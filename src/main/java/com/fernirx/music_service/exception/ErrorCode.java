package com.fernirx.music_service.exception;

import lombok.Getter;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;

@Getter
public enum ErrorCode {
    // General errors (4000-4999 for client, 5000+ for server)
    INVALID_REQUEST(4001, "Invalid request", HttpStatus.BAD_REQUEST),
    INTERNAL_SERVER_ERROR(5001, "Internal Server Error", HttpStatus.INTERNAL_SERVER_ERROR),
    UNCATEGORIZED_EXCEPTION(5000, "Uncategorized Exception", HttpStatus.INTERNAL_SERVER_ERROR),

    // User/Auth errors (1000-1099)
    USER_EXISTED(1001, "User existed", HttpStatus.BAD_REQUEST),
    USER_NOT_FOUND(1002, "User Not Found", HttpStatus.NOT_FOUND),
    USERNAME_INVALID(1003, "Username must be at least 3 characters and at most 12 characters", HttpStatus.BAD_REQUEST),
    PASSWORD_INVALID(1004, "Password must be at least 8 characters and at most 20 characters", HttpStatus.BAD_REQUEST),
    USER_NOT_EXISTED(1005, "User Not Existed", HttpStatus.NOT_FOUND),
    UNAUTHENTICATED(1006, "Unauthenticated", HttpStatus.UNAUTHORIZED),
    UNAUTHORIZED(1007, "You do not have permission", HttpStatus.FORBIDDEN),
    UNVERIFIED_TOKEN(1008, "Unverified Token", HttpStatus.UNAUTHORIZED),

    // Content errors (Song, Album, Artist, Genre) (2000-2099)
    SONG_EXISTED(2001, "Song already existed", HttpStatus.BAD_REQUEST),
    SONG_NOT_FOUND(2002, "Song Not Found", HttpStatus.NOT_FOUND),
    SONG_NOT_EXISTED(2003, "Song Not Existed", HttpStatus.NOT_FOUND),
    ALBUM_NOT_FOUND(2004, "Album Not Found", HttpStatus.NOT_FOUND),
    ALBUM_EXISTED(2005, "Album Already Existed", HttpStatus.BAD_REQUEST),
    ARTIST_NOT_FOUND(2006, "Artist Not Found", HttpStatus.NOT_FOUND),
    ARTIST_EXISTED(2007, "Artist Already Existed", HttpStatus.BAD_REQUEST),
    GENRE_NOT_FOUND(2008, "Genre Not Found", HttpStatus.NOT_FOUND),
    GENRE_EXISTED(2009, "Genre Already Existed", HttpStatus.BAD_REQUEST),
    GENRESONG_EXISTED(2010, "Genre Song Already Existed", HttpStatus.BAD_REQUEST),
    ARTISTSONG_NOT_FOUND(2011, "Artist Song Not Found", HttpStatus.NOT_FOUND),
    ARTISTSONG_EXISTED(2012, "Artist Song Already Existed", HttpStatus.BAD_REQUEST),

    // Playlist/Favorite/ListenHistory errors (3000-3099)
    PLAYLIST_NOT_FOUND(3001, "Playlist Not Found", HttpStatus.NOT_FOUND),
    PLAYLIST_EXISTED(3002, "Playlist Already Existed", HttpStatus.BAD_REQUEST),
    PLAYLISTSONG_EXISTED(3003, "Playlist Song Already Existed", HttpStatus.BAD_REQUEST),
    FAVOURITE_EXISTED(3004, "Favourite Existed", HttpStatus.BAD_REQUEST),
    FAVORITE_NOT_FOUND(3005, "Favorite Not Found", HttpStatus.NOT_FOUND),
    FAVORITE_ALREADY_EXISTS(3006, "Favorite Already Exists", HttpStatus.BAD_REQUEST),
    LISTENHISTORY_EXISTED(3007, "Listenhistory Already Existed", HttpStatus.BAD_REQUEST),
    LISTENHISTORY_NOT_FOUND(3008, "Listenhistory Not Found", HttpStatus.NOT_FOUND);

    private int code;
    private String message;
    private HttpStatusCode httpStatusCode;

    ErrorCode(int code, String message, HttpStatusCode httpStatusCode) {
        this.code = code;
        this.message = message;
        this.httpStatusCode = httpStatusCode;
    }
}