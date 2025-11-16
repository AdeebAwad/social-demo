package com.app.social_demo.service;

import com.app.social_demo.domain.Post;
import com.app.social_demo.domain.PostStatus;
import com.app.social_demo.domain.User;
import com.app.social_demo.domain.UserRole;
import com.app.social_demo.dto.PostCreateRequest;
import com.app.social_demo.dto.PostResponse;
import com.app.social_demo.exception.ResourceNotFoundException;
import com.app.social_demo.repository.CommentRepository;
import com.app.social_demo.repository.LikeRepository;
import com.app.social_demo.repository.PostRepository;
import com.app.social_demo.repository.UserRepository;
import com.app.social_demo.util.FileStorageService;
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
class PostServiceTest {
    
    @Mock
    private PostRepository postRepository;
    
    @Mock
    private UserRepository userRepository;
    
    @Mock
    private LikeRepository likeRepository;
    
    @Mock
    private CommentRepository commentRepository;
    
    @Mock
    private FileStorageService fileStorageService;
    
    @InjectMocks
    private PostService postService;
    
    private User testUser;
    private Post testPost;
    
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
                .content("Test post content")
                .status(PostStatus.UNDER_APPROVAL)
                .build();
    }
    
    @Test
    void createPost_Success() {
        PostCreateRequest request = new PostCreateRequest();
        request.setContent("New post content");
        
        when(userRepository.findByUsername("testuser")).thenReturn(Optional.of(testUser));
        when(postRepository.save(any(Post.class))).thenReturn(testPost);
        when(likeRepository.countByPostId(1L)).thenReturn(0L);
        when(commentRepository.countByPostId(1L)).thenReturn(0L);
        
        PostResponse response = postService.createPost(request, "testuser");
        
        assertNotNull(response);
        assertEquals("Test post content", response.getContent());
        assertEquals(PostStatus.UNDER_APPROVAL, response.getStatus());
        verify(postRepository).save(any(Post.class));
    }
    
    @Test
    void createPost_UserNotFound_ThrowsException() {
        PostCreateRequest request = new PostCreateRequest();
        request.setContent("New post content");
        
        when(userRepository.findByUsername("testuser")).thenReturn(Optional.empty());
        
        assertThrows(ResourceNotFoundException.class, () -> postService.createPost(request, "testuser"));
        verify(postRepository, never()).save(any(Post.class));
    }
    
    @Test
    void getFeed_Success() {
        Pageable pageable = PageRequest.of(0, 20);
        Page<Post> postPage = new PageImpl<>(Collections.singletonList(testPost));
        
        when(postRepository.findByStatusOrderByCreatedAtDesc(PostStatus.APPROVED, pageable))
                .thenReturn(postPage);
        when(likeRepository.countByPostId(1L)).thenReturn(5L);
        when(commentRepository.countByPostId(1L)).thenReturn(3L);
        
        Page<PostResponse> result = postService.getFeed(pageable);
        
        assertNotNull(result);
        assertEquals(1, result.getContent().size());
    }
    
    @Test
    void getUserPosts_Success() {
        Pageable pageable = PageRequest.of(0, 20);
        Page<Post> postPage = new PageImpl<>(Collections.singletonList(testPost));
        
        when(userRepository.findByUsername("testuser")).thenReturn(Optional.of(testUser));
        when(postRepository.findByUserIdOrderByCreatedAtDesc(1L, pageable)).thenReturn(postPage);
        when(likeRepository.countByPostId(1L)).thenReturn(2L);
        when(commentRepository.countByPostId(1L)).thenReturn(1L);
        
        Page<PostResponse> result = postService.getUserPosts("testuser", pageable);
        
        assertNotNull(result);
        assertEquals(1, result.getContent().size());
    }
}

