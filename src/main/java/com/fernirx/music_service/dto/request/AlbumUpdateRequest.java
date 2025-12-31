package com.fernirx.music_service.dto.request;

import com.fernirx.music_service.entity.Artist;
import lombok.*;
import lombok.experimental.FieldDefaults;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class AlbumUpdateRequest {
    String albumname;
    Integer releaseyear;
    Integer idartist;
}