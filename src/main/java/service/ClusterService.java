package service;

import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.csvreader.CsvReader;
import compute2.Car;
import compute2.DBSCAN;
import compute2.Point;
import compute2.SingleLine;
import domain.Cluster;
import org.springframework.stereotype.Service;

import java.io.*;
import java.nio.charset.Charset;
import java.text.DecimalFormat;
import java.text.ParseException;
import java.text.SimpleDateFormat;

//import dao.*;


@Service
public class ClusterService {

    public static final String SUCCESS = "success";
    public static final String FAIL = "fail";

    public JSONObject getClusterResult(Cluster cluster) {
        String src = this.getClass().getClassLoader().getResource("/").getPath();
        src = src.substring(0, src.indexOf("webapps")) + "webapps/clusterData/" + cluster.getBaseSrc();


        DBSCAN dbscan = new DBSCAN();
        dbscan.solveCluster(src, cluster.getTimeDiffLine(), cluster.getMdlDiffVal(), cluster.getEps(),
                cluster.getMinLinesCluster(), cluster.getMinLinesRepresentative());

        return dbscan.getVrpResult();
    }

    public String deleteFile(File file) {
        //判断文件不为null或文件存在
        if (file == null || !file.exists()) {
            return FAIL;
        } else {
            file.delete();
        }

        return SUCCESS;
    }


    public JSONArray getExampleNameArr() {
        JSONArray res = new JSONArray();
        String path = this.getClass().getClassLoader().getResource("/").getPath();
        path = path.substring(0, path.indexOf("webapps")) + "webapps/clusterData/";

        File file = new File(path);
        File[] files = file.listFiles();
        for (int i = 0; i < files.length; i++) {
            if (files[i].exists() && files[i].isFile()) {
                res.add(files[i].getName());
            }
        }
        return res;
    }


    public JSONArray getPathData() {
        JSONArray res = new JSONArray();
        String path = this.getClass().getClassLoader().getResource("/").getPath();
        path = path.substring(0, path.indexOf("webapps")) + "webapps/clusterData/";

        File file = new File(path);
        File[] files = file.listFiles();
        for (int i = 0; i < files.length; i++) {
            if (files[i].exists() && files[i].isFile()) {
                JSONObject obj = new JSONObject();
                obj.put("name", files[i].getName());
                obj.put("uploadTime", files[i].lastModified());

                try (FileReader fileReader = new FileReader(files[i])) {
                    LineNumberReader lineNumberReader = new LineNumberReader(fileReader);
                    lineNumberReader.skip(Long.MAX_VALUE);
                    long customerNum = lineNumberReader.getLineNumber() - 1;
                    obj.put("pointNum", customerNum);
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


    public JSONArray getPointData(Cluster cluster) {
        String baseSrc = this.getClass().getClassLoader().getResource("/").getPath();
        baseSrc = baseSrc.substring(0, baseSrc.indexOf("webapps")) + "webapps/clusterData/" + cluster.getBaseSrc();

        DecimalFormat df = new DecimalFormat("#.00000000");
        JSONArray res = new JSONArray();
        try {
            // 创建CSV读对象
            CsvReader csvReader = new CsvReader(baseSrc, ',', Charset.forName("UTF-8"));

            // 读表头
            csvReader.readHeaders();
            double preX = 0, preY = 0;
            String preIMEI = "";
            while (csvReader.readRecord()) {
                // 读这行的某一列
                String imei = csvReader.get("IMEI");
                double GpsX = Double.parseDouble(csvReader.get("LONGITUDE"));
                double GpsY = Double.parseDouble(csvReader.get("LATITUDE"));
                GpsX = Double.valueOf(df.format(GpsX));
                GpsY = Double.valueOf(df.format(GpsY));

                if (imei.equals(preIMEI) && GpsX == preX && GpsY == preY) continue;

                JSONObject singlePoint = new JSONObject();
                singlePoint.put("GpsX", GpsX);
                singlePoint.put("GpsY", GpsY);
                res.add(singlePoint);

                preX = GpsX;
                preY = GpsY;
                preIMEI = imei;
            }
            csvReader.close();
        } catch (IOException e) {
            e.printStackTrace();
        }

        return res;
    }


}
