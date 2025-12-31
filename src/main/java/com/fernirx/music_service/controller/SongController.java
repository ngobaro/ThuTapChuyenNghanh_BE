package com.fernirx.music_service.controller;

import com.fernirx.music_service.dto.request.*;
import com.fernirx.music_service.dto.response.SongResponse;
import com.fernirx.music_service.entity.Song;
import com.fernirx.music_service.mapper.SongMapper;
import com.fernirx.music_service.service.SongService;
import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Slf4j
@RestController
@RequestMapping("/songs")
public class SongController {
    @Autowired
    private SongService songService;
    @Autowired
    private SongMapper songMapper;

    @PostMapping
    ApiResponse<SongResponse> createSong(@RequestBody @Valid SongCreateRequest request) {
        return ApiResponse.<SongResponse>builder()
                .result(songService.createSong(request))
                .build();
    }

    // SỬA: Thêm @RequestParam(required = false) Integer album để hỗ trợ filter ?album=id
    @GetMapping
    ApiResponse<List<SongResponse>> GetSongs(@RequestParam(required = false) Integer album) {
        var authentication = SecurityContextHolder.getContext().getAuthentication();
        log.info("SongName : {}", authentication.getName());
        authentication.getAuthorities().forEach(grantedAuthority -> log.info("GrantedAuthority : {}", grantedAuthority));

        List<SongResponse> songs;
        if (album != null) {
            // Nếu có param album, filter theo idalbum
            songs = songService.getSongsByAlbum(album);
            log.info("Filtered {} songs for album ID: {}", songs.size(), album);  // DEBUG log
        } else {
            // Không param: Lấy tất cả
            songs = songService.getSongs();
        }

        return ApiResponse.<List<SongResponse>>builder()
                .result(songs)
                .build();
    }

    @GetMapping("/myInfo")
    ApiResponse<SongResponse> GetMyInfo() {
        return ApiResponse.<SongResponse>builder()
                .result(songService.getSongInfo())
                .build();
    }

    @GetMapping("/{songId}")
    SongResponse getSong(@PathVariable Integer songId) {
        return songService.getSong(songId);
    }

    @PutMapping("/{songId}")
    SongResponse updateSong(@PathVariable Integer songId, @RequestBody @Valid SongUpdateRequest request) {
        return songService.updateSong(songId, request);
    }

    @DeleteMapping("/{songId}")
    String deleteSong(@PathVariable Integer songId) {
        songService.deleteSong(songId);
        return "Song has been deleted";
    }

    @PutMapping("/{songId}/listen")
    ResponseEntity<SongResponse> incrementListenCount(@PathVariable Integer songId) {
        try {
            Song updatedSong = songService.incrementListenCountAndReturn(songId);
            log.info("Incremented listen count for song ID: {}", songId);
            return ResponseEntity.ok(songMapper.toSongResponse(updatedSong));
        } catch (Exception e) {
            log.error("Error incrementing listen count for song ID {}: {}", songId, e.getMessage());
            return ResponseEntity.badRequest().body(null);
        }
    }

}