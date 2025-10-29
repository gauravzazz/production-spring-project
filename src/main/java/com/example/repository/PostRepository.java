package com.example.repository;

import com.example.model.Post;
import com.example.model.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * Repository interface for Post entity operations.
 * Demonstrates complex queries for blog functionality.
 */
@Repository
public interface PostRepository extends JpaRepository<Post, Long> {

    /**
     * Find all published posts ordered by creation date.
     * @param pageable pagination information
     * @return page of published posts
     */
    Page<Post> findByPublishedTrueOrderByCreatedAtDesc(Pageable pageable);
    
    /**
     * Find all published posts.
     * @param pageable pagination information
     * @return page of published posts
     */
    Page<Post> findByPublishedTrue(Pageable pageable);

    /**
     * Find posts by author.
     * @param author the author to search for
     * @param pageable pagination information
     * @return page of posts by the specified author
     */
    Page<Post> findByAuthor(User author, Pageable pageable);

    /**
     * Find published posts by author.
     * @param author the author to search for
     * @param pageable pagination information
     * @return page of published posts by the specified author
     */
    Page<Post> findByAuthorAndPublishedTrue(User author, Pageable pageable);

    /**
     * Find posts by tag name.
     * @param tagName the tag name to search for
     * @param pageable pagination information
     * @return page of posts with the specified tag
     */
    @Query("SELECT p FROM Post p JOIN p.tags t WHERE t.name = :tagName AND p.published = true")
    Page<Post> findByTagName(@Param("tagName") String tagName, Pageable pageable);
    
    /**
     * Find posts by tag name and published status.
     * @param tagName the tag name to search for
     * @param pageable pagination information
     * @return page of published posts with the specified tag
     */
    Page<Post> findByTagsNameAndPublishedTrue(String tagName, Pageable pageable);

    /**
     * Search published posts by title or content.
     * @param searchTerm the search term
     * @param pageable pagination information
     * @return page of matching published posts
     */
    @Query("SELECT p FROM Post p WHERE p.published = true AND " +
           "(LOWER(p.title) LIKE LOWER(CONCAT('%', :searchTerm, '%')) OR " +
           "LOWER(p.content) LIKE LOWER(CONCAT('%', :searchTerm, '%')) OR " +
           "LOWER(p.summary) LIKE LOWER(CONCAT('%', :searchTerm, '%')))")
    Page<Post> searchPublishedPosts(@Param("searchTerm") String searchTerm, Pageable pageable);
    
    /**
     * Find posts by title or content containing search terms and published status.
     * @param title the title search term
     * @param content the content search term
     * @param pageable pagination information
     * @return page of matching published posts
     */
    Page<Post> findByTitleContainingIgnoreCaseOrContentContainingIgnoreCaseAndPublishedTrue(
            String title, String content, Pageable pageable);

    /**
     * Find posts created between two dates.
     * @param startDate the start date
     * @param endDate the end date
     * @param pageable pagination information
     * @return page of posts created in the specified date range
     */
    Page<Post> findByCreatedAtBetweenAndPublishedTrue(
            LocalDateTime startDate, 
            LocalDateTime endDate, 
            Pageable pageable);

    /**
     * Find most viewed published posts.
     * @param pageable pagination information
     * @return page of most viewed published posts
     */
    Page<Post> findByPublishedTrueOrderByViewCountDesc(Pageable pageable);
    
    /**
     * Find most viewed posts.
     * @param pageable pagination information
     * @return page of most viewed posts
     */
    @Query("SELECT p FROM Post p ORDER BY p.viewCount DESC")
    Page<Post> findMostViewedPosts(Pageable pageable);

    /**
     * Find posts with comments count greater than specified value.
     * @param commentCount the minimum comment count
     * @return list of posts with more comments than specified
     */
    @Query("SELECT p FROM Post p WHERE SIZE(p.comments) > :commentCount AND p.published = true")
    List<Post> findPostsWithCommentsGreaterThan(@Param("commentCount") int commentCount);

    /**
     * Count published posts by author.
     * @param author the author
     * @return count of published posts by the author
     */
    long countByAuthorAndPublishedTrue(User author);

    /**
     * Increment view count for a post.
     * @param postId the post ID
     */
    @Modifying
    @Query("UPDATE Post p SET p.viewCount = p.viewCount + 1 WHERE p.id = :postId")
    void incrementViewCount(@Param("postId") Long postId);

    /**
     * Find recent posts by author.
     * @param author the author
     * @param days the number of days to look back
     * @return list of recent posts by the author
     */
    @Query("SELECT p FROM Post p WHERE p.author = :author AND " +
           "p.createdAt >= :sinceDate ORDER BY p.createdAt DESC")
    List<Post> findRecentPostsByAuthor(
            @Param("author") User author, 
            @Param("sinceDate") LocalDateTime sinceDate);

    /**
     * Find posts that need moderation (unpublished posts).
     * @param pageable pagination information
     * @return page of unpublished posts
     */
    Page<Post> findByPublishedFalseOrderByCreatedAtDesc(Pageable pageable);

    /**
     * Find related posts by tags (excluding the current post).
     * @param postId the current post ID
     * @param tagNames the tag names to match
     * @param pageable pagination information
     * @return page of related posts
     */
    @Query("SELECT DISTINCT p FROM Post p JOIN p.tags t WHERE " +
           "t.name IN :tagNames AND p.id != :postId AND p.published = true " +
           "ORDER BY p.createdAt DESC")
    Page<Post> findRelatedPosts(
            @Param("postId") Long postId, 
            @Param("tagNames") List<String> tagNames, 
            Pageable pageable);
}