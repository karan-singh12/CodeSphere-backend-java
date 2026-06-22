package com.kscode.ai.repository;

import com.kscode.ai.entity.Workspace;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface WorkspaceRepository extends JpaRepository<Workspace, String> {
    List<Workspace> findByUserIdOrderByUpdatedAtDesc(String userId);
    Optional<Workspace> findByIdAndUserId(String id, String userId);
    void deleteByIdAndUserId(String id, String userId);
}
