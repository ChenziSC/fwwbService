package compute2;

import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.csvreader.CsvReader;
import com.csvreader.CsvWriter;

import java.io.IOException;
import java.nio.charset.Charset;
import java.text.DecimalFormat;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.*;

import static java.lang.Double.POSITIVE_INFINITY;

public class DBSCAN {
    private static final double EARTH_RADIUS = 6378.137;

    //所有车辆信息
    private HashMap<String, Car> allCars = new HashMap<>();

    //所有线路信息
    private ArrayList<SingleLine> allLines = new ArrayList<>();

    //线段聚类结果
    private HashMap<Integer, ArrayList<SingleLine>> cluster = new HashMap<>();

    //代表轨迹结果
    private HashMap<Integer, ArrayList<Point>> representative = new HashMap<>();


    //配置数据
    private String baseSrc;//用例的文件路径

    private long timeDiffLine = 10 * 60 * 1000;//区分一辆车不同路径的时间阈值，单位为毫秒
    private double MDLDiffVal = 15.15;//MDL par与no_par差值阈值,越大分的段越少

//    double angleDiff = 150;//轨迹分段时角度的差别阈值，单位°
//    int filterNum = 5;//去除长度小于 值的轨迹

    private double eps;//聚类时的局部密度范围阈值
    private int minLinesCluster;//dbScan相关
    //    long timeDiff = 20 * 60 * 1000;//聚类时时间的差别阈值，单位毫秒
    private int minLinesRepresentative;//在计算簇内代表轨迹时的相较最小值

    private long computeTime;//算法计算所花时间

    private int prePointNum = 0;

    public void setBaseSrc(String baseSrc) {
        this.baseSrc = baseSrc;
    }

    public void setTimeDiffLine(long timeDiffLine) {
        this.timeDiffLine = timeDiffLine * 60 * 1000;
    }

    public void setMDLDiffVal(double MDLDiffVal) {
        this.MDLDiffVal = MDLDiffVal;
    }

    public void setEps(double eps) {
        this.eps = eps;
    }

    public void setMinLinesCluster(int minLinesCluster) {
        this.minLinesCluster = minLinesCluster;
    }

    public void setMinLinesRepresentative(int minLinesRepresentative) {
        this.minLinesRepresentative = minLinesRepresentative;
    }

    //读取数据
    public void initData() {
//        String baseSrc = "C:\\Users\\zhichen\\Desktop\\物流文档\\电动车\\2020-07-31.csv";
        SimpleDateFormat ft = new SimpleDateFormat("yyyy/MM/dd HH:mm:ss");

        try {
            // 创建CSV读对象
            CsvReader csvReader = new CsvReader(baseSrc, ',', Charset.forName("UTF-8"));

            Car car = null;
            SingleLine sl = null;
            String preImei = "";
            long preTime = 0;

            // 读表头
            csvReader.readHeaders();
            while (csvReader.readRecord()) {
                // 读这行的某一列
                String id = csvReader.get("ID");
                String imei = csvReader.get("IMEI");
                long time = ft.parse(csvReader.get("LOCATION_TIME")).getTime();
                double x = Double.parseDouble(csvReader.get("LONGITUDE"));
                double y = Double.parseDouble(csvReader.get("LATITUDE"));

                Point p = new Point(id, imei, x, y, time);

                if (!imei.equals(preImei)) {
                    //不同车
                    if (car != null) {
                        allCars.put(preImei, car);
                    }

                    car = new Car(imei);

                    sl = new SingleLine(imei);
                    sl.insertPoint(p);
                    car.insertLine(sl);
                } else if (time - preTime > timeDiffLine) {
                    //说明是同辆车 新的线路了
                    sl = new SingleLine(imei);
                    sl.insertPoint(p);
                    car.insertLine(sl);
                } else {
                    sl.insertPoint(p);
                }

                //更新pre参数
                preImei = imei;
                preTime = time;

                prePointNum++;
            }

            if (car != null) {
                allCars.put(preImei, car);
            }

            csvReader.close();

        } catch (IOException e) {
            e.printStackTrace();
        } catch (ParseException e) {
            e.printStackTrace();
        }
    }

