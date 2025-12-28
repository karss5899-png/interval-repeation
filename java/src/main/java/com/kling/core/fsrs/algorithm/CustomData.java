package com.kling.core.fsrs.algorithm;

public class CustomData {
    public DataItem again;
    public DataItem hard;
    public DataItem good;
    public DataItem easy;


    public CustomData() {
        this.again = new DataItem();
        this.hard = new DataItem();
        this.good = new DataItem();
        this.easy = new DataItem();
    }

    public static class DataItem {
        /**
         * 稳定度
         */
        public double s;
        /**
         * 难度
         */
        public double d;

    }
}