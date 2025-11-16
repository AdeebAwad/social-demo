package com.app.social_demo.service;

import com.app.social_demo.domain.Like;
import com.app.social_demo.domain.Post;
import com.app.social_demo.domain.User;
import com.app.social_demo.dto.LikeResponse;
import com.app.social_demo.exception.ResourceNotFoundException;
import com.app.social_demo.repository.LikeRepository;
import com.app.social_demo.repository.PostRepository;
import com.app.social_demo.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class LikeService {
    
    private final LikeRepository likeRepository;
    private final PostRepository postRepository;
    private final UserRepository userRepository;
    
    public LikeService(
            LikeRepository likeRepository,
            PostRepository postRepository,
            UserRepository userRepository) {
        this.likeRepository = likeRepository;
        this.postRepository = postRepository;
        this.userRepository = userRepository;
    }
    
    @Transactional
    public LikeResponse toggleLike(Long postId, String username) {
        Post post = postRepository.findById(postId)
                .orElseThrow(() -> new ResourceNotFoundException("Post not found"));
        
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        
        boolean exists = likeRepository.existsByPostIdAndUserId(postId, user.getId());
        
        if (exists) {
            likeRepository.deleteByPostIdAndUserId(postId, user.getId());
        } else {
            Like like = Like.builder()
                    .post(post)
                    .user(user)
                    .build();
            likeRepository.save(like);
        }
        
        long likeCount = likeRepository.countByPostId(postId);
        
        return LikeResponse.builder()
                .liked(!exists)
                .likeCount(likeCount)
                .build();
    }
}

