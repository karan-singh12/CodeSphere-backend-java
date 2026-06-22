package com.kscode.ai.controller;

import com.kscode.ai.dto.ApiResponse;
import com.kscode.ai.dto.conversation.ConversationDto;
import com.kscode.ai.security.AuthPrincipal;
import com.kscode.ai.service.ConversationService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/conversations")
@RequiredArgsConstructor
public class ConversationController {

    private final ConversationService conversationService;

    /** POST /api/conversations */
    @PostMapping
    public ResponseEntity<ApiResponse<ConversationDto.ConversationSummary>> createConversation(
            @AuthenticationPrincipal AuthPrincipal principal,
            @RequestBody(required = false) ConversationDto.CreateRequest req) {
        if (principal == null) {
            return ResponseEntity.status(401).body(ApiResponse.error("Unauthorized"));
        }
        try {
            String provider = req != null ? req.getProvider() : null;
            String model    = req != null ? req.getModel() : null;
            ConversationDto.ConversationSummary conv =
                    conversationService.createConversation(principal.getUserId(), provider, model);
            return ResponseEntity.ok(ApiResponse.success("Conversation created", conv));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(ApiResponse.error(e.getMessage()));
        }
    }

    /** GET /api/conversations */
    @GetMapping
    public ResponseEntity<ApiResponse<List<ConversationDto.ConversationSummary>>> listConversations(
            @AuthenticationPrincipal AuthPrincipal principal) {
        if (principal == null) {
            return ResponseEntity.status(401).body(ApiResponse.error("Unauthorized"));
        }
        try {
            List<ConversationDto.ConversationSummary> list =
                    conversationService.listConversations(principal.getUserId());
            return ResponseEntity.ok(ApiResponse.success("Conversations retrieved", list));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(ApiResponse.error(e.getMessage()));
        }
    }

    /** GET /api/conversations/:id */
    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<ConversationDto.ConversationSummary>> getConversationById(
            @AuthenticationPrincipal AuthPrincipal principal,
            @PathVariable String id) {
        if (principal == null) {
            return ResponseEntity.status(401).body(ApiResponse.error("Unauthorized"));
        }
        try {
            ConversationDto.ConversationSummary conv =
                    conversationService.getConversationById(id, principal.getUserId());
            if (conv == null) {
                return ResponseEntity.status(404).body(ApiResponse.error("Conversation not found"));
            }
            return ResponseEntity.ok(ApiResponse.success("Conversation retrieved", conv));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(ApiResponse.error(e.getMessage()));
        }
    }
}
