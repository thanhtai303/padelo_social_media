package com.example.padelo.services;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import com.example.padelo.dtos.GetNewFeedsResponse;
import com.example.padelo.dtos.NotificationRequestDto;
import com.example.padelo.dtos.PostComment;
import com.example.padelo.entities.Comments;
import com.example.padelo.entities.Likes;
import com.example.padelo.entities.Post;
import com.example.padelo.entities.User;
import com.example.padelo.repositories.CommentsRepository;
import com.example.padelo.repositories.LikesRepository;
import com.example.padelo.repositories.PostRepository;
import com.example.padelo.repositories.UserRepository;

@Service
public class PostService {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PostRepository postRepository;

    @Autowired
    private FriendshipService friendshipService;

    @Autowired
    GoogleCloudStorageService googleCloudStorageService;

    @Autowired
    OpenAIService openAIService;

    @Autowired
    private LikesRepository likesRepository;

    @Autowired
    private CommentsRepository commentsRepository;

    @Autowired
    private NotificationService notificationService;

    public Post createPost(Post post, List<MultipartFile> images) throws Exception {
        var context = SecurityContextHolder.getContext();
        var userMail = context.getAuthentication().getName();
        var user = userRepository.findByEmail(userMail);
        List<String> imageUrls = new ArrayList<>();
        if (images != null && !images.isEmpty()) {
            for (MultipartFile image : images) {
                if (image.isEmpty()) {
                    continue;
                }
                String imageUrl = googleCloudStorageService.uploadFile(image);

                String validCheck = openAIService.generateContent(
                        "Please review this image and evaluate it for content appropriateness according to social media platform guidelines. Specifically, check for: Nudity or sexually explicit material, Graphic violence or gore, Hate symbols, offensive language, or discriminatory content ,Dangerous or harmful activities, Misinformation or sensitive political content. Return the result in with only 'No' if the image contain any of condition above or 'Yes' if the image is appropriate.",
                        imageUrl);

                if (validCheck.equalsIgnoreCase("No")) {
                    post.setApproved(false);
                }

                imageUrls.add(imageUrl);
            }
            post.setImageUrlList(imageUrls);
        }

        post.setUserId(user.getId());
        post.setLikesCount(0);
        post.setCommentsCount(0);

        var result = postRepository.save(post);

        if (!result.isApproved()) {
            NotificationRequestDto notification = new NotificationRequestDto();
            notification.setSenderId(18);
            notification.setReceiverId(user.getId());
            notification.setMessage("Your post has been flagged for inappropriate content and under review!");
            notification.setTarget(user.getNotificationToken());
            notification.setPostId(result.getId());

            notificationService.reviewPostNotification(notification);
        }

        return result;
    }

