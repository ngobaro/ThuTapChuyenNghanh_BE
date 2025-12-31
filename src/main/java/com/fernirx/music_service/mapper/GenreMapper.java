package com.fernirx.music_service.mapper;

import com.fernirx.music_service.dto.request.GenreCreateRequest;
import com.fernirx.music_service.dto.request.GenreUpdateRequest;
import com.fernirx.music_service.dto.response.GenreResponse;
import com.fernirx.music_service.entity.Genre;
import org.mapstruct.Mapper;
import org.mapstruct.MappingTarget;

import java.util.List;

@Mapper(componentModel = "spring")
public interface GenreMapper {
    Genre toGenre(GenreCreateRequest request);

    GenreResponse toGenreResponse(Genre genre);

    List<GenreResponse> toGenreResponses(List<Genre> genres);

    void updateGenre(@MappingTarget Genre genre, GenreUpdateRequest request);
}