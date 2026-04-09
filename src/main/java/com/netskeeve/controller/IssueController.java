package com.netskeeve.controller;

import com.netskeeve.issue.Issue;
import com.netskeeve.issue.IssueRepository;
import com.netskeeve.payload.response.MessageResponse;
import com.netskeeve.security.UserDetailsImpl;
import com.netskeeve.service.FileStorageService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@CrossOrigin(origins = "*", maxAge = 3600)
@RestController
@RequestMapping("/api/issues")
public class IssueController {

    @Autowired
    private IssueRepository issueRepository;

    @Autowired
    private FileStorageService fileStorageService;

    // Create Issue (Public/Citizen)
    @PostMapping
    public ResponseEntity<?> createIssue(
            @RequestParam("title") String title,
            @RequestParam("description") String description,
            @RequestParam("category") String category,
            @RequestParam("location") String location,
            @RequestParam(value = "file", required = false) MultipartFile file,
            Authentication authentication) {
        
        Long userId = (authentication != null) 
            ? ((UserDetailsImpl) authentication.getPrincipal()).getId() 
            : 1L; // Fallback to Guest User ID
        
        Issue issue = new Issue();
        issue.setTitle(title);
        issue.setDescription(description);
        issue.setCategory(category);
        issue.setLocation(location);
        issue.setCreatedByUserId(userId);
        
        if (file != null) {
            String imageUrl = fileStorageService.storeFile(file);
            issue.setImageUrl(imageUrl);
        }

        issueRepository.save(issue);

        return ResponseEntity.ok(new MessageResponse("Issue created successfully!"));
    }

    // Public Dashboard: My Issues
    @GetMapping("/my")
    public ResponseEntity<Page<Issue>> getMyIssues(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            Authentication authentication) {
        
        Long userId = (authentication != null) 
            ? ((UserDetailsImpl) authentication.getPrincipal()).getId() 
            : 1L; // Fallback to Guest User ID
            
        Page<Issue> issues = issueRepository.findByCreatedByUserId(userId, PageRequest.of(page, size, Sort.by("createdAt").descending()));
        
        return ResponseEntity.ok(issues);
    }
}
