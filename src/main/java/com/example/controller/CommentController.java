package com.example.controller;

import com.example.dto.ApiResponse;
import com.example.dto.CommentRequest;
import com.example.dto.CommentResponse;
import com.example.dto.PagedResponse;
import com.example.security.CurrentUser;
import com.example.security.UserPrincipal;
import com.example.service.CommentService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import jakarta.validation.Valid;
import java.net.URI;

/**
 * REST controller for comment management.
 */
@RestController
@RequestMapping("/api")
public class CommentController {

    private static final Logger logger = LoggerFactory.getLogger(CommentController.class);

    @Autowired
    private CommentService commentService;

    @GetMapping("/posts/{postId}/comments")
    public PagedResponse<CommentResponse> getCommentsByPost(
            @PathVariable Long postId,
            @RequestParam(value = "page", defaultValue = "0") int page,
            @RequestParam(value = "size", defaultValue = "10") int size) {
        return commentService.getCommentsByPost(postId, page, size);
    }

    @PostMapping("/posts/{postId}/comments")
    @PreAuthorize("hasRole('USER')")
    public ResponseEntity<?> addComment(@PathVariable Long postId,
                                       @Valid @RequestBody CommentRequest commentRequest,
                                       @CurrentUser UserPrincipal currentUser) {
        CommentResponse commentResponse = commentService.createComment(postId, commentRequest, currentUser);

        URI location = ServletUriComponentsBuilder
                .fromCurrentRequest().path("/{commentId}")
                .buildAndExpand(commentResponse.getId()).toUri();

        return ResponseEntity.created(location)
                .body(new ApiResponse(true, "Comment added successfully"));
    }

    @PutMapping("/comments/{commentId}")
    @PreAuthorize("hasRole('USER')")
    public ResponseEntity<?> updateComment(@PathVariable Long commentId,
                                          @Valid @RequestBody CommentRequest commentRequest,
                                          @CurrentUser UserPrincipal currentUser) {
        CommentResponse commentResponse = commentService.updateComment(commentId, commentRequest, currentUser);

        return ResponseEntity.ok(new ApiResponse(true, "Comment updated successfully"));
    }

    @DeleteMapping("/comments/{commentId}")
    @PreAuthorize("hasRole('USER')")
    public ResponseEntity<?> deleteComment(@PathVariable Long commentId,
                                          @CurrentUser UserPrincipal currentUser) {
        commentService.deleteComment(commentId, currentUser);

        return ResponseEntity.ok(new ApiResponse(true, "Comment deleted successfully"));
    }

    @PostMapping("/comments/{commentId}/approve")
    @PreAuthorize("hasRole('MODERATOR') or hasRole('ADMIN')")
    public ResponseEntity<?> approveComment(@PathVariable Long commentId,
                                           @CurrentUser UserPrincipal currentUser) {
        CommentResponse commentResponse = commentService.approveComment(commentId, currentUser);

        return ResponseEntity.ok(new ApiResponse(true, "Comment approved successfully"));
    }

    @GetMapping("/comments/pending")
    @PreAuthorize("hasRole('MODERATOR') or hasRole('ADMIN')")
    public PagedResponse<CommentResponse> getPendingComments(
            @RequestParam(value = "page", defaultValue = "0") int page,
            @RequestParam(value = "size", defaultValue = "10") int size,
            @CurrentUser UserPrincipal currentUser) {
        return commentService.getPendingComments(page, size, currentUser);
    }
}