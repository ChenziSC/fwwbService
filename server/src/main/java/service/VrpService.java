package service;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import compute.*;
//import dao.*;
import domain.*;
import org.springframework.stereotype.Service;

import javax.xml.stream.FactoryConfigurationError;
import java.io.*;
import java.text.DecimalFormat;
import java.text.SimpleDateFormat;
import java.util.Date;


@Service
public class VrpService {

    public static final String SUCCESS = "success";
    public static final String FAIL = "fail";

    public JSONObject getVrpResult(Vrp vrp) {
//        System.out.println(vrp.getSpfa());
//        String src = "../webapps/vrpData/" + vrp.getBaseSrc() + "/";
        String src = this.getClass().getClassLoader().getResource("/").getPath();
        src = src.substring(0, src.indexOf("webapps")) + "webapps/vrpData/" + vrp.getBaseSrc() + "/";

        long startTime = System.currentTimeMillis(); //获取开始时间

        VrpSolutionImprove VrpSolutionImprove = new VrpSolutionImprove();

        VrpSolutionImprove.setBaseSrc(src);
        VrpSolutionImprove.setIsSPFA(vrp.isSpfa());
        VrpSolutionImprove.setLimitOption(
                vrp.getConstraintType(),
                vrp.getLimitTime(),
                vrp.getLimitDistance(),
                vrp.getBalancePlan(),
                vrp.getTwiceLoadingTime()
        );
        VrpSolutionImprove.setLimitSteps(vrp.isTwiceStep(), vrp.isBalanceStep());

        vrp.sortCarArr();
        VrpSolutionImprove.setCarType(vrp.getCarArr());

        VrpSolutionImprove.solveVrp();
        long endTime = System.currentTimeMillis(); //获取结束时间
        System.out.println("车辆储备是否足够：" + VrpSolutionImprove.confirmCarNum());
        System.out.println("整个算法总计花费：" + (endTime - startTime) / 1000 + "秒");

        JSONObject obj = VrpSolutionImprove.getVrpResult();
        obj.put("baseSrc", vrp.getBaseSrc());
        storeVrpResult(src, obj);

        return obj;
    }

    public void storeVrpResult(String src, JSONObject obj) {
        try {

            File file = new File(src + "result.txt");
            if (!file.exists()) {
                file.createNewFile(); // 创建新文件,有同名的文件的话直接覆盖
            }
            FileOutputStream fos = new FileOutputStream(file, true);
            OutputStreamWriter osw = new OutputStreamWriter(fos);
            BufferedWriter bw = new BufferedWriter(osw);
            bw.write(obj.toJSONString());
            bw.newLine();
            bw.flush();
            bw.close();
            osw.close();
            fos.close();
        } catch (IOException e) {
            e.printStackTrace();
        }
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

    public JSONArray getRouteData() {
        JSONArray res = new JSONArray();
        String path = this.getClass().getClassLoader().getResource("/").getPath();
        path = path.substring(0, path.indexOf("webapps")) + "webapps/vrpData/";

        File file = new File(path);
        File[] files = file.listFiles();
        for (int i = 0; i < files.length; i++) {
            if (files[i].isDirectory()) {
                JSONObject obj = new JSONObject();
                obj.put("name", files[i].getName());
                obj.put("uploadTime", files[i].lastModified());

                File order = new File(path + files[i].getName() + "/order.txt");
                try (FileReader fileReader = new FileReader(order)) {
                    LineNumberReader lineNumberReader = new LineNumberReader(fileReader);
                    lineNumberReader.skip(Long.MAX_VALUE);
                    long customerNum = lineNumberReader.getLineNumber() - 1;
                    obj.put("customerNum", customerNum);
                    fileReader.close();
                    lineNumberReader.close();
                } catch (IOException e) {
                    e.printStackTrace();
                } finally {
                    res.add(obj);
                }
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

    public JSONArray getVrpHistory(Vrp vrp) {
        JSONArray arr = new JSONArray();

        String baseSrc = this.getClass().getClassLoader().getResource("/").getPath();
        baseSrc = baseSrc.substring(0, baseSrc.indexOf("webapps")) + "webapps/vrpData/" + vrp.getBaseSrc() + "/";

        try (FileReader reader = new FileReader(baseSrc + "result.txt");
             BufferedReader br = new BufferedReader(reader) // 建立一个对象，它把文件内容转成计算机能读懂的语言
        ) {
            String line;
            while ((line = br.readLine()) != null) {
                JSONObject obj = JSONObject.parseObject(line);
                arr.add(obj);
            }
        } catch (IOException e) {
            e.printStackTrace();
        }

        return arr;
    }


    public String deleteFile(File file) {
        //判断文件不为null或文件目录存在
        if (file == null || !file.exists()) {
            return FAIL;
        }
        //取得这个目录下的所有子文件对象
        File[] files = file.listFiles();
        //遍历该目录下的文件对象
        for (File f : files) {
            //打印文件名
            String name = file.getName();
            System.out.println(name);
            //判断子目录是否存在子目录,如果是文件则删除
            if (f.isDirectory()) {
                deleteFile(f);
            } else {
                f.delete();
            }
        }
        //删除空文件夹  for循环已经把上一层节点的目录清空。
        file.delete();
        return SUCCESS;
    }


}
