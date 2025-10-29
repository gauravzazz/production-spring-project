package com.example.repository;

import com.example.model.Comment;
import com.example.model.Post;
import com.example.model.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Repository interface for Comment entity operations.
 * Handles comment management and moderation functionality.
 */
@Repository
public interface CommentRepository extends JpaRepository<Comment, Long> {

    /**
     * Find comments by post.
     * @param post the post to find comments for
     * @param pageable pagination information
     * @return page of comments for the post
     */
    Page<Comment> findByPost(Post post, Pageable pageable);

    /**
     * Find approved comments by post.
     * @param post the post to find comments for
     * @param pageable pagination information
     * @return page of approved comments for the post
     */
    Page<Comment> findByPostAndApprovedTrueOrderByCreatedAtAsc(Post post, Pageable pageable);

    /**
     * Find comments by author.
     * @param author the author to find comments for
     * @param pageable pagination information
     * @return page of comments by the author
     */
    Page<Comment> findByAuthor(User author, Pageable pageable);

    /**
     * Find pending comments (not approved).
     * @param pageable pagination information
     * @return page of pending comments
     */
    Page<Comment> findByApprovedFalseOrderByCreatedAtDesc(Pageable pageable);
    
    /**
     * Find comments that are not approved.
     * @param pageable pagination information
     * @return page of unapproved comments
     */
    Page<Comment> findByApprovedFalse(Pageable pageable);

    /**
     * Find replies to a specific comment.
     * @param parent the parent comment
     * @return list of replies to the parent comment
     */
    List<Comment> findByParentOrderByCreatedAtAsc(Comment parent);

    /**
     * Find top-level approved comments by post (parent comments only).
     * @param post the post to find comments for
     * @param pageable pagination information
     * @return page of top-level approved comments for the post
     */
    Page<Comment> findByPostAndApprovedTrueAndParentIsNull(Post post, Pageable pageable);

    /**
     * Find top-level approved comments by post (parent comments only).
     * @param post the post to find comments for
     * @param pageable pagination information
     * @return page of top-level approved comments for the post
     */
    Page<Comment> findByPostAndParentIsNullAndApprovedTrueOrderByCreatedAtAsc(
            Post post, Pageable pageable);

    /**
     * Count comments by post.
     * @param post the post to count comments for
     * @return count of comments for the post
     */
    long countByPost(Post post);

    /**
     * Count approved comments by post.
     * @param post the post to count comments for
     * @return count of approved comments for the post
     */
    long countByPostAndApprovedTrue(Post post);

    /**
     * Count comments by author.
     * @param author the author to count comments for
     * @return count of comments by the author
     */
    long countByAuthor(User author);

    /**
     * Find recent comments by author.
     * @param author the author
     * @param sinceDate the date to look back from
     * @return list of recent comments by the author
     */
    List<Comment> findByAuthorAndCreatedAtAfterOrderByCreatedAtDesc(
            User author, LocalDateTime sinceDate);

    /**
     * Search comments by content.
     * @param searchTerm the term to search for
     * @param pageable pagination information
     * @return page of matching comments
     */
    @Query("SELECT c FROM Comment c WHERE c.approved = true AND " +
           "LOWER(c.content) LIKE LOWER(CONCAT('%', :searchTerm, '%'))")
    Page<Comment> searchApprovedComments(@Param("searchTerm") String searchTerm, Pageable pageable);

    /**
     * Find comments that need moderation (created in the last N days and not approved).
     * @param sinceDate the date to look back from
     * @return list of comments needing moderation
     */
    @Query("SELECT c FROM Comment c WHERE c.approved = false AND c.createdAt >= :sinceDate " +
           "ORDER BY c.createdAt DESC")
    List<Comment> findCommentsNeedingModeration(@Param("sinceDate") LocalDateTime sinceDate);
}