    //由坐标点经纬度求两点距离
    public double getDisByGis(Point p1, Point p2) {
        // 纬度
        double lat1 = Math.toRadians(p1.y);
        double lat2 = Math.toRadians(p2.y);
        // 经度
        double lng1 = Math.toRadians(p1.x);
        double lng2 = Math.toRadians(p2.x);
        // 纬度之差
        double a = lat1 - lat2;
        // 经度之差
        double b = lng1 - lng2;
        // 计算两点距离的公式
        double s = 2 * Math.asin(Math.sqrt(Math.pow(Math.sin(a / 2), 2) +
                Math.cos(lat1) * Math.cos(lat2) * Math.pow(Math.sin(b / 2), 2)));
        // 弧长乘地球半径, 返回单位: 米
        s = s * EARTH_RADIUS * 1000;
        return s;
    }

    //垂直距离     a对应i，为较长的线段
    public double getVerticalDis(Point a1, Point a2, Point b1, Point b2) {
        double b1_x = b1.x - a1.x;
        double b1_y = b1.y - a1.y;
        double b2_x = b2.x - a1.x;
        double b2_y = b2.y - a1.y;

        double a2_x = a2.x - a1.x;
        double a2_y = a2.y - a1.y;

        double bottom = Math.pow(a2_x, 2) + Math.pow(a2_y, 2);

        double u1 = (b1_x * a2_x + b1_y * a2_y) / bottom;
        double p1x = a1.x + u1 * a2_x;
        double p1y = a1.y + u1 * a2_y;

        double u2 = (b2_x * a2_x + b2_y * a2_y) / bottom;
        double p2x = a1.x + u2 * a2_x;
        double p2y = a1.y + u2 * a2_y;

        Point p1 = new Point(p1x, p1y);
        Point p2 = new Point(p2x, p2y);
        double dis1 = getDisByGis(p1, b1);
        double dis2 = getDisByGis(p2, b2);

        if (dis1 == 0 && dis2 == 0) {
            return 0;
        } else {
            return (Math.pow(dis1, 2) + Math.pow(dis2, 2)) / (dis1 + dis2);
        }
    }

    //水平距离     a对应i，为较长的线段
    public double getHorizontalDis(Point a1, Point a2, Point b1, Point b2) {
        double b1_x = b1.x - a1.x;
        double b1_y = b1.y - a1.y;
        double b2_x = b2.x - a1.x;
        double b2_y = b2.y - a1.y;

        double a2_x = a2.x - a1.x;
        double a2_y = a2.y - a1.y;

        double bottom = Math.pow(a2_x, 2) + Math.pow(a2_y, 2);

        double u1 = (b1_x * a2_x + b1_y * a2_y) / bottom;
        double p1x = a1.x + u1 * a2_x;
        double p1y = a1.y + u1 * a2_y;

        double u2 = (b2_x * a2_x + b2_y * a2_y) / bottom;
        double p2x = a1.x + u2 * a2_x;
        double p2y = a1.y + u2 * a2_y;

        Point p1 = new Point(p1x, p1y);
        Point p2 = new Point(p2x, p2y);
        double dis1 = Math.min(getDisByGis(p1, a1), getDisByGis(p1, a2));
        double dis2 = Math.min(getDisByGis(p2, a1), getDisByGis(p2, a2));

        return Math.min(dis1, dis2);
    }

    //夹角距离     a对应i，为较长的线段
    public double getAngleDis(Point a1, Point a2, Point b1, Point b2) {
        double len = getDisByGis(b1, b2);
        double cos = cos_angle(a1, a2, b1, b2);
        double sin = Math.sqrt(1 - cos * cos);

        if (cos > 0) {
            return len * sin;
        } else {
            return len;
        }
    }

    //求两线段夹角的cos值
    public double cos_angle(Point a1, Point a2, Point b1, Point b2) {
        //把两条线段平移到原点（线段开始、结束均减去开始点的坐标）
        double x1 = b2.x - b1.x;
        double y1 = b2.y - b1.y;

        double x2 = a2.x - a1.x;
        double y2 = a2.y - a1.y;

        double lenA = Math.sqrt(Math.pow(x1, 2) + Math.pow(y1, 2));
        double lenB = Math.sqrt(Math.pow(x2, 2) + Math.pow(y2, 2));
        if (lenA == 0 || lenB == 0) {
            return 0;
        }
        double cos = (x1 * x2 + y1 * y2) / (lenA * lenB);
        return cos;
    }

