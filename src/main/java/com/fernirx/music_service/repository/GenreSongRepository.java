package com.fernirx.music_service.repository;

import com.fernirx.music_service.entity.Genre;
import com.fernirx.music_service.entity.Genresong;
import com.fernirx.music_service.entity.Song;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface GenreSongRepository extends JpaRepository<Genresong, Integer> {
    List<Genresong> findByIdsong(Song song);                    // lấy tất cả genre của 1 bài
    List<Genresong> findByIdgenre(Genre genre);                // lấy tất cả bài thuộc 1 genre
    boolean existsByIdgenreAndIdsong(Genre genre, Song song);
    void deleteByIdgenreAndIdsong(Genre genre, Song song);
}
