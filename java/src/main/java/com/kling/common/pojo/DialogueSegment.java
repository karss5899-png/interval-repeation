package com.kling.common.pojo;

import com.alibaba.fastjson2.JSON;
import lombok.Data;

import java.util.ArrayList;
import java.util.List;

@Data
public class DialogueSegment implements SegmentDefine {
    public String start;
    public String end;
    public long duration;
    public String text;
    public String chineseText;
    public String englishText;

    private List<SubtitleLine> originalLines = new ArrayList<>();

    public DialogueSegment(SubtitleLine line) {
        this.start = line.start;
        this.end = line.end;
        this.text = line.text;
        this.chineseText = line.chineseText;
        this.englishText = line.englishText;
        this.originalLines.add(line);
        calculateDuration();
    }

    public void merge(SubtitleLine nextLine) {
        this.end = nextLine.end;
        // 简单空格拼接，根据需求可调整
        this.text = this.text + " " + nextLine.text;

        // 合并中文
        if (nextLine.chineseText != null && !nextLine.chineseText.isEmpty()) {
            if (this.chineseText == null || this.chineseText.isEmpty()) {
                this.chineseText = nextLine.chineseText;
            } else {
                this.chineseText = this.chineseText + " " + nextLine.chineseText;
            }
        }

        // 合并英文
        if (nextLine.englishText != null && !nextLine.englishText.isEmpty()) {
            if (this.englishText == null || this.englishText.isEmpty()) {
                this.englishText = nextLine.englishText;
            } else {
                this.englishText = this.englishText + " " + nextLine.englishText;
            }
        }

        this.originalLines.add(nextLine);
        calculateDuration();
    }

    private void calculateDuration() {
        this.duration = SegmentDefine.parseAssTime(this.end) -  SegmentDefine.parseAssTime(this.start);
    }

    @Override
    public String toString() {
        return String.format("start=%s,end=%s,duration=%s,text=%s,", start, end, duration, englishText);
    }

    public String toStringOL() {
        return JSON.toJSONString(this.originalLines);
    }
}