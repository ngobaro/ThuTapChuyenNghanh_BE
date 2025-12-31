package com.fernirx.music_service.dto.request;

import lombok.*;
import lombok.experimental.FieldDefaults;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@FieldDefaults(level = AccessLevel.PRIVATE)
public class ArtistsongCreateRequest {
    String role;
    Integer idartist;
    Integer idsong;
}