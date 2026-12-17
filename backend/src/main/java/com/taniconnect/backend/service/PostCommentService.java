package com.taniconnect.backend.service;

import com.taniconnect.backend.dto.CommentResponse;
import com.taniconnect.backend.dto.CreateCommentRequest;
import com.taniconnect.backend.dto.UpdateCommentRequest;
import com.taniconnect.backend.entity.Post;
import com.taniconnect.backend.entity.PostComment;
import com.taniconnect.backend.entity.User;
import com.taniconnect.backend.repository.PostCommentRepository;
import com.taniconnect.backend.repository.PostRepository;
import com.taniconnect.backend.repository.UserRepository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class PostCommentService {

    private final PostCommentRepository commentRepository;
    private final PostRepository postRepository;
    private final UserRepository userRepository;
    private final NotificationService notificationService;

    public PostCommentService(
            PostCommentRepository commentRepository,
            PostRepository postRepository,
            UserRepository userRepository,
            NotificationService notificationService
    ) {
        this.commentRepository = commentRepository;
        this.postRepository = postRepository;
        this.userRepository = userRepository;
        this.notificationService = notificationService;
    }

    @Transactional
    public CommentResponse updateComment(
            Long commentId,
            String username,
            UpdateCommentRequest request
    ) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("User tidak ditemukan"));

        PostComment comment = commentRepository
                .findByIdAndUserId(commentId, user.getId())
                .orElseThrow(() -> new RuntimeException(
                        "Komentar tidak ditemukan atau bukan milik Anda"
                ));

        comment.setContent(request.content());

        return toResponse(comment, List.of());
    }

    @Transactional(readOnly = true)
    public long countComments(Long postId) {
        if (!postRepository.existsById(postId)) {
            throw new RuntimeException("Post tidak ditemukan");
        }

        return commentRepository.countByPostId(postId);
    }

    @Transactional
    public CommentResponse createComment(
            Long postId,
            String username,
            CreateCommentRequest request
    ) {
        Post post = postRepository.findById(postId)
                .orElseThrow(() -> new RuntimeException("Post tidak ditemukan"));

        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("User tidak ditemukan"));

        PostComment parentComment = null;

        if (request.parentCommentId() != null) {
            parentComment = commentRepository
                    .findById(request.parentCommentId())
                    .orElseThrow(() -> new RuntimeException(
                            "Komentar induk tidak ditemukan"
                    ));

            if (!parentComment.getPost().getId().equals(postId)) {
                throw new RuntimeException(
                        "Komentar induk bukan bagian dari post ini"
                );
            }
        }

        PostComment comment = new PostComment();
        comment.setPost(post);
        comment.setUser(user);
        comment.setParentComment(parentComment);
        comment.setContent(request.content());

        PostComment savedComment = commentRepository.save(comment);

        // Balasan memberi tahu penulis komentar induk; komentar utama memberi tahu pemilik post.
        User recipient = parentComment != null
                ? parentComment.getUser()
                : post.getUser();

        if (!recipient.getId().equals(user.getId())) {
            String actor = user.getUsername();
            String title = parentComment != null
                    ? "Balasan komentar baru"
                    : "Komentar baru";
            String message = parentComment != null
                    ? actor + " membalas komentar Anda."
                    : actor + " mengomentari postingan Anda.";

            notificationService.createNotification(
                    recipient.getId(),
                    title,
                    message,
                    parentComment != null ? "COMMENT_REPLY" : "NEW_COMMENT",
                    savedComment.getId(),
                    "COMMENT"
            );
        }

        return toResponse(savedComment, List.of());
    }

    @Transactional(readOnly = true)
    public List<CommentResponse> getComments(Long postId) {
        if (!postRepository.existsById(postId)) {
            throw new RuntimeException("Post tidak ditemukan");
        }

        List<PostComment> comments =
                commentRepository.findByPostIdOrderByCreatedAtAsc(postId);

        Map<Long, List<PostComment>> repliesMap = comments.stream()
                .filter(comment -> comment.getParentComment() != null)
                .collect(Collectors.groupingBy(
                        comment -> comment.getParentComment().getId(),
                        HashMap::new,
                        Collectors.toList()
                ));

        return comments.stream()
                .filter(comment -> comment.getParentComment() == null)
                .map(comment -> buildCommentTree(comment, repliesMap))
                .toList();
    }

    @Transactional
    public void deleteComment(Long commentId, String username) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("User tidak ditemukan"));

        PostComment comment = commentRepository
                .findByIdAndUserId(commentId, user.getId())
                .orElseThrow(() -> new RuntimeException(
                        "Komentar tidak ditemukan atau bukan milik Anda"
                ));

        if (!comment.getReplies().isEmpty()) {
            throw new RuntimeException(
                    "Komentar masih memiliki balasan dan tidak dapat dihapus"
            );
        }

        commentRepository.delete(comment);
    }

    private CommentResponse buildCommentTree(
            PostComment comment,
            Map<Long, List<PostComment>> repliesMap
    ) {
        List<PostComment> childComments =
                repliesMap.getOrDefault(comment.getId(), new ArrayList<>());

        List<CommentResponse> replies = childComments.stream()
                .map(child -> buildCommentTree(child, repliesMap))
                .toList();

        return toResponse(comment, replies);
    }

    private CommentResponse toResponse(
            PostComment comment,
            List<CommentResponse> replies
    ) {
        return new CommentResponse(
                comment.getId(),
                comment.getPost().getId(),
                comment.getUser().getId(),
                comment.getUser().getUsername(),
                comment.getContent(),
                comment.getParentComment() != null
                        ? comment.getParentComment().getId()
                        : null,
                comment.getCreatedAt(),
                replies
        );
    }

    @Transactional(readOnly = true)
    public Page<CommentResponse> getComments(
            Long postId,
            int page,
            int size
    ) {
        if (page < 0 || size < 1 || size > 50) {
            throw new IllegalArgumentException(
                    "Page harus >= 0 dan size harus antara 1-50"
            );
        }

        if (!postRepository.existsById(postId)) {
            throw new RuntimeException("Post tidak ditemukan");
        }

        Pageable pageable = PageRequest.of(page, size);

        Page<PostComment> rootPage = commentRepository
                .findByPostIdAndParentCommentIsNullOrderByCreatedAtAsc(
                        postId, pageable
                );

        Map<Long, List<PostComment>> repliesMap = loadRepliesForRoots(
                rootPage.getContent()
        );

        List<CommentResponse> content = rootPage.getContent()
                .stream()
                .map(comment -> buildCommentTree(comment, repliesMap))
                .toList();

        return new PageImpl<>(content, pageable, rootPage.getTotalElements());
    }

    /**
     * Loads replies only for the paginated root comments.
     * Each level is fetched in one batch, avoiding a full-post comment scan
     * and per-comment queries.
     */
    private Map<Long, List<PostComment>> loadRepliesForRoots(
            List<PostComment> rootComments
    ) {
        Map<Long, List<PostComment>> repliesMap = new HashMap<>();

        List<Long> parentIds = rootComments.stream()
                .map(PostComment::getId)
                .toList();

        while (!parentIds.isEmpty()) {
            List<PostComment> children = commentRepository
                    .findByParentComment_IdInOrderByCreatedAtAsc(parentIds);

            if (children.isEmpty()) {
                break;
            }

            List<Long> nextParentIds = new ArrayList<>(children.size());

            for (PostComment child : children) {
                Long parentId = child.getParentComment().getId();

                repliesMap.computeIfAbsent(parentId, ignored -> new ArrayList<>())
                        .add(child);

                nextParentIds.add(child.getId());
            }

            parentIds = nextParentIds;
        }

        return repliesMap;
    }
}
