package com.app.social_demo.service;

import com.app.social_demo.domain.Comment;
import com.app.social_demo.domain.Post;
import com.app.social_demo.domain.PostStatus;
import com.app.social_demo.domain.User;
import com.app.social_demo.domain.UserRole;
import com.app.social_demo.dto.CommentRequest;
import com.app.social_demo.dto.CommentResponse;
import com.app.social_demo.exception.ResourceNotFoundException;
import com.app.social_demo.repository.CommentRepository;
import com.app.social_demo.repository.PostRepository;
import com.app.social_demo.repository.UserRepository;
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
class CommentServiceTest {
    
    @Mock
    private CommentRepository commentRepository;
    
    @Mock
    private PostRepository postRepository;
    
    @Mock
    private UserRepository userRepository;
    
    @InjectMocks
    private CommentService commentService;
    
    private Post testPost;
    private User testUser;
    private Comment testComment;
    
    @BeforeEach
    void setUp() {
        testUser = User.builder()
                .id(1L)
                .username("testuser")
                .email("test@example.com")
                .password("password")
                .role(UserRole.USER)
                .build();
        
        testPost = Post.builder()
                .id(1L)
                .user(testUser)
                .content("Test post")
                .status(PostStatus.APPROVED)
                .build();
        
        testComment = Comment.builder()
                .id(1L)
                .post(testPost)
                .user(testUser)
                .content("Test comment")
                .build();
    }
    
    @Test
    void createComment_Success() {
        CommentRequest request = new CommentRequest();
        request.setContent("New comment");
        
        when(postRepository.findById(1L)).thenReturn(Optional.of(testPost));
        when(userRepository.findByUsername("testuser")).thenReturn(Optional.of(testUser));
        when(commentRepository.save(any(Comment.class))).thenReturn(testComment);
        
        CommentResponse response = commentService.createComment(1L, request, "testuser");
        
        assertNotNull(response);
        assertEquals("Test comment", response.getContent());
        verify(commentRepository).save(any(Comment.class));
    }
    
    @Test
    void createComment_PostNotFound_ThrowsException() {
        CommentRequest request = new CommentRequest();
        request.setContent("New comment");
        
        when(postRepository.findById(1L)).thenReturn(Optional.empty());
        
        assertThrows(ResourceNotFoundException.class, () -> commentService.createComment(1L, request, "testuser"));
    }
    
    @Test
    void getComments_Success() {
        Pageable pageable = PageRequest.of(0, 20);
        Page<Comment> commentPage = new PageImpl<>(Collections.singletonList(testComment));
        
        when(postRepository.existsById(1L)).thenReturn(true);
        when(commentRepository.findByPostIdOrderByCreatedAt(1L, pageable)).thenReturn(commentPage);
        
        Page<CommentResponse> result = commentService.getComments(1L, pageable);
        
        assertNotNull(result);
        assertEquals(1, result.getContent().size());
    }
    
    @Test
    void getComments_PostNotFound_ThrowsException() {
        Pageable pageable = PageRequest.of(0, 20);
        
        when(postRepository.existsById(1L)).thenReturn(false);
        
        assertThrows(ResourceNotFoundException.class, () -> commentService.getComments(1L, pageable));
    }
}

