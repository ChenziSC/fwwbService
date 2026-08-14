package compute;

import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import domain.carType;
import kn.uni.voronoitreemap.datastructure.OpenList;
import kn.uni.voronoitreemap.diagram.PowerDiagram;
import kn.uni.voronoitreemap.j2d.PolygonSimple;
import kn.uni.voronoitreemap.j2d.Site;

import javax.persistence.criteria.CriteriaBuilder;
import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.math.BigDecimal;
import java.text.DecimalFormat;
import java.text.SimpleDateFormat;
import java.util.*;

public class VrpSolutionImprove {
    Random ra;

    //车辆信息
    int carTypeNum;// 车型的数量
    double[] carLimitWeightArr;//不同车型 载重量
    double[] carCostArr;// 不同车型 单次出行成本
    int[] carNumArr;//不同车型 车辆提供数
    int[] carUsedNumArr;//不同车型 车辆使用数
    double maxLimitWeight;//提供车辆的最大载重量

    //订单信息
    int customerNum;// 客户数量（不包含配送中心在内）
    String[] customerIds;//客户id
    double[] customerGpsX;//客户坐标经度
    double[] customerGpsY;//客户坐标纬度
    int[] samePoint;// 表示坐标相同的地点，samePoint[66]=1表示第66个点与第一个点坐标相同
    double[] weightArr;//客户货物需求量
    double[] waitTimeArr;//客户卸货时间
    double totalweight;

    //距离信息
    HashMap<String, Integer> customerIndexMap = new HashMap<>();//存储客户id的下标
    double[][] time;//单位秒
    double[][] distance;//单位公里

    //限制信息
    double limitTime;// 限制工作时间
    double limitDistance;//行驶距离
    double balancePlan;// 能接受的最大平衡差距
    double twiceLoadingTime;//二次装载时间
    String constraintType;

    //限制步骤
    boolean twiceStep;//是否计算二次配送
    boolean balanceStep;//是否计算平衡结果

    //结果
    Matrix matrixAll = new Matrix();//结果承载类

    //维诺图n阶存储
    HashMap<Integer, List<Integer>> k1 = new HashMap<>();
    HashMap<Integer, List<Integer>> k2 = new HashMap<>();

    double localSearchFail = 0;//启发式算法失败次数（用于旅行商问题的计算）

    String baseSrc;//用例的文件路径

    boolean isSPFA;//是否使用spfa计算距离（时间）矩阵

    boolean realGps;//是否是真实坐标

    long timeInitData;//读取数据所花时间
    long timeGetInitLines;//考虑时间限制的计算 所花时间
    long timeTwiceLine;//考虑二次运输的计算 所花时间
    long timeBalance;//考虑用时均衡的计算 所花时间

    public void setBaseSrc(String baseSrc) {
        this.baseSrc = baseSrc;
    }

    public void setIsSPFA(boolean isSPFA) {
        this.isSPFA = isSPFA;
    }

    public void setRealGps(boolean realGps) {
        this.realGps = realGps;
    }

    public void setLimitOption(String constraintType, double limitTime, double limitDistance, double balancePlan, double twiceLoadingTime) {
        this.constraintType = constraintType;
        this.limitTime = limitTime * 3600.0;
        this.limitDistance = limitDistance;
        this.balancePlan = balancePlan * 60.0;
        this.twiceLoadingTime = twiceLoadingTime * 60.0;
    }

    public void setLimitSteps(boolean twiceStep, boolean balanceStep) {
        this.twiceStep = twiceStep;
        this.balanceStep = balanceStep;
    }


    //初始化函数
    void initData() {
        ra = new Random();

        initCustomerNum();

        searchOrder();
        searchCenter();

        if (isSPFA) {
            searchCu2CuSPFA();
        } else {
            searchCu2Cu();
        }
    }

