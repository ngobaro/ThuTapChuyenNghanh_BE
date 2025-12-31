package com.fernirx.music_service.repository;

import com.fernirx.music_service.entity.Playlist;
import com.fernirx.music_service.entity.Playlistsong;
import com.fernirx.music_service.entity.Song;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface PlayListSongRepository extends JpaRepository<Playlistsong, Integer> {
    void deleteByIdplaylistAndIdsong(Playlist playlist, Song song);
    boolean existsByIdplaylistAndIdsong(Playlist playlist, Song song);
    List<Playlistsong> findByIdplaylist(Playlist playlist);
}