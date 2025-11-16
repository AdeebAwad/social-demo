package com.app.social_demo.controller;

import com.app.social_demo.domain.Post;
import com.app.social_demo.domain.PostStatus;
import com.app.social_demo.domain.User;
import com.app.social_demo.domain.UserRole;
import com.app.social_demo.repository.PostRepository;
import com.app.social_demo.repository.UserRepository;
import com.app.social_demo.security.JwtTokenProvider;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
class PostControllerIntegrationTest {
    
    @Autowired
    private MockMvc mockMvc;
    
    @Autowired
    private UserRepository userRepository;
    
    @Autowired
    private PostRepository postRepository;
    
    @Autowired
    private PasswordEncoder passwordEncoder;
    
    @Autowired
    private JwtTokenProvider jwtTokenProvider;
    
    @Autowired
    private UserDetailsService userDetailsService;
    
    private User testUser;
    private String authToken;
    
    @BeforeEach
    void setUp() {
        userRepository.deleteAll();
        postRepository.deleteAll();
        
        testUser = User.builder()
                .username("testuser")
                .email("test@example.com")
                .password(passwordEncoder.encode("password123"))
                .role(UserRole.USER)
                .build();
        testUser = userRepository.save(testUser);
        
        authToken = jwtTokenProvider.generateToken(userDetailsService.loadUserByUsername("testuser"));
    }
    
    @Test
    void createPost_Success() throws Exception {
        mockMvc.perform(post("/api/posts")
                .header("Authorization", "Bearer " + authToken)
                .contentType(MediaType.MULTIPART_FORM_DATA)
                .param("content", "Test post content"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.content").value("Test post content"))
                .andExpect(jsonPath("$.status").value("UNDER_APPROVAL"));
    }
    
    @Test
    void createPost_Unauthorized_ReturnsUnauthorized() throws Exception {
        // When no authentication is provided, Spring Security may return 401 or 403
        mockMvc.perform(post("/api/posts")
                .contentType(MediaType.MULTIPART_FORM_DATA)
                .param("content", "Test post content"))
                .andExpect(status().is4xxClientError());
    }
    
    @Test
    void getFeed_Success() throws Exception {
        // Create approved post
        Post approvedPost = Post.builder()
                .user(testUser)
                .content("Approved post")
                .status(PostStatus.APPROVED)
                .build();
        postRepository.save(approvedPost);
        
        mockMvc.perform(get("/api/posts/feed")
                .param("page", "0")
                .param("size", "20"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content").isArray())
                .andExpect(jsonPath("$.content[0].status").value("APPROVED"));
    }
    
    @Test
    void getFeed_OnlyApprovedPosts() throws Exception {
        // Create both approved and pending posts
        Post approvedPost = Post.builder()
                .user(testUser)
                .content("Approved post")
                .status(PostStatus.APPROVED)
                .build();
        postRepository.save(approvedPost);
        
        Post pendingPost = Post.builder()
                .user(testUser)
                .content("Pending post")
                .status(PostStatus.UNDER_APPROVAL)
                .build();
        postRepository.save(pendingPost);
        
        mockMvc.perform(get("/api/posts/feed"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content").isArray())
                .andExpect(jsonPath("$.content[?(@.status != 'APPROVED')]").doesNotExist());
    }
    
    @Test
    void getMyPosts_Success() throws Exception {
        Post myPost = Post.builder()
                .user(testUser)
                .content("My post")
                .status(PostStatus.UNDER_APPROVAL)
                .build();
        postRepository.save(myPost);
        
        mockMvc.perform(get("/api/posts/my-posts")
                .header("Authorization", "Bearer " + authToken)
                .param("page", "0")
                .param("size", "20"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content").isArray())
                .andExpect(jsonPath("$.content[0].content").value("My post"));
    }
}

