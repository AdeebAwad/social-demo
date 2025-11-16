package com.app.social_demo.controller;

import com.app.social_demo.domain.Post;
import com.app.social_demo.domain.PostStatus;
import com.app.social_demo.domain.User;
import com.app.social_demo.domain.UserRole;
import com.app.social_demo.dto.ModerationActionRequest;
import com.app.social_demo.repository.PostRepository;
import com.app.social_demo.repository.UserRepository;
import com.app.social_demo.security.JwtTokenProvider;
import com.fasterxml.jackson.databind.ObjectMapper;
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
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
class AdminControllerIntegrationTest {
    
    @Autowired
    private MockMvc mockMvc;
    
    @Autowired
    private ObjectMapper objectMapper;
    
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
    
    private User adminUser;
    private User regularUser;
    private String adminToken;
    private String userToken;
    
    @BeforeEach
    void setUp() {
        userRepository.deleteAll();
        postRepository.deleteAll();
        
        adminUser = User.builder()
                .username("admin")
                .email("admin@example.com")
                .password(passwordEncoder.encode("password123"))
                .role(UserRole.ADMIN)
                .build();
        adminUser = userRepository.save(adminUser);
        
        regularUser = User.builder()
                .username("user")
                .email("user@example.com")
                .password(passwordEncoder.encode("password123"))
                .role(UserRole.USER)
                .build();
        regularUser = userRepository.save(regularUser);
        
        adminToken = jwtTokenProvider.generateToken(userDetailsService.loadUserByUsername("admin"));
        userToken = jwtTokenProvider.generateToken(userDetailsService.loadUserByUsername("user"));
    }
    
    @Test
    void getPendingPosts_AsAdmin_Success() throws Exception {
        Post pendingPost = Post.builder()
                .user(regularUser)
                .content("Pending post")
                .status(PostStatus.UNDER_APPROVAL)
                .build();
        postRepository.save(pendingPost);
        
        mockMvc.perform(get("/api/admin/posts/pending")
                .header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content").isArray())
                .andExpect(jsonPath("$.content[0].status").value("UNDER_APPROVAL"));
    }
    
    @Test
    void getPendingPosts_AsUser_ReturnsForbidden() throws Exception {
        mockMvc.perform(get("/api/admin/posts/pending")
                .header("Authorization", "Bearer " + userToken))
                .andExpect(status().isForbidden());
    }
    
    @Test
    void approvePost_AsAdmin_Success() throws Exception {
        Post pendingPost = Post.builder()
                .user(regularUser)
                .content("Pending post")
                .status(PostStatus.UNDER_APPROVAL)
                .build();
        pendingPost = postRepository.save(pendingPost);
        
        mockMvc.perform(put("/api/admin/posts/" + pendingPost.getId() + "/approve")
                .header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("APPROVED"));
    }
    
    @Test
    void rejectPost_AsAdmin_Success() throws Exception {
        Post pendingPost = Post.builder()
                .user(regularUser)
                .content("Pending post")
                .status(PostStatus.UNDER_APPROVAL)
                .build();
        pendingPost = postRepository.save(pendingPost);
        
        ModerationActionRequest request = new ModerationActionRequest();
        request.setRejectionReason("Inappropriate content");
        
        mockMvc.perform(put("/api/admin/posts/" + pendingPost.getId() + "/reject")
                .header("Authorization", "Bearer " + adminToken)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("REJECTED"))
                .andExpect(jsonPath("$.rejectionReason").value("Inappropriate content"));
    }
}

