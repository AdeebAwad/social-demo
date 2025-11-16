package com.app.social_demo.service;

import com.app.social_demo.domain.Post;
import com.app.social_demo.domain.PostStatus;
import com.app.social_demo.domain.User;
import com.app.social_demo.domain.UserRole;
import com.app.social_demo.dto.ModerationActionRequest;
import com.app.social_demo.dto.PostResponse;
import com.app.social_demo.exception.ResourceNotFoundException;
import com.app.social_demo.exception.ValidationException;
import com.app.social_demo.repository.CommentRepository;
import com.app.social_demo.repository.LikeRepository;
import com.app.social_demo.repository.PostRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

import java.util.Collections;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ModerationServiceTest {
    
    @Mock
    private PostRepository postRepository;
    
    @Mock
    private LikeRepository likeRepository;
    
    @Mock
    private CommentRepository commentRepository;
    
    @InjectMocks
    private ModerationService moderationService;
    
    private Post pendingPost;
    private User testUser;
    
    @BeforeEach
    void setUp() {
        testUser = User.builder()
                .id(1L)
                .username("testuser")
                .email("test@example.com")
                .password("password")
                .role(UserRole.USER)
                .build();
        
        pendingPost = Post.builder()
                .id(1L)
                .user(testUser)
                .content("Pending post")
                .status(PostStatus.UNDER_APPROVAL)
                .build();
    }
    
    @Test
    void getPendingPosts_Success() {
        Pageable pageable = PageRequest.of(0, 20);
        Page<Post> postPage = new PageImpl<>(Collections.singletonList(pendingPost));
        
        when(postRepository.findByStatus(PostStatus.UNDER_APPROVAL, pageable))
                .thenReturn(postPage);
        when(likeRepository.countByPostId(1L)).thenReturn(0L);
        when(commentRepository.countByPostId(1L)).thenReturn(0L);
        
        Page<PostResponse> result = moderationService.getPendingPosts(pageable);
        
        assertNotNull(result);
        assertEquals(1, result.getContent().size());
    }
    
    @Test
    void approvePost_Success() {
        when(postRepository.findById(1L)).thenReturn(Optional.of(pendingPost));
        when(postRepository.save(any(Post.class))).thenReturn(pendingPost);
        when(likeRepository.countByPostId(1L)).thenReturn(0L);
        when(commentRepository.countByPostId(1L)).thenReturn(0L);
        
        PostResponse response = moderationService.approvePost(1L);
        
        assertNotNull(response);
        verify(postRepository).save(any(Post.class));
    }
    
    @Test
    void approvePost_NotFound_ThrowsException() {
        when(postRepository.findById(1L)).thenReturn(Optional.empty());
        
        assertThrows(ResourceNotFoundException.class, () -> moderationService.approvePost(1L));
    }
    
    @Test
    void approvePost_NotPending_ThrowsException() {
        Post approvedPost = Post.builder()
                .id(1L)
                .status(PostStatus.APPROVED)
                .build();
        
        when(postRepository.findById(1L)).thenReturn(Optional.of(approvedPost));
        
        assertThrows(ValidationException.class, () -> moderationService.approvePost(1L));
    }
    
    @Test
    void rejectPost_Success() {
        ModerationActionRequest request = new ModerationActionRequest();
        request.setRejectionReason("Inappropriate content");
        
        when(postRepository.findById(1L)).thenReturn(Optional.of(pendingPost));
        when(postRepository.save(any(Post.class))).thenReturn(pendingPost);
        when(likeRepository.countByPostId(1L)).thenReturn(0L);
        when(commentRepository.countByPostId(1L)).thenReturn(0L);
        
        PostResponse response = moderationService.rejectPost(1L, request);
        
        assertNotNull(response);
        verify(postRepository).save(any(Post.class));
    }
    
    @Test
    void rejectPost_NoReason_ThrowsException() {
        ModerationActionRequest request = new ModerationActionRequest();
        request.setRejectionReason("");
        
        when(postRepository.findById(1L)).thenReturn(Optional.of(pendingPost));
        
        assertThrows(ValidationException.class, () -> moderationService.rejectPost(1L, request));
    }
}

