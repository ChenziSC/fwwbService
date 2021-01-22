package compute;

import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import org.dom4j.*;

import java.io.*;
import java.math.BigDecimal;
import java.nio.ByteBuffer;
import java.nio.channels.FileChannel;
import java.text.DecimalFormat;
import java.util.List;

public class ChargeData {
    public static void main(String[] args) {
        ChargeData cd = new ChargeData();

        String vrpName = "uchoa-et-al-2014";


//        String vrpName = "li-et-al-2005";
//        String vrpName = "golden-et-al-1998-set-1";
//        String vrpName = "christofides-et-al-1979-cmt";

        String path = "C:\\Users\\zhichen\\Desktop\\小论文\\外文用例\\" + vrpName;
        File file = new File(path);
        File[] files = file.listFiles();

        File dir = new File(path + "\\txtData");
        if (!dir.exists()) {// 判断目录是否存在
            dir.mkdir();
        }

        for (int i = 0; i < files.length; i++) {
            System.out.println("目前数据处理进行到 i=" + i);
            if (!files[i].isDirectory()) {
                cd.chargeXml(path + "\\" + files[i].getName(), path + "\\txtData");
            }
        }


        System.out.println("数据处理完毕！");
    }


    void chargeXml(String inputUrl, String outputUrl) {
        BufferedWriter bwCenter = null;
        BufferedWriter bwOrder = null;
        BufferedWriter bwCu2Cu = null;

        try {
            String xmlStr = readFile(inputUrl);
            Document doc = DocumentHelper.parseText(xmlStr);
            JSONObject json = new JSONObject();
            dom4j2Json(doc.getRootElement(), json);
//            System.out.println("xml2Json:" + json.toJSONString());

            String dataSetName = json.getJSONObject("info").getString("name");
            double capacity = json.getJSONObject("fleet").getJSONObject("vehicle_profile")
                    .getDouble("capacity");
            JSONArray positionArr = json.getJSONObject("network").getJSONObject("nodes")
                    .getJSONArray("node");
            int pointNum = positionArr.size();
            JSONArray requestArr = json.getJSONObject("requests").getJSONArray("request");
            //----------------------------------------------------------------------------------------
            File dir = new File(outputUrl + "\\" + dataSetName);
            if (!dir.exists()) {// 判断目录是否存在
                dir.mkdir();
            }
            //----------------------------------------------------------------------------------------
            File fileCenter = new File(outputUrl + "\\" + dataSetName, "center.txt");
            if (!fileCenter.exists()) {
                fileCenter.createNewFile();
            }
            bwCenter = new BufferedWriter(new FileWriter(fileCenter.getPath(), false));
            bwCenter.write("DEPARTSID,SMX,SMY,capacity");

            BigDecimal bCenX = new BigDecimal(positionArr.getJSONObject(0).getDouble("cx") * 0.0001);
            double cenX = bCenX.setScale(6, BigDecimal.ROUND_HALF_UP).doubleValue();
            BigDecimal bCenY = new BigDecimal(positionArr.getJSONObject(0).getDouble("cy") * 0.0001);
            double cenY = bCenY.setScale(6, BigDecimal.ROUND_HALF_UP).doubleValue();

            bwCenter.write("\n" + positionArr.getJSONObject(0).getString("@id")
                    + "," + cenX
                    + "," + cenY
                    + "," + capacity);
            //----------------------------------------------------------------------------------------
            File fileOrder = new File(outputUrl + "\\" + dataSetName, "order.txt");
            if (!fileOrder.exists()) {
                fileOrder.createNewFile();
            }
            bwOrder = new BufferedWriter(new FileWriter(fileOrder.getPath(), false));
            bwOrder.write("ORDERSID,CUSTOMERSID,TOTALDEFQTY,WAITTIME,SMX,SMY");
            for (int i = 0; i < requestArr.size(); i++) {
                double waitTime = 0;
                JSONObject vehicle = json.getJSONObject("fleet").getJSONObject("vehicle_profile");
                if (vehicle.containsKey("service_time")) {
                    waitTime = vehicle.getDouble("service_time") / 60;
                }
                BigDecimal b = new BigDecimal(waitTime);
                waitTime = b.setScale(4, BigDecimal.ROUND_DOWN).doubleValue();

                BigDecimal bX = new BigDecimal(positionArr.getJSONObject(i + 1).getDouble("cx") * 0.0001);
                double x = bX.setScale(6, BigDecimal.ROUND_HALF_UP).doubleValue();
                BigDecimal bY = new BigDecimal(positionArr.getJSONObject(i + 1).getDouble("cy") * 0.0001);
                double y = bY.setScale(6, BigDecimal.ROUND_HALF_UP).doubleValue();

                bwOrder.write("\norder" + requestArr.getJSONObject(i).getString("@node")
                        + "," + requestArr.getJSONObject(i).getString("@node")
                        + "," + requestArr.getJSONObject(i).getDouble("quantity")
                        + "," + waitTime
                        + "," + x
                        + "," + y);
            }
            //----------------------------------------------------------------------------------------
            File fileCu2Cu = new File(outputUrl + "\\" + dataSetName, "Cu2Cu.txt");
            if (!fileCu2Cu.exists()) {
                fileCu2Cu.createNewFile();
            }
            bwCu2Cu = new BufferedWriter(new FileWriter(fileCu2Cu.getPath(), false));
            bwCu2Cu.write("customerIdStart,customerIdEnd,time,distance");
            for (int i = 0; i < pointNum; i++) {
                for (int j = 0; j < pointNum; j++) {
                    if (i == j) continue;

                    String customerIdStart = positionArr.getJSONObject(i).getString("@id");
                    String customerIdEnd = positionArr.getJSONObject(j).getString("@id");
                    double distance = getDistance(positionArr.getJSONObject(i).getDouble("cx"),
                            positionArr.getJSONObject(i).getDouble("cy"),
                            positionArr.getJSONObject(j).getDouble("cx"),
                            positionArr.getJSONObject(j).getDouble("cy"));
                    BigDecimal b = new BigDecimal(distance);
                    distance = b.setScale(4, BigDecimal.ROUND_DOWN).doubleValue();
                    double time = distance;

                    bwCu2Cu.write("\n" + customerIdStart
                            + "," + customerIdEnd
                            + "," + time
                            + "," + distance);
                }
            }
            //----------------------------------------------------------------------------------------


        } catch (IOException e) {
            e.printStackTrace();
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            try {
                if (bwCenter != null) {
                    bwCenter.flush();
                    bwCenter.close();
                }
                if (bwOrder != null) {
                    bwOrder.flush();
                    bwOrder.close();
                }
                if (bwCu2Cu != null) {
                    bwCu2Cu.flush();
                    bwCu2Cu.close();
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }

    double getDistance(double x1, double y1, double x2, double y2) {
        return Math.sqrt(Math.pow(x1 - x2, 2) + Math.pow(y1 - y2, 2));
    }

    public static String readFile(String path) throws Exception {
        File file = new File(path);
        FileInputStream fis = new FileInputStream(file);
        FileChannel fc = fis.getChannel();
        ByteBuffer bb = ByteBuffer.allocate(new Long(file.length()).intValue());
        //fc向buffer中读入数据
        fc.read(bb);
        bb.flip();
        String str = new String(bb.array(), "UTF8");
        fc.close();
        fis.close();
        return str;

    }

    /**
     * xml转json
     *
     * @param xmlStr
     * @return
     * @throws DocumentException
     */
    public static JSONObject xml2Json(String xmlStr) throws DocumentException {
        Document doc = DocumentHelper.parseText(xmlStr);
        JSONObject json = new JSONObject();
        dom4j2Json(doc.getRootElement(), json);
        return json;
    }

    /**
     * xml转json
     *
     * @param element
     * @param json
     */
    public static void dom4j2Json(Element element, JSONObject json) {
        //如果是属性
        for (Object o : element.attributes()) {
            Attribute attr = (Attribute) o;
            if (!isEmpty(attr.getValue())) {
                json.put("@" + attr.getName(), attr.getValue());
            }
        }
        List<Element> chdEl = element.elements();
        if (chdEl.isEmpty() && !isEmpty(element.getText())) {//如果没有子元素,只有一个值
            json.put(element.getName(), element.getText());
        }

        for (Element e : chdEl) {//有子元素
            if (!e.elements().isEmpty()) {//子元素也有子元素
                JSONObject chdjson = new JSONObject();
                dom4j2Json(e, chdjson);
                Object o = json.get(e.getName());
                if (o != null) {
                    JSONArray jsona = null;
                    if (o instanceof JSONObject) {//如果此元素已存在,则转为jsonArray
                        JSONObject jsono = (JSONObject) o;
                        json.remove(e.getName());
                        jsona = new JSONArray();
                        jsona.add(jsono);
                        jsona.add(chdjson);
                    }
                    if (o instanceof JSONArray) {
                        jsona = (JSONArray) o;
                        jsona.add(chdjson);
                    }
                    json.put(e.getName(), jsona);
                } else {
                    if (!chdjson.isEmpty()) {
                        json.put(e.getName(), chdjson);
                    }
                }


            } else {//子元素没有子元素
                for (Object o : element.attributes()) {
                    Attribute attr = (Attribute) o;
                    if (!isEmpty(attr.getValue())) {
                        json.put("@" + attr.getName(), attr.getValue());
                    }
                }
                if (!e.getText().isEmpty()) {
                    json.put(e.getName(), e.getText());
                }
            }
        }
    }

    public static boolean isEmpty(String str) {

        if (str == null || str.trim().isEmpty() || "null".equals(str)) {
            return true;
        }
        return false;
    }
}
