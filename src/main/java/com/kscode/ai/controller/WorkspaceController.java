package com.kscode.ai.controller;

import com.kscode.ai.dto.ApiResponse;
import com.kscode.ai.dto.workspace.WorkspaceDto;
import com.kscode.ai.security.AuthPrincipal;
import com.kscode.ai.service.WorkspaceService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import java.io.IOException;
import java.util.List;

@RestController
@RequestMapping("/api/workspaces")
@RequiredArgsConstructor
public class WorkspaceController {

    private final WorkspaceService workspaceService;

    /** GET /api/workspaces */
    @GetMapping
    public ResponseEntity<ApiResponse<List<WorkspaceDto.WorkspaceSummary>>> listWorkspaces(
            @AuthenticationPrincipal AuthPrincipal principal) {
        if (principal == null) {
            return ResponseEntity.status(401).body(ApiResponse.error("Unauthorized"));
        }
        try {
            List<WorkspaceDto.WorkspaceSummary> list = workspaceService.listWorkspaces(principal.getUserId());
            return ResponseEntity.ok(ApiResponse.success("Workspaces retrieved", list));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(ApiResponse.error(e.getMessage()));
        }
    }

    /** GET /api/workspaces/:id */
    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<WorkspaceDto.WorkspaceDetail>> getWorkspaceById(
            @AuthenticationPrincipal AuthPrincipal principal,
            @PathVariable String id) {
        if (principal == null) {
            return ResponseEntity.status(401).body(ApiResponse.error("Unauthorized"));
        }
        try {
            WorkspaceDto.WorkspaceDetail workspace = workspaceService.getWorkspaceById(id, principal.getUserId());
            if (workspace == null) {
                return ResponseEntity.status(404).body(ApiResponse.error("Workspace not found"));
            }
            return ResponseEntity.ok(ApiResponse.success("Workspace retrieved", workspace));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(ApiResponse.error(e.getMessage()));
        }
    }

    /** DELETE /api/workspaces/:id */
    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> deleteWorkspace(
            @AuthenticationPrincipal AuthPrincipal principal,
            @PathVariable String id) {
        if (principal == null) {
            return ResponseEntity.status(401).body(ApiResponse.error("Unauthorized"));
        }
        try {
            workspaceService.deleteWorkspace(id, principal.getUserId());
            return ResponseEntity.ok(ApiResponse.success("Workspace deleted successfully"));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(ApiResponse.error(e.getMessage()));
        }
    }

    /**
     * POST /api/workspaces/generate-code  (SSE streaming)
     *
     * Returns an SseEmitter that streams tokens as Server-Sent Events.
     * This is a stub — wire in your actual AI SDK call inside the emitter thread.
     */
    @PostMapping(value = "/generate-code", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public SseEmitter generateCodeStream(
            @AuthenticationPrincipal AuthPrincipal principal,
            @RequestBody WorkspaceDto.GenerateCodeRequest req) {

        SseEmitter emitter = new SseEmitter(0L); // no timeout

        if (principal == null) {
            try {
                emitter.send(SseEmitter.event().data("{\"type\":\"error\",\"message\":\"Unauthorized\"}"));
            } catch (IOException ignored) {}
            emitter.complete();
            return emitter;
        }

        // Run the streaming generation in a background thread
        new Thread(() -> {
            try {
                // TODO: integrate your AI streaming service here
                // Example placeholder:
                emitter.send(SseEmitter.event()
                        .data("{\"type\":\"chunk\",\"content\":\"AI code generation placeholder\"}"));
                emitter.send(SseEmitter.event()
                        .data("{\"type\":\"done\"}"));
                emitter.complete();
            } catch (IOException e) {
                emitter.completeWithError(e);
            }
        }).start();

        return emitter;
    }

    /**
     * POST /api/workspaces/improve-code  (SSE streaming)
     */
    @PostMapping(value = "/improve-code", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public SseEmitter improveCodeStream(
            @AuthenticationPrincipal AuthPrincipal principal,
            @RequestBody WorkspaceDto.ImproveCodeRequest req) {

        SseEmitter emitter = new SseEmitter(0L);

        if (principal == null) {
            try {
                emitter.send(SseEmitter.event().data("{\"type\":\"error\",\"message\":\"Unauthorized\"}"));
            } catch (IOException ignored) {}
            emitter.complete();
            return emitter;
        }

        new Thread(() -> {
            try {
                // TODO: integrate your AI streaming service here
                emitter.send(SseEmitter.event()
                        .data("{\"type\":\"chunk\",\"content\":\"AI code improvement placeholder\"}"));
                emitter.send(SseEmitter.event()
                        .data("{\"type\":\"done\"}"));
                emitter.complete();
            } catch (IOException e) {
                emitter.completeWithError(e);
            }
        }).start();

        return emitter;
    }
}
