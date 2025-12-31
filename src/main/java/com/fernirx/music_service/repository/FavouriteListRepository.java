package com.fernirx.music_service.repository;

import com.fernirx.music_service.entity.Favouritelist;
import com.fernirx.music_service.entity.Song;
import com.fernirx.music_service.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
@Repository
public interface FavouriteListRepository extends JpaRepository<Favouritelist, Integer> {
    boolean existsByIduserAndIdsong(User user, Song song);
    void deleteByIduserAndIdsong(User user, Song song);
    List<Favouritelist> findByIduser(User user);
}