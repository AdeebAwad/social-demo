package com.app.social_demo.service;

import com.app.social_demo.domain.Post;
import com.app.social_demo.domain.PostStatus;
import com.app.social_demo.dto.ModerationActionRequest;
import com.app.social_demo.dto.PostResponse;
import com.app.social_demo.exception.ResourceNotFoundException;
import com.app.social_demo.exception.ValidationException;
import com.app.social_demo.repository.CommentRepository;
import com.app.social_demo.repository.LikeRepository;
import com.app.social_demo.repository.PostRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ModerationService {
    
    private final PostRepository postRepository;
    private final LikeRepository likeRepository;
    private final CommentRepository commentRepository;
    
    public ModerationService(
            PostRepository postRepository,
            LikeRepository likeRepository,
            CommentRepository commentRepository) {
        this.postRepository = postRepository;
        this.likeRepository = likeRepository;
        this.commentRepository = commentRepository;
    }
    
    public Page<PostResponse> getPendingPosts(Pageable pageable) {
        Page<Post> posts = postRepository.findByStatus(PostStatus.UNDER_APPROVAL, pageable);
        return posts.map(this::mapToPostResponse);
    }
    
    @Transactional
    public PostResponse approvePost(Long postId) {
        Post post = postRepository.findById(postId)
                .orElseThrow(() -> new ResourceNotFoundException("Post not found"));
        
        if (post.getStatus() != PostStatus.UNDER_APPROVAL) {
            throw new ValidationException("Post is not in pending approval status");
        }
        
        post.setStatus(PostStatus.APPROVED);
        post.setRejectionReason(null);
        post = postRepository.save(post);
        
        return mapToPostResponse(post);
    }
    
    @Transactional
    public PostResponse rejectPost(Long postId, ModerationActionRequest request) {
        Post post = postRepository.findById(postId)
                .orElseThrow(() -> new ResourceNotFoundException("Post not found"));
        
        if (post.getStatus() != PostStatus.UNDER_APPROVAL) {
            throw new ValidationException("Post is not in pending approval status");
        }
        
        if (request.getRejectionReason() == null || request.getRejectionReason().trim().isEmpty()) {
            throw new ValidationException("Rejection reason is required");
        }
        
        post.setStatus(PostStatus.REJECTED);
        post.setRejectionReason(request.getRejectionReason());
        post = postRepository.save(post);
        
        return mapToPostResponse(post);
    }
    
    private PostResponse mapToPostResponse(Post post) {
        long likeCount = likeRepository.countByPostId(post.getId());
        long commentCount = commentRepository.countByPostId(post.getId());
        
        return PostResponse.builder()
                .id(post.getId())
                .content(post.getContent())
                .mediaPath(post.getMediaPath())
                .status(post.getStatus())
                .rejectionReason(post.getRejectionReason())
                .userId(post.getUser().getId())
                .username(post.getUser().getUsername())
                .createdAt(post.getCreatedAt())
                .updatedAt(post.getUpdatedAt())
                .likeCount(likeCount)
                .commentCount(commentCount)
                .build();
    }
}

