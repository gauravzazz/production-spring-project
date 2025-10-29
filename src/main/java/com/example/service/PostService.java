package com.example.service;

import com.example.dto.PostRequest;
import com.example.dto.PostResponse;
import com.example.dto.PagedResponse;
import com.example.dto.UserSummary;
import com.example.exception.BadRequestException;
import com.example.exception.ResourceNotFoundException;
import com.example.model.Post;
import com.example.model.Tag;
import com.example.model.User;
import com.example.repository.PostRepository;
import com.example.repository.TagRepository;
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

import java.time.Instant;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * Service for managing posts.
 */
@Service
@Transactional
public class PostService {

    private static final Logger logger = LoggerFactory.getLogger(PostService.class);

    @Autowired
    private PostRepository postRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private TagRepository tagRepository;

    public PagedResponse<PostResponse> getAllPosts(int page, int size) {
        validatePageNumberAndSize(page, size);

        Pageable pageable = PageRequest.of(page, size, Sort.Direction.DESC, "createdAt");
        Page<Post> posts = postRepository.findByPublishedTrue(pageable);

        return createPagedResponse(posts);
    }

    public PagedResponse<PostResponse> getPostsByAuthor(String username, int page, int size) {
        validatePageNumberAndSize(page, size);

        User author = userRepository.findByUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException("User", "username", username));

        Pageable pageable = PageRequest.of(page, size, Sort.Direction.DESC, "createdAt");
        Page<Post> posts = postRepository.findByAuthorAndPublishedTrue(author, pageable);

