package com.fernirx.music_service.controller;

import com.fernirx.music_service.dto.request.ApiResponse;
import com.fernirx.music_service.dto.request.PlaylistCreateRequest;
import com.fernirx.music_service.dto.request.PlaylistUpdateRequest;
import com.fernirx.music_service.dto.response.PlaylistResponse;
import com.fernirx.music_service.dto.response.SongResponse;
import com.fernirx.music_service.mapper.PlaylistMapper;
import com.fernirx.music_service.service.PlaylistService;
import jakarta.validation.Valid;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Slf4j
@RestController
@RequestMapping("/playlists")
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class PlaylistController {

    PlaylistService playlistService;
    PlaylistMapper playlistMapper;

    /**
     * Tạo playlist mới cho user hiện tại (chỉ USER/ADMIN).
     */
    @PostMapping
    @PreAuthorize("hasAnyRole('USER', 'ADMIN')")
    public ResponseEntity<ApiResponse<PlaylistResponse>> createPlaylist(@RequestBody @Valid PlaylistCreateRequest request) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String username = authentication.getName();
        log.info("Creating playlist for user: {}", username);

        PlaylistResponse createdPlaylist = playlistService.createPlaylist(request, username);

        return ResponseEntity.ok(
                ApiResponse.<PlaylistResponse>builder()
                        .code(1000)
                        .message("Playlist created successfully")
                        .result(createdPlaylist)
                        .build()
        );
    }

    /**
     * Lấy playlists của user hiện tại (USER/ADMIN có thể xem của mình).
     */
    @GetMapping
    @PreAuthorize("hasAnyRole('USER', 'ADMIN')")
    public ResponseEntity<ApiResponse<List<PlaylistResponse>>> getPlaylists() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String username = authentication.getName();
        log.info("Fetching playlists for user: {}", username);
        authentication.getAuthorities().forEach(grantedAuthority ->
                log.debug("GrantedAuthority: {}", grantedAuthority));

        List<PlaylistResponse> playlists = playlistService.getPlaylistsByUser(username);

        return ResponseEntity.ok(
                ApiResponse.<List<PlaylistResponse>>builder()
                        .code(1000)
                        .message("Playlists fetched successfully")
                        .result(playlists)
                        .build()
        );
    }

    /**
     * Lấy thông tin playlist cụ thể (USER/ADMIN: USER chỉ xem của mình, ADMIN xem tất cả).
     */
    @GetMapping("/{playlistId}")
    @PreAuthorize("hasAnyRole('USER', 'ADMIN')")
    public ResponseEntity<ApiResponse<PlaylistResponse>> getPlaylist(@PathVariable Integer playlistId) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String username = authentication.getName();
        boolean isAdmin = authentication.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .anyMatch(authority -> authority.equals("ROLE_ADMIN"));
        log.info("Fetching playlist {} for user: {} (admin: {})", playlistId, username, isAdmin);

        PlaylistResponse playlist = playlistService.getPlaylist(playlistId, username, isAdmin);

        return ResponseEntity.ok(
                ApiResponse.<PlaylistResponse>builder()
                        .code(1000)
                        .message("Playlist fetched successfully")
                        .result(playlist)
                        .build()
        );
    }

    /**
     * Cập nhật playlist (USER/ADMIN: USER chỉ của mình, ADMIN tất cả).
     */
    @PutMapping("/{playlistId}")
    @PreAuthorize("hasAnyRole('USER', 'ADMIN')")
    public ResponseEntity<ApiResponse<PlaylistResponse>> updatePlaylist(
            @PathVariable Integer playlistId,
            @RequestBody @Valid PlaylistUpdateRequest request) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String username = authentication.getName();
        boolean isAdmin = authentication.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .anyMatch(authority -> authority.equals("ROLE_ADMIN"));
        log.info("Updating playlist {} for user: {} (admin: {})", playlistId, username, isAdmin);

        PlaylistResponse updatedPlaylist = playlistService.updatePlaylist(playlistId, request, username, isAdmin);

        return ResponseEntity.ok(
                ApiResponse.<PlaylistResponse>builder()
                        .code(1000)
                        .message("Playlist updated successfully")
                        .result(updatedPlaylist)
                        .build()
        );
    }

    /**
     * Xóa playlist (USER/ADMIN: USER chỉ của mình, ADMIN tất cả).
     */
    @DeleteMapping("/{playlistId}")
    @PreAuthorize("hasAnyRole('USER', 'ADMIN')")
    public ResponseEntity<ApiResponse<Void>> deletePlaylist(@PathVariable Integer playlistId) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String username = authentication.getName();
        boolean isAdmin = authentication.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .anyMatch(authority -> authority.equals("ROLE_ADMIN"));
        log.info("Deleting playlist {} for user: {} (admin: {})", playlistId, username, isAdmin);

        playlistService.deletePlaylist(playlistId, username, isAdmin);

        return ResponseEntity.ok(
                ApiResponse.<Void>builder()
                        .code(1000)
                        .message("Playlist deleted successfully")
                        .result(null)
                        .build()
        );
    }

    /**
     * Thêm song vào playlist (USER/ADMIN: USER chỉ của mình, ADMIN tất cả).
     */
    @PostMapping("/{playlistId}/songs/{songId}")
    @PreAuthorize("hasAnyRole('USER', 'ADMIN')")
    public ResponseEntity<ApiResponse<Void>> addSongToPlaylist(
            @PathVariable Integer playlistId,
            @PathVariable Integer songId) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String username = authentication.getName();
        boolean isAdmin = authentication.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .anyMatch(authority -> authority.equals("ROLE_ADMIN"));
        log.info("Adding song {} to playlist {} for user: {} (admin: {})", songId, playlistId, username, isAdmin);

        playlistService.addSongToPlaylist(playlistId, songId, username, isAdmin);

        return ResponseEntity.ok(
                ApiResponse.<Void>builder()
                        .code(1000)
                        .message("Song added to playlist successfully")
                        .result(null)
                        .build()
        );
    }

    /**
     * Xóa song khỏi playlist (USER/ADMIN: USER chỉ của mình, ADMIN tất cả).
     */
    @DeleteMapping("/{playlistId}/songs/{songId}")
    @PreAuthorize("hasAnyRole('USER', 'ADMIN')")
    public ResponseEntity<ApiResponse<Void>> removeSongFromPlaylist(
            @PathVariable Integer playlistId,
            @PathVariable Integer songId) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String username = authentication.getName();
        boolean isAdmin = authentication.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .anyMatch(authority -> authority.equals("ROLE_ADMIN"));
        log.info("Removing song {} from playlist {} for user: {} (admin: {})", songId, playlistId, username, isAdmin);

        playlistService.removeSongFromPlaylist(playlistId, songId, username, isAdmin);

        return ResponseEntity.ok(
                ApiResponse.<Void>builder()
                        .code(1000)
                        .message("Song removed from playlist successfully")
                        .result(null)
                        .build()
        );
    }

    /**
     * Lấy songs trong playlist (USER/ADMIN: USER chỉ của mình, ADMIN tất cả).
     */
    @GetMapping("/{playlistId}/songs")
    @PreAuthorize("hasAnyRole('USER', 'ADMIN')")
    public ResponseEntity<ApiResponse<List<SongResponse>>> getSongsInPlaylist(@PathVariable Integer playlistId) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String username = authentication.getName();
        boolean isAdmin = authentication.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .anyMatch(authority -> authority.equals("ROLE_ADMIN"));
        log.info("Fetching songs in playlist {} for user: {} (admin: {})", playlistId, username, isAdmin);

        List<SongResponse> songs = playlistService.getSongsInPlaylist(playlistId, username, isAdmin);

        return ResponseEntity.ok(
                ApiResponse.<List<SongResponse>>builder()
                        .code(1000)
                        .message("Songs fetched successfully")
                        .result(songs)
                        .build()
        );
    }
}