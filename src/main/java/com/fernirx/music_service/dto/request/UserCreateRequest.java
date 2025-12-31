package com.fernirx.music_service.dto.request;

import com.fernirx.music_service.enums.Role;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.*;
import lombok.experimental.FieldDefaults;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@FieldDefaults(level = AccessLevel.PRIVATE)
public class UserCreateRequest {
    @NotBlank(message = "Username not blank")
    @Size(min = 3, max = 12,message = "USERNAME_INVALID")
    String username;
    @NotBlank(message = "password not blank")
    @Size(min = 8, max = 20,message = "PASSWORD_INVALID")
    String password;

    String email;


}
