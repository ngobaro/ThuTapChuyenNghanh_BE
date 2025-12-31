package com.fernirx.music_service.dto.request;

import com.fernirx.music_service.entity.User;
import lombok.*;
import lombok.experimental.FieldDefaults;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class PlaylistUpdateRequest {
    String nameplaylist;
    Integer iduser;
}