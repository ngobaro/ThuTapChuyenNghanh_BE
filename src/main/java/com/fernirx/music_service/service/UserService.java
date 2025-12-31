package com.fernirx.music_service.service;

import com.fernirx.music_service.dto.request.UserCreateRequest;
import com.fernirx.music_service.dto.request.UserUpdateRequest;
import com.fernirx.music_service.dto.response.SongResponse;
import com.fernirx.music_service.dto.response.UserResponse;
import com.fernirx.music_service.entity.Song;
import com.fernirx.music_service.entity.User;
import com.fernirx.music_service.enums.Role;
import com.fernirx.music_service.exception.AppException;
import com.fernirx.music_service.exception.ErrorCode;
import com.fernirx.music_service.mapper.SongMapper;
import com.fernirx.music_service.mapper.UserMapper;
import com.fernirx.music_service.repository.SongRepository;
import com.fernirx.music_service.repository.UserRepository;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.access.prepost.PostAuthorize;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;


@Slf4j
@Service
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE,makeFinal = true)
public class UserService {
    UserRepository userRepository;
    UserMapper userMapper;
    SongRepository songRepository;
    SongMapper songMapper;
    PasswordEncoder passwordEncoder;

    public UserResponse createUser (UserCreateRequest request){

        if(userRepository.existsByUsername(request.getUsername())){
            throw new AppException(ErrorCode.USER_EXISTED);
        }

        User user = userMapper.toUser(request);

        user.setPassword(passwordEncoder.encode(request.getPassword()));
        user.setRole(Role.USER);

        return userMapper.toUserResponse(userRepository.save(user));
    }

    @PreAuthorize("hasRole('ADMIN')")
    public List<UserResponse> getUsers(){
        List<User> users = userRepository.findAll();
        return userMapper.toUserResponses(users);
    }

    @PostAuthorize("returnObject.username == authentication.name")
    public UserResponse getUser(Integer id){
        log.info("getUser : {}", id);
        return userMapper.toUserResponse(userRepository.findById(id)
                .orElseThrow(() ->new AppException(ErrorCode.USER_NOT_FOUND)));
    }

    public UserResponse getMyInfo(){
        var context = SecurityContextHolder.getContext();
        String name = context.getAuthentication().getName();
        log.info("getMyInfo : {}", name);
        User user = userRepository.findByUsername(name)
                .orElseThrow(() ->new AppException(ErrorCode.USER_NOT_EXISTED));
        return userMapper.toUserResponse(user);
    }

    public UserResponse updateUser(Integer id, UserUpdateRequest request){
        User user = userRepository.findById(id).orElseThrow(()
                ->new AppException(ErrorCode.USER_NOT_FOUND));
        userMapper.updateUser(user,request);
        return userMapper.toUserResponse(userRepository.save(user));
    }

    public void deleteUser(Integer id){
        userRepository.deleteById(id);
    }



    /// liên kết mối liên hệ với FavoriteSong mới thêm vào
    public void addFavoriteSong(Integer userId, Integer songId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new AppException(ErrorCode.USER_NOT_FOUND));
        Song song = songRepository.findById(songId)
                .orElseThrow(() -> new AppException(ErrorCode.SONG_NOT_FOUND));

        if (user.getFavorites().contains(song)) {
            throw new AppException(ErrorCode.FAVOURITE_EXISTED);
        }

        user.getFavorites().add(song);
        userRepository.save(user);
    }

    public void removeFavoriteSong(Integer userId, Integer songId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new AppException(ErrorCode.USER_NOT_FOUND));
        Song song = songRepository.findById(songId)
                .orElseThrow(() -> new AppException(ErrorCode.SONG_NOT_FOUND));

        user.getFavorites().remove(song);
        userRepository.save(user);
    }

    public List<SongResponse> getFavoriteSongs(Integer userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new AppException(ErrorCode.USER_NOT_FOUND));
        return songMapper.toSongResponses(new ArrayList<>(user.getFavorites()));
    }

}
