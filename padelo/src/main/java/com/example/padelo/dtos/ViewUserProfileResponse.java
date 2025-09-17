package com.example.padelo.dtos;

import java.util.Date;
import java.util.List;

import com.example.padelo.entities.Post;
import com.example.padelo.entities.User;
import com.example.padelo.enums.FriendshipStatus;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class ViewUserProfileResponse {
    private int id;
    private String firstName;
    private String lastName;
    private String email;
    private String password;
    private String phoneNumber;
    private String address;
    private String role;
    private String profilePicture;
    private Date dateOfBirth;
    private Date createdAt;
    private boolean enabled;
    private FriendshipStatus friendshipStatus;
    private List<User> sentRequestList;
    private List<User> receivedRequestList;
    private List<User> friends;
    private List<Object> imgUrl;
    private List<Post> posts;

}
