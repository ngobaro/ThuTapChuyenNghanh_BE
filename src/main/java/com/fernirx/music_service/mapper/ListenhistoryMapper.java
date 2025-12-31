package com.fernirx.music_service.mapper;

import com.fernirx.music_service.dto.request.ListenhistoryCreateRequest;
import com.fernirx.music_service.dto.request.ListenhistoryUpdateRequest;
import com.fernirx.music_service.dto.response.ListenhistoryResponse;
import com.fernirx.music_service.entity.Listenhistory;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;

import java.util.List;

@Mapper(componentModel = "spring")
public interface ListenhistoryMapper {

    @Mapping(target = "iduser", ignore = true)
    @Mapping(target = "idsong", ignore = true)
    Listenhistory toListenhistory(ListenhistoryCreateRequest request);

    @Mapping(target = "iduser", source = "iduser.id")
    @Mapping(target = "idsong", source = "idsong.id")
    ListenhistoryResponse toListenhistoryResponse(Listenhistory listenhistory);

    List<ListenhistoryResponse> toListenhistoryResponses(List<Listenhistory> listenhistories);

    @Mapping(target = "iduser", ignore = true)
    @Mapping(target = "idsong", ignore = true)
    void updateListenhistory(@MappingTarget Listenhistory listenhistory, ListenhistoryUpdateRequest request);
}