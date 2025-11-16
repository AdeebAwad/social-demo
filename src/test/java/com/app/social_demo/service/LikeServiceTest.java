package com.app.social_demo.service;

import com.app.social_demo.domain.Like;
import com.app.social_demo.domain.Post;
import com.app.social_demo.domain.PostStatus;
import com.app.social_demo.domain.User;
import com.app.social_demo.domain.UserRole;
import com.app.social_demo.dto.LikeResponse;
import com.app.social_demo.exception.ResourceNotFoundException;
import com.app.social_demo.repository.LikeRepository;
import com.app.social_demo.repository.PostRepository;
import com.app.social_demo.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class LikeServiceTest {
    
    @Mock
    private LikeRepository likeRepository;
    
    @Mock
    private PostRepository postRepository;
    
    @Mock
    private UserRepository userRepository;
    
    @InjectMocks
    private LikeService likeService;
    
    private Post testPost;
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
        
        testPost = Post.builder()
                .id(1L)
                .user(testUser)
                .content("Test post")
                .status(PostStatus.APPROVED)
                .build();
    }
    
    @Test
    void toggleLike_AddLike_Success() {
        when(postRepository.findById(1L)).thenReturn(Optional.of(testPost));
        when(userRepository.findByUsername("testuser")).thenReturn(Optional.of(testUser));
        when(likeRepository.existsByPostIdAndUserId(1L, 1L)).thenReturn(false);
        when(likeRepository.save(any(Like.class))).thenReturn(new Like());
        when(likeRepository.countByPostId(1L)).thenReturn(1L);
        
        LikeResponse response = likeService.toggleLike(1L, "testuser");
        
        assertNotNull(response);
        assertTrue(response.isLiked());
        assertEquals(1L, response.getLikeCount());
        verify(likeRepository).save(any(Like.class));
    }
    
    @Test
    void toggleLike_RemoveLike_Success() {
        when(postRepository.findById(1L)).thenReturn(Optional.of(testPost));
        when(userRepository.findByUsername("testuser")).thenReturn(Optional.of(testUser));
        when(likeRepository.existsByPostIdAndUserId(1L, 1L)).thenReturn(true);
        when(likeRepository.countByPostId(1L)).thenReturn(0L);
        
        LikeResponse response = likeService.toggleLike(1L, "testuser");
        
        assertNotNull(response);
        assertFalse(response.isLiked());
        assertEquals(0L, response.getLikeCount());
        verify(likeRepository).deleteByPostIdAndUserId(1L, 1L);
        verify(likeRepository, never()).save(any(Like.class));
    }
    
    @Test
    void toggleLike_PostNotFound_ThrowsException() {
        when(postRepository.findById(1L)).thenReturn(Optional.empty());
        
        assertThrows(ResourceNotFoundException.class, () -> likeService.toggleLike(1L, "testuser"));
    }
}

