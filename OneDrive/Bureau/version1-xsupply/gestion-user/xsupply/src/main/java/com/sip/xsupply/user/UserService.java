package com.sip.xsupply.user;


import com.sip.xsupply.exception.EmailAlreadyExistsException;
import com.sip.xsupply.file.FileStorageService;

import com.sip.xsupply.pagination.PageResponse;
import com.sip.xsupply.role.RoleRepository;
import com.sip.xsupply.user.dto.*;

import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.*;

import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;

import java.util.*;

@Service
@RequiredArgsConstructor
public class UserService {


    private final FileStorageService fileStorageService;
    private final UserRepository userRepository;
    private final UserMapper userMapper;
    private final PasswordEncoder passwordEncoder;
    private final RoleRepository roleRepository;
    private final TokenRepository tokenRepository;
    @Value("${application.backend.base-url}")
    private String backendBaseUrl;


    public UserResponse getUserById(int id) {
        return userRepository.findById(id)
                .map(userMapper::toUserResponse)
                .orElseThrow(() -> new EntityNotFoundException("No user found with ID:: " + id));
    }


    public void addUser(UserRequest request) {

        var userRole = roleRepository.findByName(request.getRole())
                .orElseThrow(() -> new IllegalStateException("ROLE " + request.getRole()
                        + " was not initiated"));
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new EmailAlreadyExistsException("This email is already registered. Please use a different email.");
        }

        var user = User.builder()
                .firstname(request.getFirstname())
                .lastname(request.getLastname())
                .email(request.getEmail())
                .password(passwordEncoder.encode(request.getPassword()))
                .accountLocked(false)
                .enabled(true)
                .roles(List.of(userRole))
                .profilePicture(backendBaseUrl + "/api/v1/default.jpg")
                .build();
        userRepository.save(user);
    }


    public PageResponse<UserResponse> getUsersWithoutConnectedOne(
            Authentication connectedUser,
            UserFilter filters,
            int page,
            int size
    ) {
        User currentUser = (User) connectedUser.getPrincipal();
        Pageable pageable = PageRequest.of(page, size, Sort.by("createdDate").descending());

        Page<User> userPage = userRepository.findUsersWithFilters(
                currentUser.getId(),
                filters.getRoleName(),
                filters.getSearchTerm(),
                pageable
        );

        List<UserResponse> userResponses = userPage.getContent().stream()
                .map(userMapper::toUserResponse)
                .toList();

        return new PageResponse<>(
                userResponses,
                userPage.getNumber(),
                userPage.getSize(),
                userPage.getTotalElements(),
                userPage.getTotalPages(),
                userPage.isFirst(),
                userPage.isLast()
        );
    }


    public String uploadProfilePicture(MultipartFile file, Authentication authentication) throws IOException {
        User user = (User) authentication.getPrincipal();
        if (user.getProfilePicture() != null && !user.getProfilePicture().isEmpty()) {
            String oldFileName = fileStorageService.extractFileNameFromUrl(user.getProfilePicture());
            fileStorageService.deleteFile("profilePictures", oldFileName);
        }
        String fileUrl = fileStorageService.saveFile("profilePictures", "/user/profilePicture/", file);
        user.setProfilePicture(fileUrl);
        userRepository.save(user);

        return fileUrl;
    }

    @Transactional
    public UserResponse updateUser(
            Authentication authentication,
            UserRequest updatedUser,
            MultipartFile profilePicture
    ) throws IOException {

        User existingUser = (User) authentication.getPrincipal();
        // Update basic fields
        if (updatedUser.getFirstname() != null) existingUser.setFirstname(updatedUser.getFirstname());
        if (updatedUser.getLastname() != null) existingUser.setLastname(updatedUser.getLastname());
        if (updatedUser.getEmail() != null) existingUser.setEmail(updatedUser.getEmail());

        // Handle file uploads
        if (profilePicture != null && !profilePicture.isEmpty()) {
            existingUser.setProfilePicture(fileStorageService.saveFile("profilePictures", "/uploads/profilePictures/", profilePicture));
        }

        User savedUser = userRepository.save(existingUser);
        return userMapper.toUserResponse(savedUser);
    }


    public void changePassword(ChangePasswordRequest changePasswordRequest, Authentication connectedUser) {
        User currentUser = (User) connectedUser.getPrincipal();
        if (!passwordEncoder.matches(changePasswordRequest.getCurrentPassword(), currentUser.getPassword())) {
            throw new IllegalStateException("Wrong password ");
        }
        if (!changePasswordRequest.getNewPassword().equals(changePasswordRequest.getConfirmationPassword())) {
            throw new IllegalStateException("Password are not the same");
        }
        currentUser.setPassword(passwordEncoder.encode(changePasswordRequest.getNewPassword()));
        userRepository.save(currentUser);

    }


    @Transactional
    public void deleteUser(int id) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("User not found"));

        tokenRepository.deleteAll(tokenRepository.findAllByUser(user));

        userRepository.delete(user);
    }


}
