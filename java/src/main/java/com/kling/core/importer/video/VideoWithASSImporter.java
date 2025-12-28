package com.kling.core.importer.video;

import com.kling.common.pojo.DialogueSegment;
import com.kling.common.pojo.SegmentDefine;
import com.kling.common.utils.IOUtils;
import com.kling.common.utils.VideoUtils;
import com.kling.config.ThreadPoolConfig;
import com.kling.core.importer.video.algorithm.ASSManualHandler;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.io.FileUtils;

import java.io.File;
import java.io.IOException;
import java.io.PrintWriter;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutorService;

@Slf4j
public class VideoWithASSImporter {

    public static void main(String[] args) {
        String path = "D:\\BaiduSyncdisk\\Video\\Eglish\\";
        process(path + "a.mp4",
                path + "a.ass",
                path + "a"
        );
    }

    /**
     * 根据 ASS 字幕提取对话段落，并批量裁剪视频
     * 自动去除原始字幕
     */
    public static void process(String videoPath, String assPath, String outputDir) {
        // 1. 确保输出目录存在
        File dir = new File(outputDir);
        if (!dir.exists()) {
            dir.mkdirs();
        }
        String cleanVideoPath = getVideoPath(videoPath, outputDir);
        if (cleanVideoPath == null) return;

        // 使用清理后的视频作为后续剪辑的源
        try {
            // 3. 提取对话段落
            log.info("开始提取对话段落: {}", assPath);
            List<DialogueSegment> segments = ASSManualHandler.bestParam(assPath, 1).getKeep();
            log.info("共提取到 {} 段对话", segments.size());

            // 4. 遍历裁剪 (使用线程池并行处理)
            ExecutorService executor = ThreadPoolConfig.getManulThreadPool();
            log.info("使用配置线程池进行并行导出");

            List<Callable<Void>> tasks = new ArrayList<>();

            for (int i = 0; i < segments.size(); i++) {
                int finalI = i;
                tasks.add(() -> {
                    try {
                        SegmentDefine segment = segments.get(finalI);

                        // 构造输出文件名
                        String outputCleanName = String.format("part_%03d_clean.mp4", finalI + 1);
                        String outputCleanPath = new File(dir, outputCleanName).getAbsolutePath();

                        String outputSubName = String.format("part_%03d_sub.mp4", finalI + 1);
                        String outputSubPath = new File(dir, outputSubName).getAbsolutePath();

                        log.info("正在处理第 {}/{} 段对话 ({} - {})", finalI + 1, segments.size(), segment.getStart(), segment.getEnd());

                        // 1. 导出无字幕版本
                        boolean successClean = VideoUtils.clipAndCompressVideo(
                                cleanVideoPath, // 使用无字幕的源
                                outputCleanPath,
                                segment.getStart(),
                                segment.getEnd()
                        );

                        if (!successClean) {
                            log.error("片段(无字幕) {} 处理失败", outputCleanPath);
                        }

                        // 2. 导出有字幕版本
                        // 计算秒数偏移量
                        long startMs = SegmentDefine.parseAssTime(segment.getStart());
                        double startSec = startMs / 1000.0;

                        boolean successSub = VideoUtils.clipCompressAndBurnSubs(
                                cleanVideoPath,
                                assPath,
                                outputSubPath,
                                segment.getStart(),
                                segment.getEnd(),
                                startSec
                        );

                        if (!successSub) {
                            log.error("片段(有字幕) {} 处理失败", outputSubPath);
                        }
                    } catch (Exception e) {
                        log.error("处理任务异常: index=" + finalI, e);
                    }
                    return null;
                });
            }

            try {
                // 阻塞等待所有任务完成
                executor.invokeAll(tasks);
                // 注意：使用的是全局线程池，不可关闭
                // executor.shutdown();
            } catch (InterruptedException e) {
                log.error("批量处理被中断", e);
                Thread.currentThread().interrupt();
            }

            // 生成 Anki 导入文件
            generateAnkiImportFile(dir, segments);

        } finally {
//            try {
//                FileUtils.delete(new File(cleanVideoPath));
//            } catch (IOException e) {
//                throw new RuntimeException(e);
//            }
        }

        log.info("所有处理完成");
    }

    private static String getVideoPath(String videoPath, String outputDir) {
        String cleanVideoPath = videoPath;
        // 2. 预处理：生成一个无字幕的临时源视频
        // 这是为了确保即使 clipAndCompressVideo 的去字幕逻辑不够彻底（针对某些特殊MKV封装）
        // 或者为了处理硬字幕等情况，先进行一次彻底的流清理。
        // 同时，VideoUtils.removeSubtitles 也应该确保移除了 metadata title
        if (videoPath.endsWith("mkv")) {
            cleanVideoPath = outputDir + File.separator + "temp_clean_source.mkv";
            log.info("正在预处理视频，移除内置字幕流: {} -> {}", videoPath, cleanVideoPath);
            boolean cleanSuccess = VideoUtils.removeSubtitles(videoPath, cleanVideoPath);

            if (!cleanSuccess) {
                log.error("预处理去除字幕失败，终止流程");
                return null;
            }
        }
        return cleanVideoPath;
    }

    /**
     * 生成 Anki 导入文件
     * 格式: [sound:无字幕视频] \t [sound:有字幕视频]
     */
    private static void generateAnkiImportFile(File dir, List<DialogueSegment> segments) {
        File importFile = new File(dir, "anki_import.txt");
        try (PrintWriter writer = new PrintWriter(importFile, StandardCharsets.UTF_8.name())) {
            for (int i = 0; i < segments.size(); i++) {
                String cleanName = String.format("part_%03d_clean.mp4", i + 1);
                String subName = String.format("part_%03d_sub.mp4", i + 1);

                // Anki 导入格式：正面(无字幕) <tab> 背面(有字幕)
                // [sound:filename] 是 Anki 引用媒体文件的语法
                String line = String.format("[video:%s]\t[sound:%s]", cleanName, subName);
                writer.println(line);
            }
            log.info("Anki 导入文件已生成: {}", importFile.getAbsolutePath());
        } catch (Exception e) {
            log.error("生成 Anki 导入文件失败", e);
        }
    }
}
