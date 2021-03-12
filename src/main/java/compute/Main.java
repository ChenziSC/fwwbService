package compute;

import domain.carType;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

public class Main {

    public static void main(String[] args) {
        Main main = new Main();
        int num = 5;
        for (int i = 0; i < num; i++) {
            System.out.println("第" + (i + 1) + "次：");
//            main.computeBeijing();

//            main.computeGolden1998("Golden_01", 650.0 / 3600.0, 650.0, 10);//timeMargin = 1.05
//            main.computeGolden1998("Golden_02", 900.0 / 3600.0, 900.0, 10);//timeMargin = 1.1
//            main.computeGolden1998("Golden_03", 1200.0 / 3600.0, 1200.0, 10);//timeMargin = 1.1
//            main.computeGolden1998("Golden_04", 1600.0 / 3600.0, 1600.0, 10);//timeMargin = 1.1
//            main.computeGolden1998("Golden_05", 1800.0 / 3600.0, 1800.0, 10);//timeMargin = 1.1
//            main.computeGolden1998("Golden_06", 1500.0 / 3600.0, 1500.0, 10);//timeMargin = 1.2
            main.computeGolden1998("Golden_07", 1300.0 / 3600.0, 1300.0, 10);//timeMargin = 1.1
//            main.computeGolden1998("Golden_08", 1200.0 / 3600.0, 1200.0, 10);//timeMargin = 1.1

//            main.computeLi2005("Li_21", 1800.0 / 3600.0, 1800.0, 5);//timeMargin:1.2
//            main.computeLi2005("Li_22", 1000.0 / 3600.0, 1000.0, 5);//timeMargin:1.2
//            main.computeLi2005("Li_23", 2200.0 / 3600.0, 2200.0, 5);//timeMargin:1.2
//            main.computeLi2005("Li_24", 2400.0 / 3600.0, 2400.0, 5);//timeMargin:1.2
//            main.computeLi2005("Li_25", 900.0 / 3600.0, 900.0, 5);  //timeMargin:1.1
//            main.computeLi2005("Li_26", 2500.0 / 3600.0, 2500.0, 5);//timeMargin:1.2
//            main.computeLi2005("Li_27", 900.0 / 3600.0, 900.0, 5);  //timeMargin:1.1
//            main.computeLi2005("Li_28", 2800.0 / 3600.0, 2800.0, 5);//timeMargin:1.2
//            main.computeLi2005("Li_29", 3000.0 / 3600.0, 3000.0, 5);//timeMargin:1.2
//            main.computeLi2005("Li_30", 3200.0 / 3600.0, 3200.0, 5);//timeMargin:1.2
//            main.computeLi2005("Li_31", 3500.0 / 3600.0, 3500.0, 5);//timeMargin:1.2
//            main.computeLi2005("Li_32", 3600.0 / 3600.0, 3600.0, 5);//timeMargin:1.1

//            main.computeChristofides1979("CMT06", 200.0 / 3600.0, 200.0, 5);//timeMargin = 1.05;
//            main.computeChristofides1979("CMT07", 160.0 / 3600.0, 160.0, 5);//timeMargin = 1.3 多一辆
//            main.computeChristofides1979("CMT08", 230.0 / 3600.0, 230.0, 5);//timeMargin = 1.2
//            main.computeChristofides1979("CMT09", 200.0 / 3600.0, 200.0, 5);//if (leftK1.size() < 1) 多一辆
//            main.computeChristofides1979("CMT10", 200.0 / 3600.0, 200.0, 5);//timeMargin = 1.3 多一辆
//            main.computeChristofides1979("CMT13", 720.0 / 3600.0, 720.0, 5);//timeMargin = 1.3
            //如果有外点的剩余一阶点小于2个，则直接收入囊中，后面的先不进行了
//            main.computeChristofides1979("CMT14", 1040.0 / 3600.0, 1040.0, 5);//timeMargin = 1.1
        }
    }

