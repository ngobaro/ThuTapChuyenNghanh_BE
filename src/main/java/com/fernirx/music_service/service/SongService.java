package com.fernirx.music_service.service;

import com.fernirx.music_service.dto.request.SongCreateRequest;
import com.fernirx.music_service.dto.request.SongUpdateRequest;
import com.fernirx.music_service.dto.response.SongResponse;
import com.fernirx.music_service.entity.Album;
import com.fernirx.music_service.entity.Song;
import com.fernirx.music_service.exception.AppException;
import com.fernirx.music_service.exception.ErrorCode;
import com.fernirx.music_service.mapper.SongMapper;
import com.fernirx.music_service.repository.AlbumRepository;
import com.fernirx.music_service.repository.SongRepository;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class SongService {
    SongRepository songRepository;
    SongMapper songMapper;
    AlbumRepository albumRepository;

    public SongResponse getSongInfo() {
        var context = SecurityContextHolder.getContext();
        String name = context.getAuthentication().getName();
        log.info("getMyInfo : {}", name);
        Song song = songRepository.findByTitle(name)
                .orElseThrow(() -> new AppException(ErrorCode.SONG_NOT_EXISTED));
        return songMapper.toSongResponse(song);
    }

    @PreAuthorize("hasRole('ADMIN')")
    public SongResponse createSong(SongCreateRequest request) {
        // Kiểm tra trùng title
        if (songRepository.existsByTitle(request.getTitle())) {
            throw new AppException(ErrorCode.SONG_EXISTED);
        }

        // SỬA: Tạo song từ mapper trước
        Song song = songMapper.toSong(request);

        // SỬA: Handle optional idalbum (join Album nếu có)
        if (request.getIdalbum() != null && request.getIdalbum() > 0) {
            Album album = albumRepository.findById(request.getIdalbum())
                    .orElseThrow(() -> new AppException(ErrorCode.ALBUM_NOT_FOUND));
            song.setIdalbum(album);  // Set relation nếu valid
            log.info("Song '{}' assigned to album ID: {}", request.getTitle(), request.getIdalbum());
        } else {
            // Null/0/invalid: Không join album (null)
            song.setIdalbum(null);
            log.info("Song '{}' created without album (idalbum=null)", request.getTitle());
        }

        return songMapper.toSongResponse(songRepository.save(song));
    }

    public List<SongResponse> getSongs() {
        return songMapper.toSongResponses(songRepository.findAll());
    }

    public List<SongResponse> getSongsByAlbum(Integer albumId) {
        List<Song> songs = songRepository.findSongsByAlbumId(albumId);
        log.info("Fetched {} songs for album ID: {}", songs.size(), albumId);
        return songMapper.toSongResponses(songs);
    }

    public SongResponse getSong(Integer id) {
        Song song = songRepository.findById(id)
                .orElseThrow(() -> new AppException(ErrorCode.SONG_NOT_FOUND));
        return songMapper.toSongResponse(song);
    }

    @PreAuthorize("hasRole('ADMIN')")
    public SongResponse updateSong(Integer id, SongUpdateRequest request) {
        Song song = songRepository.findById(id)
                .orElseThrow(() -> new AppException(ErrorCode.SONG_NOT_FOUND));

        songMapper.updateSong(song, request);

        // SỬA: Handle optional idalbum tương tự create
        if (request.getIdalbum() != null && request.getIdalbum() > 0) {
            Album album = albumRepository.findById(request.getIdalbum())
                    .orElseThrow(() -> new AppException(ErrorCode.ALBUM_NOT_FOUND));
            song.setIdalbum(album);
        } else {
            song.setIdalbum(null);
        }

        return songMapper.toSongResponse(songRepository.save(song));
    }

    @PreAuthorize("hasRole('ADMIN')")
    public void deleteSong(Integer id) {
        if (!songRepository.existsById(id)) {
            throw new AppException(ErrorCode.SONG_NOT_FOUND);
        }
        songRepository.deleteById(id);
    }

    // SỬA: Đổi method cũ thành này (trả Song thay vì void)
    @Transactional
    public Song incrementListenCountAndReturn(Integer songId) {  // SỬA: Trả Song sau save
        Song song = songRepository.findById(songId)
                .orElseThrow(() -> new AppException(ErrorCode.SONG_NOT_FOUND));

        Integer currentViews = song.getViews() != null ? song.getViews() : 0;
        Integer newViews = currentViews + 1;
        song.setViews(newViews);

        Song savedSong = songRepository.save(song);  // SỬA: Save và trả song đã update
        log.info("Incremented views for song ID: {} from {} to {}", songId, currentViews, newViews);
        return savedSong;
    }
}