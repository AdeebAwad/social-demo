package com.app.social_demo.service;

import com.app.social_demo.domain.Comment;
import com.app.social_demo.domain.Post;
import com.app.social_demo.domain.User;
import com.app.social_demo.dto.CommentRequest;
import com.app.social_demo.dto.CommentResponse;
import com.app.social_demo.exception.ResourceNotFoundException;
import com.app.social_demo.repository.CommentRepository;
import com.app.social_demo.repository.PostRepository;
import com.app.social_demo.repository.UserRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class CommentService {
    
    private final CommentRepository commentRepository;
    private final PostRepository postRepository;
    private final UserRepository userRepository;
    
    public CommentService(
            CommentRepository commentRepository,
            PostRepository postRepository,
            UserRepository userRepository) {
        this.commentRepository = commentRepository;
        this.postRepository = postRepository;
        this.userRepository = userRepository;
    }
    
    @Transactional
    public CommentResponse createComment(Long postId, CommentRequest request, String username) {
        Post post = postRepository.findById(postId)
                .orElseThrow(() -> new ResourceNotFoundException("Post not found"));
        
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        
        Comment comment = Comment.builder()
                .post(post)
                .user(user)
                .content(request.getContent())
                .build();
        
        comment = commentRepository.save(comment);
        
        return mapToCommentResponse(comment);
    }
    
    public Page<CommentResponse> getComments(Long postId, Pageable pageable) {
        if (!postRepository.existsById(postId)) {
            throw new ResourceNotFoundException("Post not found");
        }
        
        Page<Comment> comments = commentRepository.findByPostIdOrderByCreatedAt(postId, pageable);
        return comments.map(this::mapToCommentResponse);
    }
    
    private CommentResponse mapToCommentResponse(Comment comment) {
        return CommentResponse.builder()
                .id(comment.getId())
                .content(comment.getContent())
                .postId(comment.getPost().getId())
                .userId(comment.getUser().getId())
                .username(comment.getUser().getUsername())
                .createdAt(comment.getCreatedAt())
                .build();
    }
}

