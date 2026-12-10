package compute2;

import java.util.ArrayList;

public class SingleLine {
    public String imei;
    public Point startPoint;
    public Point endPoint;
    public ArrayList<Point> line;

    public int clusterId = -1;
    ArrayList<Integer> cluster;

    /*
        unclassified:未定义
        noise:不是核心点，开始可能为边界线，最后只可能是噪声线
        classified:有簇
    */
    public String type = "unclassified";

    public SingleLine(String imei) {
        this.imei = imei;
        this.line = new ArrayList<>();
        this.cluster = new ArrayList<>();
    }

    public void insertPoint(Point p) {
        line.add(p);
        if (line.size() == 1) {
            startPoint = p;
            endPoint = p;
        } else {
            endPoint = p;
        }
    }

    public void setClusterId(int clusterId) {
        this.clusterId = clusterId;
    }

    public void setType(String type) {
        this.type = type;
    }

    public void addCluster(ArrayList<Integer> lineIndexes) {
        this.cluster.addAll(lineIndexes);
    }

    public void addCluster(int lineIndex) {
        this.cluster.add(lineIndex);
    }
}
