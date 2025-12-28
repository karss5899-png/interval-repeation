package com.kling.common.pojo;

public interface SegmentDefine {

    String getStart();

    String getEnd();

    /**
     * 解析 ASS 时间戳格式为毫秒
     * 格式示例: 0:00:03.12 (H:mm:ss.SS)
     * SS 是厘秒 (10ms)
     */
    static long parseAssTime(String timeStr) {
        try {
            String[] parts = timeStr.trim().split(":");
            if (parts.length != 3) return 0;

            long h = Long.parseLong(parts[0]);
            long m = Long.parseLong(parts[1]);

            String[] secondsParts = parts[2].split("\\.");
            long s = Long.parseLong(secondsParts[0]);
            long ms = 0;
            if (secondsParts.length > 1) {
                // ASS 的小数位通常是 2 位，表示 10ms 单位
                // 例如 .12 -> 120ms
                String msPart = secondsParts[1];
                if (msPart.length() == 1) msPart += "0";
                if (msPart.length() > 2) msPart = msPart.substring(0, 2); // 截断多余的
                ms = Long.parseLong(msPart) * 10;
            }

            return (h * 3600 + m * 60 + s) * 1000 + ms;
        } catch (Exception e) {
            e.printStackTrace();
            return 0;
        }
    }

}
