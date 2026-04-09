package com.netskeeve.controller;

import com.netskeeve.issue.Issue;
import com.netskeeve.issue.IssueRepository;
import com.netskeeve.issue.IssueResponse;
import com.netskeeve.issue.IssueResponseRepository;
import com.netskeeve.issue.IssueStatus;
import com.netskeeve.notification.NotificationType;
import com.netskeeve.payload.response.MessageResponse;
import com.netskeeve.security.UserDetailsImpl;
import com.netskeeve.service.NotificationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@CrossOrigin(origins = "*", maxAge = 3600)
@RestController
@RequestMapping("/api/politician")
public class PoliticianController {

    @Autowired
    private IssueRepository issueRepository;

    @Autowired
    private IssueResponseRepository issueResponseRepository;

    @Autowired
    private NotificationService notificationService;

    // View issues assigned to them or by their location
    @GetMapping("/issues")
    @PreAuthorize("hasRole('POLITICIAN')")
    public ResponseEntity<Page<Issue>> getAssignedIssues(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            Authentication authentication) {
        
        UserDetailsImpl userDetails = (UserDetailsImpl) authentication.getPrincipal();
        Page<Issue> issues = issueRepository.findByAssignedPoliticianId(userDetails.getId(), PageRequest.of(page, size, Sort.by("createdAt").descending()));
        // Note: Real logic might filter by Region/Constituency. For now, returning assigned list. 
        // Or we could return all issues in their constituency: this requires custom repository logic. Let's just return all open issues for now.
        
        return ResponseEntity.ok(issues);
    }

    // Assign an issue to self
    @PostMapping("/issues/{id}/assign")
    @PreAuthorize("hasRole('POLITICIAN')")
    public ResponseEntity<?> assignIssue(@PathVariable Long id, Authentication authentication) {
        UserDetailsImpl userDetails = (UserDetailsImpl) authentication.getPrincipal();
        return issueRepository.findById(id).map(issue -> {
            issue.setAssignedPoliticianId(userDetails.getId());
            issueRepository.save(issue);
            return ResponseEntity.ok(new MessageResponse("Issue assigned successfully"));
        }).orElse(ResponseEntity.notFound().build());
    }

    // Respond to issue
    @PostMapping("/issues/{id}/respond")
    @PreAuthorize("hasRole('POLITICIAN')")
    public ResponseEntity<?> respondToIssue(@PathVariable Long id, @RequestBody String content, Authentication authentication) {
        UserDetailsImpl userDetails = (UserDetailsImpl) authentication.getPrincipal();
        
        return issueRepository.findById(id).map(issue -> {
            IssueResponse response = new IssueResponse();
            response.setIssueId(id);
            response.setPoliticianId(userDetails.getId());
            response.setContent(content);
            issueResponseRepository.save(response);
            
            // Notify citizen
            if (issue.getCreatedByUserId() != null) {
                notificationService.sendNotification(issue.getCreatedByUserId(), "New Response to your Issue", "A politician has responded to '" + issue.getTitle() + "'", NotificationType.NEW_RESPONSE);
            }
            
            return ResponseEntity.ok(new MessageResponse("Response posted successfully"));
        }).orElse(ResponseEntity.notFound().build());
    }

    // Update Status
    @PutMapping("/issues/{id}/status")
    @PreAuthorize("hasRole('POLITICIAN')")
    public ResponseEntity<?> updateStatus(@PathVariable Long id, @RequestParam IssueStatus status) {
        return issueRepository.findById(id).map(issue -> {
            issue.setStatus(status);
            issueRepository.save(issue);
            
            // Notify citizen
            if (issue.getCreatedByUserId() != null) {
                notificationService.sendNotification(issue.getCreatedByUserId(), "Issue Status Updated", "Your issue '" + issue.getTitle() + "' is now " + status.name(), NotificationType.STATUS_UPDATE);
            }

            return ResponseEntity.ok(new MessageResponse("Status updated to " + status.name()));
        }).orElse(ResponseEntity.notFound().build());
    }
}
