package com.kscode.ai.service;

import com.kscode.ai.dto.conversation.ConversationDto;
import com.kscode.ai.entity.Conversation;
import com.kscode.ai.repository.ConversationRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ConversationService {

    private final ConversationRepository conversationRepository;

    @Transactional
    public ConversationDto.ConversationSummary createConversation(String userId, String provider, String model) {
        Conversation conversation = Conversation.builder()
                .id(generateCuid())
                .sessionId(generateCuid())
                .userId(userId)
                .provider(provider != null ? provider : "openai")
                .model(model != null ? model : "gpt-4.1")
                .build();

        conversationRepository.save(conversation);
        return toSummary(conversation);
    }

    @Transactional(readOnly = true)
    public List<ConversationDto.ConversationSummary> listConversations(String userId) {
        return conversationRepository.findByUserIdOrderByCreatedAtDesc(userId)
                .stream()
                .map(this::toSummary)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public ConversationDto.ConversationSummary getConversationById(String conversationId, String userId) {
        return conversationRepository.findByIdAndUserId(conversationId, userId)
                .map(this::toSummary)
                .orElse(null);
    }

    private ConversationDto.ConversationSummary toSummary(Conversation c) {
        return ConversationDto.ConversationSummary.builder()
                .id(c.getId())
                .title(c.getTitle())
                .sessionId(c.getSessionId())
                .provider(c.getProvider())
                .model(c.getModel())
                .createdAt(c.getCreatedAt())
                .updatedAt(c.getUpdatedAt())
                .build();
    }

    private String generateCuid() {
        return "c" + UUID.randomUUID().toString().replace("-", "").substring(0, 24);
    }
}