    public List<GetNewFeedsResponse> getAllFriendPosts() {
        var friends = friendshipService.getFriends();

        var context = SecurityContextHolder.getContext();
        var userMail = context.getAuthentication().getName();
        var user = userRepository.findByEmail(userMail);

        List<Integer> ids = friends.stream()
                .map(obj -> obj.getId())
                .collect(Collectors.toList());

        ids.add(user.getId());
        var listOfPost = postRepository.findByUserId(ids);

        for (Post post : listOfPost) {
            List<Comments> comments = commentsRepository.findByPostId(post.getId());
            post.setCommentsCount(comments.size());

            List<Likes> likes = likesRepository.findByPostId(post.getId());
            post.setLikesCount(likes.size());
        }

        listOfPost.sort((p1, p2) -> p2.getTimestamp().compareTo(p1.getTimestamp()));

        List<GetNewFeedsResponse> responseList = listOfPost.stream()
                .map(post -> {
                    GetNewFeedsResponse response = new GetNewFeedsResponse();
                    response.setId(post.getId());
                    response.setContent(post.getContent());
                    try {
                        response.setImageUrlList(post.getImageUrlList());
                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                    response.setTimestamp(post.getTimestamp());
                    response.setCommentsCount(post.getCommentsCount());
                    response.setLikesCount(post.getLikesCount());
                    response.setUserId(post.getUserId());
                    User users = userRepository.findById(post.getUserId()).orElse(null);
                    response.setUser(users);
                    return response;
                })
                .collect(Collectors.toList());

        return responseList;
    }

    public Comments createComment(Long postId, String content, MultipartFile image) throws Exception {
        var context = SecurityContextHolder.getContext();
        var userMail = context.getAuthentication().getName();
        var user = userRepository.findByEmail(userMail);
        Comments comment = new Comments(postId, user.getId());

        if (image == null || image.isEmpty()) {
            comment.setImageUrl(null);
        } else {
            if (image.getSize() > 10 * 1024 * 1024) {
                throw new Exception("Image size exceeds the limit of 5MB");
            }
            var imgUrl = googleCloudStorageService.uploadFile(image);
            if (imgUrl != null && !imgUrl.isEmpty()) {
                String validCheck = openAIService.generateContent(
                        "Please review this image and evaluate it for content appropriateness according to social media platform guidelines. Specifically, check for: Nudity or sexually explicit material, Graphic violence or gore, Hate symbols, offensive language, or discriminatory content ,Dangerous or harmful activities, Misinformation or sensitive political content. Return the result in with only 'No' if the image contain any of condition above or 'Yes' if the image is appropriate.",
                        imgUrl);
                if (validCheck.equalsIgnoreCase("No")) {
                    return null;
                }
                comment.setImageUrl(imgUrl);
            }
        }

        comment.setContent(content);
        var data = commentsRepository.save(comment);

        var post = postRepository.findById(String.valueOf(postId)).orElse(null);
        var reciever = post != null ? userRepository.findById(post.getUserId()).orElse(null) : null;
        if (reciever == null || reciever.getId() == user.getId()) {
            return data;
        }

        NotificationRequestDto notification = new NotificationRequestDto();
        notification.setSenderId(user.getId());
        notification.setReceiverId(reciever.getId());
        notification.setMessage(user.getFirstName() + " " + user.getLastName()
                + " commented on your post!");
        notification.setTarget(reciever.getNotificationToken());
        notification.setPostId(postId);

        notificationService.commentPostNotification(notification);

        return data;
    }

    public Likes createLike(Long postId) {
        var context = SecurityContextHolder.getContext();
        var userMail = context.getAuthentication().getName();
        var user = userRepository.findByEmail(userMail);
        Likes like = new Likes(postId, user.getId());
        var data = likesRepository.save(like);

        var post = postRepository.findById(String.valueOf(postId)).orElse(null);
        var reciever = userRepository.findById(post.getUserId()).orElse(null);
        if (reciever == null || reciever.getId() == user.getId()) {
            return data;
        }

        NotificationRequestDto notification = new NotificationRequestDto();
        notification.setSenderId(user.getId());
        notification.setReceiverId(reciever.getId());
        notification.setMessage(user.getFirstName() + " " + user.getLastName()
                + " liked your post!");
        notification.setTarget(reciever.getNotificationToken());
        notification.setPostId(postId);
        notificationService.likedPostNotification(notification);

        return data;
    }

    public List<User> getPostLikes(Long postId) {
        List<Likes> likes = likesRepository.findByPostId(postId);
        List<Integer> ids = likes.stream()
                .map(obj -> obj.getUserId())
                .collect(Collectors.toList());

        List<User> users = userRepository.findByIdIn(ids);

        return users;
    }

    public List<PostComment> getPostComments(Long postId) {
        var comments = commentsRepository.findByPostId(postId);

        List<PostComment> postComments = comments.stream()
                .map(comment -> {
                    PostComment postComment = new PostComment();
                    postComment.setId(comment.getId());
                    postComment.setPostId(comment.getPostId());
                    postComment.setUserId(comment.getUserId());
                    postComment.setContent(comment.getContent());
                    postComment.setTimestamp(comment.getTimestamp());
                    postComment.setImageUrl(comment.getImageUrl());

                    User user = userRepository.findById(comment.getUserId()).orElse(null);
                    if (user != null) {
                        postComment.setUserName(user.getFirstName() + " " + user.getLastName());
                        postComment.setProfilePicture(user.getProfilePicture());
                    } else {
                        postComment.setUserName("Unknown User");
                        postComment.setProfilePicture(
                                "https://storage.googleapis.com/padelo-avatar/360_F_633547842_AugYzexTpMJ9z1YcpTKUBoqBF0CUCk10.jpg");
                    }
                    return postComment;
                })
                .collect(Collectors.toList());
        return postComments;

    }

    public List<Post> getPostByUserId(int userId) {
        List<Post> posts = postRepository.findByUserId(userId);
        for (Post post : posts) {
            List<Comments> comments = commentsRepository.findByPostId(post.getId());
            post.setCommentsCount(comments.size());

            List<Likes> likes = likesRepository.findByPostId(post.getId());
            post.setLikesCount(likes.size());
        }
        return posts;
    }

    public void deletePost(Long postId) {
        postRepository.deleteById(String.valueOf(postId));
    }

    public void deleteComment(Long commentId) {
        commentsRepository.deleteById(commentId);
    }

    public Comments updateCommentContent(Long commentId, String content) {
        var comment = commentsRepository.findById(commentId).orElse(null);
        if (comment != null) {
            comment.setContent(content);
            return commentsRepository.save(comment);
        }

        return null;
    }

    public Post updatePost(Long postId, List<MultipartFile> images, List<String> oldImages, String content)
            throws Exception {
        var context = SecurityContextHolder.getContext();
        var userMail = context.getAuthentication().getName();
        var user = userRepository.findByEmail(userMail);
        var post = postRepository.findById(String.valueOf(postId)).orElse(null);
        if (post == null) {
            return null;
        }
        if (post.getUserId() != user.getId()) {
            return null;
        }
        List<String> imageUrls = oldImages != null ? new ArrayList<>(oldImages) : new ArrayList<>();
        if (images != null && !images.isEmpty()) {
            for (MultipartFile image : images) {
                if (image.isEmpty()) {
                    continue;
                }
                String imageUrl = googleCloudStorageService.uploadFile(image);

                String validCheck = openAIService.generateContent(
                        "Please review this image and evaluate it for content appropriateness according to social media platform guidelines. Specifically, check for: Nudity or sexually explicit material, Graphic violence or gore, Hate symbols, offensive language, or discriminatory content ,Dangerous or harmful activities, Misinformation or sensitive political content. Return the result in with only 'No' if the image contain any of condition above or 'Yes' if the image is appropriate.",
                        imageUrl);

                if (validCheck.equalsIgnoreCase("No")) {
                    post.setApproved(false);
                }

                imageUrls.add(imageUrl);
            }
        }
        post.setImageUrlList(imageUrls);
        post.setContent(content);
        return postRepository.save(post);

    }
}
