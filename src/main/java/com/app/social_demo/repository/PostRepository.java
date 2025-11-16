package com.app.social_demo.repository;

import com.app.social_demo.domain.Post;
import com.app.social_demo.domain.PostStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface PostRepository extends JpaRepository<Post, Long> {
    
    // Feed: Get approved posts ordered by created_at DESC
    Page<Post> findByStatusOrderByCreatedAtDesc(PostStatus status, Pageable pageable);
    
    // User posts: Get all posts by user ordered by created_at DESC
    Page<Post> findByUserIdOrderByCreatedAtDesc(Long userId, Pageable pageable);
    
    // Moderation queue: Get posts with UNDER_APPROVAL status
    Page<Post> findByStatus(PostStatus status, Pageable pageable);
    
    // Check if post exists and belongs to user
    boolean existsByIdAndUserId(Long postId, Long userId);
}

