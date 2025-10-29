package com.example.service;

import com.example.dto.PagedResponse;
import com.example.dto.PostRequest;
import com.example.dto.PostResponse;
import com.example.exception.BadRequestException;
import com.example.exception.ResourceNotFoundException;
import com.example.model.Post;
import com.example.model.Tag;
import com.example.model.User;
import com.example.repository.PostRepository;
import com.example.repository.TagRepository;
import com.example.repository.UserRepository;
import com.example.security.UserPrincipal;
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
import org.springframework.data.domain.Sort;

import java.time.LocalDateTime;
import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class PostServiceTest {

    @Mock
    private PostRepository postRepository;

    @Mock
    private TagRepository tagRepository;

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private PostService postService;

    private Post testPost;
    private User testUser;
    private Tag testTag;
    private PostRequest postRequest;
    private UserPrincipal testUserPrincipal;

    @BeforeEach
    void setUp() {
        testUser = new User();
        testUser.setId(1L);
        testUser.setUsername("testuser");
        testUser.setEmail("test@example.com");

        testUserPrincipal = UserPrincipal.create(testUser);

        testTag = new Tag();
        testTag.setId(1L);
        testTag.setName("technology");

        testPost = new Post();
        testPost.setId(1L);
        testPost.setTitle("Test Post");
        testPost.setContent("This is a test post content");
        testPost.setSummary("Test summary");
        testPost.setPublished(true);
        testPost.setViewCount(0L);
        testPost.setAuthor(testUser);
        testPost.setTags(new HashSet<>(Arrays.asList(testTag)));
        testPost.setCreatedAt(LocalDateTime.now());
        testPost.setUpdatedAt(LocalDateTime.now());

        postRequest = new PostRequest();
        postRequest.setTitle("Test Post");
        postRequest.setContent("This is a test post content");
        postRequest.setSummary("Test summary");
        postRequest.setPublished(true);
        postRequest.setTags(new HashSet<>(Arrays.asList("technology")));
    }

    @Test
    void getAllPosts_ShouldReturnPagedResponse() {
        // Given
        List<Post> posts = Arrays.asList(testPost);
        Page<Post> postPage = new PageImpl<>(posts, PageRequest.of(0, 10), 1);
        when(postRepository.findByPublishedTrue(any(Pageable.class))).thenReturn(postPage);

        // When
        PagedResponse<PostResponse> result = postService.getAllPosts(0, 10);

        // Then
        assertNotNull(result);
        assertEquals(1, result.getContent().size());
        assertEquals(0, result.getPage());
        assertEquals(10, result.getSize());
        assertEquals(1, result.getTotalElements());
    }

    @Test
    void getPostById_ShouldReturnPost() {
        // Given
        when(postRepository.findById(1L)).thenReturn(Optional.of(testPost));

        // When
        PostResponse result = postService.getPostById(1L);

        // Then
        assertNotNull(result);
        assertEquals(testPost.getId(), result.getId());
        assertEquals(testPost.getTitle(), result.getTitle());
        assertEquals(testPost.getContent(), result.getContent());
    }

    @Test
    void getPostById_ShouldThrowExceptionWhenPostNotFound() {
        // Given
        when(postRepository.findById(1L)).thenReturn(Optional.empty());

        // When & Then
        assertThrows(ResourceNotFoundException.class, () -> postService.getPostById(1L));
    }

    @Test
    void createPost_ShouldCreatePostSuccessfully() {
        // Given
        when(userRepository.findById(1L)).thenReturn(Optional.of(testUser));
        when(tagRepository.findByName("technology")).thenReturn(Optional.of(testTag));
        when(postRepository.save(any(Post.class))).thenReturn(testPost);

        // When
        PostResponse result = postService.createPost(postRequest, testUserPrincipal);

        // Then
        assertNotNull(result);
        assertEquals(postRequest.getTitle(), result.getTitle());
        assertEquals(postRequest.getContent(), result.getContent());
        verify(postRepository).save(any(Post.class));
    }

    @Test
    void createPost_ShouldCreateNewTagWhenNotExists() {
        // Given
        when(userRepository.findById(1L)).thenReturn(Optional.of(testUser));
        when(tagRepository.findByName("newtag")).thenReturn(Optional.empty());
        when(tagRepository.save(any(Tag.class))).thenReturn(testTag);
        when(postRepository.save(any(Post.class))).thenReturn(testPost);

        postRequest.setTags(new HashSet<>(Arrays.asList("newtag")));

        // When
        PostResponse result = postService.createPost(postRequest, testUserPrincipal);

        // Then
        assertNotNull(result);
        verify(tagRepository).save(any(Tag.class));
        verify(postRepository).save(any(Post.class));
    }

    @Test
    void updatePost_ShouldUpdatePostSuccessfully() {
        // Given
        when(postRepository.findById(1L)).thenReturn(Optional.of(testPost));
        when(tagRepository.findByName("technology")).thenReturn(Optional.of(testTag));
        when(postRepository.save(any(Post.class))).thenReturn(testPost);

        PostRequest updateRequest = new PostRequest();
        updateRequest.setTitle("Updated Title");
        updateRequest.setContent("Updated content");
        updateRequest.setSummary("Updated summary");
        updateRequest.setPublished(false);
        updateRequest.setTags(new HashSet<>(Arrays.asList("technology")));

        // When
        PostResponse result = postService.updatePost(1L, updateRequest, testUserPrincipal);

        // Then
        assertNotNull(result);
        verify(postRepository).save(any(Post.class));
    }

    @Test
    void updatePost_ShouldThrowExceptionWhenUserNotAuthor() {
        // Given
        when(postRepository.findById(1L)).thenReturn(Optional.of(testPost));

        PostRequest updateRequest = new PostRequest();
        updateRequest.setTitle("Updated Title");

        User otherUser = new User();
        otherUser.setId(2L);
        otherUser.setUsername("otheruser");
        UserPrincipal otherUserPrincipal = UserPrincipal.create(otherUser);

        // When & Then
        assertThrows(BadRequestException.class, 
            () -> postService.updatePost(1L, updateRequest, otherUserPrincipal));
        verify(postRepository, never()).save(any(Post.class));
    }

    @Test
    void deletePost_ShouldDeletePostSuccessfully() {
        // Given
        when(postRepository.findById(1L)).thenReturn(Optional.of(testPost));

        // When
        postService.deletePost(1L, testUserPrincipal);

        // Then
        verify(postRepository).delete(testPost);
    }

    @Test
    void deletePost_ShouldThrowExceptionWhenUserNotAuthor() {
        // Given
        when(postRepository.findById(1L)).thenReturn(Optional.of(testPost));
        User differentUser = new User();
        differentUser.setId(2L);
        differentUser.setUsername("differentuser");
        UserPrincipal differentUserPrincipal = UserPrincipal.create(differentUser);

        // When & Then
        assertThrows(BadRequestException.class, 
            () -> postService.deletePost(1L, differentUserPrincipal));
        verify(postRepository, never()).delete(any(Post.class));
    }

    @Test
    void getPostsByAuthor_ShouldReturnPagedResponse() {
        // Given
        User author = new User();
        author.setUsername("testuser");
        List<Post> posts = Arrays.asList(testPost);
        Page<Post> postPage = new PageImpl<>(posts, PageRequest.of(0, 10), 1);
        when(postRepository.findByAuthorAndPublishedTrue(eq(author), any(Pageable.class)))
            .thenReturn(postPage);
        when(userRepository.findByUsername("testuser")).thenReturn(Optional.of(author));

        // When
        PagedResponse<PostResponse> result = postService.getPostsByAuthor("testuser", 0, 10);

        // Then
        assertNotNull(result);
        assertEquals(1, result.getContent().size());
        assertEquals(testUser.getUsername(), result.getContent().get(0).getAuthor().getUsername());
    }

    @Test
    void getPostsByTag_ShouldReturnPagedResponse() {
        // Given
        List<Post> posts = Arrays.asList(testPost);
        Page<Post> postPage = new PageImpl<>(posts, PageRequest.of(0, 10), 1);
        when(postRepository.findByTagsNameAndPublishedTrue(eq("technology"), any(Pageable.class)))
            .thenReturn(postPage);

        // When
        PagedResponse<PostResponse> result = postService.getPostsByTag("technology", 0, 10);

        // Then
        assertNotNull(result);
        assertEquals(1, result.getContent().size());
        assertTrue(result.getContent().get(0).getTags().contains("technology"));
    }

    @Test
    void searchPosts_ShouldReturnPagedResponse() {
        // Given
        List<Post> posts = Arrays.asList(testPost);
        Page<Post> postPage = new PageImpl<>(posts, PageRequest.of(0, 10), 1);
        when(postRepository.findByTitleContainingIgnoreCaseOrContentContainingIgnoreCaseAndPublishedTrue(
            eq("test"), eq("test"), any(Pageable.class))).thenReturn(postPage);

        // When
        PagedResponse<PostResponse> result = postService.searchPosts("test", 0, 10);

        // Then
        assertNotNull(result);
        assertEquals(1, result.getContent().size());
    }

    @Test
    void getPopularPosts_ShouldReturnPagedResponse() {
        // Given
        List<Post> posts = Arrays.asList(testPost);
        Page<Post> postPage = new PageImpl<>(posts, PageRequest.of(0, 10), 1);
        when(postRepository.findByPublishedTrueOrderByViewCountDesc(any(Pageable.class)))
            .thenReturn(postPage);

        // When
        PagedResponse<PostResponse> result = postService.getPopularPosts(0, 10);

        // Then
        assertNotNull(result);
        assertEquals(1, result.getContent().size());
    }

    @Test
    void incrementViewCount_ShouldIncrementSuccessfully() {
        // Given
        when(postRepository.findById(1L)).thenReturn(Optional.of(testPost));
        when(postRepository.save(any(Post.class))).thenReturn(testPost);

        // When
        postService.incrementViewCount(1L);

        // Then
        verify(postRepository).save(any(Post.class));
    }

    @Test
    void incrementViewCount_ShouldThrowExceptionWhenPostNotFound() {
        // Given
        when(postRepository.findById(1L)).thenReturn(Optional.empty());

        // When & Then
        assertThrows(ResourceNotFoundException.class, 
            () -> postService.incrementViewCount(1L));
        verify(postRepository, never()).save(any(Post.class));
    }
}