    void computeUchoa2014(String name) {
        long startTime = System.currentTimeMillis(); //获取开始时间

        VrpSolutionImprove vrp = new VrpSolutionImprove();

        double capacity = 0;

        String baseSrc = "C:\\Users\\zhichen\\Desktop\\小论文\\外文用例\\uchoa-et-al-2014\\txtData\\" + name + "\\";

        try (FileReader reader = new FileReader(baseSrc + "center.txt");
             BufferedReader br = new BufferedReader(reader) // 建立一个对象，它把文件内容转成计算机能读懂的语言
        ) {
            br.readLine();
            String line = br.readLine();
            capacity = Double.parseDouble(line.split(",")[3]);

            System.out.println("车辆载重：" + capacity);
        } catch (IOException e) {
            e.printStackTrace();
        }

        vrp.setBaseSrc(baseSrc);

        vrp.setIsSPFA(false);

        vrp.setRealGps(false);

        vrp.setLimitOption("distance", 24, 100000000, 30, 0);

        vrp.setLimitSteps(false, false);

        List<carType> carArr = new ArrayList<>();
        carType car1 = new carType(capacity, 1, 100);
        carArr.add(car1);
        vrp.setCarType(carArr);

        vrp.solveVrp();
        long endTime = System.currentTimeMillis(); //获取结束时间

        System.out.println("车辆储备是否足够：" + vrp.confirmCarNum());
        System.out.println("整个算法总计花费：" + (endTime - startTime) / 1000 + "秒");
        System.out.println();
    }

    void computeGolden1998(String name, double limitTime, double limitDistance, double balancePlan) {
        long startTime = System.currentTimeMillis(); //获取开始时间
        VrpSolutionImprove vrp = new VrpSolutionImprove();

        double capacity = 0;

        String baseSrc = "C:\\Users\\zhichen\\Desktop\\小论文\\外文用例\\golden-et-al-1998-set-1\\txtData\\" + name + "\\";

        try (FileReader reader = new FileReader(baseSrc + "center.txt");
             BufferedReader br = new BufferedReader(reader) // 建立一个对象，它把文件内容转成计算机能读懂的语言
        ) {
            br.readLine();
            String line = br.readLine();
            capacity = Double.parseDouble(line.split(",")[3]);

            System.out.println("车辆载重：" + capacity);
        } catch (IOException e) {
            e.printStackTrace();
        }

        vrp.setBaseSrc(baseSrc);

        vrp.setIsSPFA(false);

        vrp.setRealGps(false);

        vrp.setLimitOption("distance", limitTime, limitDistance, balancePlan, 0);

        vrp.setLimitSteps(true, false);

        List<carType> carArr = new ArrayList<>();
        carType car1 = new carType(capacity, 1, 100);
        carArr.add(car1);
        vrp.setCarType(carArr);

        vrp.solveVrp();
        long endTime = System.currentTimeMillis(); //获取结束时间

        System.out.println("车辆储备是否足够：" + vrp.confirmCarNum());
        System.out.println("整个算法总计花费：" + (endTime - startTime) / 1000 + "秒");
        System.out.println();
    }

    void computeLi2005(String name, double limitTime, double limitDistance, double balancePlan) {
        long startTime = System.currentTimeMillis(); //获取开始时间
        VrpSolutionImprove vrp = new VrpSolutionImprove();

        double capacity = 0;

        String baseSrc = "C:\\Users\\zhichen\\Desktop\\小论文\\外文用例\\li-et-al-2005\\txtData\\" + name + "\\";

        try (FileReader reader = new FileReader(baseSrc + "center.txt");
             BufferedReader br = new BufferedReader(reader) // 建立一个对象，它把文件内容转成计算机能读懂的语言
        ) {
            br.readLine();
            String line = br.readLine();
            capacity = Double.parseDouble(line.split(",")[3]);

            System.out.println("车辆载重：" + capacity);
        } catch (IOException e) {
            e.printStackTrace();
        }

        vrp.setBaseSrc(baseSrc);

        vrp.setIsSPFA(false);

        vrp.setRealGps(false);

        vrp.setLimitOption("distance", limitTime, limitDistance, balancePlan, 0);

        vrp.setLimitSteps(false, false);

        List<carType> carArr = new ArrayList<>();
        carType car1 = new carType(capacity, 1, 100);
        carArr.add(car1);
        vrp.setCarType(carArr);

        vrp.solveVrp();
        long endTime = System.currentTimeMillis(); //获取结束时间

        System.out.println("车辆储备是否足够：" + vrp.confirmCarNum());
        System.out.println("整个算法总计花费：" + (endTime - startTime) / 1000 + "秒");
        System.out.println();
    }

