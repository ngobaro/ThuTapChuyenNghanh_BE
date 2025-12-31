package com.fernirx.music_service.repository;

import com.fernirx.music_service.entity.Artist;
import com.fernirx.music_service.entity.Artistsong;
import com.fernirx.music_service.entity.Song;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ArtistsongRepository extends JpaRepository<Artistsong, Integer> {
    // Lấy tất cả vai trò của nghệ sĩ trong 1 bài hát (main, featured, producer…)
    List<Artistsong> findByIdsong(Song song);

    // Lấy tất cả bài hát mà 1 nghệ sĩ tham gia (dù là main hay featured)
    List<Artistsong> findByIdartist(Artist artist);

    // Kiểm tra 1 nghệ sĩ đã tham gia bài hát này chưa (bất kỳ vai trò nào) - Với entities
    boolean existsByIdartistAndIdsong(Artist artist, Song song);

    // Xóa 1 mối quan hệ nghệ sĩ - bài hát cụ thể
    void deleteByIdartistAndIdsong(Artist artist, Song song);

    // Bonus: lấy chỉ những bài mà nghệ sĩ là "main artist"
    List<Artistsong> findByIdartistAndRole(Artist artist, String role);

    // Bonus: lấy chỉ những bài hát có "featured" artist"
    List<Artistsong> findByIdsongAndRole(Song song, String role);

    // ← THÊM: Methods với Integer để service dùng trực tiếp (tránh load entity thừa)
    boolean existsByIdartistIdAndIdsongId(Integer artistId, Integer songId);

    void deleteByIdartistIdAndIdsongId(Integer artistId, Integer songId);

    List<Artistsong> findByIdsongId(Integer songId);

    List<Artistsong> findByIdartistId(Integer artistId);

    List<Artistsong> findByIdartistIdAndRole(Integer artistId, String role);

    List<Artistsong> findByIdsongIdAndRole(Integer songId, String role);


}