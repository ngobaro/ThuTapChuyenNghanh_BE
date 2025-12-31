package com.fernirx.music_service.service;

import com.fernirx.music_service.dto.request.ArtistsongCreateRequest;
import com.fernirx.music_service.dto.request.ArtistsongUpdateRequest;
import com.fernirx.music_service.dto.response.ArtistsongResponse;
import com.fernirx.music_service.entity.Artist;
import com.fernirx.music_service.entity.Artistsong;
import com.fernirx.music_service.entity.Song;
import com.fernirx.music_service.exception.AppException;
import com.fernirx.music_service.exception.ErrorCode;
import com.fernirx.music_service.mapper.ArtistsongMapper;
import com.fernirx.music_service.repository.ArtistRepository;
import com.fernirx.music_service.repository.ArtistsongRepository;
import com.fernirx.music_service.repository.SongRepository;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class ArtistsongService {
    ArtistsongRepository artistsongRepository;
    ArtistsongMapper artistsongMapper;
    ArtistRepository artistRepository;
    SongRepository songRepository;

    @PreAuthorize("hasRole('ADMIN')")
    public ArtistsongResponse createArtistsong(ArtistsongCreateRequest request) {
        if (artistsongRepository.existsByIdartistIdAndIdsongId(request.getIdartist(), request.getIdsong())) {
            throw new AppException(ErrorCode.ARTISTSONG_EXISTED);
        }

        Artistsong artistsong = artistsongMapper.toArtistsong(request);

        Artist artist = artistRepository.findById(request.getIdartist())
                .orElseThrow(() -> new AppException(ErrorCode.ARTIST_NOT_FOUND));
        artistsong.setIdartist(artist);

        Song song = songRepository.findById(request.getIdsong())
                .orElseThrow(() -> new AppException(ErrorCode.SONG_NOT_FOUND));
        artistsong.setIdsong(song);

        return artistsongMapper.toArtistsongResponse(artistsongRepository.save(artistsong));
    }

    public List<ArtistsongResponse> getArtistsongs() {
        return artistsongMapper.toArtistsongResponses(artistsongRepository.findAll());
    }

    public ArtistsongResponse getArtistsong(Integer id) {
        Artistsong artistsong = artistsongRepository.findById(id)
                .orElseThrow(() -> new AppException(ErrorCode.ARTISTSONG_NOT_FOUND));
        return artistsongMapper.toArtistsongResponse(artistsong);
    }

    @PreAuthorize("hasRole('ADMIN')")
    public ArtistsongResponse updateArtistsong(Integer id, ArtistsongUpdateRequest request) {
        Artistsong artistsong = artistsongRepository.findById(id)
                .orElseThrow(() -> new AppException(ErrorCode.ARTISTSONG_NOT_FOUND));

        if (request.getIdartist() != null) {
            Artist artist = artistRepository.findById(request.getIdartist())
                    .orElseThrow(() -> new AppException(ErrorCode.ARTIST_NOT_FOUND));
            artistsong.setIdartist(artist);
        }
        if (request.getIdsong() != null) {
            Song song = songRepository.findById(request.getIdsong())
                    .orElseThrow(() -> new AppException(ErrorCode.SONG_NOT_FOUND));
            artistsong.setIdsong(song);
        }

        artistsongMapper.updateArtistsong(artistsong, request);
        return artistsongMapper.toArtistsongResponse(artistsongRepository.save(artistsong));
    }

    @PreAuthorize("hasRole('ADMIN')")
    public void deleteArtistsong(Integer id) {
        if (!artistsongRepository.existsById(id)) {
            throw new AppException(ErrorCode.ARTISTSONG_NOT_FOUND);
        }
        artistsongRepository.deleteById(id);
    }

    // Thêm hàm này vào ArtistsongService.java (sau hàm getArtistsong)
    public List<ArtistsongResponse> getArtistsongsBySongId(Integer songId) {
        List<Artistsong> artistsongs = artistsongRepository.findByIdsongId(songId);
        return artistsongMapper.toArtistsongResponses(artistsongs);
    }
}