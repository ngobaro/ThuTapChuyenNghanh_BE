package com.fernirx.music_service.mapper;

import com.fernirx.music_service.dto.request.ArtistCreateRequest;
import com.fernirx.music_service.dto.request.ArtistUpdateRequest;
import com.fernirx.music_service.dto.response.ArtistResponse;
import com.fernirx.music_service.entity.Artist;
import org.mapstruct.Mapper;
import org.mapstruct.MappingTarget;

import java.util.List;

@Mapper(componentModel = "spring")
public interface ArtistMapper {

    Artist toArtist(ArtistCreateRequest artistCreateRequest);

    ArtistResponse toArtistResponse(Artist artist);

    List<ArtistResponse> toArtistResponses(List<Artist> artists);

    void updateArtist(@MappingTarget Artist artist, ArtistUpdateRequest artistUpdateRequest);
}