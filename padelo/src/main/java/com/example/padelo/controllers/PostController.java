package com.example.padelo.controllers;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import com.example.padelo.dtos.GetNewFeedsResponse;
import com.example.padelo.dtos.PostComment;
import com.example.padelo.dtos.ResponseObject;
import com.example.padelo.dtos.UpdatePostDTO;
import com.example.padelo.entities.Post;
import com.example.padelo.entities.User;
import com.example.padelo.services.PostService;

@RestController
@RequestMapping("/data/post")
public class PostController {

    @Autowired
    private PostService postService;

    @PostMapping(value = "/create", consumes = "multipart/form-data")
    public ResponseEntity<ResponseObject> createPost(
            @RequestPart("post") Post post,
            @RequestPart(value = "images", required = false) List<MultipartFile> images) {
        try {
            Post createdPost = postService.createPost(post, images);
            if (createdPost == null) {
                return ResponseEntity.badRequest()
                        .body(new ResponseObject("fail", "400", null,
                                "Post creation failed due to inappropriate content", null));
            }
            return ResponseEntity
                    .ok(new ResponseObject("success", "200", null, "Post created successfully", createdPost));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(null);
        }
    }

    @GetMapping("all-friend-posts")
    public ResponseEntity<ResponseObject> getAllFriendPosts() {
        try {
            List<GetNewFeedsResponse> posts = postService.getAllFriendPosts();
            return ResponseEntity.ok(new ResponseObject("success", "200", null, "Retrieved all friend posts", posts));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(null);
        }
    }

    @GetMapping("post-liked-users")
    public ResponseEntity<ResponseObject> getPostLikes(@RequestParam Long id) {
        try {
            List<User> users = postService.getPostLikes(id);
            return ResponseEntity.ok(new ResponseObject("success", "200", null, "Retrieved post likes", users));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(null);
        }
    }

    @PostMapping("create-comment")
    public ResponseEntity<ResponseObject> createComment(
            @RequestParam Long postId,
            @RequestParam String content,
            @RequestPart(required = false, value = "commentImage") MultipartFile image) {
        try {
            var comment = postService.createComment(postId, content, image);
            if (comment == null) {
                return ResponseEntity.badRequest()
                        .body(new ResponseObject("fail", "400", null,
                                "Comment creation failed due to inappropriate content", null));
            }
            return ResponseEntity
                    .ok(new ResponseObject("success", "200", null, "Comment created successfully", comment));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(null);
        }
    }

    @GetMapping("post-comments")
    public ResponseEntity<ResponseObject> getPostComments(@RequestParam Long postId) {
        try {
            List<PostComment> comments = postService.getPostComments(postId);
            return ResponseEntity.ok(new ResponseObject("success", "200", null, "Retrieved post comments", comments));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(null);
        }
    }

    @PostMapping("create-like")
    public ResponseEntity<ResponseObject> createLike(@RequestParam Long postId) {
        try {
            var like = postService.createLike(postId);
            return ResponseEntity.ok(new ResponseObject("success", "200", null, "Like created successfully", like));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(null);
        }
    }

    @GetMapping("get-posts-by-user")
    public ResponseEntity<ResponseObject> getPostByUserId(@RequestParam int userId) {
        try {
            List<Post> posts = postService.getPostByUserId(userId);
            return ResponseEntity.ok(new ResponseObject("success", "200", null, "Retrieved posts by user", posts));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(null);
        }
    }

    @DeleteMapping("delete-post")
    public ResponseEntity<ResponseObject> deletePost(@RequestParam Long postId) {
        try {
            postService.deletePost(postId);
            return ResponseEntity.ok(new ResponseObject("success", "200", null, "Post deleted successfully", null));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(null);
        }
    }

    @DeleteMapping("delete-comment")
    public ResponseEntity<ResponseObject> deleteComment(@RequestParam Long commentId) {
        try {
            postService.deleteComment(commentId);
            return ResponseEntity.ok(new ResponseObject("success", "200", null, "Comment deleted successfully", null));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(null);
        }
    }

    @PutMapping("update-post")
    public ResponseEntity<ResponseObject> updatePostImage(
            @RequestPart(value = "images", required = false) List<MultipartFile> images,
            @RequestPart(value = "post") UpdatePostDTO updatePostDTO) {
        try {
            Post updatedPost = postService.updatePost(updatePostDTO.getPostId(), images, updatePostDTO.getOldImages(),
                    updatePostDTO.getContent());
            if (updatedPost == null) {
                return ResponseEntity.badRequest()
                        .body(new ResponseObject("fail", "400", null,
                                "Post not found", null));
            }
            return ResponseEntity
                    .ok(new ResponseObject("success", "200", null, "Post images updated successfully", updatedPost));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(null);
        }
    }

}