    void computeChristofides1979(String name, double limitTime, double limitDistance, double balancePlan) {
        long startTime = System.currentTimeMillis(); //获取开始时间
        VrpSolutionImprove vrp = new VrpSolutionImprove();

        double capacity = 0;

        String baseSrc = "C:\\Users\\zhichen\\Desktop\\小论文\\外文用例\\christofides-et-al-1979-cmt\\txtData\\" + name + "\\";

        try (FileReader reader = new FileReader(baseSrc + "center.txt");
             BufferedReader br = new BufferedReader(reader) // 建立一个对象，它把文件内容转成计算机能读懂的语言
        ) {
            br.readLine();
            String line = br.readLine();
            capacity = Double.parseDouble(line.split(",")[3]);

            System.out.println("车辆载重：" + capacity);
        } catch (IOException e) {
            e.printStackTrace();
        }

        vrp.setBaseSrc(baseSrc);

        vrp.setIsSPFA(false);

        vrp.setRealGps(false);

        vrp.setLimitOption("distance", limitTime, limitDistance, balancePlan, 0);

        vrp.setLimitSteps(false, false);

        List<carType> carArr = new ArrayList<>();
        carType car1 = new carType(capacity, 1, 100);
        carArr.add(car1);
        vrp.setCarType(carArr);

        vrp.solveVrp();
        long endTime = System.currentTimeMillis(); //获取结束时间

        System.out.println("车辆储备是否足够：" + vrp.confirmCarNum());
        System.out.println("整个算法总计花费：" + (endTime - startTime) / 1000 + "秒");
        System.out.println();
    }

    void computeBeijing() {
        long startTime = System.currentTimeMillis(); //获取开始时间
        VrpSolutionImprove vrp = new VrpSolutionImprove();

//        vrp.setBaseSrc("C:\\Users\\zhichen\\Desktop\\物流文档\\bisai\\6196\\");
//        vrp.setBaseSrc("C:\\Users\\zhichen\\Desktop\\物流文档\\bisai\\9232\\");
//        vrp.setBaseSrc("C:\\Users\\zhichen\\Desktop\\物流文档\\bisai\\3083\\");
        vrp.setBaseSrc("C:\\Users\\zhichen\\Desktop\\物流文档\\bisai\\713\\");
//        vrp.setBaseSrc("C:\\Users\\zhichen\\Desktop\\物流文档\\bisai\\demo01\\");

//        vrp.setIsSPFA(true);
        vrp.setIsSPFA(false);

        vrp.setRealGps(true);

        vrp.setLimitOption("time", 7, 100000, 20, 0);
//        vrp.setLimitOption(8, 35, 15, 10);

        vrp.setLimitSteps(true, true);

        List<carType> carArr = new ArrayList<>();
        carType car1 = new carType(4000, 1, 7);
        carType car2 = new carType(6000, 1.25, 7);
        carType car3 = new carType(8000, 35.0 / 24.0, 7);
        carArr.add(car1);
        carArr.add(car2);
        carArr.add(car3);
//        carType car1 = new carType(2, 1, 7);
//        carType car2 = new carType(5, 1.75, 7);
//        carArr.add(car1);
//        carArr.add(car2);

        vrp.setCarType(carArr);

        vrp.solveVrp();
        long endTime = System.currentTimeMillis(); //获取结束时间

        System.out.println("车辆储备是否足够：" + vrp.confirmCarNum());
        System.out.println("整个算法总计花费：" + (endTime - startTime) / 1000 + "秒");
        System.out.println();
    }
}
