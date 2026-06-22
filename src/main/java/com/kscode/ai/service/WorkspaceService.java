package com.kscode.ai.service;

import com.kscode.ai.dto.workspace.WorkspaceDto;
import com.kscode.ai.entity.Workspace;
import com.kscode.ai.repository.WorkspaceRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class WorkspaceService {

    private final WorkspaceRepository workspaceRepository;
    private final ObjectMapper objectMapper;

    @Transactional(readOnly = true)
    public List<WorkspaceDto.WorkspaceSummary> listWorkspaces(String userId) {
        return workspaceRepository.findByUserIdOrderByUpdatedAtDesc(userId)
                .stream()
                .map(this::toSummary)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public WorkspaceDto.WorkspaceDetail getWorkspaceById(String id, String userId) {
        return workspaceRepository.findByIdAndUserId(id, userId)
                .map(this::toDetail)
                .orElse(null);
    }

    @Transactional
    public void deleteWorkspace(String id, String userId) {
        workspaceRepository.deleteByIdAndUserId(id, userId);
    }

    // ─── Mappers ─────────────────────────────────────────────────────────────

    @SuppressWarnings("unchecked")
    private WorkspaceDto.WorkspaceSummary toSummary(Workspace w) {
        List<Map<String, Object>> msgs = new ArrayList<>();
        try {
            Object rawMessages = w.getMessages();
            if (rawMessages instanceof List) {
                msgs = (List<Map<String, Object>>) rawMessages;
            }
        } catch (Exception ignored) {}

        final List<Map<String, Object>> finalMsgs = msgs;
        String firstPrompt = finalMsgs.stream()
                .filter(m -> "user".equals(m.get("role")))
                .map(m -> {
                    Object content = m.get("content");
                    String text = content != null ? content.toString() : "";
                    return text.length() > 120 ? text.substring(0, 120) : text;
                })
                .findFirst()
                .orElse(null);

        return WorkspaceDto.WorkspaceSummary.builder()
                .id(w.getId())
                .title(w.getTitle())
                .firstPrompt(firstPrompt)
                .createdAt(w.getCreatedAt())
                .updatedAt(w.getUpdatedAt())
                .messageCount(finalMsgs.size())
                .build();
    }

    private WorkspaceDto.WorkspaceDetail toDetail(Workspace w) {
        return WorkspaceDto.WorkspaceDetail.builder()
                .id(w.getId())
                .title(w.getTitle())
                .messages(w.getMessages())
                .fileData(w.getFileData())
                .build();
    }
}
