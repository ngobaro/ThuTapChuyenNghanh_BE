package com.fernirx.music_service.mapper;

import com.fernirx.music_service.dto.request.ArtistsongCreateRequest;
import com.fernirx.music_service.dto.request.ArtistsongUpdateRequest;
import com.fernirx.music_service.dto.response.ArtistsongResponse;
import com.fernirx.music_service.entity.Artistsong;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;

import java.util.List;

@Mapper(componentModel = "spring")
public interface ArtistsongMapper {

    @Mapping(target = "idartist", ignore = true)
    @Mapping(target = "idsong", ignore = true)
    Artistsong toArtistsong(ArtistsongCreateRequest request);

    @Mapping(target = "idartist", source = "idartist.id")
    @Mapping(target = "idsong", source = "idsong.id")
    ArtistsongResponse toArtistsongResponse(Artistsong artistsong);

    List<ArtistsongResponse> toArtistsongResponses(List<Artistsong> artistsongs);

    @Mapping(target = "idartist", ignore = true)
    @Mapping(target = "idsong", ignore = true)
    void updateArtistsong(@MappingTarget Artistsong artistsong, ArtistsongUpdateRequest request);
}