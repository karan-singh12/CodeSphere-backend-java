package com.kscode.ai.entity;

import io.hypersistence.utils.hibernate.type.json.JsonType;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.Type;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "\"Workspace\"", indexes = @Index(columnList = "\"userId\""))
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Workspace {

    @Id
    @Column(name = "id", length = 30)
    private String id;

    @Column(name = "title")
    private String title;

    @Column(name = "\"userId\"", nullable = false, length = 30)
    private String userId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "\"userId\"", insertable = false, updatable = false)
    private User user;

    @Type(JsonType.class)
    @Column(name = "messages", columnDefinition = "jsonb", nullable = false)
    @Builder.Default
    private Object messages = new ArrayList<>();

    @Type(JsonType.class)
    @Column(name = "\"fileData\"", columnDefinition = "jsonb")
    private Object fileData;

    @OneToMany(mappedBy = "workspace", cascade = CascadeType.ALL, orphanRemoval = true)
    @Builder.Default
    private List<InferenceLog> logs = new ArrayList<>();

    @CreationTimestamp
    @Column(name = "\"createdAt\"", nullable = false, updatable = false)
    private Instant createdAt;

    @UpdateTimestamp
    @Column(name = "\"updatedAt\"", nullable = false)
    private Instant updatedAt;
}
