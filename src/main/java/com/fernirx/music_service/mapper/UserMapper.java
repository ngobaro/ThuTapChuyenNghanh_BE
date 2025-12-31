package com.fernirx.music_service.mapper;

import com.fernirx.music_service.dto.request.UserCreateRequest;
import com.fernirx.music_service.dto.request.UserUpdateRequest;
import com.fernirx.music_service.dto.response.UserResponse;
import com.fernirx.music_service.entity.User;
import org.mapstruct.Mapper;
import org.mapstruct.MappingTarget;

import java.util.List;

// Annotation đánh dấu interface này là một mapper của MapStruct, kích hoạt việc tự động generate implementation.
// componentModel = "spring": Tích hợp với Spring Framework, tạo bean để có thể inject UserMapper như một dependency.
@Mapper(componentModel = "spring")

// Khai báo interface UserMapper, định nghĩa các phương thức mapping giữa DTO và Entity.
public interface UserMapper {

    // Phương thức chuyển đổi từ UserCreateRequest (DTO request tạo user) sang User (entity JPA).
// MapStruct sẽ tự động map các trường tương ứng giữa hai object này.
    User toUser(UserCreateRequest userRequest);

    // Phương thức chuyển đổi từ User (entity) sang UserResponse (DTO response).
// Dùng để trả về dữ liệu user an toàn cho client, tránh expose các trường nhạy cảm như password.
    UserResponse toUserResponse(User user);

    // Phương thức chuyển đổi danh sách User (entities) sang danh sách UserResponse (DTO responses).
// MapStruct hỗ trợ tự động mapping cho collections như List.
    List<UserResponse> toUserResponses(List<User> users);

    // Phương thức cập nhật entity User hiện có dựa trên UserUpdateRequest (DTO request cập nhật).
// @MappingTarget chỉ định 'user' là target để update trực tiếp, tránh tạo object mới.
// Trả về void, chỉ modify in-place trên entity.
    void updateUser(@MappingTarget User user, UserUpdateRequest userRequest);

}