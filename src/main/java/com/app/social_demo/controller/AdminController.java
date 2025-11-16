package com.app.social_demo.controller;

import com.app.social_demo.dto.ModerationActionRequest;
import com.app.social_demo.dto.PageResponse;
import com.app.social_demo.dto.PostResponse;
import com.app.social_demo.service.ModerationService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/admin")
@PreAuthorize("hasRole('ADMIN')")
public class AdminController {
    
    private final ModerationService moderationService;
    
    public AdminController(ModerationService moderationService) {
        this.moderationService = moderationService;
    }
    
    @GetMapping("/posts/pending")
    public ResponseEntity<PageResponse<PostResponse>> getPendingPosts(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        Pageable pageable = PageRequest.of(page, size, Sort.by("createdAt").ascending());
        Page<PostResponse> postPage = moderationService.getPendingPosts(pageable);
        
        PageResponse<PostResponse> response = PageResponse.<PostResponse>builder()
                .content(postPage.getContent())
                .page(postPage.getNumber())
                .size(postPage.getSize())
                .totalElements(postPage.getTotalElements())
                .totalPages(postPage.getTotalPages())
                .first(postPage.isFirst())
                .last(postPage.isLast())
                .build();
        
        return ResponseEntity.ok(response);
    }
    
    @PutMapping("/posts/{id}/approve")
    public ResponseEntity<PostResponse> approvePost(@PathVariable Long id) {
        PostResponse response = moderationService.approvePost(id);
        return ResponseEntity.ok(response);
    }
    
    @PutMapping("/posts/{id}/reject")
    public ResponseEntity<PostResponse> rejectPost(
            @PathVariable Long id,
            @Valid @RequestBody ModerationActionRequest request) {
        PostResponse response = moderationService.rejectPost(id, request);
        return ResponseEntity.ok(response);
    }
}

