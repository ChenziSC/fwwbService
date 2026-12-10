package compute2;

import java.util.ArrayList;

public class Car {
    public String imei;
    public ArrayList<SingleLine> lines;

    public Car(String imei) {
        this.imei = imei;
        lines = new ArrayList<>();
    }

    public void insertLine(SingleLine sl) {
        lines.add(sl);
    }

    public void setLines(ArrayList<SingleLine> lines) {
        this.lines = lines;
    }

    public void clearLines() {
        lines = new ArrayList<>();
    }

    public int getPointNum() {
        int res = 0;
        for (SingleLine sl : lines) {
            res += sl.line.size();
        }
        return res;
    }
}
