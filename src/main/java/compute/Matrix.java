package compute;

import java.util.HashMap;
import java.util.HashSet;
import java.util.List;

public class Matrix implements Cloneable {
    public HashSet<Integer> existLineNO = new HashSet<>();//有效路线编号

    public HashMap<Integer, List<Integer>> matrix;//一次配送路线（Integer：线路编号；List<Integer>：路线列表）
    public HashMap<Integer, Double> timeMap;//一次配送路线所花时间
    public HashMap<Integer, Double> distanceMap;//一次配送行驶路程
    public HashMap<Integer, Double> weightMap;//一次配送货物量
    public HashMap<Integer, Double> centerDisMap;//一次配送 路线中心点与配送中心的距离
    public HashMap<Integer, Double[]> centerGPSMap;//一次配送 路线中心点的坐标信息（数组下标0：经度，下标1：纬度）

    public HashMap<Integer, List<Integer>> matrixTwice;//同上，不同点只是这是二次配送的
    public HashMap<Integer, Double> timeMapTwice;//
    public HashMap<Integer, Double> distanceTwice;//
    public HashMap<Integer, Double> weightMapTwice;//
    public HashMap<Integer, Double> centerDisMapTwice;//
    public HashMap<Integer, Double[]> centerGPSMapTwice;//

    public HashMap<Integer, Integer> chooseCar;//不同路线所选车辆编号

    public HashMap<Integer, Integer> customerLineNO;//记录客户所属的路线编号

    public double costAll;//成本之和
    public double timeAll;//时间之和
    public double distanceAll;//距离之和
    public double balance;//平衡结果
    public int carNum;//车辆数（路线数）
    public double utilization;//装载利用率

    public Matrix() {
        matrix = new HashMap<>();
        matrixTwice = new HashMap<>();
        existLineNO = new HashSet<>();
        chooseCar = new HashMap<>();
    }

    @Override
    public Matrix clone() {
        Matrix m = null;
        try {
            m = (Matrix) super.clone();
        } catch (CloneNotSupportedException e) {
            System.out.println(e.toString());
        }

        m.existLineNO = (HashSet<Integer>) existLineNO.clone();

        m.matrix = (HashMap<Integer, List<Integer>>) matrix.clone();
        m.timeMap = (HashMap<Integer, Double>) timeMap.clone();
        m.distanceMap = (HashMap<Integer, Double>) distanceMap.clone();
        m.weightMap = (HashMap<Integer, Double>) weightMap.clone();
        m.centerDisMap = (HashMap<Integer, Double>) centerDisMap.clone();
        m.centerGPSMap = (HashMap<Integer, Double[]>) centerGPSMap.clone();

        m.matrixTwice = (HashMap<Integer, List<Integer>>) matrixTwice.clone();
        m.timeMapTwice = (HashMap<Integer, Double>) timeMapTwice.clone();
        m.distanceTwice = (HashMap<Integer, Double>) distanceTwice.clone();
        m.weightMapTwice = (HashMap<Integer, Double>) weightMapTwice.clone();
        m.centerDisMapTwice = (HashMap<Integer, Double>) centerDisMapTwice.clone();
        m.centerGPSMapTwice = (HashMap<Integer, Double[]>) centerGPSMapTwice.clone();

        m.chooseCar = (HashMap<Integer, Integer>) chooseCar.clone();

        m.customerLineNO = (HashMap<Integer, Integer>) customerLineNO.clone();
        return m;
    }
}