        return createPagedResponse(posts);
    }

    public PagedResponse<PostResponse> getPostsByTag(String tagName, int page, int size) {
        validatePageNumberAndSize(page, size);

        Pageable pageable = PageRequest.of(page, size, Sort.Direction.DESC, "createdAt");
        Page<Post> posts = postRepository.findByTagsNameAndPublishedTrue(tagName, pageable);

        return createPagedResponse(posts);
    }

    public PostResponse getPostById(Long id) {
        Post post = postRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Post", "id", id));

        if (!post.getPublished()) {
            throw new ResourceNotFoundException("Post", "id", id);
        }

        // Increment view count
        postRepository.incrementViewCount(id);
        post.setViewCount(post.getViewCount() + 1);

        return mapToPostResponse(post);
    }

    public PostResponse createPost(PostRequest postRequest, UserPrincipal currentUser) {
        User author = userRepository.findById(currentUser.getId())
                .orElseThrow(() -> new ResourceNotFoundException("User", "id", currentUser.getId()));

        Post post = new Post();
        post.setTitle(postRequest.getTitle());
        post.setContent(postRequest.getContent());
        post.setSummary(postRequest.getSummary());
        post.setPublished(postRequest.getPublished());
        post.setAuthor(author);
        post.setViewCount(0L);

        // Handle tags
        if (postRequest.getTags() != null && !postRequest.getTags().isEmpty()) {
            Set<Tag> tags = new HashSet<>();
            for (String tagName : postRequest.getTags()) {
                Tag tag = tagRepository.findByName(tagName)
                        .orElseGet(() -> {
                            Tag newTag = new Tag();
                            newTag.setName(tagName);
                            newTag.setDescription("Auto-generated tag for: " + tagName);
                            return tagRepository.save(newTag);
                        });
                tags.add(tag);
            }
            post.setTags(tags);
        }

        Post savedPost = postRepository.save(post);
        logger.info("Created new post with id: {} by user: {}", savedPost.getId(), currentUser.getUsername());

        return mapToPostResponse(savedPost);
    }

    public PostResponse updatePost(Long id, PostRequest postRequest, UserPrincipal currentUser) {
        Post post = postRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Post", "id", id));

        // Check if current user is the author or has admin role
        if (!post.getAuthor().getId().equals(currentUser.getId()) && 
            !currentUser.getAuthorities().stream()
                .anyMatch(auth -> auth.getAuthority().equals("ROLE_ADMIN"))) {
            throw new BadRequestException("You don't have permission to update this post");
        }

        post.setTitle(postRequest.getTitle());
        post.setContent(postRequest.getContent());
        post.setSummary(postRequest.getSummary());
        post.setPublished(postRequest.getPublished());

        // Handle tags
        if (postRequest.getTags() != null) {
            Set<Tag> tags = new HashSet<>();
            for (String tagName : postRequest.getTags()) {
                Tag tag = tagRepository.findByName(tagName)
                        .orElseGet(() -> {
                            Tag newTag = new Tag();
                            newTag.setName(tagName);
                            newTag.setDescription("Auto-generated tag for: " + tagName);
                            return tagRepository.save(newTag);
                        });
                tags.add(tag);
            }
            post.setTags(tags);
        }

        Post updatedPost = postRepository.save(post);
        logger.info("Updated post with id: {} by user: {}", updatedPost.getId(), currentUser.getUsername());

        return mapToPostResponse(updatedPost);
    }

    public void deletePost(Long id, UserPrincipal currentUser) {
        Post post = postRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Post", "id", id));

        // Check if current user is the author or has admin role
        if (!post.getAuthor().getId().equals(currentUser.getId()) && 
            !currentUser.getAuthorities().stream()
                .anyMatch(auth -> auth.getAuthority().equals("ROLE_ADMIN"))) {
            throw new BadRequestException("You don't have permission to delete this post");
        }

        postRepository.delete(post);
        logger.info("Deleted post with id: {} by user: {}", id, currentUser.getUsername());
    }

    public PagedResponse<PostResponse> searchPosts(String query, int page, int size) {
        validatePageNumberAndSize(page, size);

        Pageable pageable = PageRequest.of(page, size, Sort.Direction.DESC, "createdAt");
        Page<Post> posts = postRepository.findByTitleContainingIgnoreCaseOrContentContainingIgnoreCaseAndPublishedTrue(
                query, query, pageable);

        return createPagedResponse(posts);
    }

    public List<PostResponse> getMostViewedPosts(int limit) {
        validatePageNumberAndSize(0, limit);
        Pageable pageable = PageRequest.of(0, limit, Sort.by("viewCount").descending());
        Page<Post> posts = postRepository.findMostViewedPosts(pageable);
        return posts.getContent().stream()
                .map(this::mapToPostResponse)
                .collect(Collectors.toList());
    }

    public PagedResponse<PostResponse> getPopularPosts(int page, int size) {
        validatePageNumberAndSize(page, size);
        Pageable pageable = PageRequest.of(page, size, Sort.by("viewCount").descending());
        Page<Post> posts = postRepository.findByPublishedTrueOrderByViewCountDesc(pageable);
        return createPagedResponse(posts);
    }

    public void incrementViewCount(Long postId) {
        Post post = postRepository.findById(postId)
                .orElseThrow(() -> new ResourceNotFoundException("Post", "id", postId));
        post.setViewCount(post.getViewCount() + 1);
        postRepository.save(post);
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

    private PagedResponse<PostResponse> createPagedResponse(Page<Post> posts) {
        List<PostResponse> postResponses = posts.getContent().stream()
                .map(this::mapToPostResponse)
                .collect(Collectors.toList());

        return new PagedResponse<>(postResponses, posts.getNumber(), posts.getSize(),
                posts.getTotalElements(), posts.getTotalPages(), posts.isLast());
    }

    private PostResponse mapToPostResponse(Post post) {
        UserSummary author = new UserSummary(
                post.getAuthor().getId(),
                post.getAuthor().getUsername(),
                post.getAuthor().getFirstName(),
                post.getAuthor().getLastName()
        );

        Set<String> tagNames = post.getTags().stream()
                .map(Tag::getName)
                .collect(Collectors.toSet());

        return new PostResponse(
                post.getId(),
                post.getTitle(),
                post.getContent(),
                post.getSummary(),
                post.getPublished(),
                post.getViewCount(),
                author,
                tagNames,
                post.getCreatedAt().atZone(java.time.ZoneId.systemDefault()).toInstant(),
                post.getUpdatedAt().atZone(java.time.ZoneId.systemDefault()).toInstant()
        );
    }
}