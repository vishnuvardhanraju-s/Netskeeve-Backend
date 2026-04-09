package com.netskeeve.controller;

import com.netskeeve.moderation.ContentType;
import com.netskeeve.moderation.FlagStatus;
import com.netskeeve.moderation.ModerationFlag;
import com.netskeeve.moderation.ModerationFlagRepository;
import com.netskeeve.payload.response.MessageResponse;
import com.netskeeve.security.UserDetailsImpl;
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
@RequestMapping("/api/moderation")
public class ModerationController {

    @Autowired
    private ModerationFlagRepository flagRepository;

    // Flag content (Citizen or Politician)
    @PostMapping("/flag")
    @PreAuthorize("hasRole('CITIZEN') or hasRole('POLITICIAN') or hasRole('MODERATOR') or hasRole('ADMIN')")
    public ResponseEntity<?> flagContent(
            @RequestParam Long targetId,
            @RequestParam ContentType type,
            @RequestParam String reason,
            Authentication authentication) {
        
        UserDetailsImpl userDetails = (UserDetailsImpl) authentication.getPrincipal();
        ModerationFlag flag = new ModerationFlag();
        flag.setFlaggedContentId(targetId);
        flag.setContentType(type);
        flag.setReason(reason);
        flag.setFlaggedByUserId(userDetails.getId());
        
        flagRepository.save(flag);
        return ResponseEntity.ok(new MessageResponse("Content flagged successfully for review"));
    }

    // View pending flags (Moderator / Admin)
    @GetMapping("/flags")
    @PreAuthorize("hasRole('MODERATOR') or hasRole('ADMIN')")
    public ResponseEntity<Page<ModerationFlag>> getPendingFlags(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        
        Page<ModerationFlag> flags = flagRepository.findByStatus(FlagStatus.PENDING, PageRequest.of(page, size, Sort.by("createdAt").ascending()));
        return ResponseEntity.ok(flags);
    }

    // Resolve flag
    @PutMapping("/flags/{id}/resolve")
    @PreAuthorize("hasRole('MODERATOR') or hasRole('ADMIN')")
    public ResponseEntity<?> resolveFlag(
            @PathVariable Long id,
            @RequestParam FlagStatus status,
            Authentication authentication) {
        
        UserDetailsImpl userDetails = (UserDetailsImpl) authentication.getPrincipal();
        
        return flagRepository.findById(id).map(flag -> {
            flag.setStatus(status);
            flag.setModeratorId(userDetails.getId());
            flagRepository.save(flag);
            
            // Logic to actually clear/remove the content could be added here
            // e.g. finding the Issue/Response and setting isPublic = false
            return ResponseEntity.ok(new MessageResponse("Flag resolved successfully as " + status.name()));
        }).orElse(ResponseEntity.notFound().build());
    }
}
