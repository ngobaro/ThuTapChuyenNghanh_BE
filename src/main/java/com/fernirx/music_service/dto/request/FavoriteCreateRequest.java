// FILE: src/main/java/com/fernirx/music_service/dto/request/FavoriteCreateRequest.java
package com.fernirx.music_service.dto.request;

import lombok.*;
import lombok.experimental.FieldDefaults;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@FieldDefaults(level = AccessLevel.PRIVATE)
public class FavoriteCreateRequest {
    Integer songId;  // IDsong để add favorite
}