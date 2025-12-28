package com.kling.api.ai;

import com.alibaba.fastjson2.JSON;
import com.kling.api.ai.request.DeepSeekRequest;
import com.kling.api.ai.response.DeepSeekResponse;
import com.kling.api.ai.response.SegmentResponse;
import com.kling.common.utils.HttpUtils;
import com.kling.common.utils.IOUtils;
import lombok.extern.slf4j.Slf4j;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Slf4j
public class DeepSeekHttpClient {


    public static String ask(String subtitle) {
        String url = "https://api.deepseek.com/v3.2_speciale_expires_on_20251215/chat/completions";
        Map<String, String> headers = new HashMap<>();
        headers.put("Content-Type", "application/json");
        headers.put("Authorization", "Bearer sk-c40bd3b9739143e88e56e555e2deb899");

        DeepSeekRequest body = subtitlesBreaker(subtitle);
        DeepSeekResponse deepSeekResponse = HttpUtils.doJsonPost(url, headers, body, DeepSeekResponse.class);

        return deepSeekResponse.getChoices().get(0).getMessage().getContent();
    }

    @SuppressWarnings("ALL")
    private static DeepSeekRequest subtitlesBreaker(DeepSeekRequest.Message messages) {
        String template = IOUtils.getResourceAsString("template/ai/影视台词拆分专家.json");
        DeepSeekRequest deepSeekRequest = JSON.parseObject(template, DeepSeekRequest.class);
        deepSeekRequest.getMessages().add(messages);
        return deepSeekRequest;
    }

    private static DeepSeekRequest subtitlesBreaker(String subtitle) {
        return subtitlesBreaker(new DeepSeekRequest.Message("user", subtitle));
    }
}
