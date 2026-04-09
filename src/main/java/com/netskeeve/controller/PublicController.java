package com.netskeeve.controller;

import com.netskeeve.issue.Issue;
import com.netskeeve.issue.IssueRepository;
import com.netskeeve.issue.IssueResponse;
import com.netskeeve.issue.IssueResponseRepository;
import com.netskeeve.issue.IssueStatus;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@CrossOrigin(origins = "*", maxAge = 3600)
@RestController
@RequestMapping("/api/public/issues")
public class PublicController {

    @Autowired
    private IssueRepository issueRepository;

    @Autowired
    private IssueResponseRepository issueResponseRepository;

    // Cache this heavily because it's public and requested often
    @Cacheable(value = "public_issues", key = "#page + '-' + #size + '-' + #status + '-' + #category + '-' + #location")
    @GetMapping
    public ResponseEntity<Page<Issue>> getPublicIssues(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) IssueStatus status,
            @RequestParam(required = false) String category,
            @RequestParam(required = false) String location) {
                
        Pageable pageable = PageRequest.of(page, size, Sort.by("createdAt").descending());
        
        Page<Issue> issues = issueRepository.findPublicIssuesWithFilters(status, category, location, pageable);
        return ResponseEntity.ok(issues);
    }

    @Cacheable(value = "public_issue_detail", key = "#id")
    @GetMapping("/{id}")
    public ResponseEntity<Issue> getIssueById(@PathVariable Long id) {
        return issueRepository.findById(id)
                .filter(Issue::isPublic) // Only return if public
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @Cacheable(value = "public_issue_responses", key = "#issueId")
    @GetMapping("/{issueId}/responses")
    public ResponseEntity<List<IssueResponse>> getResponsesForIssue(@PathVariable Long issueId) {
        List<IssueResponse> responses = issueResponseRepository.findByIssueId(issueId, Sort.by("createdAt").ascending());
        return ResponseEntity.ok(responses);
    }
}
