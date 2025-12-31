package com.fernirx.music_service.dto.request;

import com.fernirx.music_service.entity.Artist;
import lombok.*;
import lombok.experimental.FieldDefaults;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@FieldDefaults(level = AccessLevel.PRIVATE)
public class AlbumCreateRequest {
    String albumname;
    Integer releaseyear;
    Integer idartist;
}