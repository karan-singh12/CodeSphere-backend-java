package com.kscode.ai.dto.workspace;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;

public class WorkspaceDto {

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class WorkspaceSummary {
        private String id;
        private String title;
        private String firstPrompt;
        private Instant createdAt;
        private Instant updatedAt;
        private int messageCount;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class WorkspaceDetail {
        private String id;
        private String title;
        private Object messages;
        private Object fileData;
    }

    @Data
    public static class GenerateCodeRequest {
        private String workspaceId;
        private Object messages;
        private Object fileData;
        private String template;
    }

    @Data
    public static class ImproveCodeRequest {
        private String workspaceId;
        private String userRequest;
        private Object fileData;
    }
}
