package com.app.social_demo.repository;

import com.app.social_demo.domain.Like;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface LikeRepository extends JpaRepository<Like, Long> {
    
    // Check if user has liked a post
    boolean existsByPostIdAndUserId(Long postId, Long userId);
    
    // Get like if exists
    Optional<Like> findByPostIdAndUserId(Long postId, Long userId);
    
    // Count likes for a post
    long countByPostId(Long postId);
    
    // Delete like by post and user
    void deleteByPostIdAndUserId(Long postId, Long userId);
}

