package com.fernirx.music_service.controller;

import com.fernirx.music_service.dto.request.ApiResponse;
import com.fernirx.music_service.dto.request.GenreCreateRequest;
import com.fernirx.music_service.dto.request.GenreUpdateRequest;
import com.fernirx.music_service.dto.response.GenreResponse;
import com.fernirx.music_service.dto.response.SongResponse;
import com.fernirx.music_service.mapper.GenreMapper;
import com.fernirx.music_service.service.GenreService;
import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Slf4j
@RestController
@RequestMapping("/genres")  // Ghi chú: Path base /genres
public class GenreController {
    @Autowired
    private GenreService genreService;
    @Autowired
    private GenreMapper genreMapper;  // Ghi chú: Inject mapper cho CRUD

    // Ghi chú: Tạo genre mới (admin only)
    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    ApiResponse<GenreResponse> createGenre(@RequestBody @Valid GenreCreateRequest request) {
        return ApiResponse.<GenreResponse>builder()

                .result(genreService.createGenre(request))
                .build();
    }

    // Ghi chú: Lấy tất cả genres
    @GetMapping
    ApiResponse<List<GenreResponse>> getGenres() {
        return ApiResponse.<List<GenreResponse>>builder()
                .result(genreService.getGenres())
                .build();
    }

    // Ghi chú: Lấy genre theo ID
    @GetMapping("/{genreId}")
    GenreResponse getGenre(@PathVariable Integer genreId) {
        return genreService.getGenre(genreId);
    }

    // Ghi chú: Cập nhật genre (admin only)
    @PutMapping("/{genreId}")
    @PreAuthorize("hasRole('ADMIN')")
    GenreResponse updateGenre(@PathVariable Integer genreId, @RequestBody @Valid GenreUpdateRequest request) {
        return genreService.updateGenre(genreId, request);
    }

    // Ghi chú: Xóa genre (admin only)
    @DeleteMapping("/{genreId}")
    @PreAuthorize("hasRole('ADMIN')")
    String deleteGenre(@PathVariable Integer genreId) {
        genreService.deleteGenre(genreId);
        return "Genre has been deleted";
    }

    // Ghi chú: Các methods cũ cho songs (giữ nguyên)
    @GetMapping("/{genreId}/songs")
    ApiResponse<List<SongResponse>> getSongsInGenre(@PathVariable Integer genreId) {
        return ApiResponse.<List<SongResponse>>builder()
                .result(genreService.getSongsInGenre(genreId))
                .build();
    }

    @PostMapping("/{genreId}/songs/{songId}")
    @PreAuthorize("hasRole('ADMIN')")
    String addSongToGenre(@PathVariable Integer genreId, @PathVariable Integer songId) {
        genreService.addSongToGenre(genreId, songId);
        return "Song added to genre successfully";
    }

    @DeleteMapping("/{genreId}/songs/{songId}")
    @PreAuthorize("hasRole('ADMIN')")
    String removeSongFromGenre(@PathVariable Integer genreId, @PathVariable Integer songId) {
        genreService.removeSongFromGenre(genreId, songId);
        return "Song removed from genre successfully";
    }
}