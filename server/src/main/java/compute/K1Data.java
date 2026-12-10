package compute;

class K1Data {
    public int index;
    public int appearNum;
    public int appearNum2;
    public double dis;
    public double dis2;

    public K1Data(int index) {
        this.index = index;
    }

    public K1Data(int index, int appearNum, double dis) {
        this.index = index;
        this.appearNum = appearNum;
        this.dis = dis;
    }

    public K1Data(int index, int appearNum, int appearNum2, double dis, double dis2) {
        this.index = index;
        this.appearNum = appearNum;
        this.appearNum2 = appearNum2;
        this.dis = dis;
        this.dis2 = dis2;
    }
}