package com.fernirx.music_service.dto.request;

import lombok.*;
import lombok.experimental.FieldDefaults;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@FieldDefaults(level = AccessLevel.PRIVATE)
public class ListenhistoryCreateRequest {
    Integer iduser;
    Integer idsong;
    LocalDateTime listenDate;  // Optional, auto-set if null
}