    //轨迹分段，MDL
    public void trajectoryDivide() {
        for (String imei : allCars.keySet()) {
            Car currentCar = allCars.get(imei);
            ArrayList<SingleLine> lines = currentCar.lines;
            currentCar.clearLines();
            ArrayList<SingleLine> resLines = new ArrayList<>();

            for (SingleLine sl : lines) {
                int preIndex = 0;
                ArrayList<Point> currentLine = sl.line;
                SingleLine shortLine = new SingleLine(imei);
                for (int currentIndex = 0; currentIndex < currentLine.size(); currentIndex++) {
                    Point currentPoint = currentLine.get(currentIndex);

                    if (shortLine.line.size() <= 1) {
                        shortLine.insertPoint(currentPoint);
                        continue;
                    }

                    Point startPoint = shortLine.line.get(0);
                    Point prePoint = shortLine.line.get(shortLine.line.size() - 1);
                    // 如果和上个点位置重合，直接加进去，不算LH了（有log2，距离不能为0）
                    if (samePoint(startPoint, prePoint) || samePoint(prePoint, currentPoint)) {
                        shortLine.insertPoint(currentPoint);
                        continue;
                    }

                    double MDLpar = getL_H(currentLine, preIndex, currentIndex, "par")
                            + getL_DH(currentLine, preIndex, currentIndex);
                    double MDLno_par = getL_H(currentLine, preIndex, currentIndex, "no_par");
                    if (MDLpar > MDLno_par + MDLDiffVal) {
                        resLines.add(shortLine);
                        shortLine = new SingleLine(imei);
                        shortLine.insertPoint(currentPoint);
                        preIndex = currentIndex;
                    } else {
                        shortLine.insertPoint(currentPoint);
                    }

//                    if (currentPoint.imei.equals("355488020006649")) {
//                        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
//                        System.out.println(currentPoint.id
//                                + " time:" + sdf.format(new Date(currentPoint.time))
//                                + " MDLpar:" + MDLpar
//                                + " MDLno_par:" + MDLno_par + " "
//                                + (MDLpar > MDLno_par + MDLDiffVal) + " " + (MDLpar - MDLno_par));
//                    }
                }

                //最后的line要至少两个点才能加进去，如果只有最后一个点了，就丢弃之
                if (shortLine.line.size() > 1) {
                    resLines.add(shortLine);
                }
            }
            currentCar.setLines(resLines);
        }
    }

    public double log2(double N) {
        return Math.log(N) / Math.log(2);
    }

    //L(H) : 描述压缩模型（或编码方式）所需要的长度
    public double getL_H(ArrayList<Point> line, int startIndex, int endIndex, String type) {
        double res = 0;
        if (type.equals("par")) {
            res = log2(getDisByGis(line.get(startIndex), line.get(endIndex)));
        } else if (type.equals("no_par")) {
            for (int i = startIndex; i < endIndex; i++) {
                res += getDisByGis(line.get(i), line.get(i + 1));
            }
            res = log2(res);
        }
        return res;
    }

    //L(D|H) : 描述利用压缩模型所编码的数据所需要的长度
    public double getL_DH(ArrayList<Point> line, int startIndex, int endIndex) {
        double verticalTemp = 0;
        double angleTemp = 0;
        for (int i = startIndex; i < endIndex; i++) {
            Point a1 = line.get(startIndex);
            Point a2 = line.get(endIndex);
            Point b1 = line.get(i);
            Point b2 = line.get(i + 1);
            if (getDisByGis(a1, a2) < getDisByGis(b1, b2)) {
                Point tempA1 = a1;
                Point tempA2 = a2;
                a1 = b1;
                a2 = b2;
                b1 = tempA1;
                b2 = tempA2;
            }

            verticalTemp += getVerticalDis(a1, a2, b1, b2);
            angleTemp += getAngleDis(a1, a2, b1, b2);
        }

        if (verticalTemp == 0 || angleTemp == 0) {
            return 0;
        } else {
            return log2(verticalTemp) + log2(angleTemp);
        }
    }

    public boolean samePoint(Point a, Point b) {
        return a.x == b.x && a.y == b.y;
    }

    //将所有线段放至allLines中
    public void setAllLines() {
        for (String imei : allCars.keySet()) {
            Car currentCar = allCars.get(imei);
            allLines.addAll(currentCar.lines);
        }
    }

