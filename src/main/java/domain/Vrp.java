package domain;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

public class Vrp {
    String baseSrc;//用例名

    String constraintType;
    double limitTime;//工作时间
    double limitDistance;//行驶距离
    double balancePlan;// 能接受的最大平衡差距
    double twiceLoadingTime = 0;//二次装载时间

    boolean spfa;//是否spfa算法

    boolean twiceStep;//是否考虑二次配送计算
    boolean balanceStep;//是否考虑平衡计算

    List<carType> carArr;//车型数组

    public Vrp() {
    }

    public void sortCarArr() {
        Collections.sort(this.carArr, new Comparator<carType>() {
            @Override
            public int compare(carType c1, carType c2) {
                if (c1.limitWeight > c2.limitWeight) {
                    return 1;
                } else if (c1.limitWeight < c2.limitWeight) {
                    return -1;
                } else {
                    return 0;
                }
            }
        });
    }

    public String getBaseSrc() {
        return baseSrc;
    }

    public void setBaseSrc(String baseSrc) {
        this.baseSrc = baseSrc;
    }

    public String getConstraintType() {
        return constraintType;
    }

    public void setConstraintType(String constraintType) {
        this.constraintType = constraintType;
    }

    public double getLimitTime() {
        return limitTime;
    }

    public void setLimitTime(double limitTime) {
        this.limitTime = limitTime;
    }

    public double getLimitDistance() {
        return limitDistance;
    }

    public void setLimitDistance(double limitDistance) {
        this.limitDistance = limitDistance;
    }

    public double getBalancePlan() {
        return balancePlan;
    }

    public void setBalancePlan(double balancePlan) {
        this.balancePlan = balancePlan;
    }

    public double getTwiceLoadingTime() {
        return twiceLoadingTime;
    }

    public void setTwiceLoadingTime(double twiceLoadingTime) {
        this.twiceLoadingTime = twiceLoadingTime;
    }

    public boolean isSpfa() {
        return spfa;
    }

    public void setSpfa(boolean spfa) {
        this.spfa = spfa;
    }

    public boolean isTwiceStep() {
        return twiceStep;
    }

    public void setTwiceStep(boolean twiceStep) {
        this.twiceStep = twiceStep;
    }

    public boolean isBalanceStep() {
        return balanceStep;
    }

    public void setBalanceStep(boolean balanceStep) {
        this.balanceStep = balanceStep;
    }

    public List<carType> getCarArr() {
        return carArr;
    }

    public void setCarArr(List<carType> carArr) {
        this.carArr = carArr;
    }
}
