package com.fernirx.music_service.service;

import com.fernirx.music_service.dto.request.AlbumCreateRequest;
import com.fernirx.music_service.dto.request.AlbumUpdateRequest;
import com.fernirx.music_service.dto.response.AlbumResponse;
import com.fernirx.music_service.entity.Album;
import com.fernirx.music_service.entity.Artist;
import com.fernirx.music_service.exception.AppException;
import com.fernirx.music_service.exception.ErrorCode;
import com.fernirx.music_service.mapper.AlbumMapper;
import com.fernirx.music_service.repository.AlbumRepository;
import com.fernirx.music_service.repository.ArtistRepository;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class AlbumService {
    AlbumRepository albumRepository;
    AlbumMapper albumMapper;
    ArtistRepository artistRepository;

    public AlbumResponse getAlbumInfo() {
        var context = SecurityContextHolder.getContext();
        String name = context.getAuthentication().getName();
        log.info("getMyInfo : {}", name);
        Album album = albumRepository.findByAlbumname(name)
                .orElseThrow(() -> new AppException(ErrorCode.ALBUM_NOT_FOUND)); // Giả sử ErrorCode có ALBUM_NOT_FOUND, nếu không thì dùng SONG_NOT_FOUND tương tự
        return albumMapper.toAlbumResponse(album);
    }

    @PreAuthorize("hasRole('ADMIN')")  // Chỉ admin mới tạo được
    public AlbumResponse createAlbum(AlbumCreateRequest request) {

        // Kiểm tra trùng albumname
        if (albumRepository.existsByAlbumname(request.getAlbumname())) {
            throw new AppException(ErrorCode.ALBUM_EXISTED); // Giả sử có ErrorCode.ALBUM_EXISTED
        }

        Artist artist = artistRepository.findById(request.getIdartist())
                .orElseThrow(() -> new AppException(ErrorCode.ARTIST_NOT_FOUND)); // Giả sử có ErrorCode.ARTIST_NOT_FOUND

        Album album = albumMapper.toAlbum(request);
        album.setIdartist(artist);

        return albumMapper.toAlbumResponse(albumRepository.save(album));
    }

    public List<AlbumResponse> getAlbums() {
        return albumMapper.toAlbumResponses(albumRepository.findAll());
    }

    public AlbumResponse getAlbum(Integer id) {
        Album album = albumRepository.findById(id)
                .orElseThrow(() -> new AppException(ErrorCode.ALBUM_NOT_FOUND));
        return albumMapper.toAlbumResponse(album);
    }

    @PreAuthorize("hasRole('ADMIN')")
    public AlbumResponse updateAlbum(Integer id, AlbumUpdateRequest request) {
        Album album = albumRepository.findById(id)
                .orElseThrow(() -> new AppException(ErrorCode.ALBUM_NOT_FOUND));
        albumMapper.updateAlbum(album, request);
        return albumMapper.toAlbumResponse(albumRepository.save(album));
    }

    @PreAuthorize("hasRole('ADMIN')")
    public void deleteAlbum(Integer id) {
        if (!albumRepository.existsById(id)) {
            throw new AppException(ErrorCode.ALBUM_NOT_FOUND);
        }
        albumRepository.deleteById(id);
    }
}