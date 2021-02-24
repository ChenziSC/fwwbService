package domain;

public class Cluster {
    String baseSrc;//用例名

    long timeDiffLine;//区分一辆车不同路径的时间阈值，单位输入为分钟，DBSCAN会换算
    double mdlDiffVal;//MDL par与no_par差值阈值,越大分的段越少

    double eps;//聚类时的局部密度范围阈值
    int minLinesCluster;//dbScan相关

    int minLinesRepresentative;//在计算簇内代表轨迹时的相较最小值

    public Cluster() {
    }

    public Cluster(String baseSrc, long timeDiffLine, double mdlDiffVal, double eps, int minLinesCluster, int minLinesRepresentative) {
        this.baseSrc = baseSrc;
        this.timeDiffLine = timeDiffLine;
        this.mdlDiffVal = mdlDiffVal;
        this.eps = eps;
        this.minLinesCluster = minLinesCluster;
        this.minLinesRepresentative = minLinesRepresentative;
    }

    public String getBaseSrc() {
        return baseSrc;
    }

    public void setBaseSrc(String baseSrc) {
        this.baseSrc = baseSrc;
    }

    public long getTimeDiffLine() {
        return timeDiffLine;
    }

    public void setTimeDiffLine(long timeDiffLine) {
        this.timeDiffLine = timeDiffLine;
    }

    public double getMdlDiffVal() {
        return mdlDiffVal;
    }

    public void setMdlDiffVal(double mdlDiffVal) {
        this.mdlDiffVal = mdlDiffVal;
    }

    public double getEps() {
        return eps;
    }

    public void setEps(double eps) {
        this.eps = eps;
    }

    public int getMinLinesCluster() {
        return minLinesCluster;
    }

    public void setMinLinesCluster(int minLinesCluster) {
        this.minLinesCluster = minLinesCluster;
    }

    public int getMinLinesRepresentative() {
        return minLinesRepresentative;
    }

    public void setMinLinesRepresentative(int minLinesRepresentative) {
        this.minLinesRepresentative = minLinesRepresentative;
    }
}
