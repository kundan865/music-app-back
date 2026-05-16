package com.kundan.music_app.mapper;

import com.kundan.music_app.dtos.UserDto;
import com.kundan.music_app.entity.User;

import java.util.stream.Collectors;

public class UserMapper {

    public static UserDto toDto(User user) {
        return UserDto.builder()
                .id(user.getId())
                .firstName(user.getFirstName())
                .lastName(user.getLastName())
                .email(user.getEmail())
                .profilePic(user.getProfilePic())
                .isVerified(user.isVerified())
                .isLoggedIn(user.isLoggedIn())
                .address(user.getAddress())
                .city(user.getCity())
                .zipcode(user.getZipcode())
                .phoneNumber(user.getPhoneNumber())
                .createdAt(user.getCreatedAt())

                .roles(user.getRoles()
                        .stream()
                        .map(role -> role.getName())
                        .collect(Collectors.toSet()))

                .build();
    }
}



