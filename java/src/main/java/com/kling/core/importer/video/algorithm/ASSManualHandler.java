package com.kling.core.importer.video.algorithm;

import com.kling.common.pojo.DialogueSegment;
import com.kling.common.pojo.SubtitleLine;
import com.kling.common.utils.ASSUtils;
import com.kling.common.utils.IOUtils;
import lombok.extern.slf4j.Slf4j;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

import static com.kling.core.importer.video.algorithm.Percent.highKeep;
import static com.kling.core.importer.video.algorithm.Percent.highUse;

@Slf4j
public class ASSManualHandler {

    /**
     * 分割段落
     *
     * @param filePath ASS 文件路径
     * @return 包含间隔时间信息的字幕列表
     */
    public static List<DialogueSegment> splitDialogues(String filePath, long dialogueGap, long maxDuration) {
        List<DialogueSegment> dialogueSegments = ASSUtils.extractDialogues(filePath, dialogueGap);
        return splitDialogues(dialogueSegments, maxDuration);
    }


    public static List<DialogueSegment> splitDialogues(List<DialogueSegment> segmentList, long maxDuration) {
        List<DialogueSegment> result = new ArrayList<>();
        for (DialogueSegment seg : segmentList) {
            if (seg.duration < maxDuration) {
                result.add(seg);
                continue;
            }
            List<SubtitleLine> subTitleList = seg.getOriginalLines();
            //找到句子內部最大间隔作为分割间隔，这样台词只会分为两段。
            long maxedGap = ASSUtils.maxGapToNext(subTitleList);
            List<DialogueSegment> dialogueList = ASSUtils.extractDialogues(subTitleList, maxedGap);
            List<DialogueSegment> dialogueSegments = splitDialogues(dialogueList, maxDuration);
            result.addAll(dialogueSegments);
        }
        return result;
    }

    public static Percent calculateParam(String filePath, long dialogueGap, long maxDuration, long minDuration) {
        List<DialogueSegment> dialogueSegmentList = splitDialogues(filePath, dialogueGap, maxDuration);
        List<DialogueSegment> keep = new ArrayList<>();
        List<DialogueSegment> lose = new ArrayList<>();
        for (DialogueSegment seg : dialogueSegmentList) {
            if (seg.duration < minDuration) {
                lose.add(seg);
                continue;
            }
            keep.add(seg);
        }
        Percent percent = new Percent(dialogueGap, maxDuration, minDuration);
        percent.keep = keep;
        percent.lose = lose;
        percent.loseCountPercent = lose.size() / (dialogueSegmentList.size() * 1.00);
        percent.loseTimePercent = lose.stream().mapToDouble(l -> l.duration).sum() /
                dialogueSegmentList.stream().mapToDouble(l -> l.duration).sum();
        return percent;
    }

    public static Percent bestParam(String filePath, int strategy) {
        ArrayList<Percent> percents = new ArrayList<>();
        for (int d = 1000; d <= 3000; d += 500) {
            for (int a = 10000; a <= 20000; a += 1000) {
                for (int i = 3000; i < 5000; i += 500) {
                    Percent percent = calculateParam(filePath, d, a, i);
                    percents.add(percent);
                }
            }
        }

        List<Percent> list = percents.stream().filter(p -> p.loseTimePercent < 0.2)
                .sorted(strategy == 1 ? highUse : highKeep).collect(Collectors.toList());
        String str = list.stream().map(Object::toString).collect(Collectors.joining("\n", "", ""));
        IOUtils.strToFile(str, filePath + ".log");
        return list.stream().findFirst().orElse(null);
    }

    public static void main(String[] args) {
        String filePath = "D:\\interval-repetition\\间隔重复\\java\\src\\main\\resources\\a.ass";

        System.out.println(bestParam(filePath, 1));
    }
}