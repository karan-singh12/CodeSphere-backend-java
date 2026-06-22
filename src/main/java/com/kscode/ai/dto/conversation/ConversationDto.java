package com.kscode.ai.dto.conversation;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;

public class ConversationDto {

    @Data
    public static class CreateRequest {
        private String provider;
        private String model;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ConversationSummary {
        private String id;
        private String title;
        private String sessionId;
        private String provider;
        private String model;
        private Instant createdAt;
        private Instant updatedAt;
    }

    @Data
    public static class SendMessageRequest {
        private String conversationId;
        private String prompt;
    }
}
