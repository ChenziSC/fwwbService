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
        for (int i = 0; i < 10; i++) {
            System.out.println("第" + (i + 1) + "次：");
            main.computeBeijing();

//            main.computeUchoa2014("X-n1001-k43");
//            main.computeUchoa2014("X-n979-k58");
//            main.computeUchoa2014("X-n957-k87");
//            main.computeUchoa2014("X-n801-k40");
//            main.computeUchoa2014("X-n716-k35");
//            main.computeUchoa2014("X-n641-k35");
//            main.computeUchoa2014("X-n439-k37");
//            main.computeUchoa2014("X-n367-k17");
//            main.computeUchoa2014("X-n331-k15");
//            main.computeUchoa2014("X-n327-k20");
//            main.computeUchoa2014("X-n308-k13");
//            main.computeUchoa2014("X-n284-k15");

//            main.computeGolden1998("Golden_01");

//            main.computeLi2005("Li_21");
        }
    }

    void computeUchoa2014(String name) {
        long startTime = System.currentTimeMillis(); //获取开始时间

        VrpSolutionNoDisAndTime vrp = new VrpSolutionNoDisAndTime();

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

        vrp.setLimitOption(24, 1000000, 30, 0);

        vrp.setLimitSteps(true, true);

        List<carType> carArr = new ArrayList<>();
        carType car1 = new carType(capacity, 1, 100);
        carArr.add(car1);
        vrp.setCarType(carArr);

        vrp.solveVrp();
        long endTime = System.currentTimeMillis(); //获取结束时间

        System.out.println("车辆储备是否足够：" + vrp.confirmCarNum());
        System.out.println("整个算法总计花费：" + (endTime - startTime) / 1000 + "秒");
    }

    void computeGolden1998(String name) {
        long startTime = System.currentTimeMillis(); //获取开始时间
        VrpSolutionNoDisAndTime vrp = new VrpSolutionNoDisAndTime();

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

        vrp.setLimitOption(24, 1000000, 20, 0);

        vrp.setLimitSteps(false, false);

        List<carType> carArr = new ArrayList<>();
        carType car1 = new carType(capacity, 1, 100);
        carArr.add(car1);
        vrp.setCarType(carArr);

        vrp.solveVrp();
        long endTime = System.currentTimeMillis(); //获取结束时间

        System.out.println("车辆储备是否足够：" + vrp.confirmCarNum());
        System.out.println("整个算法总计花费：" + (endTime - startTime) / 1000 + "秒");
    }

    void computeLi2005(String name) {
        long startTime = System.currentTimeMillis(); //获取开始时间
        VrpSolutionNoDisAndTime vrp = new VrpSolutionNoDisAndTime();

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

        vrp.setLimitOption(24, 1000000, 20, 0);

        vrp.setLimitSteps(true, true);

        List<carType> carArr = new ArrayList<>();
        carType car1 = new carType(capacity, 1, 100);
        carArr.add(car1);
        vrp.setCarType(carArr);

        vrp.solveVrp();
        long endTime = System.currentTimeMillis(); //获取结束时间

        System.out.println("车辆储备是否足够：" + vrp.confirmCarNum());
        System.out.println("整个算法总计花费：" + (endTime - startTime) / 1000 + "秒");
    }

    void computeBeijing() {
        long startTime = System.currentTimeMillis(); //获取开始时间
        VrpSolution vrp = new VrpSolution();

//            vrp.setBaseSrc("C:\\Users\\zhichen\\Desktop\\物流文档\\bisai\\6196\\");
        vrp.setBaseSrc("C:\\Users\\zhichen\\Desktop\\物流文档\\bisai\\9232\\");
//            vrp.setBaseSrc("C:\\Users\\zhichen\\Desktop\\物流文档\\bisai\\3083\\");
//        vrp.setBaseSrc("C:\\Users\\zhichen\\Desktop\\物流文档\\bisai\\713\\");
//        vrp.setBaseSrc("C:\\Users\\zhichen\\Desktop\\物流文档\\bisai\\demo01\\");

//        vrp.setIsSPFA(true);
        vrp.setIsSPFA(false);

        vrp.setLimitOption(7, 1000, 20, 0);
//        vrp.setLimitOption(8, 35, 15, 10);

        vrp.setLimitSteps(true, true);

        List<carType> carArr = new ArrayList<>();
        carType car1 = new carType(4000, 1, 105);
        carType car2 = new carType(6000, 1.25, 105);
        carType car3 = new carType(8000, 1.4583, 105);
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
//        System.out.println(vrp.getVrpResult());
    }
}
