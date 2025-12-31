package com.fernirx.music_service.repository;

import com.fernirx.music_service.entity.Album;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface AlbumRepository extends JpaRepository<Album, Integer> {

    Optional<Album> findByAlbumname(String albumname);
    boolean existsByAlbumname(String albumname);
}