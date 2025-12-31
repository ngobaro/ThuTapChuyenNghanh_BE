// FILE: com/fernirx/music_service/service/ListenhistoryService.java
// Fixed: In createListenHistory, check for existing entry for the same user/song on the current day using native query.
// If exists, UPDATE listen_date to NOW() (minimize entity usage with @Modifying @Query native).
// Else, create new entity and save. Added logging. Handles validation. Limited entity loading for check.

package com.fernirx.music_service.service;

import com.fernirx.music_service.dto.request.ListenhistoryCreateRequest;
import com.fernirx.music_service.dto.request.ListenhistoryUpdateRequest;
import com.fernirx.music_service.dto.response.ListenhistoryResponse;
import com.fernirx.music_service.entity.Listenhistory;
import com.fernirx.music_service.entity.Song;
import com.fernirx.music_service.entity.User;
import com.fernirx.music_service.exception.AppException;
import com.fernirx.music_service.exception.ErrorCode;
import com.fernirx.music_service.mapper.ListenhistoryMapper;
import com.fernirx.music_service.repository.ListenhistoryRepository;
import com.fernirx.music_service.repository.SongRepository;
import com.fernirx.music_service.repository.UserRepository;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@Transactional
public class ListenhistoryService {
    ListenhistoryRepository listenhistoryRepository;
    ListenhistoryMapper listenhistoryMapper;
    UserRepository userRepository;
    SongRepository songRepository;

    @PreAuthorize("hasAnyRole('USER', 'ADMIN')")
    public ListenhistoryResponse createListenHistory(ListenhistoryCreateRequest request) {
        log.info("Creating listen history for songId: {}, userId: {}", request.getIdsong(), request.getIduser());

        // Validate request
        if (request.getIdsong() == null || request.getIduser() == null) {
            throw new AppException(ErrorCode.INVALID_REQUEST);
        }

        Integer songId = request.getIdsong();
        Integer userId = request.getIduser();
        LocalDate today = LocalDate.now();

        // FIXED: Check existence with native query (minimize entity usage)
        int updatedRows = listenhistoryRepository.updateListenDateIfExistsToday(userId, songId, today);
        if (updatedRows > 0) {
            log.info("Updated existing listen history for userId: {}, songId: {} on today (rows: {})", userId, songId, updatedRows);
            // Return the updated entry (fetch minimal)
            Listenhistory updated = listenhistoryRepository.findTopByIduserIdAndIdsongIdOrderByListenDateDesc(userId, songId)
                    .orElseThrow(() -> new AppException(ErrorCode.INTERNAL_SERVER_ERROR));
            return listenhistoryMapper.toListenhistoryResponse(updated);
        }

        // Create new if no existing today
        Listenhistory listenhistory = listenhistoryMapper.toListenhistory(request);

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new AppException(ErrorCode.USER_NOT_FOUND));
        listenhistory.setIduser(user);

        Song song = songRepository.findById(songId)
                .orElseThrow(() -> new AppException(ErrorCode.SONG_NOT_FOUND));
        listenhistory.setIdsong(song);

        // Auto set date if null
        if (listenhistory.getListenDate() == null) {
            listenhistory.setListenDate(LocalDateTime.now());
        }

        Listenhistory saved = listenhistoryRepository.save(listenhistory);
        log.info("Created new listen history: idlisten={}", saved.getId());

        return listenhistoryMapper.toListenhistoryResponse(saved);
    }

    public List<ListenhistoryResponse> getListenHistories() {
        log.debug("Fetching all listen histories");
        return listenhistoryMapper.toListenhistoryResponses(listenhistoryRepository.findAll());
    }

    public List<ListenhistoryResponse> getUserHistory(Integer userId) {
        log.debug("Fetching user history for userId: {}", userId);
        return listenhistoryMapper.toListenhistoryResponses(listenhistoryRepository.findByIduserId(userId));
    }

    public ListenhistoryResponse getListenHistory(Integer id) {
        Listenhistory listenhistory = listenhistoryRepository.findById(id)
                .orElseThrow(() -> new AppException(ErrorCode.LISTENHISTORY_NOT_FOUND));
        return listenhistoryMapper.toListenhistoryResponse(listenhistory);
    }

    @PreAuthorize("hasRole('ADMIN')")
    public ListenhistoryResponse updateListenHistory(Integer id, ListenhistoryUpdateRequest request) {
        Listenhistory listenhistory = listenhistoryRepository.findById(id)
                .orElseThrow(() -> new AppException(ErrorCode.LISTENHISTORY_NOT_FOUND));

        if (request.getIduser() != null) {
            User user = userRepository.findById(request.getIduser())
                    .orElseThrow(() -> new AppException(ErrorCode.USER_NOT_FOUND));
            listenhistory.setIduser(user);
        }
        if (request.getIdsong() != null) {
            Song song = songRepository.findById(request.getIdsong())
                    .orElseThrow(() -> new AppException(ErrorCode.SONG_NOT_FOUND));
            listenhistory.setIdsong(song);
        }

        listenhistoryMapper.updateListenhistory(listenhistory, request);
        return listenhistoryMapper.toListenhistoryResponse(listenhistoryRepository.save(listenhistory));
    }

    @PreAuthorize("hasRole('ADMIN')")
    public void deleteListenHistory(Integer id) {
        if (!listenhistoryRepository.existsById(id)) {
            throw new AppException(ErrorCode.LISTENHISTORY_NOT_FOUND);
        }
        listenhistoryRepository.deleteById(id);
        log.info("Deleted listen history: idlisten={}", id);
    }
}