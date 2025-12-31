package com.fernirx.music_service.controller;

import com.fernirx.music_service.dto.request.ApiResponse;
import com.fernirx.music_service.dto.request.ArtistsongCreateRequest;
import com.fernirx.music_service.dto.request.ArtistsongUpdateRequest;
import com.fernirx.music_service.dto.response.ArtistsongResponse;
import com.fernirx.music_service.mapper.ArtistsongMapper;
import com.fernirx.music_service.service.ArtistsongService;
import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Slf4j
@RestController
@RequestMapping("/artistsongs")
public class ArtistsongController {
    @Autowired
    private ArtistsongService artistsongService;
    @Autowired
    private ArtistsongMapper artistsongMapper;

    @PostMapping
    ApiResponse<ArtistsongResponse> createArtistsong(@RequestBody @Valid ArtistsongCreateRequest request) {
        return ApiResponse.<ArtistsongResponse>builder()

                .result(artistsongService.createArtistsong(request))
                .build();
    }

    @GetMapping
    ApiResponse<List<ArtistsongResponse>> getArtistsongs() {
        return ApiResponse.<List<ArtistsongResponse>>builder()
                .result(artistsongService.getArtistsongs())
                .build();
    }

    @GetMapping("/{id}")
    ArtistsongResponse getArtistsong(@PathVariable Integer id) {
        return artistsongService.getArtistsong(id);
    }

    @PutMapping("/{id}")
    ArtistsongResponse updateArtistsong(@PathVariable Integer id, @RequestBody @Valid ArtistsongUpdateRequest request) {
        return artistsongService.updateArtistsong(id, request);
    }

    @DeleteMapping("/{id}")
    String deleteArtistsong(@PathVariable Integer id) {
        artistsongService.deleteArtistsong(id);
        return "Artistsong has been deleted";
    }
    //hàm khi mà nhập id bài hát sẽ tìm kiếm được tác giả của bài hát đó
    // Thêm hàm này vào ArtistsongController.java
    @GetMapping("/song/{songId}")
    ApiResponse<List<ArtistsongResponse>> getArtistsongsBySongId(@PathVariable Integer songId) {
        return ApiResponse.<List<ArtistsongResponse>>builder()
                .result(artistsongService.getArtistsongsBySongId(songId))
                .build();
    }
}