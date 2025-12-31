package com.fernirx.music_service.repository;

import com.fernirx.music_service.entity.Song;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface SongRepository extends JpaRepository<Song, Integer> {

    Optional<Song> findByTitle(String title);
    boolean existsByTitle(String title);

    @Query("SELECT s FROM Song s WHERE s.idalbum.id = :albumId")
    List<Song> findSongsByAlbumId(@Param("albumId") Integer albumId);
}