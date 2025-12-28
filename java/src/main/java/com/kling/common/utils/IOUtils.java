package com.kling.common.utils;

import lombok.extern.slf4j.Slf4j;
import org.apache.commons.io.FileUtils;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Paths;

@Slf4j
public class IOUtils extends org.apache.commons.io.IOUtils {
    public static String getDownLoadPath(String name) {
        return "E:/BaiduNetdiskDownload/" + name;
    }

    public static String getDownLoadPath() {
        return "E:/BaiduNetdiskDownload";
    }

    public static boolean strToFile(String content, String filePath) {
        return strToFile(content, filePath, false);
    }

    public static boolean strToFile(String content, String filePath, boolean append) {
        try {
            File file = new File(filePath);
            FileUtils.writeStringToFile(file, content, StandardCharsets.UTF_8, append);
            return true;
        } catch (IOException e) {
            log.error("失败", e);
            return false;
        }
    }

    public static String fileToString(String filePath) {
        try {
            return new String(Files.readAllBytes(Paths.get(filePath)), StandardCharsets.UTF_8);
        } catch (IOException e) {
            log.error("失败", e);
            return null;
        }
    }

    public static String streamToString(InputStream stream) {
        try {
            byte[] byteArray = toByteArray(stream);
            return new String(byteArray, StandardCharsets.UTF_8);
        } catch (IOException e) {
            log.error("失败", e);
            return null;
        }
    }

    public static String getResourceAsString(String name) {
        try {
            return streamToString(getResourceAsStream(name));
        } catch (Exception e) {
            log.error("失败", e);
            return null;
        }
    }


    public static InputStream getResourceAsStream(String name) {
        try {
            return IOUtils.class.getClassLoader().getResourceAsStream(name);
        } catch (Exception e) {
            log.error("失败", e);
            return null;
        }
    }

    public static String getResource(String name) {
        try {
            return IOUtils.class.getClassLoader().getResource(name).getPath();
        } catch (Exception e) {
            log.error("失败", e);
            return null;
        }
    }

    public static String getFileNameBy(String path) {
        int i1 = path.lastIndexOf("/");
        int i2 = path.lastIndexOf("\\");
        if (i1 > i2) {
            return path.substring(i1 + 1, path.lastIndexOf("."));
        } else {
            return path.substring(i2 + 1, path.lastIndexOf("."));
        }
    }

    public static void main(String[] args) {
        System.out.println(getFileNameBy("D:\\my-project\\间隔重复\\java\\src\\main\\java\\com\\kling/common\\body.json"));
    }
}
