package com.sip.xsupply.user.dto;

import com.sip.xsupply.user.User;
import org.springframework.stereotype.Service;


@Service
public class UserMapper {
    public UserResponse toUserResponse(User user) {

        return UserResponse.builder()
                .id(user.getId())
                .firstname(user.getFirstname())
                .lastname(user.getLastname())
                .email(user.getEmail())
                .profilePicture(user.getProfilePicture())
                .role(String.valueOf(user.getRoles().get(0).getName()))
                .createdDate(user.getCreatedDate())
                .lastModifiedDate(user.getLastModifiedDate())
                .build();
    }

}
