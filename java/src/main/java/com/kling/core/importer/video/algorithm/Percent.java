package com.kling.core.importer.video.algorithm;

import com.alibaba.fastjson2.JSON;
import com.kling.common.pojo.DialogueSegment;
import lombok.Getter;

import java.util.Comparator;
import java.util.List;

@Getter
public class Percent {
    long dialogueGap, maxDuration, minDuration;
    Double loseCountPercent;
    Double loseTimePercent;
    List<DialogueSegment> keep;
    List<DialogueSegment> lose;

    @Override
    public String toString() {
        return String.format("loseTimePercent=%s, maxDuration=%s,minDuration=%s,dialogueGap=%s,loseCountPercent=%s,",
                loseTimePercent, maxDuration, minDuration, dialogueGap, loseCountPercent);
    }

    public String toStringJson() {
        return JSON.toJSONString(this);
    }

    public Percent(long dialogueGap, long maxDuration, long minDuration) {
        this.dialogueGap = dialogueGap;
        this.maxDuration = maxDuration;
        this.minDuration = minDuration;
    }

    public final static Comparator<Percent> highUse = (p1, p2) -> {
        int c2 = Long.compare(p1.maxDuration, p2.maxDuration);
        if (c2 != 0) return c2;
        int c1 = Long.compare(p1.minDuration, p2.minDuration);
        if (c1 != 0) return -c1;
        return c1;
    };

    public final static Comparator<Percent> highKeep = (p1, p2) -> {
        int c3 = Double.compare(p1.loseTimePercent, p2.loseTimePercent);
        if (c3 != 0) return c3;
        int c2 = Long.compare(p1.maxDuration, p2.maxDuration);
        if (c2 != 0) return c2;
        int c1 = Long.compare(p1.minDuration, p2.minDuration);
        if (c1 != 0) return -c1;
        return c1;
    };

}