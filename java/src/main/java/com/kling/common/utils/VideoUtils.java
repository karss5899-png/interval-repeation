package com.kling.common.utils;

import lombok.extern.slf4j.Slf4j;

import java.io.BufferedReader;
import java.io.File;
import java.io.IOException;
import java.io.InputStreamReader;
import java.util.ArrayList;
import java.util.List;

@Slf4j
public class VideoUtils {

    /**
     * 获取 FFmpeg 可执行文件路径
     * 策略：
     * 1. 检查项目根目录下是否有 ffmpeg.exe
     * 2. 如果没有，假定系统环境变量中已配置，直接返回 "ffmpeg"
     */
    private static String getFFmpegPath() {
        // System.getProperty("user.dir") 获取的是项目启动时的根目录
        String projectDir = System.getProperty("user.dir");
        String localPath = projectDir + File.separator + "ffmpeg.exe";
        File localFile = new File(localPath);

        if (localFile.exists()) {
            log.info("Found local FFmpeg: {}", localPath);
            return localPath;
        }

        // 回退到系统命令
        return "ffmpeg";
    }

    public enum EncoderType {
        CPU,
        NVIDIA_GPU
    }

    /**
     * 剪辑视频、去除字幕并压缩
     */
    public static boolean clipAndCompressVideo(String inputPath, String outputPath, String startTime, String endTime) {
        return clipAndCompressVideo(inputPath, outputPath, startTime, endTime, EncoderType.CPU);
    }

    public static boolean clipAndCompressVideo(String inputPath, String outputPath, String startTime, String endTime, EncoderType encoderType) {
        String ffmpegExec = getFFmpegPath();
        
        List<String> command = new ArrayList<>();
        command.add(ffmpegExec);
        
        // -y: 自动覆盖已存在的输出文件
        command.add("-y");

        // -ss: 放在 -i 之前，启用"输入搜索"，速度极快
        command.add("-ss");
        command.add(startTime);
        
        // -to: 剪辑结束时间
        command.add("-to");
        command.add(endTime);

        // -i: 输入文件
        command.add("-i");
        command.add(inputPath);

        // -sn: (Subtitle None) 移除所有内挂字幕流
        command.add("-sn");

        // 分辨率限制：高度 480p (宽度按比例缩放，强制偶数)
        command.add("-vf");
        command.add("scale=trunc(iw/2)*2:480");

        // 视频编码设置
        command.add("-c:v");
        
        if (encoderType == EncoderType.NVIDIA_GPU) {
            command.add("h264_nvenc"); // 启用 NVIDIA GPU 编码
            
            // 使用 QP 模式替代 CRF/VBR，兼容性更好
            command.add("-qp");
            command.add("28"); 
            
            command.add("-preset");
            command.add("p4");
        } else {
            command.add("libx264"); // 使用 H.264 编码
            command.add("-crf");
            command.add("30");
            command.add("-preset");
            command.add("veryfast");
        }

        // 音频编码
        command.add("-c:a");
        command.add("aac");

        // 输出路径
        command.add(outputPath);

        boolean success = executeFFmpeg(command);
        if (success) {
            log.info("Video processed successfully: {}", outputPath);
        }
        return success;
    }

    /**
     * 剪辑视频、烧录字幕并压缩
     */
    public static boolean clipCompressAndBurnSubs(String inputPath, String assPath, String outputPath,
                                                  String startTime, String endTime, double startSecondsOffset) {
        return clipCompressAndBurnSubs(inputPath, assPath, outputPath, startTime, endTime, startSecondsOffset, EncoderType.CPU);
    }

    public static boolean clipCompressAndBurnSubs(String inputPath, String assPath, String outputPath,
                                                  String startTime, String endTime, double startSecondsOffset, EncoderType encoderType) {
        String ffmpegExec = getFFmpegPath();

        List<String> command = new ArrayList<>();
        command.add(ffmpegExec);
        command.add("-y");

        // 快速寻找
        command.add("-ss");
        command.add(startTime);

        command.add("-to");
        command.add(endTime);

        command.add("-i");
        command.add(inputPath);

        // 构造滤镜链：先偏移PTS以匹配字幕绝对时间，应用字幕，再恢复PTS
        // 注意：subtitles 滤镜路径需要转义
        String escapedAssPath = formatPathForFilter(assPath);
        
        String filterComplex = String.format("setpts=PTS+%.3f/TB,subtitles='%s',setpts=PTS-STARTPTS,scale=trunc(iw/2)*2:480", 
                                             startSecondsOffset, escapedAssPath);
        
        command.add("-vf");
        command.add(filterComplex);

        command.add("-c:v");
        
        if (encoderType == EncoderType.NVIDIA_GPU) {
            command.add("h264_nvenc");
            command.add("-qp");
            command.add("28");
            command.add("-preset");
            command.add("p4");
        } else {
            command.add("libx264");
            command.add("-crf");
            command.add("30");
            command.add("-preset");
            command.add("veryfast");
        }

        command.add("-c:a");
        command.add("aac");

        command.add(outputPath);

        boolean success = executeFFmpeg(command);
        if (success) {
            log.info("Video (Hardsub) processed successfully: {}", outputPath);
        }
        return success;
    }

    private static String formatPathForFilter(String path) {
        // Windows 路径处理：将 \ 替换为 /，并且将盘符后的 : 转义为 \:
        String p = path.replace('\\', '/');
        p = p.replace(":", "\\:");
        return p;
    }

    public static void main(String[] args) {
        String downLoadPath = IOUtils.getDownLoadPath("101.mkv");
        String loadPath = IOUtils.getDownLoadPath("1001.mp4");
        removeSubtitles(downLoadPath, loadPath);
    }
    /**
     * 移除视频中的所有字幕流
     *
     * @param inputPath  源视频路径
     * @param outputPath 输出视频路径
     * @return true if success
     */
    public static boolean removeSubtitles(String inputPath, String outputPath) {
        String ffmpegExec = getFFmpegPath();

        List<String> command = new ArrayList<>();
        command.add(ffmpegExec);
        command.add("-y");

        command.add("-i");
        command.add(inputPath);

        // -map 0: 选择所有流
        command.add("-map");
        command.add("0");

        // -c copy: 复制所有流
        command.add("-c");
        command.add("copy");

        // -sn: 移除所有字幕流
        command.add("-sn");

        // -metadata title="": 清除标题元数据
        command.add("-metadata");
        command.add("title=\"\"");

        command.add(outputPath);

        return executeFFmpeg(command);
    }

    private static boolean executeFFmpeg(List<String> command) {
        log.info("Executing FFmpeg command: {}", String.join(" ", command));

        ProcessBuilder processBuilder = new ProcessBuilder(command);
        processBuilder.redirectErrorStream(true);

        try {
            Process process = processBuilder.start();

            try (BufferedReader reader = new BufferedReader(new InputStreamReader(process.getInputStream()))) {
                String line;
                while ((line = reader.readLine()) != null) {
                    if (line.toLowerCase().contains("error")) {
                        log.error("FFmpeg Error: {}", line);
                    }
                }
            }

            int exitCode = process.waitFor();
            if (exitCode == 0) {
                return true;
            } else {
                log.error("FFmpeg exited with error code: {}", exitCode);
                return false;
            }

        } catch (IOException | InterruptedException e) {
            log.error("Exception during video processing", e);
            Thread.currentThread().interrupt();
            return false;
        }
    }
}