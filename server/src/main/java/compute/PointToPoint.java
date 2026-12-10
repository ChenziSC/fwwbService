package compute;

public class PointToPoint implements Cloneable {
    public int fromNo;
    public int toNo;

    public double time;
    public double distance;

    public PointToPoint(int fromNo, int toNo, double time, double distance) {
        this.fromNo = fromNo;
        this.toNo = toNo;
        this.time = time;
        this.distance = distance;
    }

    @Override
    public PointToPoint clone() {
        PointToPoint p = null;
        try {
            p = (PointToPoint) super.clone();
        } catch (CloneNotSupportedException e) {
            System.out.println(e.toString());
        }
        return p;
    }
}
