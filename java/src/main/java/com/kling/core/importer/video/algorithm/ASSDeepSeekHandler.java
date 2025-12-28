package com.kling.core.importer.video.algorithm;

import com.alibaba.fastjson2.JSON;
import com.alibaba.fastjson2.TypeReference;
import com.kling.api.ai.DeepSeekHttpClient;
import com.kling.api.ai.response.SegmentResponse;
import com.kling.common.pojo.DialogueSegment;
import com.kling.common.pojo.SegmentDefine;
import com.kling.common.utils.IOUtils;
import com.kling.config.ThreadPoolConfig;
import lombok.extern.slf4j.Slf4j;

import java.util.*;
import java.util.concurrent.FutureTask;
import java.util.concurrent.ThreadPoolExecutor;

@Slf4j
@Deprecated
public class ASSDeepSeekHandler {

    private  ArrayList<SegmentDefine> invoke(List<DialogueSegment> result, String videoPath) {
        SortedMap<Integer, Object> taskHashMap = new TreeMap<>();
        for (int i = 0, resultSize = result.size(); i < resultSize; i++) {
            DialogueSegment seg = result.get(i);
            if (seg.getDuration() < 15000) {
                taskHashMap.put(i, seg);
                continue;
            }
            String stringOL = seg.toStringOL();
            LinkedHashMap<String, String> map = load(videoPath);
            if (map.containsKey(stringOL)) {
                continue;
            }
            ThreadPoolExecutor aiThreadPool = ThreadPoolConfig.getAiThreadPool();
            FutureTask<List<SegmentResponse>> task = new FutureTask<>(() -> {
                String strResult = DeepSeekHttpClient.ask(stringOL);
                map.put(stringOL, strResult);
                save(map, videoPath);
                return JSON.parseArray(strResult, SegmentResponse.class);
            });
            taskHashMap.put(i, task);
            aiThreadPool.submit(task);
        }
        ArrayList<SegmentDefine> list = new ArrayList<>();
        taskHashMap.values().forEach(o -> {
            if (o instanceof DialogueSegment) {
                list.add((DialogueSegment) o);
            } else {
                FutureTask<List<SegmentResponse>> task = (FutureTask<List<SegmentResponse>>) o;
                try {
                    List<SegmentResponse> segmentResponses = task.get();
                    list.addAll(segmentResponses);
                } catch (Exception e) {
                    log.error("失败", e);
                }
            }
        });
        return list;
    }


    private static LinkedHashMap<String, String> load(String videoPath) {
        String property = System.getProperty("user.dir");
        String s = IOUtils.fileToString(property + "/api/" + IOUtils.getFileNameBy(videoPath) + ".json");
        if (s == null) {
            return new LinkedHashMap<>();
        }
        return JSON.parseObject(s, new TypeReference<LinkedHashMap<String, String>>() {
        });
    }

    private static void save(LinkedHashMap<String, String> map, String videoPath) {
        String name = IOUtils.getFileNameBy(videoPath);
        String property = System.getProperty("user.dir");
        IOUtils.strToFile(JSON.toJSONString(map), property + "/api/" + name + ".json");
    }


}
