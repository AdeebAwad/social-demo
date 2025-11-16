package com.app.social_demo.repository;

import com.app.social_demo.domain.Comment;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface CommentRepository extends JpaRepository<Comment, Long> {
    
    // Get comments for a post ordered by created_at
    Page<Comment> findByPostIdOrderByCreatedAt(Long postId, Pageable pageable);
    
    // Count comments for a post
    long countByPostId(Long postId);
}

