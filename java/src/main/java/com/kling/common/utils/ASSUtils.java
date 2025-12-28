package com.kling.common.utils;

import com.kling.common.pojo.DialogueSegment;
import com.kling.common.pojo.SegmentDefine;
import com.kling.common.pojo.SubtitleLine;
import lombok.extern.slf4j.Slf4j;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Pattern;

@Slf4j
public class ASSUtils {

    public static long maxGapToNext(List<SubtitleLine> list) {
        if (list == null || list.isEmpty()) {
            return -1L;
        }
        long max = -1L;
        for (int i = 0; i < list.size() - 1; i++) {
            max = Math.max(list.get(i).gapToNext, max);
        }
        return max;
    }

    public static List<SubtitleLine> parseAss(String filePath) {
        List<SubtitleLine> lines = new ArrayList<>();
        Map<String, Integer> formatMap = new HashMap<>();
        boolean inEvents = false;

        try (BufferedReader br = new BufferedReader(new FileReader(filePath))) {
            String line;
            while ((line = br.readLine()) != null) {
                line = line.trim();

                // 1. 定位 [Events] 区域
                if (line.equalsIgnoreCase("[Events]")) {
                    inEvents = true;
                    continue;
                }

                if (!inEvents || line.isEmpty()) continue;

                // 2. 解析 Format 行 (确定字段顺序)
                if (line.startsWith("Format:")) {
                    String[] formats = line.substring(7).split(",");
                    for (int i = 0; i < formats.length; i++) {
                        formatMap.put(formats[i].trim().toLowerCase(), i);
                    }
                    continue;
                }

                // 3. 解析 Dialogue 行
                if (line.startsWith("Dialogue:")) {
                    // 限制split次数，防止Text内容里有逗号被错误切分
                    // Format部分的字段数量即为我们需要切分的数量
                    // Text是最后一个字段，包含所有剩余内容
                    int formatCount = formatMap.size();
                    if (formatCount == 0) continue; // 没找到Format定义，跳过

                    String content = line.substring(9).trim(); // 去掉 "Dialogue:"
                    String[] parts = content.split(",", formatCount);

                    if (parts.length >= formatCount) {
                        SubtitleLine sub = new SubtitleLine();
                        // 根据Format的索引动态获取值
                        sub.start = parts[formatMap.getOrDefault("start", 1)];
                        sub.end = parts[formatMap.getOrDefault("end", 2)];
                        sub.style = parts[formatMap.getOrDefault("style", 3)];
                        sub.text = parts[formatMap.getOrDefault("text", formatCount - 1)]; // 最后一个通常是Text

                        // 清理字幕文本中的ASS特效代码 (如 {\blur1} )
                        sub.text = sub.text.replaceAll("\\{.*?\\}", "");

                        // 分割中英文
                        // 常见的分隔符是 \N (ASS换行)
                        String[] splitTexts = sub.text.split("\\\\N");
                        StringBuilder cnBuilder = new StringBuilder();
                        StringBuilder enBuilder = new StringBuilder();

                        if (splitTexts.length > 0) {
                            for (String s : splitTexts) {
                                String sTrimmed = s.trim();
                                if (sTrimmed.isEmpty()) continue;

                                if (containsChinese(sTrimmed)) {
                                    // 优化：如果汉语句子结尾没有'。'加上'。'
                                    // 防止重复标点，如果已有 。！？则不加
                                    if (!sTrimmed.endsWith("。") && !sTrimmed.endsWith("！") && !sTrimmed.endsWith("？")) {
                                        sTrimmed += "。";
                                    }

                                    if (cnBuilder.length() > 0) cnBuilder.append(" ");
                                    cnBuilder.append(sTrimmed);
                                } else {
                                    if (enBuilder.length() > 0) enBuilder.append(" ");
                                    enBuilder.append(sTrimmed);
                                }
                            }
                        }

                        sub.chineseText = cnBuilder.toString();
                        sub.englishText = enBuilder.toString();

                        lines.add(sub);
                    }
                }
            }
        } catch (Exception e) {
            log.error("解析失败", e);
        }

        // 计算每行字幕距离下一行的间隔时间
        for (int i = 0; i < lines.size() - 1; i++) {
            SubtitleLine current = lines.get(i);
            SubtitleLine next = lines.get(i + 1);

            long currentEndTime = SegmentDefine.parseAssTime(current.end);
            long nextStartTime = SegmentDefine.parseAssTime(next.start);

            // 间隔 = 下一句开始 - 当前句结束
            current.gapToNext = nextStartTime - currentEndTime;
        }
        // 最后一行间隔设为0
        if (!lines.isEmpty()) {
            lines.get(lines.size() - 1).gapToNext = 0L;
        }

        return lines;
    }


