package com.sip.xsupply.user.dto;

import lombok.*;


import java.time.LocalDateTime;


@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class UserResponse {
    private Integer id;
    private String firstname;
    private String lastname;
    private String email;
    private String role;
    private String profilePicture; //file
    private LocalDateTime createdDate;
    private LocalDateTime lastModifiedDate;
}
