package com.fernirx.music_service.controller;

import com.fernirx.music_service.dto.request.ApiResponse;
import com.fernirx.music_service.dto.request.UserCreateRequest;
import com.fernirx.music_service.dto.request.UserUpdateRequest;
import com.fernirx.music_service.dto.response.SongResponse;
import com.fernirx.music_service.dto.response.UserResponse;
import com.fernirx.music_service.mapper.UserMapper;
import com.fernirx.music_service.service.UserService;
import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.List;


@Slf4j
@RestController
@RequestMapping("/users")
public class UserController {
    @Autowired
    private UserService userservice;
    @Autowired
    private UserMapper userMapper;

    @PostMapping
    ApiResponse<UserResponse> createUser(@RequestBody @Valid UserCreateRequest request) {
        ApiResponse<UserResponse> response = new ApiResponse<>();
        response.setResult(userservice.createUser(request));
        return response;
    }

    @GetMapping
    ApiResponse<List<UserResponse>> GetUsers() {
        var authentication = SecurityContextHolder.getContext().getAuthentication();
        log.info("UserName : {}", authentication.getName());
        authentication.getAuthorities().forEach(grantedAuthority -> log.info("GrantedAuthority : {}", grantedAuthority));

        return ApiResponse.<List<UserResponse>>builder()
                .result(userservice.getUsers())
                .build();
    }

    @GetMapping("/{userId}")
    UserResponse GetUser(@PathVariable Integer userId) {
        return userservice.getUser(userId);
    }

    @PutMapping("/{userId}")
    UserResponse updateUser(@PathVariable Integer userId, @RequestBody @Valid UserUpdateRequest request) {
        return userservice.updateUser(userId, request);
    }

    @GetMapping("/myInfo")
    ApiResponse<UserResponse> GetMyInfo() {
        return ApiResponse.<UserResponse>builder()
                .result(userservice.getMyInfo())
                .build();
    }

    @DeleteMapping("/{userId}")
    String deleteUser(@PathVariable Integer userId) {
        userservice.deleteUser(userId);
        return "User has been deleted";
    }

    /// thêm class với những chức năng add, remove, get
    // Thêm vào class
    @PostMapping("/{userId}/favorites/{songId}")
    String addFavoriteSong(@PathVariable Integer userId, @PathVariable Integer songId) {
        userservice.addFavoriteSong(userId, songId);
        return "Song added to favorites successfully";
    }

    @DeleteMapping("/{userId}/favorites/{songId}")
    String removeFavoriteSong(@PathVariable Integer userId, @PathVariable Integer songId) {
        userservice.removeFavoriteSong(userId, songId);
        return "Song removed from favorites successfully";
    }

    @GetMapping("/{userId}/favorites")
    ApiResponse<List<SongResponse>> getFavoriteSongs(@PathVariable Integer userId) {
        return ApiResponse.<List<SongResponse>>builder()
                .result(userservice.getFavoriteSongs(userId))
                .build();
    }


}
