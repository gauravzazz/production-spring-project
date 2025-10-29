package com.example.service;

import com.example.dto.CommentRequest;
import com.example.dto.CommentResponse;
import com.example.dto.PagedResponse;
import com.example.dto.UserSummary;
import com.example.exception.BadRequestException;
import com.example.exception.ResourceNotFoundException;
import com.example.model.Comment;
import com.example.model.Post;
import com.example.model.User;
import com.example.repository.CommentRepository;
import com.example.repository.PostRepository;
import com.example.repository.UserRepository;
import com.example.security.UserPrincipal;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Service for managing comments.
 */
@Service
@Transactional
public class CommentService {

    private static final Logger logger = LoggerFactory.getLogger(CommentService.class);

    @Autowired
    private CommentRepository commentRepository;

    @Autowired
    private PostRepository postRepository;

    @Autowired
    private UserRepository userRepository;

    public PagedResponse<CommentResponse> getCommentsByPost(Long postId, int page, int size) {
        validatePageNumberAndSize(page, size);

        Post post = postRepository.findById(postId)
                .orElseThrow(() -> new ResourceNotFoundException("Post", "id", postId));

        Pageable pageable = PageRequest.of(page, size, Sort.Direction.ASC, "createdAt");
        Page<Comment> comments = commentRepository.findByPostAndApprovedTrueAndParentIsNull(post, pageable);

        List<CommentResponse> commentResponses = comments.getContent().stream()
                .map(this::mapToCommentResponse)
                .collect(Collectors.toList());

        return new PagedResponse<>(commentResponses, comments.getNumber(), comments.getSize(),
                comments.getTotalElements(), comments.getTotalPages(), comments.isLast());
    }

    public CommentResponse createComment(Long postId, CommentRequest commentRequest, UserPrincipal currentUser) {
        Post post = postRepository.findById(postId)
                .orElseThrow(() -> new ResourceNotFoundException("Post", "id", postId));

        User author = userRepository.findById(currentUser.getId())
                .orElseThrow(() -> new ResourceNotFoundException("User", "id", currentUser.getId()));

        Comment comment = new Comment();
        comment.setContent(commentRequest.getContent());
        comment.setPost(post);
        comment.setAuthor(author);
        comment.setApproved(false); // Comments need approval by default

        // Handle parent comment for replies
        if (commentRequest.getParentId() != null) {
            Comment parentComment = commentRepository.findById(commentRequest.getParentId())
                    .orElseThrow(() -> new ResourceNotFoundException("Comment", "id", commentRequest.getParentId()));
            
            if (!parentComment.getPost().getId().equals(postId)) {
                throw new BadRequestException("Parent comment does not belong to the specified post");
            }
            
            comment.setParent(parentComment);
        }

        Comment savedComment = commentRepository.save(comment);
        logger.info("Created new comment with id: {} for post: {} by user: {}", 
                savedComment.getId(), postId, currentUser.getUsername());

        return mapToCommentResponse(savedComment);
    }

    public CommentResponse updateComment(Long id, CommentRequest commentRequest, UserPrincipal currentUser) {
        Comment comment = commentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Comment", "id", id));

        // Check if current user is the author or has admin/moderator role
        if (!comment.getAuthor().getId().equals(currentUser.getId()) && 
            !currentUser.getAuthorities().stream()
                .anyMatch(auth -> auth.getAuthority().equals("ROLE_ADMIN") || 
                                auth.getAuthority().equals("ROLE_MODERATOR"))) {
            throw new BadRequestException("You don't have permission to update this comment");
        }

        comment.setContent(commentRequest.getContent());
        
        Comment updatedComment = commentRepository.save(comment);
        logger.info("Updated comment with id: {} by user: {}", updatedComment.getId(), currentUser.getUsername());

        return mapToCommentResponse(updatedComment);
    }

    public void deleteComment(Long id, UserPrincipal currentUser) {
        Comment comment = commentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Comment", "id", id));

        // Check if current user is the author or has admin/moderator role
        if (!comment.getAuthor().getId().equals(currentUser.getId()) && 
            !currentUser.getAuthorities().stream()
                .anyMatch(auth -> auth.getAuthority().equals("ROLE_ADMIN") || 
                                auth.getAuthority().equals("ROLE_MODERATOR"))) {
            throw new BadRequestException("You don't have permission to delete this comment");
        }

        commentRepository.delete(comment);
        logger.info("Deleted comment with id: {} by user: {}", id, currentUser.getUsername());
    }

    public CommentResponse approveComment(Long id, UserPrincipal currentUser) {
        // Only admins and moderators can approve comments
        if (!currentUser.getAuthorities().stream()
                .anyMatch(auth -> auth.getAuthority().equals("ROLE_ADMIN") || 
                                auth.getAuthority().equals("ROLE_MODERATOR"))) {
            throw new BadRequestException("You don't have permission to approve comments");
        }

        Comment comment = commentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Comment", "id", id));

        comment.setApproved(true);
        Comment approvedComment = commentRepository.save(comment);
        
        logger.info("Approved comment with id: {} by user: {}", id, currentUser.getUsername());
        return mapToCommentResponse(approvedComment);
    }

    public PagedResponse<CommentResponse> getPendingComments(int page, int size, UserPrincipal currentUser) {
        // Only admins and moderators can view pending comments
        if (!currentUser.getAuthorities().stream()
                .anyMatch(auth -> auth.getAuthority().equals("ROLE_ADMIN") || 
                                auth.getAuthority().equals("ROLE_MODERATOR"))) {
            throw new BadRequestException("You don't have permission to view pending comments");
        }

        validatePageNumberAndSize(page, size);

        Pageable pageable = PageRequest.of(page, size, Sort.Direction.DESC, "createdAt");
        Page<Comment> comments = commentRepository.findByApprovedFalse(pageable);

        List<CommentResponse> commentResponses = comments.getContent().stream()
                .map(this::mapToCommentResponse)
                .collect(Collectors.toList());

        return new PagedResponse<>(commentResponses, comments.getNumber(), comments.getSize(),
                comments.getTotalElements(), comments.getTotalPages(), comments.isLast());
    }

    private void validatePageNumberAndSize(int page, int size) {
        if (page < 0) {
            throw new BadRequestException("Page number cannot be less than zero.");
        }

        if (size <= 0) {
            throw new BadRequestException("Size number cannot be less than or equal to zero.");
        }

        if (size > 50) {
            throw new BadRequestException("Page size must not be greater than 50");
        }
    }

    private CommentResponse mapToCommentResponse(Comment comment) {
        UserSummary author = new UserSummary(
                comment.getAuthor().getId(),
                comment.getAuthor().getUsername(),
                comment.getAuthor().getFirstName(),
                comment.getAuthor().getLastName()
        );

        // Get replies for this comment
        List<CommentResponse> replies = new ArrayList<>();
        if (comment.getReplies() != null && !comment.getReplies().isEmpty()) {
            replies = comment.getReplies().stream()
                    .filter(Comment::getApproved) // Only show approved replies
                    .map(this::mapToCommentResponse)
                    .collect(Collectors.toList());
        }

        Long parentId = comment.getParent() != null ? comment.getParent().getId() : null;

        return new CommentResponse(
                comment.getId(),
                comment.getContent(),
                comment.getApproved(),
                author,
                parentId,
                replies,
                comment.getCreatedAt().atZone(java.time.ZoneId.systemDefault()).toInstant(),
                comment.getUpdatedAt().atZone(java.time.ZoneId.systemDefault()).toInstant()
        );
    }
}