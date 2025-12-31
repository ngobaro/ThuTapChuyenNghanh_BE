package com.fernirx.music_service.mapper;

import com.fernirx.music_service.dto.request.PlaylistsongCreateRequest;
import com.fernirx.music_service.dto.request.PlaylistsongUpdateRequest;
import com.fernirx.music_service.dto.response.PlaylistsongResponse;
import com.fernirx.music_service.entity.Playlistsong;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;

import java.util.List;

@Mapper(componentModel = "spring")
public interface PlaylistsongMapper {

    @Mapping(target = "idsong", ignore = true)
    @Mapping(target = "idplaylist", ignore = true)
    Playlistsong toPlaylistsong(PlaylistsongCreateRequest playlistsongCreateRequest);

    @Mapping(target = "idsong", source = "idsong.id")
    @Mapping(target = "idplaylist", source = "idplaylist.id")
    PlaylistsongResponse toPlaylistsongResponse(Playlistsong playlistsong);

    List<PlaylistsongResponse> toPlaylistsongResponses(List<Playlistsong> playlistsongs);

    @Mapping(target = "idsong", ignore = true)
    @Mapping(target = "idplaylist", ignore = true)
    void updatePlaylistsong(@MappingTarget Playlistsong playlistsong, PlaylistsongUpdateRequest playlistsongUpdateRequest);
}