package compute2;

public class Point {
    public String id;
    public String imei;
    public double x;
    public double y;
    public long time;

    public int clusterSize;

    public Point(String id, String imei, double x, double y, long time) {
        this.id = id;
        this.imei = imei;
        this.x = x;
        this.y = y;
        this.time = time;

    }

    public Point(double x, double y) {
        this.x = x;
        this.y = y;
    }

    public Point(String id, double x, double y, int clusterSize) {
        this.id = id;
        this.x = x;
        this.y = y;
        this.clusterSize = clusterSize;
    }
}
