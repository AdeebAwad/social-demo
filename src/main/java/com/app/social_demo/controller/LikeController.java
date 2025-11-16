package com.app.social_demo.controller;

import com.app.social_demo.dto.LikeResponse;
import com.app.social_demo.service.LikeService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/posts")
public class LikeController {
    
    private final LikeService likeService;
    
    public LikeController(LikeService likeService) {
        this.likeService = likeService;
    }
    
    @PostMapping("/{id}/like")
    public ResponseEntity<LikeResponse> toggleLike(
            @PathVariable Long id,
            Authentication authentication) {
        String username = authentication.getName();
        LikeResponse response = likeService.toggleLike(id, username);
        return ResponseEntity.ok(response);
    }
}

