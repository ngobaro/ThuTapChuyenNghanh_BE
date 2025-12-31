package com.fernirx.music_service.dto.response;

import com.fernirx.music_service.entity.Album;
import lombok.*;
import lombok.experimental.FieldDefaults;

import java.time.LocalDate;
import java.time.LocalTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@FieldDefaults(level = AccessLevel.PRIVATE)
public class SongResponse {
    int songId;
    String title;
    LocalTime duration;
    LocalDate releasedate;
    Integer views;
    String avatar;
    String path;
    String lyrics;
    Integer idalbum;
}
