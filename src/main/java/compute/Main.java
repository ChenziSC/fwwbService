package compute;

import domain.carType;

import java.util.ArrayList;
import java.util.List;

public class Main {

    public static void main(String[] args) {
        for (int i = 0; i < 5; i++) {
            long startTime = System.currentTimeMillis(); //获取开始时间
            System.out.println("第" + (i + 1) + "次：");
            vrpSolution vrp = new vrpSolution();

//            vrp.setBaseSrc("C:\\Users\\zhichen\\Desktop\\物流文档\\bisai\\6196\\");
//            vrp.setBaseSrc("C:\\Users\\zhichen\\Desktop\\物流文档\\bisai\\9232\\");
//            vrp.setBaseSrc("C:\\Users\\zhichen\\Desktop\\物流文档\\bisai\\3083\\");
            vrp.setBaseSrc("C:\\Users\\zhichen\\Desktop\\物流文档\\bisai\\713\\");

//        vrp.setIsSPFA(true);
            vrp.setIsSPFA(false);

            vrp.setLimitOption(7, 1000, 20, 0);
//        vrp.setLimitOption(8,35,15,10);

            vrp.setLimitSteps(true, true);

            List<carType> carArr = new ArrayList<>();
            carType car1 = new carType(4000, 1, 7);
            carType car2 = new carType(6000, 1.25, 7);
            carType car3 = new carType(8000, 1.4583, 7);
            carArr.add(car1);
            carArr.add(car2);
            carArr.add(car3);
            vrp.setCarType(carArr);

            vrp.solveVrp();
            long endTime = System.currentTimeMillis(); //获取结束时间

            System.out.println("车辆储备是否足够：" + vrp.confirmCarNum());
            System.out.println("整个算法总计花费：" + (endTime - startTime) / 1000 + "秒");
//        System.out.println(vrp.getVrpResult());
        }
    }
}
