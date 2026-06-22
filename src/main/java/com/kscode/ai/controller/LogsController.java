package com.kscode.ai.controller;

import com.kscode.ai.dto.ApiResponse;
import com.kscode.ai.entity.InferenceLog;
import com.kscode.ai.repository.InferenceLogRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.Instant;
import java.util.UUID;

@RestController
@RequestMapping("/api/logs")
@RequiredArgsConstructor
public class LogsController {

    private final InferenceLogRepository inferenceLogRepository;

    /**
     * POST /api/logs
     * Ingests a single inference log entry.
     * Mirrors: prisma.inferenceLog.create({ data: payload })
     */
    @PostMapping
    public ResponseEntity<ApiResponse<Void>> ingestLog(@RequestBody InferenceLogRequest req) {
        try {
            InferenceLog log = InferenceLog.builder()
                    .id(generateCuid())
                    .conversationId(req.getConversationId())
                    .workspaceId(req.getWorkspaceId())
                    .provider(req.getProvider())
                    .model(req.getModel())
                    .latency(req.getLatency())
                    .promptTokens(req.getPromptTokens())
                    .completionTokens(req.getCompletionTokens())
                    .totalTokens(req.getTotalTokens())
                    .status(req.getStatus())
                    .inputPreview(req.getInputPreview())
                    .outputPreview(req.getOutputPreview())
                    .errorMessage(req.getErrorMessage())
                    .timestamp(req.getTimestamp() != null ? req.getTimestamp() : Instant.now())
                    .build();

            inferenceLogRepository.save(log);
            return ResponseEntity.ok(ApiResponse.success("Log ingested"));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(ApiResponse.error(
                    e.getMessage() != null ? e.getMessage() : "Could not ingest log"));
        }
    }

    private String generateCuid() {
        return "c" + UUID.randomUUID().toString().replace("-", "").substring(0, 24);
    }

    // ── Inner request DTO ────────────────────────────────────────────────────

    @lombok.Data
    public static class InferenceLogRequest {
        private String conversationId;
        private String workspaceId;
        private String provider;
        private String model;
        private Integer latency;
        private Integer promptTokens;
        private Integer completionTokens;
        private Integer totalTokens;
        private String status;
        private String inputPreview;
        private String outputPreview;
        private String errorMessage;
        private Instant timestamp;
    }
}
