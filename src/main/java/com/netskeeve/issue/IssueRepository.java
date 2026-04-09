package com.netskeeve.issue;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface IssueRepository extends JpaRepository<Issue, Long> {
    
    Page<Issue> findByIsPublicTrue(Pageable pageable);

    @Query("SELECT i FROM Issue i WHERE i.isPublic = true AND (:status IS NULL OR i.status = :status) AND (:category IS NULL OR i.category = :category) AND (:location IS NULL OR i.location LIKE %:location%)")
    Page<Issue> findPublicIssuesWithFilters(
        @Param("status") IssueStatus status,
        @Param("category") String category,
        @Param("location") String location,
        Pageable pageable
    );

    Page<Issue> findByCreatedByUserId(Long userId, Pageable pageable);
    
    Page<Issue> findByAssignedPoliticianId(Long politicianId, Pageable pageable);
}
