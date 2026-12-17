package com.taniconnect.backend.service;

import com.taniconnect.backend.dto.CreatePostRequest;
import com.taniconnect.backend.dto.PostMediaResponse;
import com.taniconnect.backend.dto.PostResponse;
import com.taniconnect.backend.dto.UpdatePostRequest;
import com.taniconnect.backend.entity.Post;
import com.taniconnect.backend.entity.User;
import com.taniconnect.backend.repository.PostCommentRepository;
import com.taniconnect.backend.repository.PostLikeRepository;
import com.taniconnect.backend.repository.PostMediaRepository;
import com.taniconnect.backend.repository.PostRepository;
import com.taniconnect.backend.repository.PostShareRepository;
import com.taniconnect.backend.repository.UserRepository;
import com.taniconnect.backend.repository.FollowRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class PostService {

    private final PostRepository postRepository;
    private final UserRepository userRepository;
    private final PostLikeRepository postLikeRepository;
    private final PostCommentRepository postCommentRepository;
    private final PostMediaRepository postMediaRepository;
    private final PostShareRepository postShareRepository;
    private final FollowRepository followRepository;
    private final NotificationService notificationService;

    public PostService(
            PostRepository postRepository,
            UserRepository userRepository,
            PostLikeRepository postLikeRepository,
            PostCommentRepository postCommentRepository,
            PostMediaRepository postMediaRepository,
            PostShareRepository postShareRepository,
            FollowRepository followRepository,
            NotificationService notificationService
    ) {
        this.postRepository = postRepository;
        this.userRepository = userRepository;
        this.postLikeRepository = postLikeRepository;
        this.postCommentRepository = postCommentRepository;
        this.postMediaRepository = postMediaRepository;
        this.postShareRepository = postShareRepository;
        this.followRepository = followRepository;
        this.notificationService = notificationService;
    }

    @Transactional
    public PostResponse createPost(String username, CreatePostRequest request) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("User tidak ditemukan"));

        Post post = new Post();
        post.setUser(user);
        post.setContent(request.content());
        post.setPostType(request.postType());

        Post savedPost = postRepository.save(post);

        followRepository.findByFollowingIdOrderByCreatedAtDesc(user.getId())
                .forEach(follow -> notificationService.createNotification(
                        follow.getFollower().getId(),
                        "Postingan baru",
                        user.getUsername() + " membuat postingan baru.",
                        "NEW_POST",
                        savedPost.getId(),
                        "POST"
                ));

        return toResponse(savedPost, user.getId());
    }

    @Transactional(readOnly = true)
    public Page<PostResponse> getAllPosts(String username, int page, int size) {
        validatePage(page, size);

        User user = findUser(username);
        Pageable pageable = PageRequest.of(
                page, size, Sort.by("createdAt").descending()
        );

        Page<Post> posts = postRepository.findAllByOrderByCreatedAtDesc(pageable);
        return toPostResponsePage(posts, user.getId());
    }

    @Transactional(readOnly = true)
    public Page<PostResponse> getFollowingPosts(
            String username, int page, int size
    ) {
        validatePage(page, size);

        User user = findUser(username);
        Pageable pageable = PageRequest.of(page, size);
        Page<Post> posts = postRepository.findFollowingPosts(user.getId(), pageable);

        return toPostResponsePage(posts, user.getId());
    }

    @Transactional(readOnly = true)
    public Page<PostResponse> getForYouPosts(
            String username, int page, int size
    ) {
        validatePage(page, size);

        User user = findUser(username);
        Pageable pageable = PageRequest.of(page, size);
        Page<Post> posts = postRepository.findForYouPosts(pageable);

        return toPostResponsePage(posts, user.getId());
    }

    @Transactional
    public PostResponse updatePost(
            Long postId, String username, UpdatePostRequest request
    ) {
        User user = findUser(username);
        Post post = postRepository.findById(postId)
                .orElseThrow(() -> new RuntimeException("Post tidak ditemukan"));

        if (!post.getUser().getId().equals(user.getId())) {
            throw new RuntimeException("Anda tidak memiliki izin mengedit post ini");
        }

        post.setContent(request.content());
        post.setPostType(request.postType());

        return toResponse(post, user.getId());
    }

    @Transactional
    public void deletePost(Long postId, String username) {
        User user = findUser(username);
        Post post = postRepository.findById(postId)
                .orElseThrow(() -> new RuntimeException("Post tidak ditemukan"));

        if (!post.getUser().getId().equals(user.getId())) {
            throw new RuntimeException("Anda tidak memiliki izin menghapus post ini");
        }

        postRepository.delete(post);
    }

    @Transactional(readOnly = true)
    public List<PostResponse> getMyPosts(String username) {
        User user = findUser(username);
        List<Post> posts = postRepository.findByUserIdOrderByCreatedAtDesc(user.getId());

        return toResponses(posts, user.getId());
    }

    private User findUser(String username) {
        return userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("User tidak ditemukan"));
    }

    private void validatePage(int page, int size) {
        if (page < 0 || size < 1 || size > 50) {
            throw new IllegalArgumentException(
                    "Page harus >= 0 dan size harus antara 1-50"
            );
        }
    }

    private Page<PostResponse> toPostResponsePage(
            Page<Post> posts,
            Long currentUserId
    ) {
        List<PostResponse> content = toResponses(posts.getContent(), currentUserId);
        return new PageImpl<>(content, posts.getPageable(), posts.getTotalElements());
    }

    /**
     * Builds post responses using batch queries instead of issuing multiple
     * count, like-status, and media queries for every individual post.
     */
    private List<PostResponse> toResponses(List<Post> posts, Long currentUserId) {
        if (posts.isEmpty()) {
            return List.of();
        }

        List<Long> postIds = posts.stream().map(Post::getId).toList();

        Map<Long, Long> likeCounts = toCountMap(
                postLikeRepository.countLikesByPostIds(postIds)
        );
        Map<Long, Long> commentCounts = toCountMap(
                postCommentRepository.countCommentsByPostIds(postIds)
        );
        Map<Long, Long> shareCounts = toCountMap(
                postShareRepository.countSharesByPostIds(postIds)
        );

        Set<Long> likedPostIds = Set.copyOf(
                postLikeRepository.findLikedPostIdsByUser(postIds, currentUserId)
        );

        Map<Long, List<PostMediaResponse>> mediaByPostId =
                postMediaRepository.findByPostIdInOrderByDisplayOrderAsc(postIds)
                        .stream()
                        .collect(Collectors.groupingBy(
                                media -> media.getPost().getId(),
                                HashMap::new,
                                Collectors.mapping(media -> new PostMediaResponse(
                                        media.getId(),
                                        media.getPost().getId(),
                                        media.getMediaUrl(),
                                        media.getMediaType(),
                                        media.getDisplayOrder(),
                                        media.getCreatedAt()
                                ), Collectors.toList())
                        ));

        return posts.stream()
                .map(post -> new PostResponse(
                        post.getId(),
                        post.getUser().getId(),
                        post.getUser().getUsername(),
                        post.getContent(),
                        post.getPostType(),
                        post.getCreatedAt(),
                        post.getUpdatedAt(),
                        likeCounts.getOrDefault(post.getId(), 0L),
                        commentCounts.getOrDefault(post.getId(), 0L),
                        shareCounts.getOrDefault(post.getId(), 0L),
                        likedPostIds.contains(post.getId()),
                        mediaByPostId.getOrDefault(post.getId(), List.of())
                ))
                .toList();
    }

    private Map<Long, Long> toCountMap(List<Object[]> rows) {
        return rows.stream().collect(Collectors.toMap(
                row -> (Long) row[0],
                row -> ((Number) row[1]).longValue()
        ));
    }

    private PostResponse toResponse(Post post, Long currentUserId) {
        return toResponses(List.of(post), currentUserId).get(0);
    }
}
