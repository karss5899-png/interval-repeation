package com.kling.api.ai.request;

import lombok.Builder;
import lombok.Data;

import java.util.List;

@Data
@Builder
public class DeepSeekRequest {

    /**
     * 对话消息列表
     */
    private List<Message> messages;

    /**
     * 模型名称，如 "deepseek-reasoner"
     */
    private String model;

    /**
     * 思维链配置
     */
    private ThinkingConfig thinking;

    /**
     * 频率惩罚系数
     */
    private Double frequencyPenalty;

    /**
     * 最大生成token数
     */
    private Integer maxTokens;

    /**
     * 存在惩罚系数
     */
    private Double presencePenalty;

    /**
     * 响应格式配置
     */
    private ResponseFormat responseFormat;

    /**
     * 停止词列表
     */
    private List<String> stop;

    /**
     * 是否流式输出
     */
    private Boolean stream;

    /**
     * 流式输出配置选项
     */
    private Object streamOptions;

    /**
     * 温度参数，控制随机性
     */
    private Double temperature;

    /**
     * Top-p采样参数
     */
    private Double topP;

    /**
     * 可用工具列表
     */
    private List<Object> tools;

    /**
     * 工具选择策略
     */
    private String toolChoice;

    /**
     * 是否返回logprobs
     */
    private Boolean logprobs;

    /**
     * 返回的top logprobs数量
     */
    private Integer topLogprobs;


    @Data
    public static class Message {
        /**
         * 消息内容
         */
        private String content;

        /**
         * 角色：system/user/assistant
         */
        private String role;

        public Message(String role, String content) {
            this.role = role;
            this.content = content;
        }


    }

    @Data
    public static class ThinkingConfig {
        /**
         * 思维链类型，如 "enabled"
         */
        private String type;

        public ThinkingConfig(String type) {
            this.type = type;
        }
    }

    @Data
    public static class ResponseFormat {
        /**
         * 响应格式类型，如 "text"
         */
        private String type;
    }


}
