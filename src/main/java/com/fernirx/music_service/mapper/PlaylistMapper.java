package com.fernirx.music_service.mapper;

import com.fernirx.music_service.dto.request.PlaylistCreateRequest;
import com.fernirx.music_service.dto.request.PlaylistUpdateRequest;
import com.fernirx.music_service.dto.response.PlaylistResponse;
import com.fernirx.music_service.entity.Playlist;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;

import java.util.List;

@Mapper(componentModel = "spring", uses = {SongMapper.class})  // uses = SongMapper để map nested songs nếu cần
public interface PlaylistMapper {

    @Mapping(target = "iduser", ignore = true)  // Handle in service
    Playlist toPlaylist(PlaylistCreateRequest playlistCreateRequest);

    @Mapping(target = "iduser", source = "iduser.id")
    @Mapping(target = "songs", source = "songs")  // Map collection songs (MapStruct tự handle)
    PlaylistResponse toPlaylistResponse(Playlist playlist);

    List<PlaylistResponse> toPlaylistResponses(List<Playlist> playlists);

    @Mapping(target = "iduser", ignore = true)
    @Mapping(target = "songs", ignore = true)  // Ignore collection khi update (handle thủ công nếu cần)
    void updatePlaylist(@MappingTarget Playlist playlist, PlaylistUpdateRequest playlistUpdateRequest);
}