    private static void utf116ToUtf8(String path) {
        // 核心：读取时指定源文件编码为 UTF-16，写入时自动使用 UTF-8
        try {
            Files.write(Paths.get(path), Files.readAllLines(Paths.get(path), StandardCharsets.UTF_16));
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }


    private static boolean containsChinese(String s) {
        if (s == null) return false;
        // 匹配常见的CJK字符范围
        return Pattern.compile("[\\u4e00-\\u9fa5]").matcher(s).find();
    }


    public static List<DialogueSegment> extractDialogues(String assFilePath) {
        // 1. 获取所有字幕行
        return extractDialogues(assFilePath, 3000);
    }

    public static List<DialogueSegment> extractDialogues(String assFilePath, long dialogueGap) {
        // 1. 获取所有字幕行
        List<SubtitleLine> allLines = parseAss(assFilePath);
        return extractDialogues(allLines, dialogueGap);
    }

    /**
     * 提取并合并字幕对话
     * 规则：
     * 1. 只保留 Style 为 *Default 的字幕（去除字幕组信息等）
     * 2. 两个字幕间隔小于 2s 则视为同一段对话进行合并
     *
     * @return 合并后的对话段落列表
     */
    public static List<DialogueSegment> extractDialogues(List<SubtitleLine> allLines, long dialogueGap) {
        List<SubtitleLine> filteredLines = new ArrayList<>();

        // 2. 过滤：只保留 Style 等于 *Default 的内容
        for (SubtitleLine line : allLines) {
            // 严格匹配 *Default，或者为了容错包含 Default
            if (line.style != null && (line.style.equals("*Default") || line.style.equals("Default"))) {
                filteredLines.add(line);
            }
        }

        if (filteredLines.isEmpty()) {
            return new ArrayList<>();
        }

        // 3. 合并逻辑
        List<DialogueSegment> segments = new ArrayList<>();

        // 初始化第一段
        DialogueSegment currentSegment = new DialogueSegment(filteredLines.get(0));
        long currentEndTimeMs = SegmentDefine.parseAssTime(currentSegment.getEnd());

        for (int i = 1; i < filteredLines.size(); i++) {
            SubtitleLine nextLine = filteredLines.get(i);
            long nextStartTimeMs = SegmentDefine.parseAssTime(nextLine.start);
            long nextEndTimeMs = SegmentDefine.parseAssTime(nextLine.end);

            // 计算间隔 (下一条开始 - 上一条结束)
            long gap = nextStartTimeMs - currentEndTimeMs;

            if (gap < dialogueGap) { // 小于 splitGap 毫秒
                // 合并到当前段
                currentSegment.merge(nextLine);
                // 更新当前段的结束时间判定基准
                currentEndTimeMs = nextEndTimeMs;
            } else {
                // 间隔大于等于 dialogueGap seconds，当前段结束，归档
                segments.add(currentSegment);

                // 开启新的一段
                currentSegment = new DialogueSegment(nextLine);
                currentEndTimeMs = nextEndTimeMs;
            }
        }

        // 添加最后一段
        segments.add(currentSegment);

        return segments;
    }


    public static void main(String[] args) {
        // 简单的测试入口 (实际使用时通常由外部调用)
        // 假设 IOUtils 可用，用于获取测试文件路径
        String path = "D:\\interval-repetition\\间隔重复\\java\\src\\main\\resources\\a.ass";

        List<SubtitleLine> subtitleLines = ASSUtils.parseAss(path);

        List<DialogueSegment> dialogueSegments = ASSUtils.extractDialogues(path);
        dialogueSegments.forEach(System.out::println);
    }
}
