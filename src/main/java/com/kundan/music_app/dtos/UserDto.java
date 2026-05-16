package com.kundan.music_app.dtos;

import lombok.Builder;
import lombok.Data;

import java.time.Instant;
import java.util.Set;


@Data
@Builder
public class UserDto {

    private String id;

    private String firstName;
    private String lastName;

    private String email;

    private String profilePic;

    private boolean isVerified;

    private boolean isLoggedIn;

    private String address;
    private String city;
    private String zipcode;
    private String phoneNumber;

    private Set<String> roles;

    private Instant createdAt;
}

