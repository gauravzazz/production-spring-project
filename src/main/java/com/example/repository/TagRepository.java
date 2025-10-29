package com.example.repository;

import com.example.model.Tag;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * Repository interface for Tag entity operations.
 * Handles content categorization and tagging functionality.
 */
@Repository
public interface TagRepository extends JpaRepository<Tag, Long> {

    /**
     * Find tag by name.
     * @param name the tag name to search for
     * @return Optional containing the tag if found
     */
    Optional<Tag> findByName(String name);

    /**
     * Check if tag name exists.
     * @param name the tag name to check
     * @return true if tag name exists, false otherwise
     */
    boolean existsByName(String name);

    /**
     * Find all tags ordered by name.
     * @return list of tags ordered by name
     */
    List<Tag> findAllByOrderByNameAsc();

    /**
     * Search tags by name containing the search term.
     * @param searchTerm the term to search for
     * @return list of matching tags
     */
    @Query("SELECT t FROM Tag t WHERE LOWER(t.name) LIKE LOWER(CONCAT('%', :searchTerm, '%'))")
    List<Tag> searchByName(@Param("searchTerm") String searchTerm);

    /**
     * Find tags by post ID.
     * @param postId the post ID
     * @return list of tags associated with the post
     */
    @Query("SELECT t FROM Tag t JOIN t.posts p WHERE p.id = :postId")
    List<Tag> findByPostId(@Param("postId") Long postId);

    /**
     * Find most popular tags (by post count).
     * @param limit the maximum number of tags to return
     * @return list of popular tags
     */
    @Query("SELECT t FROM Tag t ORDER BY SIZE(t.posts) DESC")
    List<Tag> findMostPopularTags(@Param("limit") int limit);

    /**
     * Count posts for a specific tag.
     * @param tagName the tag name
     * @return count of posts with the specified tag
     */
    @Query("SELECT COUNT(p) FROM Post p JOIN p.tags t WHERE t.name = :tagName AND p.published = true")
    long countPostsByTagName(@Param("tagName") String tagName);

    /**
     * Find unused tags (tags with no posts).
     * @return list of unused tags
     */
    @Query("SELECT t FROM Tag t WHERE SIZE(t.posts) = 0")
    List<Tag> findUnusedTags();
}