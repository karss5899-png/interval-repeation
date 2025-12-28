package com.kling.core.fsrs.algorithm;

import java.math.BigDecimal;
import java.math.MathContext;

public final class Decimal implements Comparable<Decimal>{
    private BigDecimal value;

    public Decimal(BigDecimal value) {
        this.value = value;
    }

    public Decimal(double value) {
        this.value = new BigDecimal(value);
    }

    public Decimal(int value) {
        this.value = new BigDecimal(value);
    }

    public double val() {
        return value.doubleValue();
    }

    public Decimal toFixed(int scale) {
        return new Decimal(value.setScale(scale, BigDecimal.ROUND_HALF_UP));
    }

    public Decimal multiply(double multiplier) {
        return multiply(new Decimal(multiplier));
    }

    public Decimal multiply(Decimal multiplier) {
        return new Decimal(value.multiply(multiplier.value, MathContext.DECIMAL128));
    }

    public Decimal divide(double divisor) {
        return divide(new Decimal(divisor));
    }

    public Decimal divide(Decimal divisor) {
        return new Decimal(value.divide(divisor.value, MathContext.DECIMAL128));
    }

    public static Decimal max(Decimal a, Decimal b) {
        return a.compareTo(b) > 0 ? a : b;
    }

    public static Decimal max(Decimal a, int b) {
        Decimal var = new Decimal(b);
        return max(a, var);
    }

    public static Decimal max(double a, double b) {
        Decimal v_a = new Decimal(a);
        Decimal v_b = new Decimal(b);
        return max(v_a, v_b);
    }

    public static Decimal min(Decimal a, Decimal b) {
        return a.compareTo(b) < 0 ? a : b;
    }

    public static Decimal min(Decimal a, int b) {
        Decimal var = new Decimal(b);
        return min(a, var);
    }

    @Override
    public int compareTo(Decimal o) {
        return value.compareTo(o.value);
    }
}