    //载入客户数量
    void initCustomerNum() {
        String pathname = baseSrc + "order.txt";
        try (FileReader reader = new FileReader(pathname);
             BufferedReader br = new BufferedReader(reader) // 建立一个对象，它把文件内容转成计算机能读懂的语言
        ) {
            br.readLine();
            int num = 0;
            while (br.readLine() != null) {
                // 一次读入一行数据
                num++;
            }
            customerNum = num;
            System.out.println("不包含配送中心在内的客户数为：" + customerNum);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    //载入车型数据
    public void setCarType(List<carType> carArr) {
        carTypeNum = carArr.size();

        carLimitWeightArr = new double[carTypeNum];
        carCostArr = new double[carTypeNum];// 单次出行成本
        carNumArr = new int[carTypeNum];
        carUsedNumArr = new int[carTypeNum];
        maxLimitWeight = 0;

        for (int i = 0; i < carTypeNum; i++) {
            carLimitWeightArr[i] = carArr.get(i).getLimitWeight();
            carCostArr[i] = carArr.get(i).getCost();
            carNumArr[i] = carArr.get(i).getCarNum();
            maxLimitWeight = Math.max(maxLimitWeight, carArr.get(i).getLimitWeight());
            carUsedNumArr[i] = 0;
        }
    }

    //载入订单数据
    void searchOrder() {
        String pathname = baseSrc + "order.txt";
        int index = 1;
        customerIds = new String[customerNum + 1];
        customerGpsX = new double[customerNum + 1];
        customerGpsY = new double[customerNum + 1];
        samePoint = new int[customerNum + 1];
        weightArr = new double[customerNum + 1];
        waitTimeArr = new double[customerNum + 1];
        totalweight = 0;

        try (FileReader reader = new FileReader(pathname);
             BufferedReader br = new BufferedReader(reader) // 建立一个对象，它把文件内容转成计算机能读懂的语言
        ) {
            String line;
            br.readLine();

            while ((line = br.readLine()) != null) {
                // 一次读入一行数据
                String[] data = line.split(",");
                customerIds[index] = data[1];
                customerGpsX[index] = Double.parseDouble(data[4]);
                customerGpsY[index] = Double.parseDouble(data[5]);
                weightArr[index] = Double.parseDouble(data[2]);
                waitTimeArr[index] = Double.parseDouble(data[3]) * 60;
                customerIndexMap.put(data[1], index);

                totalweight = totalweight + Double.parseDouble(data[2]);
                index++;
            }
            System.out.println("总需求量：" + totalweight);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    //载入配送中心数据
    void searchCenter() {
        String pathname = baseSrc + "center.txt";
        try (FileReader reader = new FileReader(pathname);
             BufferedReader br = new BufferedReader(reader) // 建立一个对象，它把文件内容转成计算机能读懂的语言
        ) {
            br.readLine();
            String line = br.readLine();
            String[] data = line.split(",");

            customerIds[0] = data[0];
            customerGpsX[0] = Double.parseDouble(data[1]);
            customerGpsY[0] = Double.parseDouble(data[2]);
            weightArr[0] = 0;
            customerIndexMap.put(data[0], 0);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    //载入距离矩阵
    void searchCu2Cu() {
        String pathname = baseSrc + "Cu2Cu.txt";
        try (FileReader reader = new FileReader(pathname);
             BufferedReader br = new BufferedReader(reader) // 建立一个对象，它把文件内容转成计算机能读懂的语言
        ) {
            String line;
            br.readLine();

            time = new double[customerNum + 1][customerNum + 1];
            for (int i = 0; i < customerNum + 1; i++) {
                for (int j = 0; j < customerNum + 1; j++) {
                    if (i == j) {
                        time[i][j] = 0;
                    } else {
                        time[i][j] = Double.MAX_VALUE;//设为较大的数
                    }
                }
            }

            distance = new double[customerNum + 1][customerNum + 1];
            for (int i = 0; i < customerNum + 1; i++) {
                for (int j = 0; j < customerNum + 1; j++) {
                    if (i == j) {
                        distance[i][j] = 0;
                    } else {
                        distance[i][j] = Double.MAX_VALUE;//设为较大的数
                    }
                }
            }

            while ((line = br.readLine()) != null) {
                // 一次读入一行数据
                String[] data = line.split(",");
                int indexPre = customerIndexMap.get(data[0]);
                int indexAfter = customerIndexMap.get(data[1]);
                time[indexPre][indexAfter] = Double.parseDouble(data[2]);
                distance[indexPre][indexAfter] = Double.parseDouble(data[3]);
            }

        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    //载入时间距离数据
    void searchCu2CuSPFA() {
        String pathname = baseSrc + "Cu2Cu.txt";
        try (FileReader reader = new FileReader(pathname);
             BufferedReader br = new BufferedReader(reader) // 建立一个对象，它把文件内容转成计算机能读懂的语言
        ) {
            String str;
            br.readLine();

            List<Line> line = new ArrayList<>();

            while ((str = br.readLine()) != null) {
                // 一次读入一行数据
                String[] data = str.split(",");
                line.add(new Line(data[0], data[1], Double.parseDouble(data[2]), Double.parseDouble(data[3])));
            }

            SPFA spfa = new SPFA();

            HashMap<String, double[][]> resMap = spfa.getResult(customerIndexMap, customerIds, line,
                    limitTime, limitDistance);
            time = resMap.get("time");
            distance = resMap.get("distance");

        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    void getVoronoi() {
        PowerDiagram diagram = new PowerDiagram();

        OpenList sites = new OpenList();

        double x_min = customerGpsX[0];
        double x_max = customerGpsX[0];

        double y_min = customerGpsY[0];
        double y_max = customerGpsY[0];

        for (int i = 1; i < customerNum + 1; i++) {
            if (customerGpsX[i] < x_min) {
                x_min = customerGpsX[i];
            }
            if (customerGpsX[i] > x_max) {
                x_max = customerGpsX[i];
            }
            if (customerGpsY[i] < y_min) {
                y_min = customerGpsY[i];
            }
            if (customerGpsY[i] > y_max) {
                y_max = customerGpsY[i];
            }
        }

        double multi = 10000;

        x_min = x_min * multi;
        x_max = x_max * multi;
        y_min = y_min * multi;
        y_max = y_max * multi;

        PolygonSimple rootPolygon = new PolygonSimple();
        rootPolygon.add(x_min, y_min);
        rootPolygon.add(x_min, y_max);
        rootPolygon.add(x_max, y_max);
        rootPolygon.add(x_max, y_min);

        //查找相同坐标的点
        for (int i = 0; i <= customerNum; i++) {
            samePoint[i] = i;
        }

        for (int i = 1; i < customerNum; i++) {
            if (samePoint[i] != i) continue;
            for (int j = i + 1; j < customerNum + 1; j++) {
                if (customerGpsX[i] == customerGpsX[j] && customerGpsY[i] == customerGpsY[j] && samePoint[j] == j) {
                    samePoint[j] = i;

                    weightArr[i] = Math.min(weightArr[i] + weightArr[j], maxLimitWeight);
                    weightArr[j] = 0;
                    waitTimeArr[i] += waitTimeArr[j];
                    waitTimeArr[j] = 0;
                }
            }
        }

        for (int i = 0; i <= customerNum; i++) {
            if (samePoint[i] == i) {
                Site site = new Site(customerGpsX[i] * multi, customerGpsY[i] * multi);
                sites.add(site);
            }
        }

        diagram.setSites(sites);
        diagram.setClipPoly(rootPolygon);

        diagram.computeDiagram();

        //计算k1
        //次序回正
        ArrayList<Site> orderSites = new ArrayList<>();
        for (int i = 0; i <= customerNum; i++) {
            for (int j = 0; j < sites.size; j++) {
                if (customerGpsX[i] * multi == sites.get(j).getX() && customerGpsY[i] * multi == sites.get(j).getY()) {
                    Site s = sites.get(j);

//                    //精度误差矫正-------------------------------
//                    PolygonSimple polygon = s.getPolygon();
//                    int lineNum = polygon.length;
//                    double sX = s.getX(), sY = s.getY();
//                    for (int k = 0; k < s.getNeighbours().size(); k++) {
//                        Site neighbour = s.getNeighbours().get(k);
//                        double neiX = neighbour.getX(), neiY = neighbour.getY();
//                        boolean success = false;
//
//                        for (int q = 0; q < lineNum; q++) {
//                            double p1X = polygon.getXPoints()[q];
//                            double p1Y = polygon.getYPoints()[q];
//                            double p2X = polygon.getXPoints()[(q + 1) % lineNum];
//                            double p2Y = polygon.getYPoints()[(q + 1) % lineNum];
//                            BigDecimal b_p1X = new BigDecimal(p1X);
//                            BigDecimal b_p1Y = new BigDecimal(p1Y);
//                            BigDecimal b_p2X = new BigDecimal(p2X);
//                            BigDecimal b_p2Y = new BigDecimal(p2Y);
//                            p1X = b_p1X.setScale(6, BigDecimal.ROUND_HALF_UP).doubleValue();
//                            p1Y = b_p1Y.setScale(6, BigDecimal.ROUND_HALF_UP).doubleValue();
//                            p2X = b_p2X.setScale(6, BigDecimal.ROUND_HALF_UP).doubleValue();
//                            p2Y = b_p2Y.setScale(6, BigDecimal.ROUND_HALF_UP).doubleValue();
//
//                            if (getDistance(p1X, p1Y, p2X, p2Y) < 0.001) {
//                                continue;
//                            }
//
//                            if (sX == neiX || p1X == p2X) {
//                                if ((sX == neiX && p1Y == p2Y) || (p1X == p2X && sY == neiY)) {
//                                    success = true;
//                                    break;
//                                }
//                            } else {
//                                double lineK1 = (neiY - sY) / (neiX - sX);
//                                double lineK2 = (p1Y - p2Y) / (p1X - p2X);
//                                BigDecimal b = new BigDecimal(-lineK1 * lineK2);
//                                double res = b.setScale(2, BigDecimal.ROUND_HALF_UP).doubleValue();
//                                if (res == 1.00) {
//                                    success = true;
//                                    break;
//                                }
//                            }
//                        }
//
//                        if (!success) {
//                            ArrayList<Site> neighbours = s.getNeighbours();
//                            neighbours.remove(k);
//                            s.setNeighbours(neighbours);
//                            k--;
//                        }
//                    }
//                    //精度误差矫正-------------------------------

                    orderSites.add(s);
                    break;
                }
            }
        }

        for (int i = 1; i <= customerNum; i++) {
            List<Integer> currentK1 = new ArrayList<>();
            List<Site> neighbours = new ArrayList<>(orderSites.get(i).getNeighbours());

            for (Site neighbour : neighbours) {
                double neiX = neighbour.getX();
                double neiY = neighbour.getY();

                for (int q = 1; q <= customerNum; q++) {
                    if (orderSites.get(q).getX() == neiX && orderSites.get(q).getY() == neiY) {
//                        if (time[q][i] + time[i][q] <= 2000)
                        currentK1.add(q);
                    }
                }
            }

            //重复点添加k1
            for (int j = 1; j <= customerNum; j++) {
                if (i != j && samePoint[i] == samePoint[j]) {
                    currentK1.add(j);
                }
            }
            k1.put(i, currentK1);
        }

        //计算k2
        for (int i = 1; i <= customerNum; i++) {
            List<Integer> currentK1 = new ArrayList<>(k1.get(i));
            List<Integer> currentK2 = new ArrayList<>(currentK1);

            for (int j = 0; j < currentK1.size(); j++) {
                int no = currentK1.get(j);
                List<Integer> currentNO = new ArrayList<>(k1.get(no));
                currentNO.remove(new Integer(i));
                currentK2.addAll(currentNO);
            }
            currentK2 = removeDuplicate(currentK2);
            k2.put(i, currentK2);
        }
    }

    void initLines() {
        HashSet<Integer> availableCustomers = new HashSet<>();
        //先找出离配送中心最远的点
        int furthestIndex = -1;
        double furthestDis = -1;
        for (int i = 1; i <= customerNum; i++) {
            if (samePoint[i] == i) {
                availableCustomers.add(i);

                double timeTemp = time[0][i] + time[i][0];
                if (timeTemp > furthestDis) {
                    furthestIndex = i;
                    furthestDis = timeTemp;
                }
            }
        }
        Integer currentLineNO = 0;
        List<Integer> currentLine = new ArrayList<>();
        currentLine.add(furthestIndex);
        availableCustomers.remove(furthestIndex);

        double timeMargin = 1.1;

        while (availableCustomers.size() > 0) {
            double currentWeight = getWeightSingleLine(currentLine);
            double currentTime = getTimeSingleLine(currentLine);

            //先扩充线路，使其时间或载重量略微超出
            while (currentWeight < maxLimitWeight && currentTime < limitTime * timeMargin) {
                int lengthBefore = currentLine.size();
                currentLine = getExpandRoute(currentLine, availableCustomers);
                if (lengthBefore == currentLine.size()) break;

//                while (true) {
//                    List<Integer> temp = receiveLonelyPoint(currentLine, availableCustomers);
//                    if (currentLine.size() == temp.size()) {
//                        break;
//                    } else {
//                        currentLine = temp;
//                    }
//                }
                currentLine = receiveLonelyGroup(currentLine, availableCustomers);

                currentLine = getTspQuickly(currentLine);
                currentWeight = getWeightSingleLine(currentLine);
                currentTime = getTimeSingleLine(currentLine);
            }

//            //---测试查看
//            matrixAll.matrix.put(currentLineNO, currentLine);
//            matrixAll.matrixTwice.put(currentLineNO, new ArrayList<Integer>());
//            evaluate(matrixAll);
//            outputSingleIdeaData(matrixAll, currentLineNO);
//            //---


            boolean isDecideCar = false;
            List<Integer> lineInsert = new ArrayList<>(currentLine);
            List<Integer> lineSaving = new ArrayList<>(tspSaving(currentLine));

            lineInsert = localSearch(lineInsert);
            lineSaving = localSearch(lineSaving);

            while (!isDecideCar) {
                double minTime;
                double timeInsert = getTimeSingleLine(lineInsert);
                double timeSaving = getTimeSingleLine(lineSaving);
                if (timeInsert < timeSaving) {
                    currentLine = lineInsert;
                    minTime = timeInsert;
                } else {
                    currentLine = lineSaving;
                    minTime = timeSaving;
                }

                if (minTime <= limitTime && getWeightSingleLine(currentLine) <= maxLimitWeight) {
                    //没超标，就看能不能再借进
                    int lengthBefore = currentLine.size();
                    currentLine = borrowInVoronoi(currentLine, availableCustomers, maxLimitWeight);

                    //只有不能再借进了，已到极限，才能进行车型选择
                    if (lengthBefore == currentLine.size()) {
                        currentLine = decideCarType(currentLineNO, availableCustomers, lineInsert, lineSaving);
                        isDecideCar = true;
                    } else {
                        List<Integer> temp = new ArrayList<>(currentLine);
                        temp.removeAll(lineInsert);
                        Integer borrowInIndex = temp.get(0);
                        lineInsert = addCustomerToLine(lineInsert, borrowInIndex);
                        lineSaving = addCustomerToLine(lineSaving, borrowInIndex);
                    }
                } else {
                    //有超标，就先borrowOut，再重新while
                    currentLine = borrowOutVoronoi(currentLine, availableCustomers);
                    lineInsert.retainAll(currentLine);
                    lineSaving.retainAll(currentLine);
                }

                if (!isDecideCar) {
                    lineInsert = localSearch(lineInsert);
                    lineSaving = localSearch(lineSaving);
                }
            }

            //一辆车分配完毕
            matrixAll.matrix.put(currentLineNO, currentLine);
            matrixAll.matrixTwice.put(currentLineNO, new ArrayList<Integer>());
//            System.out.println("车辆 " + currentLineNO + " 初始化完成");
//            System.out.println("------------------------------------");
            currentLineNO++;

            //准备下一辆车
            Integer nextCustomerIndex = getNextCustomer(availableCustomers);
            currentLine = new ArrayList<>();
            currentLine.add(nextCustomerIndex);
            availableCustomers.remove(nextCustomerIndex);
        }

        evaluate(matrixAll);
    }

    List<Integer> getTspQuickly(List<Integer> line) {
        int size = line.size();

        List<Integer> res = new ArrayList<>();
        double minDis = Double.MAX_VALUE;

        for (int i = 0; i < size / 10 + 2; i++) {
            List<Integer> insertTemp = tspInsert(line);
            double insertDis = getTimeSingleLine(insertTemp);
            if (insertDis < minDis) {
                minDis = insertDis;
                res = insertTemp;
            }
        }

        return res;
    }

    List<Integer> getExpandRoute(List<Integer> currentLine, HashSet<Integer> availableCustomers) {
        currentLine = new ArrayList<>(currentLine);

        HashMap<Integer, K1Data> k1DataMap = new HashMap<>();
        for (Integer customerInLine : currentLine) {
            HashSet<Integer> currentK1 = new HashSet<>(k1.get(customerInLine));
            currentK1.retainAll(availableCustomers);
            //otherCustomer：向外扩张寻找的点
            for (Integer otherCustomer : currentK1) {
                if (k1DataMap.containsKey(otherCustomer)) continue;
                else if (time[customerInLine][otherCustomer] + time[otherCustomer][customerInLine] > limitTime / 20
                        && getAngle(customerInLine, otherCustomer) > 20) continue;

                List<Integer> tempLine = new ArrayList<>(currentLine);
                tempLine = addCustomerToLine(tempLine, otherCustomer);
                List<Integer> tempLine2 = getTspQuickly(tempLine);
                double timeTemp = Math.min(getTimeSingleLine(tempLine), getTimeSingleLine(tempLine2));

                HashSet<Integer> appear1 = new HashSet<>(k1.get(otherCustomer));
                appear1.retainAll(currentLine);

                HashSet<Integer> appear2 = new HashSet<>(k2.get(otherCustomer));
                appear2.removeAll(availableCustomers);

                K1Data newK1Data = new K1Data(otherCustomer, appear1.size(), appear2.size(),
                        timeTemp, time[0][otherCustomer] + time[otherCustomer][0]);
                k1DataMap.put(otherCustomer, newK1Data);
            }
        }

        //找到的那个点
        K1Data expandCustomer = new K1Data(-1, 0, 0, Double.MAX_VALUE, 0);
        //选择优先级：
        // 1.与路线内点的一阶次数最大
        // 2.一阶外点与除availableCustomers外的二阶数量最大
        // 3.加入路线后时间最小
        // 4.和中心的距离最远

        List<K1Data> k1DataArr = new ArrayList<>(k1DataMap.values());
        for (K1Data k1Data : k1DataArr) {
            if (k1Data.appearNum > expandCustomer.appearNum) {
                expandCustomer = k1Data;
            } else if (k1Data.appearNum == expandCustomer.appearNum) {
                if (k1Data.appearNum2 > expandCustomer.appearNum2) {
                    expandCustomer = k1Data;
                } else if (k1Data.appearNum2 == expandCustomer.appearNum2) {
                    if (k1Data.dis < expandCustomer.dis) {
                        expandCustomer = k1Data;
                    } else if (k1Data.dis == expandCustomer.dis && k1Data.dis2 > expandCustomer.dis2) {
                        expandCustomer = k1Data;
                    }
                }
            }
        }

        if (expandCustomer.index != -1) {
            Integer expandIndex = expandCustomer.index;
            currentLine.add(expandIndex);
            availableCustomers.remove(expandIndex);
//            System.out.println("expandCustomer: " + expandIndex);
        }

        return currentLine;
    }

    List<Integer> receiveLonelyPoint(List<Integer> currentLine, HashSet<Integer> availableCustomers) {
        currentLine = new ArrayList<>(currentLine);

        HashSet<Integer> leftOne = new HashSet<>();
        for (Integer customerInLine : currentLine) {
            HashSet<Integer> currentK1 = new HashSet<>(k1.get(customerInLine));
            currentK1.retainAll(availableCustomers);
            //otherCustomer：向外扩张寻找的点
            for (Integer otherCustomer : currentK1) {
                if (leftOne.contains(otherCustomer)) continue;
                else if (time[customerInLine][otherCustomer] + time[otherCustomer][customerInLine] > limitTime / 20)
                    continue;

                HashSet<Integer> leftK1 = new HashSet<>(k1.get(otherCustomer));
                leftK1.retainAll(availableCustomers);
                Iterator<Integer> it = leftK1.iterator();
                while (it.hasNext()) {
                    Integer i = it.next();
                    if (time[otherCustomer][i] + time[i][otherCustomer] > limitTime / 20) {
                        it.remove();
                    }
                }

                if (leftK1.size() <= 1) {
                    leftOne.add(otherCustomer);
                }
            }
        }

        //如果有外点的剩余一阶点小于2个，则直接收入囊中，后面的先不进行了
        currentLine.addAll(leftOne);
        availableCustomers.removeAll(leftOne);

        return currentLine;
    }

    List<Integer> receiveLonelyGroup(List<Integer> currentLine, HashSet<Integer> availableCustomers) {
        currentLine = new ArrayList<>(currentLine);

        HashSet<Integer> leftOne = new HashSet<>();

        for (Integer customerInLine : currentLine) {
            HashSet<Integer> currentK1 = new HashSet<>(k1.get(customerInLine));
            currentK1.retainAll(availableCustomers);
            //otherCustomer：向外扩张寻找的点
            for (Integer otherCustomer : currentK1) {
                if (leftOne.contains(otherCustomer)) continue;
                else if (time[customerInLine][otherCustomer] + time[otherCustomer][customerInLine] > limitTime / 20
                        && getAngle(customerInLine, otherCustomer) > 20) continue;

                HashSet<Integer> current = new HashSet<>();
                current.add(otherCustomer);

                boolean isOver = false;
                while (!isOver) {
                    int preSize = current.size();
                    HashSet<Integer> temp = new HashSet<>(current);
                    for (Integer i : current) {
                        HashSet<Integer> leftK1 = new HashSet<>(k1.get(i));
                        leftK1.retainAll(availableCustomers);
                        leftK1.removeAll(current);
                        leftK1.removeAll(leftOne);
                        for (Integer j : leftK1) {
                            if (time[i][j] + time[j][i] < limitTime / 20 || getAngle(i, j) < 20) {
                                temp.add(j);
                            }
                        }
                    }
                    current = temp;
                    if (current.size() == preSize) {
                        isOver = true;
                    }
                    if (current.size() > 10) {
                        isOver = true;
                    }
                }
                if (current.size() <= 10) {
                    leftOne.addAll(current);
                }
            }
        }

        currentLine.addAll(leftOne);
        availableCustomers.removeAll(leftOne);

        return currentLine;
    }

    List<Integer> borrowOutVoronoi(List<Integer> currentLine, HashSet<Integer> availableCustomers) {
        currentLine = new ArrayList<>(currentLine);
        Integer outCustomer;

        if (availableCustomers.size() == 0) {
            double minDis = Double.MAX_VALUE;
            int chooseIndex = -1;

            for (Integer index : currentLine) {
                double disTemp = time[0][index] + time[index][0];
                if (disTemp < minDis) {
                    minDis = disTemp;
                    chooseIndex = index;
                }
            }

            outCustomer = chooseIndex;
        } else {
            //选择优先级：
            // 1：路线内的点对剩余一阶外点的数量最大(appearNum)
            // 2：与一阶外点的距离最小(dis)
            K1Data choose = new K1Data(-1, 0, Double.MAX_VALUE);
            for (Integer customerInLine : currentLine) {
                List<Integer> leftK1 = new ArrayList<>(k1.get(customerInLine));
                leftK1.retainAll(availableCustomers);

                double minDis = Double.MAX_VALUE;
                for (Integer i : leftK1) {
                    double disTemp = time[i][customerInLine] + time[customerInLine][i];
                    if (disTemp < minDis) {
                        minDis = disTemp;
                    }
                }
                if (leftK1.size() > choose.appearNum) {
                    choose = new K1Data(customerInLine, leftK1.size(), minDis);
                } else if (leftK1.size() == choose.appearNum && minDis < choose.dis) {
                    choose = new K1Data(customerInLine, leftK1.size(), minDis);
                }
            }

            if (choose.index == -1) {
                //如果没有一阶外点了
                double minDis = Double.MAX_VALUE;
                int chooseIndex = -1;

                for (Integer customerInLine : currentLine) {
                    for (Integer otherCustomer : availableCustomers) {
                        double disTemp = time[0][customerInLine] + time[customerInLine][otherCustomer]
                                + time[otherCustomer][customerInLine] + time[customerInLine][0];
                        if (disTemp < minDis) {
                            minDis = disTemp;
                            chooseIndex = customerInLine;
                        }
                    }
                }

                outCustomer = chooseIndex;
            } else {
                outCustomer = choose.index;
            }
        }

        currentLine.remove(new Integer(outCustomer));
        availableCustomers.add(outCustomer);
//        System.out.println("借出 " + outCustomer);

        return currentLine;
    }

    List<Integer> borrowInVoronoi(List<Integer> currentLine, HashSet<Integer> availableCustomers, double limitWeight) {
        if (availableCustomers.size() == 0) return currentLine;

        int preNum = currentLine.size();
        currentLine = new ArrayList<>(currentLine);
        double currentWeight = getWeightSingleLine(currentLine);

        HashMap<Integer, K1Data> k1DataMap = new HashMap<>();
        for (Integer customerInLine : currentLine) {
            List<Integer> outLineK1 = new ArrayList<>(k1.get(customerInLine));
            outLineK1.retainAll(availableCustomers);

            for (Integer otherCustomer : outLineK1) {
                if (k1DataMap.containsKey(otherCustomer)) continue;
                else if (currentWeight + weightArr[otherCustomer] > limitWeight) continue;
                else if (time[customerInLine][otherCustomer] + time[otherCustomer][customerInLine] > limitTime / 20
                        || getAngle(customerInLine, otherCustomer) > 20) continue;

                List<Integer> tempLine = new ArrayList<>(currentLine);
                tempLine = addCustomerToLine(tempLine, otherCustomer);
                double timeTemp = getTimeSingleLine(tempLine);

                HashSet<Integer> appear1 = new HashSet<>(k1.get(otherCustomer));
                appear1.retainAll(currentLine);

                HashSet<Integer> appear2 = new HashSet<>(k2.get(otherCustomer));
                appear2.removeAll(availableCustomers);

                k1DataMap.put(otherCustomer, new K1Data(otherCustomer, appear1.size(), appear2.size(),
                        timeTemp, time[0][otherCustomer] + time[otherCustomer][0]));
            }
        }

        List<K1Data> k1DataArr = new ArrayList<>(k1DataMap.values());
        //排序
        // 1、appearNum：外点与本路线内所有点的一阶个数 从大到小
        // 2、appearNum2：一阶外点与除availableCustomers外的二阶数量个数 从大到小
        // 3、dis：加入路线后的时间 从小到大
        // 4、dis2：和中心的距离 从大到小
        Collections.sort(k1DataArr, new Comparator<K1Data>() {
            @Override
            public int compare(K1Data p1, K1Data p2) {
                if (p1.appearNum == p2.appearNum) {
                    if (p1.appearNum2 == p2.appearNum2) {
                        if (p1.dis == p2.dis) {
                            double temp = p1.dis2 - p2.dis2;
                            if (temp > 0) {
                                return -1;
                            } else if (temp < 0) {
                                return 1;
                            } else {
                                return 0;
                            }
                        } else {
                            double temp = p1.dis - p2.dis;
                            if (temp > 0) {
                                return 1;
                            } else if (temp < 0) {
                                return -1;
                            } else {
                                return 0;
                            }
                        }
                    } else {
                        return -(p1.appearNum2 - p2.appearNum2);
                    }
                } else {
                    return -(p1.appearNum - p2.appearNum);
                }
            }
        });

        List<Integer> readyCustomers = new ArrayList<>();
        for (K1Data k1data : k1DataArr) {
            readyCustomers.add(k1data.index);
        }

        for (Integer customerNO : readyCustomers) {
            List<Integer> lineTemp = addCustomerToLine(currentLine, customerNO);

            if (getTimeSingleLine(lineTemp) <= limitTime) {
                currentLine = lineTemp;
                availableCustomers.remove(customerNO);
//                System.out.println("借进 " + customerNO);
                break;
            }
        }

        //如果一阶外点都不行，则最后去离配送中心较近的点去查找
        if (preNum == currentLine.size()) {
            List<K1Data> planB = new ArrayList<>();
            for (Integer customerNO : availableCustomers) {
                if (readyCustomers.contains(customerNO) || currentWeight + weightArr[customerNO] > limitWeight) {
                    continue;
                }

                if (time[0][customerNO] + time[customerNO][0] < limitTime / 20) {
                    planB.add(new K1Data(customerNO));
                } else {
                    for (int i = 0; i < currentLine.size() - 1; i++) {
                        double angle1 = getAngle(customerNO, currentLine.get(i));
                        double angle2 = getAngle(customerNO, currentLine.get(i + 1));

                        double angle3 = getAngle(currentLine.get(i), currentLine.get(i + 1));
                        if (angle1 + angle2 < angle3 + 20) {
                            planB.add(new K1Data(customerNO));
                            break;
                        }
                    }
                }
            }

            for (int i = 0; i < planB.size(); i++) {
                K1Data k1Data = planB.get(i);
                Integer index = k1Data.index;

                HashSet<Integer> currentKn = new HashSet<>();
                currentKn.add(index);

                for (int kn = 1; ; kn++) {
                    HashSet<Integer> oneK1 = new HashSet<>();
                    for (Integer j : currentKn) {
                        oneK1.addAll(k1.get(j));
                    }
                    HashSet<Integer> temp = new HashSet<>(oneK1);
                    oneK1.retainAll(currentLine);
                    if (oneK1.size() > 0) {
                        double minKDis = Double.MAX_VALUE;
                        for (Integer j : oneK1) {
                            minKDis = Math.min(minKDis, time[index][j] + time[j][index]);
                        }
                        k1Data.appearNum = kn;
                        k1Data.dis = minKDis;

                        break;
                    } else {
                        currentKn.addAll(temp);
                    }
                }
            }

            Collections.sort(planB, new Comparator<K1Data>() {
                @Override
                public int compare(K1Data p1, K1Data p2) {
                    if (p1.appearNum == p2.appearNum) {
                        if (p1.dis > p2.dis) return 1;
                        else if (p1.dis < p2.dis) return -1;
                        else return 0;
                    } else {
                        return p1.appearNum - p2.appearNum;
                    }
                }
            });

            for (K1Data k1Data : planB) {
                Integer customerNO = k1Data.index;
                List<Integer> lineTemp = addCustomerToLine(currentLine, customerNO);

                if (getTimeSingleLine(lineTemp) <= limitTime) {
                    currentLine = lineTemp;
                    availableCustomers.remove(customerNO);
//                    System.out.println("借进 " + customerNO);
                    break;
                }
            }
        }

//        //如果还是不能借进，且时长小于3.5小时，就找离线路最近的点
//        if (preNum == currentLine.size() && getTimeSingleLine(currentLine) < limitTime * 0.7) {
//            List<K1Data> arr = new ArrayList<>();
//
//            for (Integer i : availableCustomers) {
//                if (currentWeight + weightArr[i] > limitWeight) continue;
//
//                double minDis = Double.MAX_VALUE;
//                for (Integer j : currentLine) {
//                    double tempDis = time[i][j] + time[j][i];
//                    if (tempDis < minDis) {
//                        minDis = tempDis;
//                    }
//                }
//                arr.add(new K1Data(i, -1, minDis));
//            }
//
//            Collections.sort(arr, new Comparator<K1Data>() {
//                @Override
//                public int compare(K1Data p1, K1Data p2) {
//                    if (p1.dis > p2.dis) {
//                        return 1;
//                    } else if (p1.dis < p2.dis) {
//                        return -1;
//                    } else {
//                        return 0;
//                    }
//                }
//            });
//
//            for (K1Data k1Data : arr) {
//                Integer customerNO = k1Data.index;
//                List<Integer> lineTemp = addCustomerToLine(currentLine, customerNO);
//
//                if (getTimeSingleLine(lineTemp) <= limitTime) {
//                    currentLine = lineTemp;
//                    availableCustomers.remove(customerNO);
////                    System.out.println("借进 " + customerNO);
//                    break;
//                }
//            }
//        }

        return currentLine;
    }

//    double[] getLineCenter(List<Integer> line) {
//        int size = line.size();
//        double avgX = 0, avgY = 0;
//
//        for (Integer index : line) {
//            avgX += customerGpsX[index];
//            avgY += customerGpsY[index];
//        }
//
//        double[] res = {avgX / size, avgY / size};
//        return res;
//    }

    //求两点与配送中心的夹角
    double getAngle(Integer point1, Integer point2) {
        //把两条线段平移到原点（线段开始、结束均减去开始点的坐标）
        double a = getDistance(customerGpsX[0], customerGpsY[0], customerGpsX[point1], customerGpsY[point1]);
        double b = getDistance(customerGpsX[0], customerGpsY[0], customerGpsX[point2], customerGpsY[point2]);
        double c = getDistance(customerGpsX[point1], customerGpsY[point1], customerGpsX[point2], customerGpsY[point2]);

        if (a == b) return 0;

        double cos = (a * a + b * b - c * c) / (2 * a * b);
        double res = Math.acos(cos) * 180 / Math.PI;

        return res;
    }

    List<Integer> removeDuplicate(List<Integer> list) {
        HashSet<Integer> hash = new HashSet<>(list);
        List<Integer> res = new ArrayList<>(hash);
        return res;
    }

    List<Integer> tspSaving(List<Integer> currentClass) {
        List<Integer> customerList = new ArrayList<>(currentClass);
        int currentNum = currentClass.size();

        //heng为尾部寻找，zong为头部寻找
        int[][] savingRankNO_heng = new int[currentNum][currentNum];
        int[][] savingRankNO_zong = new int[currentNum][currentNum];
        double[][] savingRankVal_heng = new double[currentNum][currentNum];
        double[][] savingRankVal_zong = new double[currentNum][currentNum];

        for (int i = 0; i < currentNum; i++) {
            for (int j = 0; j < currentNum; j++) {
                int ii = customerList.get(i);
                int jj = customerList.get(j);

                savingRankNO_heng[i][j] = j;
                savingRankVal_heng[i][j] = time[ii][0] + time[0][jj] - time[ii][jj];

                savingRankNO_zong[i][j] = j;
                savingRankVal_zong[i][j] = time[jj][0] + time[0][ii] - time[jj][ii];
            }
        }

        for (int i = 0; i < currentNum; i++) {

            for (int ii = 0; ii < currentNum - 1; ii++) {
                for (int jj = ii + 1; jj < currentNum; jj++) {
                    if (savingRankVal_heng[i][ii] < savingRankVal_heng[i][jj]) {
                        int tempNO = savingRankNO_heng[i][ii];
                        savingRankNO_heng[i][ii] = savingRankNO_heng[i][jj];
                        savingRankNO_heng[i][jj] = tempNO;

                        double tempValue = savingRankVal_heng[i][ii];
                        savingRankVal_heng[i][ii] = savingRankVal_heng[i][jj];
                        savingRankVal_heng[i][jj] = tempValue;
                    }
                }
            }

            for (int ii = 0; ii < currentNum - 1; ii++) {
                for (int jj = ii + 1; jj < currentNum; jj++) {
                    if (savingRankVal_zong[i][ii] < savingRankVal_zong[i][jj]) {
                        int tempNO = savingRankNO_zong[i][ii];
                        savingRankNO_zong[i][ii] = savingRankNO_zong[i][jj];
                        savingRankNO_zong[i][jj] = tempNO;

                        double tempValue = savingRankVal_zong[i][ii];
                        savingRankVal_zong[i][ii] = savingRankVal_zong[i][jj];
                        savingRankVal_zong[i][jj] = tempValue;
                    }
                }
            }
        }

        double minTime = 10000 * 3600;
        List<Integer> result = new ArrayList<>();

        for (int i = 0; i < currentNum; i++) {
            Set<Integer> available = new HashSet<>(currentClass);

            int currentHead;
            int currentFoot;

//            int random = ra.nextInt(currentNum);
            currentHead = i;
            currentFoot = i;
            available.remove(customerList.get(i));
            List<Integer> currentCar = new ArrayList<>();
            currentCar.add(customerList.get(i));

            while (available.size() > 0) {
                int headBest = 0, footBest = 0;
                double headValue = 0, footValue = 0;
                for (int q = 0; q < currentNum; q++) {
                    if (available.contains(customerList.get(savingRankNO_heng[currentHead][q]))) {
                        footBest = savingRankNO_heng[currentHead][q];
                        footValue = savingRankVal_heng[currentHead][q];
                        break;
                    }
                }
                for (int q = 0; q < currentNum; q++) {
                    if (available.contains(customerList.get(savingRankNO_zong[currentFoot][q]))) {
                        headBest = savingRankNO_zong[currentFoot][q];
                        headValue = savingRankVal_zong[currentFoot][q];
                        break;
                    }
                }

                if (headValue >= footValue) {
                    currentCar.add(0, customerList.get(headBest));
                    available.remove(customerList.get(headBest));
                    currentHead = headBest;
                } else {
                    currentCar.add(customerList.get(footBest));
                    available.remove(customerList.get(footBest));
                    currentFoot = footBest;
                }
            }
            double time = getTimeSingleLine(currentCar);
            if (time < minTime) {
                result = new ArrayList<>(currentCar);
                minTime = time;
            }
        }
        return result;
    }

    List<Integer> tspInsert(List<Integer> currentClass) {
        List<Integer> customerList = new ArrayList<>(currentClass);
        int currentNum = currentClass.size();

        int[] referenceDisNO = new int[currentNum];
        double[] referenceDisVal = new double[currentNum];

        int reference = ra.nextInt(currentNum + 1);
//        int reference = 0;

        for (int i = 0; i < currentNum; i++) {
            int ii = customerList.get(i);

            referenceDisNO[i] = ii;
            referenceDisVal[i] = time[reference][ii] + time[ii][reference];
        }

        for (int i = 0; i < currentNum - 1; i++) {
            for (int j = i + 1; j < currentNum; j++) {
                if (referenceDisVal[i] > referenceDisVal[j]) {
                    int tempNO = referenceDisNO[i];
                    referenceDisNO[i] = referenceDisNO[j];
                    referenceDisNO[j] = tempNO;

                    double tempValue = referenceDisVal[i];
                    referenceDisVal[i] = referenceDisVal[j];
                    referenceDisVal[j] = tempValue;
                }
            }
        }

        List<Integer> result = new ArrayList<>();
        result.add(referenceDisNO[0]);
        int k = 1;
        while (k < currentNum) {
            int thisCustomer = referenceDisNO[k];

            int minIndex = 0;
            double minTime = 10000 * 3600;

            for (int i = 0; i <= result.size(); i++) {
                List<Integer> temp = new ArrayList<>(result);
                temp.add(i, thisCustomer);
                double time = getTimeSingleLine(temp);
                if (time < minTime) {
                    minIndex = i;
                    minTime = time;
                }
            }

            result.add(minIndex, thisCustomer);
            k++;
        }

        return result;
    }

    List<Integer> insertSearch(List<Integer> currentLine) {
//        insertSearchNum++;

        int num = currentLine.size();
        if (num < 3) return currentLine;

        int insertIndex = ra.nextInt(num);
        int insertNO = currentLine.get(insertIndex);

//        int insertedIndex = ra.nextInt(num);
//        while (insertedIndex == insertIndex) {
//            insertedIndex = ra.nextInt(num);
//        }
//        int insertedNO = currentLine.get(insertedIndex);

        List<Integer> existK2 = new ArrayList<>(k2.get(insertNO));
        existK2.retainAll(currentLine);
        int insertedNO = insertNO;

        if (existK2.size() > 0) {
            int ran = ra.nextInt(existK2.size());
            insertedNO = existK2.get(ran);
        } else {
            while (insertedNO == insertNO) {
                int ran = ra.nextInt(num);
                insertedNO = currentLine.get(ran);
            }
        }

        List<Integer> newLine = new ArrayList<>(currentLine);
        newLine.remove(insertIndex);
        newLine.add(newLine.indexOf(insertedNO), insertNO);

        if (getTimeSingleLine(newLine) < getTimeSingleLine(currentLine)) {
            currentLine = new ArrayList<>(newLine);
//            insertSearchSuccess++;
            localSearchFail = 0;
        }
        return currentLine;
    }

    List<Integer> swapSearch(List<Integer> currentLine) {
//        swapSearchNum++;

        int num = currentLine.size();
        if (num < 3) return currentLine;

        int swapIndex = ra.nextInt(num);
        int swapNo = currentLine.get(swapIndex);

        int swappedIndex = ra.nextInt(num);
        while (swappedIndex == swapIndex) {
            swappedIndex = ra.nextInt(num);
        }
        int swappedNO = currentLine.get(swappedIndex);

        List<Integer> newLine = new ArrayList<>(currentLine);
        newLine.set(swapIndex, swappedNO);
        newLine.set(swappedIndex, swapNo);

        if (getTimeSingleLine(newLine) < getTimeSingleLine(currentLine)) {
            currentLine = new ArrayList<>(newLine);
//            swapSearchSuccess++;
            localSearchFail = 0;
        }
        return currentLine;
    }

    List<Integer> opt_2Search(List<Integer> currentLine) {
//        opt_2SearchNum++;

        int num = currentLine.size();
        if (num < 3) return currentLine;

        int ran1 = ra.nextInt(num);
        int ran2 = ra.nextInt(num);
        while (ran1 == ran2) {
            ran2 = ra.nextInt(num);
        }
        if (ran1 > ran2) {// 确保ran1<ran2
            int temp = ran1;
            ran1 = ran2;
            ran2 = temp;
        }

        List<Integer> newLine = new ArrayList<>(currentLine);

        for (int i = ran1; i <= (ran1 + ran2) / 2; i++) {
            int temp = newLine.get(i);
            newLine.set(i, newLine.get(ran1 + ran2 - i));
            newLine.set(ran1 + ran2 - i, temp);
        }

        if (getTimeSingleLine(newLine) < getTimeSingleLine(currentLine)) {
            currentLine = new ArrayList<>(newLine);
//            opt_2SearchSuccess++;
            localSearchFail = 0;
        }
        return currentLine;
    }

    List<Integer> opt_3Search(List<Integer> currentLine) {
//        opt_3SearchNum++;

        int num = currentLine.size();

        if (num < 3) return currentLine;

        int separate1 = ra.nextInt(num + 1 - 2);//num+1个分割线，后两个不能用
        int separate2 = ra.nextInt((num + 1 - 1) - (separate1 + 1)) + (separate1 + 1);
        int separate3 = ra.nextInt((num + 1) - (separate2 + 1)) + (separate2 + 1);

        double minTime = 10000 * 3600;

        List<Integer>[] listOrder1 = new ArrayList[2];
        List<Integer>[] listOrder2 = new ArrayList[2];

        List<Integer> listHead = new ArrayList<>(currentLine.subList(0, separate1));

        listOrder1[0] = new ArrayList<>(currentLine.subList(separate1, separate2));
        listOrder2[0] = new ArrayList<>(currentLine.subList(separate2, separate3));

        listOrder1[1] = new ArrayList<>(currentLine.subList(separate2, separate3));
        listOrder2[1] = new ArrayList<>(currentLine.subList(separate1, separate2));

        List<Integer> listFoot = new ArrayList<>(currentLine.subList(separate3, num));


        List<Integer> newLine = new ArrayList<>();
        for (int i = 0; i < 2; i++) {
            List<Integer> firstRound = new ArrayList<>(listHead);
            if (i == 0) {
                firstRound.addAll(listOrder1[0]);
            } else {
                List<Integer> temp = new ArrayList<>(listOrder1[0]);
                Collections.reverse(temp);
                firstRound.addAll(temp);
            }
            for (int j = 0; j < 2; j++) {
                List<Integer> secondRound = new ArrayList<>(firstRound);
                if (j == 0) {
                    secondRound.addAll(listOrder1[1]);
                } else {
                    List<Integer> temp = new ArrayList<>(listOrder1[1]);
                    Collections.reverse(temp);
                    secondRound.addAll(temp);
                }
                secondRound.addAll(listFoot);
                double time = getTimeSingleLine(secondRound);
                if (time < minTime) {
                    minTime = time;
                    newLine = new ArrayList<>(secondRound);
                }
            }
        }

        for (int i = 0; i < 2; i++) {
            List<Integer> firstRound = new ArrayList<>(listHead);
            if (i == 0) {
                firstRound.addAll(listOrder2[0]);
            } else {
                List<Integer> temp = new ArrayList<>(listOrder2[0]);
                Collections.reverse(temp);
                firstRound.addAll(temp);
            }
            for (int j = 0; j < 2; j++) {
                List<Integer> secondRound = new ArrayList<>(firstRound);
                if (j == 0) {
                    secondRound.addAll(listOrder2[1]);
                } else {
                    List<Integer> temp = new ArrayList<>(listOrder2[1]);
                    Collections.reverse(temp);
                    secondRound.addAll(temp);
                }
                secondRound.addAll(listFoot);
                double time = getTimeSingleLine(secondRound);
                if (time < minTime) {
                    minTime = time;
                    newLine = new ArrayList<>(secondRound);
                }
            }
        }

        if (minTime < getTimeSingleLine(currentLine) && !newLine.isEmpty()) {
            currentLine = new ArrayList<>(newLine);
//            opt_3SearchSuccess++;
            localSearchFail = 0;
        }

        return currentLine;
    }

    List<Integer> opt_orSearch(List<Integer> currentLine) {
//        opt_orSearchNum++;

        int num = currentLine.size();

        if (num < 2) return currentLine;

        int orNum = ra.nextInt(num / 5 + 1) + 1;
        int ran1 = ra.nextInt(num - orNum + 1);
        List<Integer> separate = new ArrayList<>(currentLine.subList(ran1, orNum + ran1));

        List<Integer> newLine1 = new ArrayList<>(currentLine);
        newLine1.removeAll(separate);
        List<Integer> newLine2 = new ArrayList<>(newLine1);

        List<Integer> existK2 = new ArrayList<>(k2.get(separate.get(0)));
        existK2.retainAll(newLine1);
        if (existK2.isEmpty()) {
            return currentLine;
        }
        int number = existK2.get(ra.nextInt(existK2.size()));
        int ran2 = newLine1.indexOf(number);

//        int ran2 = ra.nextInt(newLine.size() + 1);
        newLine1.addAll(ran2, separate);
        Collections.reverse(separate);
        newLine2.addAll(ran2, separate);

        List<Integer> newLine = new ArrayList<>();

        if (getTimeSingleLine(newLine1) < getTimeSingleLine(newLine2)) {
            newLine = new ArrayList<>(newLine1);
        } else {
            newLine = new ArrayList<>(newLine2);
        }

        if (getTimeSingleLine(newLine) < getTimeSingleLine(currentLine)) {
            currentLine = new ArrayList<>(newLine);
//            opt_orSearchSuccess++;
            localSearchFail = 0;
        }

        return currentLine;
    }

    List<Integer> localSearch(List<Integer> line) {
        List<Integer> currentLine = new ArrayList<>(line);
        int size = currentLine.size();
        localSearchFail = 0;

        double limit = 0;
        if (size < 40) {
            limit = Math.pow(10, 1 + size / 10) * (size % 10 + 1) * 1.2;
        } else {
            limit = 250000;
        }

        while (localSearchFail < limit) {
            localSearchFail++;
            switch (ra.nextInt(2)) {
//                case 2: {
//                    currentLine = insertSearch(currentLine);
//                    break;
//                }
//                case 2: {
//                    currentLine = swapSearch(currentLine);
//                    break;
//                }
//                case 2: {
//                    currentLine = opt_2Search(currentLine);
//                    break;
//                }
                case 0: {
                    currentLine = opt_3Search(currentLine);
                    break;
                }
                case 1: {
                    currentLine = opt_orSearch(currentLine);
                    break;
                }
                default:
            }
        }

        return currentLine;
    }

    double getTimeSingleLine(List<Integer> line) {
        if (line.isEmpty()) return 0;

        double res = 0;
        res += (time[0][line.get(0)] + waitTimeArr[line.get(0)]);
        for (int i = 1; i < line.size(); i++) {
            res += (time[line.get(i - 1)][line.get(i)] + waitTimeArr[line.get(i)]);
        }
        res += time[line.get(line.size() - 1)][0];
        return res;
    }

    double getWeightSingleLine(List<Integer> line) {
        double res = 0;
        for (Integer i : line) {
            res += weightArr[i];
        }
        return res;
    }

    double getWeightSingleLine(Set<Integer> line) {
        double res = 0;
        for (Integer i : line) {
            res += weightArr[i];
        }
        return res;
    }

    int getNextCustomer(HashSet<Integer> availableCustomers) {
        if (availableCustomers.isEmpty()) return -1;

        HashSet<Integer> done = new HashSet<>();
        for (int i = 1; i <= customerNum; i++) {
            done.add(i);
        }
        done.removeAll(availableCustomers);

        HashSet<Integer> k1Set = new HashSet<>();
        for (Integer index : done) {
            k1Set.addAll(k1.get(index));
        }
        k1Set.retainAll(availableCustomers);

        int nextCustomer = -1;
        double maxDisFromCenter = 0;
        int minLeftK1 = Integer.MAX_VALUE;
        for (Integer index : k1Set) {
            double disFromCenter = time[0][index] + time[index][0];
            HashSet<Integer> leftK1 = new HashSet<>(k1.get(index));
            leftK1.retainAll(availableCustomers);
            int leftK1Num = leftK1.size();

            if (disFromCenter > maxDisFromCenter ||
                    (disFromCenter == maxDisFromCenter && leftK1Num < minLeftK1)) {
                nextCustomer = index;
                maxDisFromCenter = disFromCenter;
                minLeftK1 = leftK1Num;
            }
        }

        if (nextCustomer == -1) {
            //如果没有一阶的剩余了，就找离配送中心最远的点
            System.out.println("没有一阶的剩余了，就找离配送中心最远的点");
            Integer longestIndex = -1;
            double longestDis = 0;
            for (Integer index : availableCustomers) {
                double disTemp = time[0][index] + time[index][0];
                if (disTemp > longestDis) {
                    longestDis = disTemp;
                    longestIndex = index;
                }
            }
            nextCustomer = longestIndex;
        }

        return nextCustomer;
    }

    List<Integer> decideCarType(Integer lineNO, HashSet<Integer> availableCustomers,
                                List<Integer> lineInsert, List<Integer> lineSaving) {
        lineInsert = new ArrayList<>(lineInsert);
        lineSaving = new ArrayList<>(lineSaving);

        double weight = getWeightSingleLine(lineInsert);
        //initCarIndex：能够容纳当前载货量的最小车
        int initCarIndex = -1;
        for (int i = 0; i < carTypeNum; i++) {
            if (carLimitWeightArr[i] >= weight) {
                initCarIndex = i;
                break;
            }
        }
        if (initCarIndex == -1) {
            //没有车能容纳，就选最大的车
            initCarIndex = carTypeNum - 1;
        }

        //最终选择的车型
        int finalCarIndex = -1;
        int carIndexIfNot = -1;
        double minAvgCost = Double.MAX_VALUE;

        for (int i = 0; i <= initCarIndex; i++) {
            double avgCostTemp;
            if (carLimitWeightArr[i] > weight) {
                avgCostTemp = carCostArr[i] / weight;
            } else {
                avgCostTemp = carCostArr[i] / carLimitWeightArr[i];
            }

            if (avgCostTemp < minAvgCost) {
                carIndexIfNot = i;

                if (carUsedNumArr[i] < carNumArr[i]) {
                    minAvgCost = avgCostTemp;
                    finalCarIndex = i;
                }
            }
        }

        //如果之前的车型都被用完了，就从之后开始找能用的最小车型
        if (finalCarIndex == -1) {
            for (int i = initCarIndex + 1; i < carTypeNum; i++) {
                if (carUsedNumArr[i] < carNumArr[i]) {
                    finalCarIndex = i;
                    break;
                }
            }
        }

        //如果还是-1，说明所有车都被用完了，还是用平均重量成本最低的吧。。
        if (finalCarIndex == -1) {
            finalCarIndex = carIndexIfNot;
        }

        matrixAll.chooseCar.put(lineNO, finalCarIndex);
        double limitWeight = carLimitWeightArr[finalCarIndex];
        carUsedNumArr[finalCarIndex]++;

//        System.out.println("车辆编号：" + lineNO + " 初始重量：" + weight + " 选择车型：" + limitWeight);

        List<Integer> currentLine = new ArrayList<>();
        boolean isOver = false;
        while (!isOver) {
            double minTime;
            double timeInsert = getTimeSingleLine(lineInsert);
            double timeSaving = getTimeSingleLine(lineSaving);
            if (timeInsert < timeSaving) {
                currentLine = lineInsert;
                minTime = timeInsert;
            } else {
                currentLine = lineSaving;
                minTime = timeSaving;
            }

            if (minTime <= limitTime && getWeightSingleLine(currentLine) <= limitWeight) {
                //没超标，就看能不能再借进
                int lengthBefore = currentLine.size();
                currentLine = borrowInVoronoi(currentLine, availableCustomers, limitWeight);

                //只有不能再借进了，已到极限，才能完成本路线
                if (lengthBefore == currentLine.size()) {
                    isOver = true;
                } else {
                    List<Integer> temp = new ArrayList<>(currentLine);
                    temp.removeAll(lineInsert);
                    Integer borrowInIndex = temp.get(0);
                    lineInsert = addCustomerToLine(lineInsert, borrowInIndex);
                    lineSaving = addCustomerToLine(lineSaving, borrowInIndex);
                }
            } else {
                //有超标，就先borrowOut，再重新while
                currentLine = borrowOutVoronoi(currentLine, availableCustomers);
                lineInsert.retainAll(currentLine);
                lineSaving.retainAll(currentLine);
            }

            if (!isOver) {
                lineInsert = localSearch(lineInsert);
                lineSaving = localSearch(lineSaving);
            }
        }

        return currentLine;
    }

    List<Integer> addCustomerToLine(List<Integer> line, int customerNO) {
        List<Integer> thisLine = new ArrayList<>(line);
        thisLine.add(0, 0);
        thisLine.add(0);
        double minTime = Double.MAX_VALUE;//添加后增加的时间
        int minIndex = 0;
        for (int i = 1; i < thisLine.size(); i++) {
            double currentTime = time[thisLine.get(i - 1)][customerNO] + time[customerNO][thisLine.get(i)]
                    - time[thisLine.get(i - 1)][thisLine.get(i)];
            if (currentTime < minTime) {
                minTime = currentTime;
                minIndex = i;
            }
        }

        thisLine.add(minIndex, customerNO);
        thisLine.remove(new Integer(0));
        thisLine.remove(new Integer(0));
        return thisLine;
    }

    double getDistance(double x1, double y1, double x2, double y2) {
        return Math.sqrt(Math.pow(x1 - x2, 2) + Math.pow(y1 - y2, 2));
    }

    void evaluate(Matrix m) {
        HashSet<Integer> existLineNO = new HashSet<>();

        HashMap<Integer, List<Integer>> matrix = new HashMap<>(m.matrix);
        HashMap<Integer, Double> timeMap = new HashMap<>();
        HashMap<Integer, Double> distanceMap = new HashMap<>();
        HashMap<Integer, Double> weightMap = new HashMap<>();
        HashMap<Integer, Double> centerDisMap = new HashMap<>();
        HashMap<Integer, Double[]> centerGPSMap = new HashMap<>();

        HashMap<Integer, List<Integer>> matrixTwice = new HashMap<>(m.matrixTwice);
        HashMap<Integer, Double> timeMapTwice = new HashMap<>();
        HashMap<Integer, Double> distanceTwice = new HashMap<>();
        HashMap<Integer, Double> weightMapTwice = new HashMap<>();
        HashMap<Integer, Double> centerDisMapTwice = new HashMap<>();
        HashMap<Integer, Double[]> centerGPSMapTwice = new HashMap<>();

        HashMap<Integer, Integer> customerLineNO = new HashMap<>();

        double timeAll = 0;//总时间
        double distanceAll = 0;//总路程
        double costAll = 0;
        int carNum = 0;

        double maxTime = 0;
        double minTime = 99999999;

        for (int i = 0; i < matrix.size(); i++) {
            double singleTimeAll = 0;

            if (matrix.get(i).size() > 0) {
                carNum++;

                List<Integer> currentList = new ArrayList<>(matrix.get(i));
                double currentTime = 0;
                double currentDistance = 0;
                double currentWeight = 0;
                double avgX = 0;
                double avgY = 0;

                currentTime += (time[0][currentList.get(0)] + waitTimeArr[currentList.get(0)]);
                currentDistance += distance[0][currentList.get(0)];
                currentWeight += weightArr[currentList.get(0)];
                avgX += customerGpsX[currentList.get(0)];
                avgY += customerGpsY[currentList.get(0)];

                customerLineNO.put(currentList.get(0), i);

                for (int j = 1; j < currentList.size(); j++) {
                    currentTime += time[currentList.get(j - 1)][currentList.get(j)] + waitTimeArr[currentList.get(j)];
                    currentDistance += distance[currentList.get(j - 1)][currentList.get(j)];
                    currentWeight += weightArr[currentList.get(j)];
                    avgX += customerGpsX[currentList.get(j)];
                    avgY += customerGpsY[currentList.get(j)];

                    customerLineNO.put(currentList.get(j), i);
                }
                currentTime += time[currentList.get(currentList.size() - 1)][0];
                currentDistance += distance[currentList.get(currentList.size() - 1)][0];

                timeMap.put(i, currentTime);
                distanceMap.put(i, currentDistance);
                singleTimeAll += currentTime;
                weightMap.put(i, currentWeight);
                timeAll += currentTime;
                distanceAll += currentDistance;

                avgX = avgX / currentList.size();
                avgY = avgY / currentList.size();

                centerDisMap.put(i, getDistance(avgX, avgY, customerGpsX[0], customerGpsY[0]));
                Double[] gps = {avgX, avgY};
                centerGPSMap.put(i, gps);

                if (m.chooseCar.containsKey(i)) {
                    costAll += carCostArr[m.chooseCar.get(i)];
                }

            } else {
                timeMap.put(i, new Double(0));
                distanceMap.put(i, new Double(0));
            }

            if (matrixTwice.get(i).size() > 0) {
                List<Integer> currentList = new ArrayList<>(matrixTwice.get(i));
                double currentTime = twiceLoadingTime;
                double currentDistance = 0;
                double currentWeight = 0;
                double avgX = 0;
                double avgY = 0;

                currentTime += (time[0][currentList.get(0)] + waitTimeArr[currentList.get(0)]);
                currentDistance += distance[0][currentList.get(0)];
                currentWeight += weightArr[currentList.get(0)];
                avgX += customerGpsX[currentList.get(0)];
                avgY += customerGpsY[currentList.get(0)];

                customerLineNO.put(currentList.get(0), i);

                for (int j = 1; j < currentList.size(); j++) {
                    currentTime += time[currentList.get(j - 1)][currentList.get(j)] + waitTimeArr[currentList.get(j)];
                    currentDistance += distance[currentList.get(j - 1)][currentList.get(j)];
                    currentWeight += weightArr[currentList.get(j)];
                    avgX += customerGpsX[currentList.get(j)];
                    avgY += customerGpsY[currentList.get(j)];

                    customerLineNO.put(currentList.get(j), i);
                }
                currentTime += time[currentList.get(currentList.size() - 1)][0];
                currentDistance += distance[currentList.get(currentList.size() - 1)][0];

                timeMapTwice.put(i, currentTime);
                distanceTwice.put(i, currentDistance);
                singleTimeAll += currentTime;
                weightMapTwice.put(i, currentWeight);
                timeAll += currentTime;
                distanceAll += currentDistance;

                avgX = avgX / currentList.size();
                avgY = avgY / currentList.size();

                centerDisMapTwice.put(i, getDistance(avgX, avgY, customerGpsX[0], customerGpsY[0]));
                Double[] gps = {avgX, avgY};
                centerGPSMapTwice.put(i, gps);
            } else {
                timeMapTwice.put(i, new Double(0));
                distanceTwice.put(i, new Double(0));
            }

            if (singleTimeAll > 0) {
                existLineNO.add(i);
                if (singleTimeAll < minTime) {
                    minTime = singleTimeAll;
                }
                if (singleTimeAll > maxTime) {
                    maxTime = singleTimeAll;
                }
            }
        }

        m.existLineNO = new HashSet<>(existLineNO);

        m.timeMap = new HashMap<>(timeMap);
        m.distanceMap = new HashMap<>(distanceMap);
        m.weightMap = new HashMap<>(weightMap);
        m.centerDisMap = new HashMap<>(centerDisMap);
        m.centerGPSMap = new HashMap<>(centerGPSMap);

        m.timeMapTwice = new HashMap<>(timeMapTwice);
        m.distanceTwice = new HashMap<>(distanceTwice);
        m.weightMapTwice = new HashMap<>(weightMapTwice);
        m.centerDisMapTwice = new HashMap<>(centerDisMap);
        m.centerGPSMapTwice = new HashMap<>(centerGPSMap);

        m.customerLineNO = new HashMap<>(customerLineNO);

        m.costAll = costAll;
        m.timeAll = timeAll;
        m.distanceAll = distanceAll;
        m.balance = maxTime - minTime;
        m.carNum = carNum;

        //计算装载利用率
        double totalCapacity = 0;
        for (int i = 0; i < carTypeNum; i++) {
            totalCapacity += carUsedNumArr[i] * carLimitWeightArr[i];
        }

        m.utilization = totalweight / totalCapacity;
    }

    Boolean modifyResult(Matrix m) {
        Set<Integer> set = new HashSet<>();
        for (int i = 1; i <= customerNum; i++) {
            if (samePoint[i] == i) {
                set.add(i);
            }
        }

        for (Integer i : m.existLineNO) {
            for (Integer j : m.matrix.get(i)) {
                set.remove(j);
            }
            if (m.matrixTwice.get(i).size() > 0) {
                for (Integer j : m.matrixTwice.get(i)) {
                    set.remove(j);
                }
            }
        }
        return set.isEmpty();
    }

    void outputFinally(Matrix m) {
        double maxTime = -1;
        for (Integer i : m.existLineNO) {
//            System.out.println("i：" + i);
//            System.out.println("工作时间：" + (m.timeMap.get(i) + m.timeMapTwice.get(i)) / 3600 + " 小时 / " + limitTime / 3600);
//            System.out.println("运输里程：" + (m.distanceMap.get(i) + m.distanceTwice.get(i)) + " 公里");
//            System.out.println("一次运输客户数量：" + m.matrix.get(i).size());
//            System.out.println("一次运输载重：" + m.weightMap.get(i) + " / 车型：" + carLimitWeightArr[m.chooseCar.get(i)]);
//            System.out.println("一次运输时间：" + m.timeMap.get(i) / 3600 + " 小时");
//            System.out.println("一次运输里程：" + m.distanceMap.get(i) + " 公里");
//            System.out.println("染色体：" + m.matrix.get(i));
//            if (m.matrixTwice.get(i).size() > 0) {
//                System.out.println("二次运输客户数量：" + m.matrixTwice.get(i).size());
//                System.out.println("二次运输载重：" + m.weightMapTwice.get(i));
//                System.out.println("二次运输时间：" + m.timeMapTwice.get(i) / 3600 + " 小时");
//                System.out.println("二次运输里程：" + m.distanceTwice.get(i) + " 公里");
//                System.out.println("染色体：" + m.matrixTwice.get(i));
//            }
//            System.out.println();
            if (maxTime < m.timeMap.get(i) + m.timeMapTwice.get(i)) {
                maxTime = m.timeMap.get(i) + m.timeMapTwice.get(i);
            }
        }

        String carString = "载重量/车辆数";
        for (int i = 0; i < carTypeNum; i++) {
            carString += " " + carLimitWeightArr[i] + "/" + carUsedNumArr[i];
        }

        System.out.println("车辆数：" + m.carNum);
        System.out.println("总成本：" + m.costAll);
        System.out.println("总工作时间：" + m.timeAll / 3600 + " 小时");
        System.out.println("总运输里程：" + m.distanceAll + " 公里");
        System.out.println("每辆车平均工作时间：" + m.timeAll / 3600 / m.carNum + " 小时");
        System.out.println("每辆车平均运输里程：" + m.distanceAll / m.carNum + " 公里");
        System.out.println("平衡指数：" + m.balance / 60 + " 分钟");
        System.out.println("车辆使用情况：" + carString);
        System.out.println("最长工时：" + maxTime / 3600 + " 小时");
        System.out.println();

//        System.out.println("insertSearch: " + (int) insertSearchSuccess + "/" + (int) insertSearchNum + " = "
//                + (insertSearchSuccess / insertSearchNum * 100) + " %");
//        System.out.println("swapSearch: " + (int) swapSearchSuccess + "/" + (int) swapSearchNum + " = "
//                + (swapSearchSuccess / swapSearchNum * 100) + " %");
//        System.out.println("opt_2Search: " + (int) opt_2SearchSuccess + "/" + (int) opt_2SearchNum + " = "
//                + (opt_2SearchSuccess / opt_2SearchNum * 100) + " %");
//        System.out.println("opt_3Search: " + (int) opt_3SearchSuccess + "/" + (int) opt_3SearchNum + " = "
//                + (opt_3SearchSuccess / opt_3SearchNum * 100) + " %");
//        System.out.println("opt_orSearch: " + (int) opt_orSearchSuccess + "/" + (int) opt_orSearchNum + " = "
//                + (opt_orSearchSuccess / opt_orSearchNum * 100) + " %");
//        System.out.println();
    }

    void outputIdeaData(Matrix m) {
        List<Double[][]> res = new ArrayList<>();
        for (Integer i : m.existLineNO) {
            List<Double[]> currentCar = new ArrayList<>();
            currentCar.add(new Double[]{
                    realGps ? customerGpsX[0] : customerGpsX[0] * 10 + 160,
                    realGps ? customerGpsY[0] : customerGpsY[0] * 10});
            for (int j = 0; j < m.matrix.get(i).size(); j++) {
                int customerNO = m.matrix.get(i).get(j);
                currentCar.add(new Double[]{
                        realGps ? customerGpsX[customerNO] : customerGpsX[customerNO] * 10 + 160,
                        realGps ? customerGpsY[customerNO] : customerGpsY[customerNO] * 10});
            }
            currentCar.add(new Double[]{
                    realGps ? customerGpsX[0] : customerGpsX[0] * 10 + 160,
                    realGps ? customerGpsY[0] : customerGpsY[0] * 10});

            if (m.matrixTwice.get(i).size() > 0) {
                for (int j = 0; j < m.matrixTwice.get(i).size(); j++) {
                    int customerNO = m.matrixTwice.get(i).get(j);
                    currentCar.add(new Double[]{
                            realGps ? customerGpsX[customerNO] : customerGpsX[customerNO] * 10 + 160,
                            realGps ? customerGpsY[customerNO] : customerGpsY[customerNO] * 10});
                }
                currentCar.add(new Double[]{
                        realGps ? customerGpsX[0] : customerGpsX[0] * 10 + 160,
                        realGps ? customerGpsY[0] : customerGpsY[0] * 10});
            }

            Double[][] array = currentCar.toArray(new Double[0][]);
            res.add(array);
        }

        System.out.println("var path = [");
        for (int i = 0; i < res.size(); i++) {
            System.out.print("[");
            for (int j = 0; j < res.get(i).length; j++) {
                System.out.print(Arrays.toString(res.get(i)[j]) + ",");
            }
            System.out.println("],");
        }
        System.out.println("];");
        System.out.println();
    }

    void outputSingleIdeaData(Matrix m, Integer index) {
        List<Double[][]> res = new ArrayList<>();
        List<Double[]> currentCar = new ArrayList<>();
        currentCar.add(new Double[]{
                realGps ? customerGpsX[0] : customerGpsX[0] * 10 + 160,
                realGps ? customerGpsY[0] : customerGpsY[0] * 10});
        for (int j = 0; j < m.matrix.get(index).size(); j++) {
            int customerNO = m.matrix.get(index).get(j);
            currentCar.add(new Double[]{
                    realGps ? customerGpsX[customerNO] : customerGpsX[customerNO] * 10 + 160,
                    realGps ? customerGpsY[customerNO] : customerGpsY[customerNO] * 10});
        }
        currentCar.add(new Double[]{
                realGps ? customerGpsX[0] : customerGpsX[0] * 10 + 160,
                realGps ? customerGpsY[0] : customerGpsY[0] * 10});

        if (m.matrixTwice.get(index).size() > 0) {
            for (int j = 0; j < m.matrixTwice.get(index).size(); j++) {
                int customerNO = m.matrixTwice.get(index).get(j);
                currentCar.add(new Double[]{
                        realGps ? customerGpsX[customerNO] : customerGpsX[customerNO] * 10 + 160,
                        realGps ? customerGpsY[customerNO] : customerGpsY[customerNO] * 10});
            }
            currentCar.add(new Double[]{
                    realGps ? customerGpsX[0] : customerGpsX[0] * 10 + 160,
                    realGps ? customerGpsY[0] : customerGpsY[0] * 10});
        }

        Double[][] array = currentCar.toArray(new Double[0][]);
        res.add(array);

        System.out.println("var path = [");
        for (int i = 0; i < res.size(); i++) {
            System.out.print("[");
            for (int j = 0; j < res.get(i).length; j++) {
                System.out.print(Arrays.toString(res.get(i)[j]) + ",");
            }
            System.out.println("],");
        }
        System.out.println("];");
        System.out.println();
    }

    //二次配送
    void twiceLine() {
        while (true) {
//            System.out.println(matrixAll.matrix.toString());
//            System.out.println(matrixAll.matrixTwice.toString());
            int size = matrixAll.matrix.size();
            int limitLineNO = -1;
            List<Integer> limitLine = new ArrayList<>();
            for (int i = size - 1; i >= 0; i--) {
                if (matrixAll.timeMap.get(i) + matrixAll.timeMapTwice.get(i) > 0) {
                    limitLineNO = i;
                    limitLine.addAll(matrixAll.matrix.get(i));
                    limitLine.addAll(matrixAll.matrixTwice.get(i));
                    break;
                }
            }
            HashSet<Integer> existLineNO = new HashSet<>(matrixAll.existLineNO);
            existLineNO.remove(limitLineNO);//除去被分的线路

            List<Integer> lineNO = new ArrayList<>();
            List<Double> lineTime = new ArrayList<>();
            for (Integer i : existLineNO) {
                double time = matrixAll.timeMap.get(i) + matrixAll.timeMapTwice.get(i);
                lineNO.add(i);
                lineTime.add(time);
            }

            for (int i = 0; i < existLineNO.size() - 1; i++) {
                for (int j = i + 1; j < existLineNO.size(); j++) {
                    if (lineTime.get(i) < lineTime.get(j)) {
                        int NOTemp = lineNO.get(i);
                        lineNO.set(i, lineNO.get(j));
                        lineNO.set(j, NOTemp);

                        double timeTemp = lineTime.get(i);
                        lineTime.set(i, lineTime.get(j));
                        lineTime.set(j, timeTemp);
                    }
                }
            }

            boolean success = false;
            for (Integer currentCarNO : lineNO) {
                double onceTime = matrixAll.timeMap.get(currentCarNO);
                double carWeight = carLimitWeightArr[matrixAll.chooseCar.get(currentCarNO)];

                List<Integer> currentTwiceLine = new ArrayList<>(matrixAll.matrixTwice.get(currentCarNO));

                while (true) {
                    if (limitLine.isEmpty()) {
                        if (matrixAll.chooseCar.containsKey(limitLineNO)) {
                            int carIndex = matrixAll.chooseCar.get(limitLineNO);
                            carUsedNumArr[carIndex]--;
                            matrixAll.chooseCar.remove(limitLineNO);
                        }
                        break;
                    }

                    //如果二次运输为空，则把最近的一个点给他
                    if (currentTwiceLine.isEmpty()) {
                        double minTime = 99999999;
                        int minTimeCustomerNO = -1;
                        for (Integer customerNO : limitLine) {
                            double curTime = time[0][customerNO] + time[customerNO][0] + waitTimeArr[customerNO];
                            if (curTime < minTime) {
                                minTime = curTime;
                                minTimeCustomerNO = customerNO;
                            }
                        }
                        currentTwiceLine.add(minTimeCustomerNO);
                        if (getTimeSingleLine(currentTwiceLine) + onceTime + twiceLoadingTime <= limitTime
                                && getWeightSingleLine(currentTwiceLine) <= carWeight) {
                            limitLine.remove(new Integer(minTimeCustomerNO));
                            matrixAll.matrix.get(limitLineNO).remove(new Integer(minTimeCustomerNO));
                            matrixAll.matrixTwice.get(limitLineNO).remove(new Integer(minTimeCustomerNO));

                            success = true;
                            matrixAll.matrixTwice.put(currentCarNO, currentTwiceLine);
                            evaluate(matrixAll);
                            continue;
                        }
                    } else {
                        int limitLineSize = limitLine.size();
                        double currentTwiceLineCenterX = matrixAll.centerGPSMapTwice.get(currentCarNO)[0];
                        double currentTwiceLineCenterY = matrixAll.centerGPSMapTwice.get(currentCarNO)[1];

                        int[] customerNO = new int[limitLineSize];
                        double[] centerDis = new double[limitLineSize];
                        for (int j = 0; j < limitLineSize; j++) {
                            customerNO[j] = limitLine.get(j);
                            centerDis[j] = getDistance(currentTwiceLineCenterX, currentTwiceLineCenterY,
                                    customerGpsX[customerNO[j]], customerGpsY[customerNO[j]]);
                        }

                        if (limitLineSize > 1) {//根据距离排序,先给接近限时的路线添加点
                            for (int j = 0; j < limitLineSize - 1; j++) {
                                for (int k = j + 1; k < limitLineSize; k++) {
                                    if (centerDis[j] < centerDis[k]) {
                                        int NoTemp = customerNO[j];
                                        customerNO[j] = customerNO[k];
                                        customerNO[k] = NoTemp;

                                        double disTemp = centerDis[j];
                                        centerDis[j] = centerDis[k];
                                        centerDis[k] = disTemp;
                                    }
                                }
                            }
                        }

                        boolean isLoop = false;
                        for (int j = 0; j < limitLineSize; j++) {
                            List<Integer> spare = new ArrayList<>(currentTwiceLine);

                            currentTwiceLine = addCustomerToLine(currentTwiceLine, customerNO[j]);

//                            ArrayList<Integer> temp = new ArrayList<>(currentTwiceLine);

                            currentTwiceLine = new ArrayList<>(localSearch(currentTwiceLine));
                            if (getTimeSingleLine(currentTwiceLine) + onceTime + twiceLoadingTime <= limitTime
                                    && getWeightSingleLine(currentTwiceLine) <= carWeight) {

                                limitLine.remove(new Integer(customerNO[j]));
                                matrixAll.matrix.get(limitLineNO).remove(new Integer(customerNO[j]));
                                matrixAll.matrixTwice.get(limitLineNO).remove(new Integer(customerNO[j]));

                                success = true;
                                matrixAll.matrixTwice.put(currentCarNO, currentTwiceLine);
                                evaluate(matrixAll);
                                isLoop = true;

                                break;
                            } else {
                                currentTwiceLine.remove(new Integer(customerNO[j]));
                                if (getTimeSingleLine(spare) < getTimeSingleLine(currentTwiceLine)) {
                                    currentTwiceLine = new ArrayList<>(spare);
                                }
                            }
                        }
                        if (isLoop) continue;
                    }
                    break;
                }
            }
            if (!success) break;
        }
    }

    void fixLastLine() {
        int size = matrixAll.matrix.size();
        int limitLineNO = size;
        for (int i = size - 1; i >= 0; i--) {
            if (matrixAll.matrix.get(i).size() > 0 || matrixAll.matrixTwice.get(i).size() > 0) {
                limitLineNO = i;
                break;
            }
        }

        fixLine(limitLineNO, matrixAll);
    }

    void fixLine(int lineIndex, Matrix m) {
        List<Integer> lastLineOnce = new ArrayList<>(m.matrix.get(lineIndex));
        List<Integer> lastLineTwice = new ArrayList<>(m.matrixTwice.get(lineIndex));
        int carIndex = m.chooseCar.get(lineIndex);

        if (!lastLineOnce.isEmpty() && !lastLineTwice.isEmpty()) {

            while (true) {
                if (lastLineTwice.isEmpty()) {
                    break;
                }

                boolean success = false;
                double onceAvgX = m.centerGPSMap.get(lineIndex)[0];
                double onceAvgY = m.centerGPSMap.get(lineIndex)[1];

                int twiceSize = lastLineTwice.size();

                int[] customerNO = new int[twiceSize];
                double[] centerDis = new double[twiceSize];
                for (int i = 0; i < twiceSize; i++) {
                    customerNO[i] = lastLineTwice.get(i);
                    centerDis[i] = getDistance(onceAvgX, onceAvgY,
                            customerGpsX[customerNO[i]], customerGpsY[customerNO[i]]);
                }

                if (twiceSize > 1) {//根据距离排序,先给接近限时的路线添加点
                    for (int i = 0; i < twiceSize - 1; i++) {
                        for (int j = i + 1; j < twiceSize; j++) {
                            if (centerDis[i] > centerDis[j]) {
                                int NoTemp = customerNO[i];
                                customerNO[i] = customerNO[j];
                                customerNO[j] = NoTemp;

                                double disTemp = centerDis[i];
                                centerDis[i] = centerDis[j];
                                centerDis[j] = disTemp;
                            }
                        }
                    }
                }

                for (int i = 0; i < twiceSize; i++) {
                    List<Integer> spareOnce = new ArrayList<>(lastLineOnce);
                    List<Integer> spareTwice = new ArrayList<>(lastLineTwice);

                    lastLineOnce = addCustomerToLine(lastLineOnce, customerNO[i]);
                    lastLineOnce = new ArrayList<>(localSearch(lastLineOnce));
                    lastLineTwice.remove(new Integer(customerNO[i]));

                    if (getTimeSingleLine(lastLineOnce) + getTimeSingleLine(lastLineTwice) + twiceLoadingTime <= limitTime
                            && getWeightSingleLine(lastLineOnce) <= carLimitWeightArr[carIndex]) {
                        success = true;
                    } else {
                        lastLineOnce.remove(new Integer(customerNO[i]));
                        lastLineTwice = addCustomerToLine(lastLineTwice, customerNO[i]);

                        if (getTimeSingleLine(spareOnce) < getTimeSingleLine(lastLineOnce)) {
                            lastLineOnce = new ArrayList<>(spareOnce);
                        }

                        if (getTimeSingleLine(spareTwice) < getTimeSingleLine(lastLineTwice)) {
                            lastLineTwice = new ArrayList<>(spareTwice);
                        }
                    }
                }

                if (!success) break;
            }

            m.matrix.put(lineIndex, lastLineOnce);
            m.matrixTwice.put(lineIndex, lastLineTwice);

        } else if (lastLineOnce.isEmpty() && !lastLineTwice.isEmpty()) {
            lastLineTwice = new ArrayList<>(localSearch(lastLineTwice));
            m.matrix.put(lineIndex, lastLineTwice);
            m.matrixTwice.put(lineIndex, lastLineOnce);
        }

        double onceWeight = getWeightSingleLine(m.matrix.get(lineIndex));
        for (int i = carIndex - 1; i >= 0; i--) {
            if (carLimitWeightArr[i] < onceWeight) {
                break;
            } else if (carUsedNumArr[i] < carNumArr[i]) {
                m.chooseCar.put(lineIndex, i);
                carUsedNumArr[i + 1]--;
                carUsedNumArr[i]++;
            }
        }
    }

    void balance(Matrix matrix, int lastBalanceNum) {
        Matrix m = matrix;

        int balanceNum = 0;

        HashSet<Integer> banTable = new HashSet<>();

        while (m.balance > balancePlan) {
            //先找到时间最小的那条路线，编号为limitLineNO
            boolean success = false;
            List<Integer> existLine = new ArrayList<>(m.existLineNO);

            double minTime = 99999999;
            int minLineNO = -1;
//            List<Integer> minLine = new ArrayList<>();//默认twice线路，后续fix
            for (Integer i : existLine) {
                double lineTime = m.timeMap.get(i) + m.timeMapTwice.get(i);
                if (lineTime < minTime) {
                    minTime = lineTime;
                    minLineNO = i;
//                    minLine = new ArrayList<>(m.matrixTwice.get(i))
                }
            }
            List<Integer> minLine = new ArrayList<>(m.matrixTwice.get(minLineNO));//默认twice线路，后续fix
            //最小的路线不算在内
            existLine.remove(new Integer(minLineNO));

            if (minLine.isEmpty()) {
                //如果minLine为空，则找到时间最长的路线，将离中心最近的点给minLine
                List<Integer> lineNO = new ArrayList<>();
                List<Double> lineTime = new ArrayList<>();
                for (Integer NO : existLine) {
                    lineNO.add(NO);
                    lineTime.add(m.timeMap.get(NO) + m.timeMapTwice.get(NO));
                }
                //排序,从大到小
                for (int i = 0; i < lineNO.size() - 1; i++) {
                    for (int j = i + 1; j < lineNO.size(); j++) {
                        if (lineTime.get(i) < lineTime.get(j)) {
                            int NOTemp = lineNO.get(i);
                            lineNO.set(i, lineNO.get(j));
                            lineNO.set(j, NOTemp);

                            double TimeTemp = lineTime.get(i);
                            lineTime.set(i, lineTime.get(j));
                            lineTime.set(j, TimeTemp);
                        }
                    }
                }

                for (Integer outLineNO : lineNO) {
                    if (banTable.contains(outLineNO)) continue;

                    List<Integer> maxLine;
                    if (m.matrixTwice.get(outLineNO).isEmpty()) {
                        maxLine = new ArrayList<>(m.matrix.get(outLineNO));
                    } else {
                        maxLine = new ArrayList<>(m.matrixTwice.get(outLineNO));
                    }

                    int closestCustNO = -1;
                    double closestTime = 999999999;
                    for (Integer customerNO : maxLine) {
                        double currTime = time[0][customerNO] + time[customerNO][0] + waitTimeArr[customerNO];
                        if (currTime < closestTime) {
                            closestTime = currTime;
                            closestCustNO = customerNO;
                        }
                    }

                    minLine.add(closestCustNO);
                    if (m.timeMap.get(minLineNO) + twiceLoadingTime + getTimeSingleLine(minLine) <= limitTime
                            && getWeightSingleLine(minLine) <= carLimitWeightArr[m.chooseCar.get(minLineNO)]) {
                        success = true;
                        m.matrixTwice.put(minLineNO, minLine);

                        m.matrix.get(outLineNO).remove(new Integer(closestCustNO));
                        m.matrixTwice.get(outLineNO).remove(new Integer(closestCustNO));

                        banTable.add(minLineNO);

                        fixLine(minLineNO, m);
                        evaluate(m);
                        balanceNum++;

                        break;
                    } else {
                        minLine.remove(new Integer(closestCustNO));
                    }
                }
            } else {
                //如果minLine不为空，则对所有路线的中心的距离排序，从小到大，如果不在ban表里，对中心距离从小到大取点，取一个点即重新while
                double minLineCenterX = m.centerGPSMapTwice.get(minLineNO)[0];
                double minLineCenterY = m.centerGPSMapTwice.get(minLineNO)[1];

                List<Integer> lineNO = new ArrayList<>();
                List<Double> lineCenterDis = new ArrayList<>();
                for (Integer NO : existLine) {
                    lineNO.add(NO);
                    if (m.matrixTwice.get(NO).isEmpty()) {
                        lineCenterDis.add(getDistance(m.centerGPSMap.get(NO)[0], m.centerGPSMap.get(NO)[1],
                                minLineCenterX, minLineCenterY));
                    } else {
                        lineCenterDis.add(getDistance(m.centerGPSMapTwice.get(NO)[0], m.centerGPSMapTwice.get(NO)[1],
                                minLineCenterX, minLineCenterY));
                    }
                }

                //排序,从小到大
                for (int i = 0; i < lineNO.size() - 1; i++) {
                    for (int j = i + 1; j < lineNO.size(); j++) {
                        if (lineCenterDis.get(i) > lineCenterDis.get(j)) {
                            int NOTemp = lineNO.get(i);
                            lineNO.set(i, lineNO.get(j));
                            lineNO.set(j, NOTemp);

                            double centerDisTemp = lineCenterDis.get(i);
                            lineCenterDis.set(i, lineCenterDis.get(j));
                            lineCenterDis.set(j, centerDisTemp);
                        }
                    }
                }

                for (Integer outLineNO : lineNO) {
                    if (banTable.contains(outLineNO)) continue;

                    List<Integer> outLine;
                    if (m.matrixTwice.get(outLineNO).isEmpty()) {
                        outLine = new ArrayList<>(m.matrix.get(outLineNO));
                    } else {
                        outLine = new ArrayList<>(m.matrixTwice.get(outLineNO));
                    }

                    List<Double> disToMinCenter = new ArrayList<>();
                    for (Integer customerNO : outLine) {
                        disToMinCenter.add(getDistance(minLineCenterX, minLineCenterY,
                                customerGpsX[customerNO], customerGpsY[customerNO]));
                    }

                    for (int i = 0; i < outLine.size() - 1; i++) {
                        for (int j = i + 1; j < outLine.size(); j++) {
                            if (disToMinCenter.get(i) > disToMinCenter.get(j)) {
                                int NOTemp = outLine.get(i);
                                outLine.set(i, outLine.get(j));
                                outLine.set(j, NOTemp);

                                double disTemp = disToMinCenter.get(i);
                                disToMinCenter.set(i, disToMinCenter.get(j));
                                disToMinCenter.set(j, disTemp);
                            }
                        }
                    }

                    for (Integer customerNO : outLine) {
                        minLine = addCustomerToLine(minLine, customerNO);

                        if (m.timeMap.get(minLineNO) + twiceLoadingTime + getTimeSingleLine(minLine) <= limitTime
                                && getWeightSingleLine(minLine) <= carLimitWeightArr[m.chooseCar.get(minLineNO)]) {
                            success = true;
                            m.matrixTwice.put(minLineNO, minLine);

                            m.matrix.get(outLineNO).remove(new Integer(customerNO));
                            m.matrixTwice.get(outLineNO).remove(new Integer(customerNO));

                            banTable.add(minLineNO);

                            fixLine(minLineNO, m);
                            evaluate(m);

                            balanceNum++;

                            break;
                        } else {
                            minLine.remove(new Integer(customerNO));
                        }
                    }
                    if (success) break;
                }
            }

            if (!success) break;
        }

        System.out.println("balanceNum " + balanceNum);
        if (balanceNum != 0 && balanceNum < lastBalanceNum) {
            balance(m, balanceNum);
        }
    }

    public boolean confirmCarNum() {
        for (int i = 0; i < carTypeNum; i++) {
            if (carUsedNumArr[i] > carNumArr[i]) {
                return false;
            }
        }
        return true;
    }

    public void solveVrp() {
        // 初始化数据，不同问题初始化数据不一样
        System.out.println("------------------------------------------------");
        long initDataStart = System.currentTimeMillis(); //获取开始时间
        initData();
        long initDataEnd = System.currentTimeMillis(); //获取结束时间
        timeInitData = initDataEnd - initDataStart;
        System.out.println("初始化(读取)数据用时： " + timeInitData / 1000 + "秒");
        System.out.println("------------------------------------------------");

        //---------------------------------------------------------------

        System.out.println("------------------------------------------------");
        long getInitLinesStart = System.currentTimeMillis(); //获取开始时间
        getVoronoi();
        initLines();
        long getInitLinesEnd = System.currentTimeMillis(); //获取结束时间
        timeGetInitLines = getInitLinesEnd - getInitLinesStart;
        evaluate(matrixAll);
        outputFinally(matrixAll);
        outputIdeaData(matrixAll);
        System.out.println("选择车型并考虑时间、路程限制的计算用时：" + timeGetInitLines / 1000 + " s");
        System.out.println("------------------------------------------------");

        //---------------------------------------------------------------


        if (this.twiceStep) {
            System.out.println("------------------------------------------------");
            long twiceLineStart = System.currentTimeMillis(); //获取开始时间
            twiceLine();
            fixLastLine();
            long twiceLineEnd = System.currentTimeMillis(); //获取结束时间
            timeTwiceLine = twiceLineEnd - twiceLineStart;
            evaluate(matrixAll);
            outputFinally(matrixAll);
//            outputIdeaData(matrixAll);
            System.out.println("考虑二次运输的计算用时：" + timeTwiceLine + " ms");
            System.out.println("------------------------------------------------");
        }

        //---------------------------------------------------------------

        if (this.balanceStep) {
            System.out.println("------------------------------------------------");
            long balanceStart = System.currentTimeMillis(); //获取开始时间
            balance(matrixAll, 9999);
            long balanceEnd = System.currentTimeMillis(); //获取开始时间
            timeBalance = balanceEnd - balanceStart;
            evaluate(matrixAll);
            outputFinally(matrixAll);
//            outputIdeaData(matrixAll);
            System.out.println("考虑用时平衡的计算用时：" + timeBalance / 1000 + " s");
            System.out.println("------------------------------------------------");
        }

        //---------------------------------------------------------------

        System.out.println();
        System.out.println("各步骤计算时间:");
        System.out.println("读取数据时间：" + timeInitData / 1000 + " s");
        System.out.println("选择车型并考虑时间、路程限制的计算用时：" + timeGetInitLines / 1000 + " s");
        if (this.twiceStep) {
            System.out.println("考虑二次运输的计算用时：" + timeTwiceLine + " ms");
        }
        if (this.balanceStep) {
            System.out.println("考虑用时平衡(不减少车辆数)的计算用时：" + timeBalance / 1000 + " s");
        }
        System.out.println("客户点是否正确？ " + modifyResult(matrixAll));

    }

    public JSONObject getVrpResult() {
        JSONObject json = new JSONObject();

        DecimalFormat df = new DecimalFormat("0.00");

        //各项步骤计算时间
        json.put("timeInitData", timeInitData);
        json.put("timeGetInitLines", timeGetInitLines);
        json.put("timeTwiceLine", timeTwiceLine);
        json.put("timeBalance", timeBalance);
        json.put("timeAllSteps", timeInitData + timeGetInitLines + timeTwiceLine + timeBalance);

        //运送路线
        JSONArray route = new JSONArray();
        JSONObject indexOfEveryCustomerInRoute = new JSONObject();
        JSONObject routeOfEveryCustomer = new JSONObject();
        int routeIndex = 0;
        for (Integer i : matrixAll.existLineNO) {
            JSONObject singleRoute = new JSONObject();
            singleRoute.put("timeAll", df.format((matrixAll.timeMap.get(i) + matrixAll.timeMapTwice.get(i)) / 3600));
            singleRoute.put("distanceAll", df.format(matrixAll.distanceMap.get(i) + matrixAll.distanceTwice.get(i)));
            singleRoute.put("weightOnce", df.format(matrixAll.weightMap.get(i)));
            singleRoute.put("carLimitWeight", df.format(carLimitWeightArr[matrixAll.chooseCar.get(i)]));
            singleRoute.put("timeOnce", df.format(matrixAll.timeMap.get(i) / 3600));
            singleRoute.put("distanceOnce", df.format(matrixAll.distanceMap.get(i)));

            List<String> arrayOnce = new ArrayList<>();
            arrayOnce.add(customerIds[0]);
            int index = 0;
            for (Integer j : matrixAll.matrix.get(i)) {
                arrayOnce.add(customerIds[j]);
                routeOfEveryCustomer.put(customerIds[j], routeIndex);
                index++;
                indexOfEveryCustomerInRoute.put(customerIds[j], index);
            }
            arrayOnce.add(customerIds[0]);

            singleRoute.put("arrayOnce", arrayOnce);


            if (matrixAll.matrixTwice.get(i).size() > 0) {
                singleRoute.put("weightTwice", df.format(matrixAll.weightMapTwice.get(i)));
                singleRoute.put("timeTwice", df.format(matrixAll.timeMapTwice.get(i) / 3600));
                singleRoute.put("distanceTwice", df.format(matrixAll.distanceTwice.get(i)));

                List<String> arrayTwice = new ArrayList<>();
                arrayTwice.add(customerIds[0]);
                index = 0;
                for (Integer j : matrixAll.matrixTwice.get(i)) {
                    arrayTwice.add(customerIds[j]);
                    routeOfEveryCustomer.put(customerIds[j], routeIndex);
                    index++;
                    indexOfEveryCustomerInRoute.put(customerIds[j], index);
                }
                arrayTwice.add(customerIds[0]);

                singleRoute.put("arrayTwice", arrayTwice);
            }
            routeIndex++;
            route.add(singleRoute);
        }
        json.put("route", route);
        json.put("routeOfEveryCustomer", routeOfEveryCustomer);
        json.put("indexOfEveryCustomerInRoute", indexOfEveryCustomerInRoute);

        //车种类信息
        JSONArray carType = new JSONArray();
        for (int i = 0; i < carTypeNum; i++) {
            JSONObject singleCar = new JSONObject();
            singleCar.put("weight", carLimitWeightArr[i]);
            singleCar.put("cost", carCostArr[i]);
            singleCar.put("usedNum", carUsedNumArr[i]);
            singleCar.put("num", carNumArr[i]);
            singleCar.put("index", i + 1);
            carType.add(singleCar);
        }
        json.put("carType", carType);

        //点信息
        JSONObject pointData = new JSONObject();
        for (int i = 0; i < customerNum + 1; i++) {
            JSONObject singlePoint = new JSONObject();
            singlePoint.put("GpsX", customerGpsX[i]);
            singlePoint.put("GpsY", customerGpsY[i]);
            singlePoint.put("weight", df.format(weightArr[i]));
            singlePoint.put("waitTime", df.format(waitTimeArr[i]));
            pointData.put(customerIds[i], singlePoint);
        }
        json.put("pointData", pointData);

        //其他信息
        json.put("totalWeight", totalweight);
        json.put("carNum", matrixAll.carNum);
        json.put("costAll", matrixAll.costAll);
        json.put("timeAll", df.format(matrixAll.timeAll / 3600));
        json.put("distanceAll", df.format(matrixAll.distanceAll));
        json.put("balance", df.format(matrixAll.balance / 60));
        json.put("isCarEnough", confirmCarNum());
        json.put("center", customerIds[0]);
        json.put("twiceStep", this.twiceStep);
        json.put("balanceStep", this.balanceStep);
        json.put("utilization", matrixAll.utilization);

        //计算时的当时时间
        SimpleDateFormat formatter = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        String dateStr = formatter.format(System.currentTimeMillis());
        json.put("currentDate", dateStr);

        //算法的输入参数
        json.put("baseSrc", baseSrc);
        json.put("isSPFA", isSPFA);
        json.put("constraintType", constraintType);
        json.put("limitTime", limitTime / 3600);
        json.put("limitDistance", limitDistance);
        json.put("balancePlan", balancePlan / 60);
        json.put("twiceLoadingTime", twiceLoadingTime / 60);
        json.put("isTwiceStep", twiceStep);
        json.put("isBalanceStep", balanceStep);


        return json;
    }

}