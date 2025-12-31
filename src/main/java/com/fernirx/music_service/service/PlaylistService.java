package com.fernirx.music_service.service;

import com.fernirx.music_service.dto.request.PlaylistCreateRequest;
import com.fernirx.music_service.dto.request.PlaylistUpdateRequest;
import com.fernirx.music_service.dto.response.PlaylistResponse;
import com.fernirx.music_service.dto.response.SongResponse;
import com.fernirx.music_service.entity.Playlist;
import com.fernirx.music_service.entity.Song;
import com.fernirx.music_service.entity.User;
import com.fernirx.music_service.exception.AppException;
import com.fernirx.music_service.exception.ErrorCode;
import com.fernirx.music_service.mapper.PlaylistMapper;
import com.fernirx.music_service.mapper.SongMapper;
import com.fernirx.music_service.repository.PlaylistRepository;
import com.fernirx.music_service.repository.SongRepository;
import com.fernirx.music_service.repository.UserRepository;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class PlaylistService {
    PlaylistRepository playlistRepository;
    PlaylistMapper playlistMapper;
    UserRepository userRepository;
    SongRepository songRepository;
    SongMapper songMapper;

    // Ghi chú: User/ADMIN có thể tạo (đã có @PreAuthorize ở controller)
    public PlaylistResponse createPlaylist(PlaylistCreateRequest request, String currentUsername) {
        User currentUser = getCurrentUser(currentUsername);
        if (playlistRepository.existsByNameplaylistAndIduserId(request.getNameplaylist(), currentUser.getId())) {
            throw new AppException(ErrorCode.PLAYLIST_EXISTED);
        }

        Playlist playlist = playlistMapper.toPlaylist(request);
        playlist.setIduser(currentUser);  // Set user hiện tại

        return playlistMapper.toPlaylistResponse(playlistRepository.save(playlist));
    }

    /**
     * Lấy tất cả playlists của user hiện tại (filter theo username).
     * Chỉ trả playlists của user gọi API (USER hoặc ADMIN đều chỉ thấy của mình).
     * Nếu cần ADMIN xem tất cả, thêm method riêng (e.g., getAllPlaylists() với @PreAuthorize('ADMIN')).
     */
    public List<PlaylistResponse> getPlaylistsByUser(String currentUsername) {
        User currentUser = getCurrentUser(currentUsername);
        List<Playlist> playlists = playlistRepository.findByIduser(currentUser);
        log.info("Loaded {} playlists for user {}", playlists.size(), currentUsername);  // Debug log
        return playlistMapper.toPlaylistResponses(playlists);
    }

    public PlaylistResponse getPlaylist(Integer id, String currentUsername, boolean isAdmin) {
        Playlist playlist = playlistRepository.findById(id)
                .orElseThrow(() -> new AppException(ErrorCode.PLAYLIST_NOT_FOUND));

        // Ownership check: Bypass nếu ADMIN, USER chỉ xem của mình
        if (!isAdmin && !playlist.getIduser().getUsername().equals(currentUsername)) {
            throw new AppException(ErrorCode.UNAUTHORIZED);
        }

        return playlistMapper.toPlaylistResponse(playlist);
    }

    // Ghi chú: User/ADMIN có thể sửa (USER chỉ của mình, ADMIN tất cả)
    public PlaylistResponse updatePlaylist(Integer id, PlaylistUpdateRequest request, String currentUsername, boolean isAdmin) {
        Playlist playlist = playlistRepository.findById(id)
                .orElseThrow(() -> new AppException(ErrorCode.PLAYLIST_NOT_FOUND));

        // Ownership check: Bypass nếu ADMIN, USER chỉ sửa của mình
        if (!isAdmin && !playlist.getIduser().getUsername().equals(currentUsername)) {
            throw new AppException(ErrorCode.UNAUTHORIZED);
        }

        playlistMapper.updatePlaylist(playlist, request);
        return playlistMapper.toPlaylistResponse(playlistRepository.save(playlist));
    }

    // Ghi chú: User/ADMIN có thể xóa (USER chỉ của mình, ADMIN tất cả)
    public void deletePlaylist(Integer id, String currentUsername, boolean isAdmin) {
        Playlist playlist = playlistRepository.findById(id)
                .orElseThrow(() -> new AppException(ErrorCode.PLAYLIST_NOT_FOUND));

        // Ownership check: Bypass nếu ADMIN, USER chỉ xóa của mình
        if (!isAdmin && !playlist.getIduser().getUsername().equals(currentUsername)) {
            throw new AppException(ErrorCode.UNAUTHORIZED);
        }

        playlistRepository.delete(playlist);
    }

    // Ghi chú: User/ADMIN có thể thêm song (USER chỉ vào playlist của mình, ADMIN vào tất cả)
    public void addSongToPlaylist(Integer playlistId, Integer songId, String currentUsername, boolean isAdmin) {
        Playlist playlist = playlistRepository.findById(playlistId)
                .orElseThrow(() -> new AppException(ErrorCode.PLAYLIST_NOT_FOUND));

        // Ownership check: Bypass nếu ADMIN, USER chỉ thêm vào của mình
        if (!isAdmin && !playlist.getIduser().getUsername().equals(currentUsername)) {
            throw new AppException(ErrorCode.UNAUTHORIZED);
        }

        Song song = songRepository.findById(songId)
                .orElseThrow(() -> new AppException(ErrorCode.SONG_NOT_FOUND));

        if (playlist.getSongs().contains(song)) {
            throw new AppException(ErrorCode.PLAYLISTSONG_EXISTED);
        }

        playlist.getSongs().add(song);
        playlistRepository.save(playlist);
    }

    // Ghi chú: User/ADMIN có thể xóa song (USER chỉ khỏi playlist của mình, ADMIN khỏi tất cả)
    public void removeSongFromPlaylist(Integer playlistId, Integer songId, String currentUsername, boolean isAdmin) {
        Playlist playlist = playlistRepository.findById(playlistId)
                .orElseThrow(() -> new AppException(ErrorCode.PLAYLIST_NOT_FOUND));

        // Ownership check: Bypass nếu ADMIN, USER chỉ xóa khỏi của mình
        if (!isAdmin && !playlist.getIduser().getUsername().equals(currentUsername)) {
            throw new AppException(ErrorCode.UNAUTHORIZED);
        }

        Song song = songRepository.findById(songId)
                .orElseThrow(() -> new AppException(ErrorCode.SONG_NOT_FOUND));

        playlist.getSongs().remove(song);
        playlistRepository.save(playlist);
    }

    // Ghi chú: User/ADMIN có thể xem songs (USER chỉ playlist của mình, ADMIN tất cả)
    public List<SongResponse> getSongsInPlaylist(Integer playlistId, String currentUsername, boolean isAdmin) {
        Playlist playlist = playlistRepository.findById(playlistId)
                .orElseThrow(() -> new AppException(ErrorCode.PLAYLIST_NOT_FOUND));

        // Ownership check: Bypass nếu ADMIN, USER chỉ xem của mình
        if (!isAdmin && !playlist.getIduser().getUsername().equals(currentUsername)) {
            throw new AppException(ErrorCode.UNAUTHORIZED);
        }

        return songMapper.toSongResponses(new ArrayList<>(playlist.getSongs()));
    }

    /**
     * Helper: Lấy current user từ username (cache nếu cần).
     */
    private User getCurrentUser(String currentUsername) {
        return userRepository.findByUsername(currentUsername)
                .orElseThrow(() -> new AppException(ErrorCode.USER_NOT_FOUND));
    }
}