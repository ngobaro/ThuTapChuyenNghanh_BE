package com.fernirx.music_service.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.*;
import lombok.experimental.FieldDefaults;

import java.time.LocalDate;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class UserUpdateRequest {
    @NotBlank(message = "Username not blank")
    @Size(min = 3, max = 12,message = "USERNAME_INVALID")
    String username;
    @NotBlank(message = "password not blank")
    @Size(min = 8, max = 20,message = "PASSWORD_INVALID")
    String password;

    String email;
}
