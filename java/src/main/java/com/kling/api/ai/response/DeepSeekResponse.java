package com.kling.api.ai.response;

import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@NoArgsConstructor
public class DeepSeekResponse {
    private String id;
    private String object;
    private long created;
    private String model;
    private List<Choice> choices;
    private Usage usage;
    private String system_fingerprint;

    @Data
    @NoArgsConstructor
    public static class Choice {
        private int index;
        private Message message;
        private Object logprobs;
        private String finish_reason;

        @Data
        @NoArgsConstructor
        public static class Message {
            private String role;
            private String content;
            private String reasoning_content;
        }
    }

    @Data
    @NoArgsConstructor
    public static class Usage {
        private int prompt_tokens;
        private int completion_tokens;
        private int total_tokens;
        private PromptTokensDetails prompt_tokens_details;
        private CompletionTokensDetails completion_tokens_details;
        private int prompt_cache_hit_tokens;
        private int prompt_cache_miss_tokens;

        @Data
        @NoArgsConstructor
        public static class PromptTokensDetails {
            private int cached_tokens;
        }

        @Data
        @NoArgsConstructor
        public static class CompletionTokensDetails {
            private int reasoning_tokens;
        }
    }
}