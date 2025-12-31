package com.fernirx.music_service.controller;

import com.fernirx.music_service.dto.request.ApiResponse;
import com.fernirx.music_service.dto.request.ListenhistoryCreateRequest;
import com.fernirx.music_service.dto.response.ListenhistoryResponse;
import com.fernirx.music_service.service.ListenhistoryService;  // Tạo service tương tự
import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Slf4j
@RestController
@RequestMapping("/listenhistories")
public class ListenhistoryController {
    @Autowired
    private ListenhistoryService listenhistoryService;

    @PostMapping
    @PreAuthorize("hasAnyRole('USER', 'ADMIN')")
    ApiResponse<ListenhistoryResponse> createListenHistory(@RequestBody @Valid ListenhistoryCreateRequest request) {
        return ApiResponse.<ListenhistoryResponse>builder()

                .result(listenhistoryService.createListenHistory(request))
                .build();
    }

    @GetMapping
    ApiResponse<List<ListenhistoryResponse>> getListenHistories() {
        return ApiResponse.<List<ListenhistoryResponse>>builder()
                .result(listenhistoryService.getListenHistories())
                .build();
    }

    @GetMapping("/{userId}")
    ApiResponse<List<ListenhistoryResponse>> getUserHistory(@PathVariable Integer userId) {
        return ApiResponse.<List<ListenhistoryResponse>>builder()
                .result(listenhistoryService.getUserHistory(userId))
                .build();
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    String deleteListenHistory(@PathVariable Integer id) {
        listenhistoryService.deleteListenHistory(id);
        return "Listen history has been deleted";
    }
}