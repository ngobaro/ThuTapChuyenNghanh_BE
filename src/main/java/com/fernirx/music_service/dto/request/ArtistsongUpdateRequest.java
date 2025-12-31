package com.fernirx.music_service.dto.request;

import lombok.*;
import lombok.experimental.FieldDefaults;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class ArtistsongUpdateRequest {
    String role;
    Integer idartist;
    Integer idsong;
}