    //按线段长度从大到小排序，长度长的优先聚类
    public void sortLine() {
        try {
            Collections.sort(allLines, new Comparator<SingleLine>() {
                @Override
                public int compare(SingleLine sl1, SingleLine sl2) {
                    return sl2.line.size() - sl1.line.size();
                }
            });
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    //获取邻近线段，返回值不包含自身
    public ArrayList<Integer> getNeighbor(int index) {
        ArrayList<Integer> res = new ArrayList<>();
        SingleLine sl = allLines.get(index);

        for (int i = 0; i < allLines.size(); i++) {
            if (i == index) continue;

            SingleLine slTemp = allLines.get(i);
            Point a1 = sl.startPoint;
            Point a2 = sl.endPoint;
            Point b1 = slTemp.startPoint;
            Point b2 = slTemp.endPoint;
            if (getDisByGis(a1, a2) < getDisByGis(b1, b2)) {
                Point tempA1 = a1;
                Point tempA2 = a2;
                a1 = b1;
                a2 = b2;
                b1 = tempA1;
                b2 = tempA2;
            }

            double dis = getVerticalDis(a1, a2, b1, b2) + getHorizontalDis(a1, a2, b1, b2) + getAngleDis(a1, a2, b1, b2);
            if (dis <= eps) {
                res.add(i);
            }
        }

        return res;
    }

    public int getNeighborNum(int index, ArrayList<Integer> neighbor) {
        HashSet<String> set = new HashSet<>();
        for (Integer i : neighbor) {
            set.add(allLines.get(i).imei);
        }
        set.remove(allLines.get(index).imei);
        return set.size();
    }

    //聚类
    public void cluster() {
        System.out.println("DBSCAN聚类开始...");
        int pointNum = getPointNum();
        int lineNum = allLines.size();
        System.out.println("点总数：" + pointNum + " 线段数量：" + lineNum + " 点总数/线段数量:" + pointNum / lineNum);
        int clusterId = 1;
        for (int i = 0; i < lineNum; i++) {
//            if (i % 100 == 0) {
//                System.out.println("聚类中 " + i + "/" + lineNum + "...");
//            }

            SingleLine currentLine = allLines.get(i);
            if (currentLine.type.equals("unclassified")) {
                ArrayList<Integer> neighbor = getNeighbor(i);
                if (getNeighborNum(i, neighbor) + 1 >= minLinesCluster) {
                    //先到先得，已经有簇的线不能再被分配
                    for (int j = 0; j < neighbor.size(); j++) {
                        if (allLines.get(neighbor.get(j)).type.equals("classified")) {
                            neighbor.remove(j);
                            j--;
                        }
                    }
                    currentLine.addCluster(i);
                    currentLine.addCluster(neighbor);
                    currentLine.setClusterId(clusterId);

                    currentLine.setType("classified");
                    for (int lineIndex : neighbor) {
                        allLines.get(lineIndex).setType("classified");
                    }

                    expandCluster(i, neighbor);
                    clusterId++;
                } else {
                    currentLine.setType("noise");
                }
            }
        }

        for (SingleLine sl : allLines) {
            if (sl.clusterId > 0) {
                ArrayList<SingleLine> clusterList = new ArrayList<>();
                for (Integer lineIndex : sl.cluster) {
                    clusterList.add(allLines.get(lineIndex));
                }
                cluster.put(sl.clusterId, clusterList);
            }
        }
        System.out.println("聚类结束...");
    }

    //传销、扩散
    public void expandCluster(int center, ArrayList<Integer> neighbor) {
        while (neighbor.size() > 0) {
//            System.out.println(neighbor.size());
            int lineIndex = neighbor.get(0);
            ArrayList<Integer> subNeighbor = getNeighbor(lineIndex);
            if (getNeighborNum(lineIndex, subNeighbor) + 1 >= minLinesCluster) {
                //先到先得，已经有簇的线不能再被分配
                for (int j = 0; j < subNeighbor.size(); j++) {
                    if (allLines.get(subNeighbor.get(j)).type.equals("classified")) {
                        subNeighbor.remove(j);
                        j--;
                    }
                }

                for (int i : subNeighbor) {
                    String type = allLines.get(i).type;
                    allLines.get(center).addCluster(i);
                    allLines.get(i).setType("classified");

                    if (type.equals("unclassified")) {
                        neighbor.add(i);
                    }
                }
            }
            neighbor.remove(0);
        }
    }

    //筛选，去除长度小于min值的轨迹
    public void trajectoryFilter() {
        for (String imei : allCars.keySet()) {
            Car currentCar = allCars.get(imei);
            ArrayList<SingleLine> lines = currentCar.lines;
            for (int i = 0; i < lines.size(); i++) {
                if (lines.get(i).line.size() < 5) {
                    lines.remove(i);
                    i--;
                }
            }
        }
    }

    // 计算代表轨迹
    public void getRepresentative() {
        int id = 0;

        for (Integer clusterId : cluster.keySet()) {
            ArrayList<SingleLine> slList = cluster.get(clusterId);
            ArrayList<Point> pointList = new ArrayList<>();
            ArrayList<Point> res = new ArrayList<>();

            double px = 0, py = 0;
            for (SingleLine sl : slList) {
                pointList.add(sl.startPoint);
                pointList.add(sl.endPoint);

                px += (sl.endPoint.x - sl.startPoint.x);
                py += (sl.endPoint.y - sl.startPoint.y);
            }
            px /= slList.size();
            py /= slList.size();
            double l = Math.sqrt(px * px + py * py);
            double cosVal = px / l;
            double sinVal = py / l;

            double avgK = px == 0 ? POSITIVE_INFINITY : sinVal / cosVal;
            double pLineK = avgK == 0 ? 1000000000 : -1 / avgK;
            for (Point p : pointList) {
                double kkk1 = pLineK, bbb1 = p.y - kkk1 * p.x;
                int num = 1;
                double allX = p.x, allY = p.y;
                for (SingleLine sl : slList) {
                    if (sl.startPoint.id.equals(p.id) || sl.endPoint.id.equals(p.id)) {
                        continue;
                    }

                    if (sl.startPoint.x == sl.endPoint.x) {
                        double xVal = sl.startPoint.x;
                        double yVal = kkk1 * sl.startPoint.x + bbb1;

                        if (yVal >= Math.min(sl.startPoint.y, sl.endPoint.y) &&
                                yVal <= Math.max(sl.startPoint.y, sl.endPoint.y)) {
                            num++;
                            allX += xVal;
                            allY += yVal;
                        }
                    } else {
                        double kkk2 = (sl.endPoint.y - sl.startPoint.y) / (sl.endPoint.x - sl.startPoint.x);
                        double bbb2 = sl.startPoint.y - kkk2 * sl.startPoint.x;
                        double xVal = (bbb2 - bbb1) / (kkk1 - kkk2);
                        double yVal = (kkk1 * bbb2 - kkk2 * bbb1) / (kkk1 - kkk2);

                        if (yVal >= Math.min(sl.startPoint.y, sl.endPoint.y) &&
                                yVal <= Math.max(sl.startPoint.y, sl.endPoint.y)) {
                            num++;
                            allX += xVal;
                            allY += yVal;
                        }
                    }
                }
                if (num >= minLinesRepresentative) {
                    id += 1;
                    res.add(new Point(id + "", allX / num, allY / num, num));
                }
            }
//            sortPoint(res, avgK);

            representative.put(clusterId, res);
        }
    }

    public void sortPoint(ArrayList<Point> pList, double avgK) {
        final double k = avgK;
        Collections.sort(pList, new Comparator<Point>() {
            @Override
            public int compare(Point a, Point b) {
                Point p = new Point(1, k);
                double bottom = Math.pow(p.x, 2) + Math.pow(p.y, 2);

                double ua = (a.x * p.x + a.y * p.y) / bottom;
                double uaX = ua * p.x;

                double ub = (b.x * p.x + b.y * p.y) / bottom;
                double ubX = ub * p.x;

                if (uaX > ubX) {
                    return 1;
                } else if (uaX < ubX) {
                    return -1;
                } else {
                    return 0;
                }
            }
        });
    }

    public void printOneCar(String path, String imei) throws IOException {
        CsvWriter csvWriter = new CsvWriter(path, ',', Charset.forName("UTF-8"));

        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");

        // 表头和内容
        String[] headers = {"id", "imei", "time", "x", "y", "lineIndex"};
        csvWriter.writeRecord(headers);

        Car car = allCars.get(imei);
        int lineIndex = 1;
        int i = 0;
        for (SingleLine sl : car.lines) {
            for (Point p : sl.line) {
                String[] content = {p.id, p.imei, sdf.format(new Date(p.time)), p.x + "", p.y + "", lineIndex + ""};
                csvWriter.writeRecord(content);
                i++;
            }
            lineIndex++;
        }
        System.out.println("此车辆的线段共被分成了 " + lineIndex + " 段 " + i);
        csvWriter.close();
    }

    public void printClusterRes(String path) throws IOException {
        CsvWriter csvWriter = new CsvWriter(path, ',', Charset.forName("UTF-8"));
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");

        // 表头和内容
        String[] headers = {"id", "imei", "time", "x", "y", "clusterId"};
        csvWriter.writeRecord(headers);

        int pointNum = 0;
        for (Integer clusterId : cluster.keySet()) {
            ArrayList<SingleLine> slList = cluster.get(clusterId);
            for (SingleLine sl : slList) {
                for (Point p : sl.line) {
                    String[] content = {p.id, p.imei, sdf.format(new Date(p.time)), p.x + "", p.y + "", clusterId + ""};
                    csvWriter.writeRecord(content);
                    pointNum++;
                }
            }
//            System.out.println("clusterId：" + clusterId + "    lineNum：" + slList.size());
        }
        System.out.println("聚类后   聚类数量：" + cluster.size() + "   剩余点数量：" + pointNum);
        csvWriter.close();
    }

    public void printRepresentativeRes(String path) throws IOException {
        CsvWriter csvWriter = new CsvWriter(path, ',', Charset.forName("UTF-8"));
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");

        // 表头和内容
        String[] headers = {"id", "imei", "time", "x", "y", "clusterId"};
        csvWriter.writeRecord(headers);

        int pointNum = 0;
        Iterator<Map.Entry<Integer, ArrayList<Point>>> it = representative.entrySet().iterator();
        while (it.hasNext()) {
            Map.Entry<Integer, ArrayList<Point>> entry = it.next();
            int clusterId = entry.getKey();
            ArrayList<Point> points = entry.getValue();
            for (Point p : points) {
                String[] content = {p.id, p.imei, sdf.format(new Date(p.time)), p.x + "", p.y + "", clusterId + ""};
                csvWriter.writeRecord(content);
                pointNum++;
            }
//            System.out.println("clusterId：" + clusterId + "    pointNum：" + points.size());
            if (points.size() < 2) {
                it.remove();
            }
        }
        System.out.println("计算代表路径后   聚类数量：" + cluster.size() + "   剩余点数量：" + pointNum);
        csvWriter.close();
    }

    public int getPointNum() {
        int res = 0;
        for (String imei : allCars.keySet()) {
            Car currentCar = allCars.get(imei);
            res += currentCar.getPointNum();
        }
        return res;
    }

    public double HX(double eps) {
        setEps(eps);

        ArrayList<Double> neighborNumList = new ArrayList<>();
        double sum = 0;

        for (int i = 0; i < allLines.size(); i++) {
            double num = getNeighborNum(i, getNeighbor(i)) + 1;
            neighborNumList.add(num);
            sum += num;
        }

        double res = 0;
        for (int i = 0; i < allLines.size(); i++) {
            double p = neighborNumList.get(i) / sum;
            double temp = p * log2(p);
            res += temp;
        }
        res = -res;

        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        System.out.println(sdf.format(new Date()) +
                "    eps:" + eps + "    HX:" + res + "    avg:" + (sum / allLines.size()));

        return res;
    }

    public void solveCluster(String baseSrc, long timeDiffLine, double MDLDiffVal, double eps,
                             int minLinesCluster, int minLinesRepresentative) {
        long startTime = System.currentTimeMillis(); //获取开始时间

        setBaseSrc(baseSrc);
        setTimeDiffLine(timeDiffLine);
        setMDLDiffVal(MDLDiffVal);
        setEps(eps);
        setMinLinesCluster(minLinesCluster);
        setMinLinesRepresentative(minLinesRepresentative);

        initData();
        trajectoryDivide();
        trajectoryFilter();
        setAllLines();
        sortLine();
        cluster();
        getRepresentative();

        long endTime = System.currentTimeMillis(); //获取结束时间
        computeTime = endTime - startTime;

        System.out.println("整个算法总计花费：" + computeTime / 1000 + "秒");
    }

    public JSONObject getVrpResult() {
        DecimalFormat df = new DecimalFormat("0.00000000");
        JSONObject json = new JSONObject();

        //计算时间
        json.put("computeTime", computeTime);

        //簇类的代表线路
        JSONArray lineArr = new JSONArray();
        int id = 0;
        int afterPointNum = 0;//剩余点数量
        Iterator<Map.Entry<Integer, ArrayList<Point>>> it = representative.entrySet().iterator();
        while (it.hasNext()) {
            Map.Entry<Integer, ArrayList<Point>> entry = it.next();
            int clusterId = entry.getKey();
            ArrayList<Point> points = entry.getValue();

            if (points.size() > 1) {
                id++;

                JSONObject lineObj = new JSONObject();
                lineObj.put("lineSize", cluster.get(clusterId).size());
                lineObj.put("clusterId", id);
                lineObj.put("pointNum", points.size());
                JSONArray pointArr = new JSONArray();
                for (Point p : points) {
                    JSONObject obj = new JSONObject();
                    obj.put("GpsX", Double.valueOf(df.format(p.x)));
                    obj.put("GpsY", Double.valueOf(df.format(p.y)));
                    obj.put("clusterPointSize", p.clusterSize);

                    pointArr.add(obj);
                    afterPointNum++;
                }
                lineObj.put("line", pointArr);
                lineArr.add(lineObj);
            }
        }
        json.put("route", lineArr);

        //其他信息
        json.put("carNum", allCars.size());
        json.put("clusterNum", cluster.size());//只是聚类后的类数量，计算代表路径后可能会减少
        json.put("lineNum", id);
        json.put("prePointNum", prePointNum);
        json.put("afterPointNum", afterPointNum);

        return json;
    }

    //    //轨迹分段,自创，利用角度
//    public void trajectoryDivide2() {
//        for (String imei : cars.keySet()) {
//            Car currentCar = cars.get(imei);
//            ArrayList<SingleLine> lines = currentCar.lines;
//            currentCar.clearLines();
//            ArrayList<SingleLine> resLines = new ArrayList<>();
//
//            for (SingleLine sl : lines) {
//                int preIndex = 0;
//                int currentIndex = 0;
//                ArrayList<Point> currentLine = sl.line;
//                SingleLine shortLine = new SingleLine(imei);
//                for (Point currentPoint : currentLine) {
//                    // 如果和上个点位置重合，直接加进去
//                    if (shortLine.line.size() > 0) {
//                        Point prePoint = shortLine.line.get(shortLine.line.size() - 1);
//                        if (samePoint(prePoint, currentPoint)) {
//                            shortLine.insertPoint(currentPoint);
//                            currentIndex++;
//                            continue;
//                        }
//                    }
//
//                    if (currentIndex - preIndex <= 3) {
//                        shortLine.insertPoint(currentPoint);
//                        currentIndex++;
//                    } else {
//                        double angle = getAngle(currentLine.get(preIndex), currentLine.get(currentIndex - 1),
//                                currentLine.get(currentIndex));
//
//                        if (currentPoint.imei.equals("355488020008980")) {
//                            SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
//                            System.out.println(sdf.format(new Date(currentPoint.time)) + " angle:" + angle);
//                        }
//
//                        if (angle < angleDiff) {
//                            int tempEnd = Math.min(currentIndex + 10, currentLine.size() - 1);
//
//                            boolean isDifferent = true;
//                            for (int i = currentIndex + 1; i <= tempEnd; i++) {
//                                if (getAngle(currentLine.get(preIndex), currentLine.get(currentIndex - 1),
//                                        currentLine.get(i)) > angleDiff) {
//                                    isDifferent = false;
//                                    break;
//                                }
//                            }
//
//                            if (isDifferent) {
//                                resLines.add(shortLine);
//                                shortLine = new SingleLine(imei);
//                                shortLine.insertPoint(currentPoint);
//                                preIndex = currentIndex;
//                                currentIndex++;
//                            } else {
//                                shortLine.insertPoint(currentPoint);
//                                currentIndex++;
//                            }
//                        } else {
//                            shortLine.insertPoint(currentPoint);
//                            currentIndex++;
//                        }
//                    }
//
//                }
//
//                if (shortLine.line.size() > 0) {
//                    resLines.add(shortLine);
//                }
//            }
//            currentCar.setLines(resLines);
//        }
//    }
//
//    //a -> b -> c
//    public double getAngle(Point a, Point b, Point c) {
//        double lenA = Math.sqrt((b.x - c.x) * (b.x - c.x) + (b.y - c.y) * (b.y - c.y));
//        double lenB = Math.sqrt((a.x - c.x) * (a.x - c.x) + (a.y - c.y) * (a.y - c.y));
//        double lenC = Math.sqrt((a.x - b.x) * (a.x - b.x) + (a.y - b.y) * (a.y - b.y));
//
//        double cosValue = (lenA * lenA + lenC * lenC - lenB * lenB) / (2 * lenA * lenC);
//        if (cosValue > 1) {
//            cosValue = 1;
//        } else if (cosValue < -1) {
//            cosValue = -1;
//        }
//
//        return Math.acos(cosValue) * 180 / Math.PI;
//    }


    public static void main(String[] args) throws IOException {
//        computeCluster();
        computeOptEps();
//        computeManyCluster();
    }

    public static void computeCluster() throws IOException {
        long startTime = System.currentTimeMillis(); //获取开始时间

        DBSCAN dbscan = new DBSCAN();
        dbscan.setBaseSrc("C:\\Users\\zhichen\\Desktop\\物流文档\\电动车\\2020-07-31.csv");
        dbscan.initData();
        dbscan.trajectoryDivide();
        dbscan.trajectoryFilter();
//        dbscan.printOneCar("C:\\Users\\zhichen\\Desktop\\article.csv", "355488020006649");
        dbscan.setAllLines();
        dbscan.sortLine();
        dbscan.setEps(30);
        dbscan.setMinLinesCluster(5);
        dbscan.cluster();
        dbscan.printClusterRes("C:\\Users\\zhichen\\Desktop\\res.csv");

        dbscan.setMinLinesRepresentative(3);
        dbscan.getRepresentative();
        dbscan.printRepresentativeRes("C:\\Users\\zhichen\\Desktop\\representative.csv");

        long endTime = System.currentTimeMillis(); //获取结束时间
        System.out.println("整个算法总计花费：" + (endTime - startTime) / 1000 + "秒");
        System.out.println("done!");
    }

    public static void computeManyCluster() throws IOException {
        for (int eps = 30; eps <= 50; eps = eps + 5) {
            long startTime = System.currentTimeMillis(); //获取开始时间

            System.out.println("eps:" + eps);
            DBSCAN dbscan = new DBSCAN();
            dbscan.setBaseSrc("C:\\Users\\zhichen\\Desktop\\物流文档\\电动车\\2020-07-31.csv");
            dbscan.setTimeDiffLine(10);
            dbscan.setMDLDiffVal(15.15);
            dbscan.setEps(eps);
            dbscan.setMinLinesCluster(4);
            dbscan.setMinLinesRepresentative(3);

            dbscan.initData();
            dbscan.trajectoryDivide();
            dbscan.trajectoryFilter();
            dbscan.setAllLines();
            dbscan.sortLine();
            dbscan.cluster();
            dbscan.printClusterRes("C:\\Users\\zhichen\\Desktop\\cluster-" + eps + "-4.csv");

            dbscan.getRepresentative();
            dbscan.printRepresentativeRes("C:\\Users\\zhichen\\Desktop\\representative-" + eps + "-4.csv");

            long endTime = System.currentTimeMillis(); //获取结束时间
            System.out.println("整个算法总计花费：" + (endTime - startTime) / 1000 + "秒");
            System.out.println();
        }

    }

    public static void computeOptEps() {
        DBSCAN dbscan = new DBSCAN();
        dbscan.setBaseSrc("C:\\Users\\zhichen\\Desktop\\物流文档\\电动车\\2020-07-31.csv");
        dbscan.initData();
        dbscan.trajectoryDivide();
        dbscan.trajectoryFilter();
        dbscan.setAllLines();

        ArrayList<Double> x = new ArrayList<>();
        ArrayList<Double> y = new ArrayList<>();
        for (double i = 95; i <= 105; i = i + 1) {
            double yValue = dbscan.HX(i);

            x.add(i);
            y.add(yValue);
        }
        System.out.println("Eps计算完成！  结果如下：");
        System.out.println("x:");
        System.out.println(x.toString());
        System.out.println("y:");
        System.out.println(y.toString());
    }

}
