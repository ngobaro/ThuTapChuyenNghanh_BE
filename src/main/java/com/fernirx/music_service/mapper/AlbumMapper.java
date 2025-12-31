package com.fernirx.music_service.mapper;

import com.fernirx.music_service.dto.request.AlbumCreateRequest;
import com.fernirx.music_service.dto.request.AlbumUpdateRequest;
import com.fernirx.music_service.dto.response.AlbumResponse;
import com.fernirx.music_service.entity.Album;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;

import java.util.List;

@Mapper(componentModel = "spring")
public interface AlbumMapper {

    @Mapping(target = "idartist", ignore = true)
    Album toAlbum(AlbumCreateRequest albumCreateRequest);

    @Mapping(target = "idartist", source = "idartist.id")
    AlbumResponse toAlbumResponse(Album album);

    List<AlbumResponse> toAlbumResponses(List<Album> albums);
    @Mapping(target = "idartist", ignore = true)
    void updateAlbum(@MappingTarget Album album, AlbumUpdateRequest albumUpdateRequest);
}