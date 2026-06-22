package com.kscode.ai.service;

import com.kscode.ai.entity.InferenceLog;
import com.kscode.ai.repository.InferenceLogRepository;
import com.kscode.ai.repository.WorkspaceRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;

@Service
@RequiredArgsConstructor
public class DashboardService {

    private final InferenceLogRepository inferenceLogRepository;
    private final WorkspaceRepository workspaceRepository;

    // ─── Summary ─────────────────────────────────────────────────────────────

    @Transactional(readOnly = true)
    public Map<String, Object> getSummary(String userId, String workspaceId) {
        long totalRequests;
        long totalTokens;
        double avgLatency;
        long errors;

        if (workspaceId != null) {
            totalRequests = inferenceLogRepository.countByWorkspace(workspaceId, userId);
            totalTokens   = inferenceLogRepository.sumTokensByWorkspace(workspaceId, userId);
            avgLatency    = inferenceLogRepository.avgLatencyByWorkspace(workspaceId, userId);
            errors        = inferenceLogRepository.countByWorkspaceAndStatus(workspaceId, userId, "error");
        } else {
            totalRequests = inferenceLogRepository.countByUserId(userId);
            totalTokens   = inferenceLogRepository.sumTokensByUserId(userId);
            avgLatency    = inferenceLogRepository.avgLatencyByUserId(userId);
            errors        = inferenceLogRepository.countByUserIdAndStatus(userId, "error");
        }

        double errorRate = totalRequests == 0 ? 0 : (double) errors / totalRequests;

        Map<String, Object> result = new LinkedHashMap<>();
        result.put("totalRequests", totalRequests);
        result.put("totalTokens", totalTokens);
        result.put("averageLatency", Math.round(avgLatency));
        result.put("errorRate", errorRate);
        result.put("workspaceId", workspaceId);
        return result;
    }

    // ─── Daily Requests ───────────────────────────────────────────────────────

    @Transactional(readOnly = true)
    public List<Map<String, Object>> getDailyRequests(String userId, String workspaceId) {
        List<Object[]> rows = workspaceId != null
                ? inferenceLogRepository.dailyRequestsByWorkspace(workspaceId, userId)
                : inferenceLogRepository.dailyRequestsByUserId(userId);

        return rows.stream().map(row -> {
            Map<String, Object> m = new LinkedHashMap<>();
            m.put("day", row[0]);
            m.put("count", row[1] instanceof Number ? ((Number) row[1]).longValue() : row[1]);
            return m;
        }).toList();
    }

    // ─── Provider Usage ───────────────────────────────────────────────────────

    @Transactional(readOnly = true)
    public List<Map<String, Object>> getProviderUsage(String userId, String workspaceId) {
        List<Object[]> rows = workspaceId != null
                ? inferenceLogRepository.providerUsageByWorkspace(workspaceId, userId)
                : inferenceLogRepository.providerUsageByUserId(userId);

        return rows.stream().map(row -> {
            Map<String, Object> m = new LinkedHashMap<>();
            m.put("provider", row[0]);
            m.put("totalTokens", row[1] instanceof Number ? ((Number) row[1]).longValue() : 0L);
            m.put("requests", row[2] instanceof Number ? ((Number) row[2]).longValue() : 0L);
            return m;
        }).toList();
    }

    // ─── Latency Trends ──────────────────────────────────────────────────────

    @Transactional(readOnly = true)
    public List<Map<String, Object>> getLatencyTrends(String userId, String workspaceId) {
        List<Object[]> rows = workspaceId != null
                ? inferenceLogRepository.latencyTrendsByWorkspace(workspaceId, userId)
                : inferenceLogRepository.latencyTrendsByUserId(userId);

        return rows.stream().map(row -> {
            Map<String, Object> m = new LinkedHashMap<>();
            m.put("day", row[0]);
            m.put("avg_latency", row[1] instanceof Number ? ((Number) row[1]).doubleValue() : 0.0);
            return m;
        }).toList();
    }

    // ─── Anomalies ───────────────────────────────────────────────────────────

    @Transactional(readOnly = true)
    public Map<String, Object> getAnomalies(String userId, String workspaceId) {
        PageRequest top100 = PageRequest.of(0, 100);
        List<InferenceLog> logs = workspaceId != null
                ? inferenceLogRepository.findRecentByWorkspace(workspaceId, userId, top100)
                : inferenceLogRepository.findRecentByUserId(userId, top100);

        List<Map<String, Object>> anomalies = new ArrayList<>();

        for (InferenceLog log : logs) {
            if ("error".equals(log.getStatus())) {
                anomalies.add(buildAnomaly(log.getId() + "-error", log.getId(), "error", "critical",
                        "Request failed on model " + log.getModel() + " (" + log.getProvider() + ")",
                        log.getErrorMessage() != null ? log.getErrorMessage() : "Unknown provider error",
                        log));
            }
            if (log.getLatency() > 3000) {
                String severity = log.getLatency() > 8000 ? "critical" : "high";
                anomalies.add(buildAnomaly(log.getId() + "-latency", log.getId(), "latency", severity,
                        "Unusually high latency detected: " + log.getLatency() + "ms",
                        "Model " + log.getModel() + " responded in " + log.getLatency() + "ms (threshold is 3000ms).",
                        log));
            }
            if (log.getTotalTokens() > 3500) {
                String severity = log.getTotalTokens() > 6000 ? "high" : "medium";
                anomalies.add(buildAnomaly(log.getId() + "-tokens", log.getId(), "token_usage", severity,
                        "Excessive token usage: " + log.getTotalTokens() + " tokens",
                        "Model " + log.getModel() + " consumed " + log.getTotalTokens() + " tokens (threshold is 3500).",
                        log));
            }
        }

        long critical = anomalies.stream().filter(a -> "critical".equals(a.get("severity"))).count();
        long high     = anomalies.stream().filter(a -> "high".equals(a.get("severity"))).count();
        long medium   = anomalies.stream().filter(a -> "medium".equals(a.get("severity"))).count();

        long totalDeduction = critical * 15 + high * 8 + medium * 3;
        long healthScore = Math.max(0, 100 - totalDeduction);

        Map<String, Object> summary = new LinkedHashMap<>();
        summary.put("total", anomalies.size());
        summary.put("critical", critical);
        summary.put("high", high);
        summary.put("medium", medium);
        summary.put("healthScore", healthScore);

        Map<String, Object> result = new LinkedHashMap<>();
        result.put("anomalies", anomalies);
        result.put("summary", summary);
        return result;
    }

    // ─── Workspace list (for monitoring page filter) ──────────────────────────

    @Transactional(readOnly = true)
    public List<Map<String, Object>> getWorkspaceList(String userId) {
        return workspaceRepository.findByUserIdOrderByUpdatedAtDesc(userId)
                .stream()
                .map(w -> {
                    Map<String, Object> m = new LinkedHashMap<>();
                    m.put("id", w.getId());
                    m.put("title", w.getTitle());
                    m.put("createdAt", w.getCreatedAt());
                    return m;
                })
                .toList();
    }

    // ─── Helper ──────────────────────────────────────────────────────────────

    private Map<String, Object> buildAnomaly(String id, String logId, String type, String severity,
                                              String message, String details, InferenceLog log) {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("id", id);
        m.put("logId", logId);
        m.put("type", type);
        m.put("severity", severity);
        m.put("message", message);
        m.put("timestamp", log.getTimestamp());
        m.put("details", details);
        m.put("latency", log.getLatency());
        m.put("tokens", log.getTotalTokens());
        m.put("model", log.getModel());
        m.put("provider", log.getProvider());
        return m;
    }
}
