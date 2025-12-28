package com.kling.core.importer;

import cn.hutool.core.io.FileUtil;
import cn.hutool.core.util.ZipUtil;
import cn.hutool.json.JSONUtil;

import java.io.File;
import java.io.IOException;
import java.nio.charset.Charset;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.LinkedHashSet;
import java.util.Set;
import java.util.stream.Collectors;
import java.util.stream.Stream;

public class MdImporter {

    // 500MB limit
    private static final long MAX_FILE_SIZE = 500 * 1024 * 1024;
    private static final String CACHE_DIR = "cache";

    public static void main(String[] args) {
        String downloadPath = "C:\\Users\\kling\\Downloads\\";
        // 示例：处理文件
        processPackage(new File(downloadPath + "docs.zip"));
    }

    /**
     * 处理压缩包：校验大小、存入缓存、解压解析
     *
     * @param zipFile 源文件
     */
    public static void processPackage(File zipFile) {
        // 1. 基础校验
        if (zipFile == null || !zipFile.exists() || !zipFile.isFile()) {
            throw new IllegalArgumentException("文件不存在或无效: " + (zipFile != null ? zipFile.getAbsolutePath() : "null"));
        }

        // 1.5 校验文件格式 (仅支持 zip)
        String extName = FileUtil.extName(zipFile);
        if (!"zip".equalsIgnoreCase(extName)) {
            throw new IllegalArgumentException("不支持的文件格式: " + extName + "，仅支持 .zip 格式的压缩包");
        }

        // 2. 校验大小 (500MB)
        if (zipFile.length() > MAX_FILE_SIZE) {
            throw new IllegalArgumentException(String.format("文件大小超过限制 (当前: %d bytes, 最大: %d bytes)", zipFile.length(), MAX_FILE_SIZE));
        }

        // 3. 准备缓存目录
        File cacheDir = new File(CACHE_DIR);
        if (!cacheDir.exists()) {
            cacheDir.mkdirs();
        }

        // 4. 将压缩包放入缓存目录 (这里使用复制，保留原文件)
        File cachedZipFile = new File(cacheDir, zipFile.getName());
        FileUtil.copy(zipFile, cachedZipFile, true);
        System.out.println("压缩包已缓存至: " + cachedZipFile.getAbsolutePath());

        // 5. 解析/解压压缩包
        // 解压到缓存目录下同名文件夹
        File unzipDir = new File(cacheDir, FileUtil.mainName(cachedZipFile));
        // 使用 Hutool ZipUtil 解压，尝试使用 GBK 编码解决中文文件名问题
        // Windows 默认压缩通常是 GBK，如果报错 MALFORMED 通常是因为编码不匹配
        try {
            ZipUtil.unzip(cachedZipFile, unzipDir, Charset.forName("GBK"));
        } catch (Exception e) {
            System.err.println("GBK 解压异常，尝试使用默认编码 (UTF-8): " + e.getMessage());
            // 如果 GBK 失败，尝试默认 (UTF-8)
            // 注意：Hutool 的 unzip 如果目录已存在可能会合并，这里可能需要清理，视需求而定
            ZipUtil.unzip(cachedZipFile, unzipDir);
        }

        System.out.println("压缩包已解压至: " + unzipDir.getAbsolutePath());

        // 6. 获取所有文件的相对路径
        Set<String> files = listRelativePaths(unzipDir);

        // 7. 分离 assets 文件和普通文件
        Set<String> assetFiles = new LinkedHashSet<>();
        Set<String> normalFiles = new LinkedHashSet<>();

        for (String file : files) {
            if (file.contains("assets/")) {
                assetFiles.add(file);
            } else {
                normalFiles.add(file);
            }
        }

        System.out.println("普通文件: " + normalFiles.size() + " 个, 资源文件: " + assetFiles.size() + " 个");

        String jsonResult = JSONUtil.toJsonStr(normalFiles);
        System.out.println("解压文件列表 (" + normalFiles.size() + " 个): " + jsonResult);

        // 输出到文件
        String outputPath = "D:\\project\\project-js\\Project\\间隔重复\\java\\src\\test\\resources\\a.json";
        FileUtil.writeUtf8String(JSONUtil.formatJsonStr(jsonResult), outputPath);
        System.out.println("结果已写入: " + outputPath);
    }

    /**
     * 递归遍历目录，获取所有文件的相对路径
     *
     * @param rootDir 根目录
     * @return 相对路径集合
     */
    public static Set<String> listRelativePaths(File rootDir) {
        if (rootDir == null || !rootDir.exists()) {
            return new LinkedHashSet<>();
        }

        Path rootPath = rootDir.toPath();
        try (Stream<Path> stream = Files.walk(rootPath)) {
            return stream
                    .filter(Files::isRegularFile) // 忽略文件夹，只保留文件
                    .filter(path -> {
                        // 过滤隐藏文件/文件夹（以 . 开头的）
                        // 检查路径中的每一级是否以 . 开头
                        Path relative = rootPath.relativize(path);
                        for (Path part : relative) {
                            if (part.toString().startsWith(".")) {
                                return false;
                            }
                        }
                        return true;
                    })
                    .map(path -> rootPath.relativize(path).toString()) // 获取相对路径
                    .map(pathStr -> pathStr.replace("\\", "/")) // 统一使用正斜杠，方便跨平台处理
                    .collect(Collectors.toCollection(LinkedHashSet::new));
        } catch (IOException e) {
            throw new RuntimeException("遍历目录失败: " + rootDir.getAbsolutePath(), e);
        }
    }
}
