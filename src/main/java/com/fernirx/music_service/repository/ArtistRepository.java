package com.fernirx.music_service.repository;

import com.fernirx.music_service.entity.Artist;
import com.fernirx.music_service.entity.Artistsong;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ArtistRepository extends JpaRepository<Artist, Integer> {

    Optional<Artist> findByArtistname(String artistname);
    boolean existsByArtistname(String artistname);
    // Trong ArtistsongRepository.java thêm method này
}