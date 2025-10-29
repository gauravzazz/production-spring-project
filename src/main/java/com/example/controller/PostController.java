package com.example.controller;

import com.example.dto.ApiResponse;
import com.example.dto.PagedResponse;
import com.example.dto.PostRequest;
import com.example.dto.PostResponse;
import com.example.security.CurrentUser;
import com.example.security.UserPrincipal;
import com.example.service.PostService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import jakarta.validation.Valid;
import java.net.URI;
import java.util.List;

/**
 * REST controller for post management.
 */
@RestController
@RequestMapping("/api/posts")
public class PostController {

    private static final Logger logger = LoggerFactory.getLogger(PostController.class);

    @Autowired
    private PostService postService;

    @GetMapping
    public PagedResponse<PostResponse> getPosts(
            @RequestParam(value = "page", defaultValue = "0") int page,
            @RequestParam(value = "size", defaultValue = "10") int size) {
        return postService.getAllPosts(page, size);
    }

    @GetMapping("/{postId}")
    public PostResponse getPost(@PathVariable Long postId) {
        return postService.getPostById(postId);
    }

    @PostMapping
    @PreAuthorize("hasRole('USER')")
    public ResponseEntity<?> createPost(@Valid @RequestBody PostRequest postRequest,
                                       @CurrentUser UserPrincipal currentUser) {
        PostResponse postResponse = postService.createPost(postRequest, currentUser);

        URI location = ServletUriComponentsBuilder
                .fromCurrentRequest().path("/{postId}")
                .buildAndExpand(postResponse.getId()).toUri();

        return ResponseEntity.created(location)
                .body(new ApiResponse(true, "Post created successfully"));
    }

    @PutMapping("/{postId}")
    @PreAuthorize("hasRole('USER')")
    public ResponseEntity<?> updatePost(@PathVariable Long postId,
                                       @Valid @RequestBody PostRequest postRequest,
                                       @CurrentUser UserPrincipal currentUser) {
        PostResponse postResponse = postService.updatePost(postId, postRequest, currentUser);

        return ResponseEntity.ok(new ApiResponse(true, "Post updated successfully"));
    }

    @DeleteMapping("/{postId}")
    @PreAuthorize("hasRole('USER')")
    public ResponseEntity<?> deletePost(@PathVariable Long postId,
                                       @CurrentUser UserPrincipal currentUser) {
        postService.deletePost(postId, currentUser);

        return ResponseEntity.ok(new ApiResponse(true, "Post deleted successfully"));
    }

    @GetMapping("/author/{username}")
    public PagedResponse<PostResponse> getPostsByAuthor(
            @PathVariable(value = "username") String username,
            @RequestParam(value = "page", defaultValue = "0") int page,
            @RequestParam(value = "size", defaultValue = "10") int size) {
        return postService.getPostsByAuthor(username, page, size);
    }

    @GetMapping("/tag/{tagName}")
    public PagedResponse<PostResponse> getPostsByTag(
            @PathVariable(value = "tagName") String tagName,
            @RequestParam(value = "page", defaultValue = "0") int page,
            @RequestParam(value = "size", defaultValue = "10") int size) {
        return postService.getPostsByTag(tagName, page, size);
    }

    @GetMapping("/search")
    public PagedResponse<PostResponse> searchPosts(
            @RequestParam(value = "q") String query,
            @RequestParam(value = "page", defaultValue = "0") int page,
            @RequestParam(value = "size", defaultValue = "10") int size) {
        return postService.searchPosts(query, page, size);
    }

    @GetMapping("/popular")
    public List<PostResponse> getMostViewedPosts(
            @RequestParam(value = "limit", defaultValue = "10") int limit) {
        return postService.getMostViewedPosts(limit);
    }
}