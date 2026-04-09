package com.netskeeve.issue;

import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface IssueResponseRepository extends JpaRepository<IssueResponse, Long> {
    List<IssueResponse> findByIssueId(Long issueId, Sort sort);
}
