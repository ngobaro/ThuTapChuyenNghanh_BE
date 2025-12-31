package com.fernirx.music_service.controller;

import com.fernirx.music_service.dto.request.*;
import com.fernirx.music_service.dto.response.AlbumResponse;
import com.fernirx.music_service.mapper.AlbumMapper;
import com.fernirx.music_service.service.AlbumService;
import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Slf4j
@RestController
@RequestMapping("/albums")
public class AlbumController {
    @Autowired
    private AlbumService albumService;
    @Autowired
    private AlbumMapper albumMapper;

    @PostMapping
    ApiResponse<AlbumResponse> createAlbum(@RequestBody @Valid AlbumCreateRequest request) {
        return ApiResponse.<AlbumResponse>builder()
                .result(albumService.createAlbum(request))
                .build();
    }

    @GetMapping
    ApiResponse<List<AlbumResponse>> GetAlbums() {
        var authentication = SecurityContextHolder.getContext().getAuthentication();
        log.info("AlbumName : {}", authentication.getName());
        authentication.getAuthorities().forEach(grantedAuthority -> log.info("GrantedAuthority : {}", grantedAuthority));

        return ApiResponse.<List<AlbumResponse>>builder()
                .result(albumService.getAlbums())
                .build();
    }

    @GetMapping("/myInfo")
    ApiResponse<AlbumResponse> GetMyInfo() {
        return ApiResponse.<AlbumResponse>builder()
                .result(albumService.getAlbumInfo())
                .build();
    }

    @GetMapping("/{albumId}")
    AlbumResponse getAlbum(@PathVariable Integer albumId) {
        return albumService.getAlbum(albumId);
    }

    @PutMapping("/{albumId}")
    AlbumResponse updateAlbum(@PathVariable Integer albumId, @RequestBody @Valid AlbumUpdateRequest request) {
        return albumService.updateAlbum(albumId, request);
    }

    @DeleteMapping("/{albumId}")
    String deleteAlbum(@PathVariable Integer albumId) {
        albumService.deleteAlbum(albumId);
        return "Album has been deleted";
    }


}