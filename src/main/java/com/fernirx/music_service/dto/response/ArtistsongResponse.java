package com.fernirx.music_service.dto.response;

import lombok.*;
import lombok.experimental.FieldDefaults;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class ArtistsongResponse {
    Integer id;
    String role;
    Integer idartist;
    Integer idsong;
}