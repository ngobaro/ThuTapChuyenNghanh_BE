package com.fernirx.music_service.controller;

import com.fernirx.music_service.dto.request.*;
import com.fernirx.music_service.dto.response.ArtistResponse;
import com.fernirx.music_service.mapper.ArtistMapper;
import com.fernirx.music_service.service.ArtistService;
import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Slf4j
@RestController
@RequestMapping("/artists")
public class ArtistController {
    @Autowired
    private ArtistService artistService;
    @Autowired
    private ArtistMapper artistMapper;

    @PostMapping
    ApiResponse<ArtistResponse> createArtist(@RequestBody @Valid ArtistCreateRequest request) {
        return ApiResponse.<ArtistResponse>builder()
                .result(artistService.createArtist(request))
                .build();
    }

    @GetMapping
    ApiResponse<List<ArtistResponse>> GetArtists() {
        var authentication = SecurityContextHolder.getContext().getAuthentication();
        log.info("ArtistName : {}", authentication.getName());
        authentication.getAuthorities().forEach(grantedAuthority -> log.info("GrantedAuthority : {}", grantedAuthority));

        return ApiResponse.<List<ArtistResponse>>builder()
                .result(artistService.getArtists())
                .build();
    }

    @GetMapping("/myInfo")
    ApiResponse<ArtistResponse> GetMyInfo() {
        return ApiResponse.<ArtistResponse>builder()
                .result(artistService.getArtistInfo())
                .build();
    }

    @GetMapping("/{artistId}")
    ArtistResponse getArtist(@PathVariable Integer artistId) {
        return artistService.getArtist(artistId);
    }

    @PutMapping("/{artistId}")
    ArtistResponse updateArtist(@PathVariable Integer artistId, @RequestBody @Valid ArtistUpdateRequest request) {
        return artistService.updateArtist(artistId, request);
    }

    @DeleteMapping("/{artistId}")
    String deleteArtist(@PathVariable Integer artistId) {
        artistService.deleteArtist(artistId);
        return "Artist has been deleted";
    }
}