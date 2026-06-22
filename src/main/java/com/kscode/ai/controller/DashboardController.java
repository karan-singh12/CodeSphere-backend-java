package com.kscode.ai.controller;

import com.kscode.ai.dto.ApiResponse;
import com.kscode.ai.security.AuthPrincipal;
import com.kscode.ai.service.DashboardService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/dashboard")
@RequiredArgsConstructor
public class DashboardController {

    private final DashboardService dashboardService;

    /** GET /api/dashboard/summary?workspaceId= */
    @GetMapping("/summary")
    public ResponseEntity<ApiResponse<Map<String, Object>>> summary(
            @AuthenticationPrincipal AuthPrincipal principal,
            @RequestParam(required = false) String workspaceId) {
        if (principal == null) return ResponseEntity.status(401).body(ApiResponse.error("Unauthorized"));
        try {
            Map<String, Object> data = dashboardService.getSummary(principal.getUserId(), workspaceId);
            return ResponseEntity.ok(ApiResponse.success("Dashboard summary", data));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(ApiResponse.error(e.getMessage()));
        }
    }

    /** GET /api/dashboard/daily-requests?workspaceId= */
    @GetMapping("/daily-requests")
    public ResponseEntity<ApiResponse<List<Map<String, Object>>>> dailyRequests(
            @AuthenticationPrincipal AuthPrincipal principal,
            @RequestParam(required = false) String workspaceId) {
        if (principal == null) return ResponseEntity.status(401).body(ApiResponse.error("Unauthorized"));
        try {
            List<Map<String, Object>> data = dashboardService.getDailyRequests(principal.getUserId(), workspaceId);
            return ResponseEntity.ok(ApiResponse.success("Daily requests", data));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(ApiResponse.error(e.getMessage()));
        }
    }

    /** GET /api/dashboard/provider-usage?workspaceId= */
    @GetMapping("/provider-usage")
    public ResponseEntity<ApiResponse<List<Map<String, Object>>>> providerUsage(
            @AuthenticationPrincipal AuthPrincipal principal,
            @RequestParam(required = false) String workspaceId) {
        if (principal == null) return ResponseEntity.status(401).body(ApiResponse.error("Unauthorized"));
        try {
            List<Map<String, Object>> data = dashboardService.getProviderUsage(principal.getUserId(), workspaceId);
            return ResponseEntity.ok(ApiResponse.success("Provider usage", data));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(ApiResponse.error(e.getMessage()));
        }
    }

    /** GET /api/dashboard/latency-trends?workspaceId= */
    @GetMapping("/latency-trends")
    public ResponseEntity<ApiResponse<List<Map<String, Object>>>> latencyTrends(
            @AuthenticationPrincipal AuthPrincipal principal,
            @RequestParam(required = false) String workspaceId) {
        if (principal == null) return ResponseEntity.status(401).body(ApiResponse.error("Unauthorized"));
        try {
            List<Map<String, Object>> data = dashboardService.getLatencyTrends(principal.getUserId(), workspaceId);
            return ResponseEntity.ok(ApiResponse.success("Latency trends", data));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(ApiResponse.error(e.getMessage()));
        }
    }

    /** GET /api/dashboard/anomalies?workspaceId= */
    @GetMapping("/anomalies")
    public ResponseEntity<ApiResponse<Map<String, Object>>> anomalies(
            @AuthenticationPrincipal AuthPrincipal principal,
            @RequestParam(required = false) String workspaceId) {
        if (principal == null) return ResponseEntity.status(401).body(ApiResponse.error("Unauthorized"));
        try {
            Map<String, Object> data = dashboardService.getAnomalies(principal.getUserId(), workspaceId);
            return ResponseEntity.ok(ApiResponse.success("Dashboard anomalies", data));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(ApiResponse.error(e.getMessage()));
        }
    }

    /** GET /api/dashboard/workspaces */
    @GetMapping("/workspaces")
    public ResponseEntity<ApiResponse<List<Map<String, Object>>>> workspaceList(
            @AuthenticationPrincipal AuthPrincipal principal) {
        if (principal == null) return ResponseEntity.status(401).body(ApiResponse.error("Unauthorized"));
        try {
            List<Map<String, Object>> data = dashboardService.getWorkspaceList(principal.getUserId());
            return ResponseEntity.ok(ApiResponse.success("Workspace list", data));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(ApiResponse.error(e.getMessage()));
        }
    }
}
