package com.fernirx.music_service.repository;

import com.fernirx.music_service.entity.Playlist;
import com.fernirx.music_service.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface PlaylistRepository extends JpaRepository<Playlist, Integer> {

    Optional<Playlist> findByNameplaylist(String nameplaylist);
    boolean existsByNameplaylist(String nameplaylist);

    /**
     * Tìm playlists theo user (dùng cho getPlaylistsByUser).
     */
    List<Playlist> findByIduser(User user);

    /**
     * Kiểm tra playlist tồn tại theo name và userId (dùng cho createPlaylist để tránh duplicate per user).
     */
    boolean existsByNameplaylistAndIduserId(String nameplaylist, Integer userId);

    /**
     * Optional: Tìm playlist theo name và user (nếu cần cho unique check chi tiết hơn).
     */
    @Query("SELECT p FROM Playlist p WHERE p.nameplaylist = :name AND p.iduser.id = :userId")
    Optional<Playlist> findByNameplaylistAndIduserId(@Param("name") String nameplaylist, @Param("userId") Integer userId);
}