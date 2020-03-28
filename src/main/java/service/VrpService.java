package service;

import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import compute.*;
//import dao.*;
import domain.*;
import org.springframework.stereotype.Service;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.io.IOException;
import java.text.DecimalFormat;
import java.util.ArrayList;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;


@Service
public class VrpService {

    public JSONObject getVrpResult(Vrp vrp) {
//        System.out.println(vrp.getSpfa());
//        String src = "../webapps/vrpData/" + vrp.getBaseSrc() + "/";
        String src = this.getClass().getClassLoader().getResource("/").getPath();
        src = src.substring(0, src.indexOf("webapps")) + "webapps/vrpData/" + vrp.getBaseSrc() + "/";

        long startTime = System.currentTimeMillis(); //获取开始时间

        vrpSolution vrpSolution = new vrpSolution();

        vrpSolution.setBaseSrc(src);
        vrpSolution.setIsSPFA(vrp.isSpfa());
        vrpSolution.setLimitOption(
                vrp.getLimitTime(),
                vrp.getLimitDistance(),
                vrp.getBalancePlan(),
                vrp.getTwiceLoadingTime()
        );
        vrpSolution.setLimitSteps(vrp.isTwiceStep(), vrp.isBalanceStep());

        vrp.sortCarArr();
        vrpSolution.setCarType(vrp.getCarArr());

        vrpSolution.solveVrp();
        long endTime = System.currentTimeMillis(); //获取结束时间
        System.out.println("车辆储备是否足够：" + vrpSolution.confirmCarNum());
        System.out.println("整个算法总计花费：" + (endTime - startTime) / 1000 + "秒");
        return vrpSolution.getVrpResult();
    }

    public JSONArray getExampleNameArr() {
        JSONArray res = new JSONArray();
//        String path = "../webapps/vrpData/";
        String path = this.getClass().getClassLoader().getResource("/").getPath();
        path = path.substring(0, path.indexOf("webapps")) + "webapps/vrpData/";

        File file = new File(path);
        File[] files = file.listFiles();
        for (int i = 0; i < files.length; i++) {
            if (files[i].isDirectory()) {
                res.add(files[i].getName());
            }
        }
        return res;
    }


    public JSONObject getPointData(Vrp vrp) {
//        System.out.println(vrp.getSpfa());
//        String baseSrc = "../webapps/vrpData/" + vrp.getBaseSrc() + "/";
        String baseSrc = this.getClass().getClassLoader().getResource("/").getPath();
        baseSrc = baseSrc.substring(0, baseSrc.indexOf("webapps")) + "webapps/vrpData/" + vrp.getBaseSrc() + "/";

        DecimalFormat df = new DecimalFormat("0.00");

        JSONObject res = new JSONObject();

        JSONObject pointData = new JSONObject();

        //读取中心信息
        String pathNameCenter = baseSrc + "center.txt";
        try (FileReader reader = new FileReader(pathNameCenter);
             BufferedReader br = new BufferedReader(reader) // 建立一个对象，它把文件内容转成计算机能读懂的语言
        ) {
            br.readLine();
            String line = br.readLine();
            String[] data = line.split(",");

            JSONObject singlePoint = new JSONObject();
            singlePoint.put("GpsX", Double.parseDouble(data[1]));
            singlePoint.put("GpsY", Double.parseDouble(data[2]));
            singlePoint.put("weight", df.format(0));
            singlePoint.put("waitTime", df.format(0));
            pointData.put(data[0], singlePoint);
            res.put("center", data[0]);
        } catch (IOException e) {
            e.printStackTrace();
        }

        //读取客户点信息
        String pathNameCustomer = baseSrc + "order.txt";
        try (FileReader reader = new FileReader(pathNameCustomer);
             BufferedReader br = new BufferedReader(reader) // 建立一个对象，它把文件内容转成计算机能读懂的语言
        ) {
            String line;
            br.readLine();

            while ((line = br.readLine()) != null) {
                // 一次读入一行数据
                String[] data = line.split(",");

                JSONObject singlePoint = new JSONObject();
                singlePoint.put("GpsX", Double.parseDouble(data[4]));
                singlePoint.put("GpsY", Double.parseDouble(data[5]));
                singlePoint.put("weight", df.format(Double.parseDouble(data[2])));
                singlePoint.put("waitTime", df.format(Double.parseDouble(data[3]) * 60));
                pointData.put(data[1], singlePoint);
            }
        } catch (IOException e) {
            e.printStackTrace();
        }

        res.put("pointData", pointData);
        return res;
    }
}
