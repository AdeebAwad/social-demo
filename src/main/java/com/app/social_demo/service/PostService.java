package com.app.social_demo.service;

import com.app.social_demo.domain.Post;
import com.app.social_demo.domain.PostStatus;
import com.app.social_demo.domain.User;
import com.app.social_demo.dto.PostCreateRequest;
import com.app.social_demo.dto.PostResponse;
import com.app.social_demo.exception.ResourceNotFoundException;
import com.app.social_demo.repository.CommentRepository;
import com.app.social_demo.repository.LikeRepository;
import com.app.social_demo.repository.PostRepository;
import com.app.social_demo.repository.UserRepository;
import com.app.social_demo.util.FileStorageService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class PostService {
    
    private final PostRepository postRepository;
    private final UserRepository userRepository;
    private final LikeRepository likeRepository;
    private final CommentRepository commentRepository;
    private final FileStorageService fileStorageService;
    
    public PostService(
            PostRepository postRepository,
            UserRepository userRepository,
            LikeRepository likeRepository,
            CommentRepository commentRepository,
            FileStorageService fileStorageService) {
        this.postRepository = postRepository;
        this.userRepository = userRepository;
        this.likeRepository = likeRepository;
        this.commentRepository = commentRepository;
        this.fileStorageService = fileStorageService;
    }
    
    @Transactional
    public PostResponse createPost(PostCreateRequest request, String username) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        
        String mediaPath = null;
        if (request.getMedia() != null && !request.getMedia().isEmpty()) {
            mediaPath = fileStorageService.storeFile(request.getMedia());
        }
        
        Post post = Post.builder()
                .user(user)
                .content(request.getContent())
                .mediaPath(mediaPath)
                .status(PostStatus.UNDER_APPROVAL)
                .build();
        
        post = postRepository.save(post);
        return mapToPostResponse(post);
    }
    
    public Page<PostResponse> getFeed(Pageable pageable) {
        Page<Post> posts = postRepository.findByStatusOrderByCreatedAtDesc(PostStatus.APPROVED, pageable);
        return posts.map(this::mapToPostResponse);
    }
    
    public Page<PostResponse> getUserPosts(String username, Pageable pageable) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        
        Page<Post> posts = postRepository.findByUserIdOrderByCreatedAtDesc(user.getId(), pageable);
        return posts.map(this::mapToPostResponse);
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

