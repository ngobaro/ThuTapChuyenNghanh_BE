package com.fernirx.music_service.mapper;

import com.fernirx.music_service.dto.request.SongCreateRequest;
import com.fernirx.music_service.dto.request.SongUpdateRequest;
import com.fernirx.music_service.dto.response.SongResponse;
import com.fernirx.music_service.entity.Song;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;

import java.util.List;

@Mapper(componentModel = "spring")
public interface SongMapper {

    @Mapping(target = "idalbum", ignore = true)
    @Mapping(target = "id", ignore = true)
    Song toSong(SongCreateRequest songCreateRequest);

    @Mapping(target = "songId", source = "id")  // Map id của entity sang songId của response
    @Mapping(target = "idalbum", source = "idalbum.id")
    SongResponse toSongResponse(Song song);

    List<SongResponse> toSongResponses(List<Song> songs);

    @Mapping(target = "idalbum", ignore = true)
    @Mapping(target = "id", ignore = true)
    void updateSong(@MappingTarget Song song, SongUpdateRequest songUpdateRequest);
}