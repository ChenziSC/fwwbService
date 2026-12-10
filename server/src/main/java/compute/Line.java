package compute;

public class Line {
    public String fromNo;
    public String toNo;

    public double time;
    public double distance;

    public Line(String fromNo, String toNo, double time, double distance) {
        this.fromNo = fromNo;
        this.toNo = toNo;
        this.time = time;
        this.distance = distance;
    }
}
