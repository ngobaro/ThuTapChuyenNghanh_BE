// FILE: com/fernirx/music_service/repository/ListenhistoryRepository.java
// Fixed: Added native @Modifying @Query for updateListenDateIfExistsToday (update without loading entity).
// Added findTopByIduserIdAndIdsongIdOrderByListenDateDesc for fetching updated entry minimally.

package com.fernirx.music_service.repository;

import com.fernirx.music_service.entity.Listenhistory;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
@Transactional
public interface ListenhistoryRepository extends JpaRepository<Listenhistory, Integer> {
    List<Listenhistory> findByIduserId(Integer userId);

    boolean existsByIduserIdAndIdsongId(Integer userId, Integer songId);

    // FIXED: Native query to update listen_date if exists on today (no entity load, returns rows affected)
    @Modifying
    @Query(value = "UPDATE listenhistory SET listen_date = NOW() WHERE iduser = :userId AND idsong = :songId AND DATE(listen_date) = :date", nativeQuery = true)
    int updateListenDateIfExistsToday(@Param("userId") Integer userId, @Param("songId") Integer songId, @Param("date") LocalDate date);

    // Fetch latest entry for user/song (minimal, after update)
    Optional<Listenhistory> findTopByIduserIdAndIdsongIdOrderByListenDateDesc(Integer userId, Integer songId);
}