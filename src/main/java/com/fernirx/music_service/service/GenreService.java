package com.fernirx.music_service.service;

import com.fernirx.music_service.dto.request.GenreCreateRequest;
import com.fernirx.music_service.dto.request.GenreUpdateRequest;
import com.fernirx.music_service.dto.response.GenreResponse;
import com.fernirx.music_service.dto.response.SongResponse;
import com.fernirx.music_service.entity.Genre;
import com.fernirx.music_service.entity.Song;
import com.fernirx.music_service.exception.AppException;
import com.fernirx.music_service.exception.ErrorCode;
import com.fernirx.music_service.mapper.GenreMapper;
import com.fernirx.music_service.mapper.SongMapper;
import com.fernirx.music_service.repository.GenreRepository;
import com.fernirx.music_service.repository.SongRepository;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class GenreService {
    GenreRepository genreRepository;
    GenreMapper genreMapper;
    SongRepository songRepository;
    SongMapper songMapper;

    // Ghi chú: Tạo genre mới (admin only)
    @PreAuthorize("hasRole('ADMIN')")
    public GenreResponse createGenre(GenreCreateRequest request) {
        // Ghi chú: Kiểm tra trùng tên
        if (genreRepository.existsByGenrename(request.getGenrename())) {
            throw new AppException(ErrorCode.GENRE_EXISTED);
        }

        Genre genre = genreMapper.toGenre(request);
        return genreMapper.toGenreResponse(genreRepository.save(genre));
    }

    // Ghi chú: Lấy tất cả genres
    public List<GenreResponse> getGenres() {
        return genreMapper.toGenreResponses(genreRepository.findAll());
    }

    // Ghi chú: Lấy genre theo ID
    public GenreResponse getGenre(Integer id) {
        Genre genre = genreRepository.findById(id)
                .orElseThrow(() -> new AppException(ErrorCode.GENRE_NOT_FOUND));
        return genreMapper.toGenreResponse(genre);
    }

    // Ghi chú: Cập nhật genre (admin only)
    @PreAuthorize("hasRole('ADMIN')")
    public GenreResponse updateGenre(Integer id, GenreUpdateRequest request) {
        Genre genre = genreRepository.findById(id)
                .orElseThrow(() -> new AppException(ErrorCode.GENRE_NOT_FOUND));
        genreMapper.updateGenre(genre, request);
        return genreMapper.toGenreResponse(genreRepository.save(genre));
    }

    // Ghi chú: Xóa genre (admin only)
    @PreAuthorize("hasRole('ADMIN')")
    public void deleteGenre(Integer id) {
        if (!genreRepository.existsById(id)) {
            throw new AppException(ErrorCode.GENRE_NOT_FOUND);
        }
        genreRepository.deleteById(id);
    }

    // Ghi chú: Các methods cũ cho songs (giữ nguyên)
    @PreAuthorize("hasRole('ADMIN')")
    public void addSongToGenre(Integer genreId, Integer songId) {
        Genre genre = genreRepository.findById(genreId)
                .orElseThrow(() -> new AppException(ErrorCode.GENRE_NOT_FOUND));
        Song song = songRepository.findById(songId)
                .orElseThrow(() -> new AppException(ErrorCode.SONG_NOT_FOUND));

        if (genre.getSongs().contains(song)) {
            throw new AppException(ErrorCode.GENRESONG_EXISTED);
        }

        genre.getSongs().add(song);
        genreRepository.save(genre);
    }

    @PreAuthorize("hasRole('ADMIN')")
    public void removeSongFromGenre(Integer genreId, Integer songId) {
        Genre genre = genreRepository.findById(genreId)
                .orElseThrow(() -> new AppException(ErrorCode.GENRE_NOT_FOUND));
        Song song = songRepository.findById(songId)
                .orElseThrow(() -> new AppException(ErrorCode.SONG_NOT_FOUND));

        genre.getSongs().remove(song);
        genreRepository.save(genre);
    }

    public List<SongResponse> getSongsInGenre(Integer genreId) {
        Genre genre = genreRepository.findById(genreId)
                .orElseThrow(() -> new AppException(ErrorCode.GENRE_NOT_FOUND));
        return songMapper.toSongResponses(new ArrayList<>(genre.getSongs()));
    }
}