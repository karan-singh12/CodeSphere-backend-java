package com.kscode.ai.repository;

import com.kscode.ai.entity.InferenceLog;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface InferenceLogRepository extends JpaRepository<InferenceLog, String> {

    // ─── Count ───────────────────────────────────────────────────────────────

    @Query("SELECT COUNT(il) FROM InferenceLog il " +
           "WHERE il.workspace.userId = :userId OR il.conversation.userId = :userId")
    long countByUserId(@Param("userId") String userId);

    @Query("SELECT COUNT(il) FROM InferenceLog il " +
           "JOIN il.workspace w WHERE w.id = :workspaceId AND w.userId = :userId")
    long countByWorkspace(@Param("workspaceId") String workspaceId, @Param("userId") String userId);

    @Query("SELECT COUNT(il) FROM InferenceLog il " +
           "WHERE (il.workspace.userId = :userId OR il.conversation.userId = :userId) AND il.status = :status")
    long countByUserIdAndStatus(@Param("userId") String userId, @Param("status") String status);

    @Query("SELECT COUNT(il) FROM InferenceLog il " +
           "JOIN il.workspace w WHERE w.id = :workspaceId AND w.userId = :userId AND il.status = :status")
    long countByWorkspaceAndStatus(@Param("workspaceId") String workspaceId,
                                   @Param("userId") String userId,
                                   @Param("status") String status);

    // ─── Aggregates ──────────────────────────────────────────────────────────

    @Query("SELECT COALESCE(SUM(il.totalTokens), 0) FROM InferenceLog il " +
           "WHERE il.workspace.userId = :userId OR il.conversation.userId = :userId")
    Long sumTokensByUserId(@Param("userId") String userId);

    @Query("SELECT COALESCE(SUM(il.totalTokens), 0) FROM InferenceLog il " +
           "JOIN il.workspace w WHERE w.id = :workspaceId AND w.userId = :userId")
    Long sumTokensByWorkspace(@Param("workspaceId") String workspaceId, @Param("userId") String userId);

    @Query("SELECT COALESCE(AVG(il.latency), 0) FROM InferenceLog il " +
           "WHERE il.workspace.userId = :userId OR il.conversation.userId = :userId")
    Double avgLatencyByUserId(@Param("userId") String userId);

    @Query("SELECT COALESCE(AVG(il.latency), 0) FROM InferenceLog il " +
           "JOIN il.workspace w WHERE w.id = :workspaceId AND w.userId = :userId")
    Double avgLatencyByWorkspace(@Param("workspaceId") String workspaceId, @Param("userId") String userId);

    // ─── Token usage for profile ──────────────────────────────────────────────

    @Query("SELECT COALESCE(SUM(il.totalTokens), 0) FROM InferenceLog il " +
           "WHERE il.workspace.userId = :userId OR il.conversation.userId = :userId")
    Long totalTokenUsageForUser(@Param("userId") String userId);

    // ─── Group by provider ────────────────────────────────────────────────────

    @Query("SELECT il.provider, SUM(il.totalTokens), COUNT(il) FROM InferenceLog il " +
           "WHERE il.workspace.userId = :userId OR il.conversation.userId = :userId " +
           "GROUP BY il.provider")
    List<Object[]> providerUsageByUserId(@Param("userId") String userId);

    @Query("SELECT il.provider, SUM(il.totalTokens), COUNT(il) FROM InferenceLog il " +
           "JOIN il.workspace w WHERE w.id = :workspaceId AND w.userId = :userId " +
           "GROUP BY il.provider")
    List<Object[]> providerUsageByWorkspace(@Param("workspaceId") String workspaceId, @Param("userId") String userId);

    // ─── Daily requests (raw SQL) ────────────────────────────────────────────

    @Query(value = """
            SELECT to_char(il.timestamp::date, 'YYYY-MM-DD') as day, COUNT(il.id) as count
            FROM "InferenceLog" il
            LEFT JOIN "Workspace" w ON il."workspaceId" = w.id
            LEFT JOIN "Conversation" c ON il."conversationId" = c.id
            WHERE w."userId" = :userId OR c."userId" = :userId
            GROUP BY day ORDER BY day DESC LIMIT 30
            """, nativeQuery = true)
    List<Object[]> dailyRequestsByUserId(@Param("userId") String userId);

    @Query(value = """
            SELECT to_char(il.timestamp::date, 'YYYY-MM-DD') as day, COUNT(il.id) as count
            FROM "InferenceLog" il
            INNER JOIN "Workspace" w ON il."workspaceId" = w.id
            WHERE w.id = :workspaceId AND w."userId" = :userId
            GROUP BY day ORDER BY day DESC LIMIT 30
            """, nativeQuery = true)
    List<Object[]> dailyRequestsByWorkspace(@Param("workspaceId") String workspaceId,
                                            @Param("userId") String userId);

    // ─── Latency trends (raw SQL) ────────────────────────────────────────────

    @Query(value = """
            SELECT to_char(il.timestamp::date, 'YYYY-MM-DD') as day, ROUND(AVG(il.latency)) as avg_latency
            FROM "InferenceLog" il
            LEFT JOIN "Workspace" w ON il."workspaceId" = w.id
            LEFT JOIN "Conversation" c ON il."conversationId" = c.id
            WHERE w."userId" = :userId OR c."userId" = :userId
            GROUP BY day ORDER BY day DESC LIMIT 30
            """, nativeQuery = true)
    List<Object[]> latencyTrendsByUserId(@Param("userId") String userId);

    @Query(value = """
            SELECT to_char(il.timestamp::date, 'YYYY-MM-DD') as day, ROUND(AVG(il.latency)) as avg_latency
            FROM "InferenceLog" il
            INNER JOIN "Workspace" w ON il."workspaceId" = w.id
            WHERE w.id = :workspaceId AND w."userId" = :userId
            GROUP BY day ORDER BY day DESC LIMIT 30
            """, nativeQuery = true)
    List<Object[]> latencyTrendsByWorkspace(@Param("workspaceId") String workspaceId,
                                             @Param("userId") String userId);

    // ─── Anomalies ───────────────────────────────────────────────────────────

    @Query("SELECT il FROM InferenceLog il " +
           "WHERE il.workspace.userId = :userId OR il.conversation.userId = :userId " +
           "ORDER BY il.timestamp DESC")
    List<InferenceLog> findRecentByUserId(@Param("userId") String userId, Pageable pageable);

    @Query("SELECT il FROM InferenceLog il " +
           "JOIN il.workspace w WHERE w.id = :workspaceId AND w.userId = :userId " +
           "ORDER BY il.timestamp DESC")
    List<InferenceLog> findRecentByWorkspace(@Param("workspaceId") String workspaceId,
                                              @Param("userId") String userId,
                                              Pageable pageable);
}
