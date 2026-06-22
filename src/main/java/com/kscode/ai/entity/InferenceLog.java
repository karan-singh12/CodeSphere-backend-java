package com.kscode.ai.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;

@Entity
@Table(name = "\"InferenceLog\"")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class InferenceLog {

    @Id
    @Column(name = "id", length = 30)
    private String id;

    @Column(name = "\"conversationId\"", length = 30)
    private String conversationId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "\"conversationId\"", insertable = false, updatable = false)
    private Conversation conversation;

    @Column(name = "\"workspaceId\"", length = 30)
    private String workspaceId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "\"workspaceId\"", insertable = false, updatable = false)
    private Workspace workspace;

    @Column(name = "provider", nullable = false)
    private String provider;

    @Column(name = "model", nullable = false)
    private String model;

    @Column(name = "latency", nullable = false)
    private Integer latency;

    @Column(name = "\"promptTokens\"", nullable = false)
    private Integer promptTokens;

    @Column(name = "\"completionTokens\"", nullable = false)
    private Integer completionTokens;

    @Column(name = "\"totalTokens\"", nullable = false)
    private Integer totalTokens;

    @Column(name = "status", nullable = false)
    private String status;

    @Column(name = "\"inputPreview\"", columnDefinition = "TEXT")
    private String inputPreview;

    @Column(name = "\"outputPreview\"", columnDefinition = "TEXT")
    private String outputPreview;

    @Column(name = "\"errorMessage\"", columnDefinition = "TEXT")
    private String errorMessage;

    @Column(name = "timestamp", nullable = false)
    private Instant timestamp;
}
