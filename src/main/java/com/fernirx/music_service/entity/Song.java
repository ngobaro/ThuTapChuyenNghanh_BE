package com.fernirx.music_service.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.ColumnDefault;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.HashSet;
import java.util.Set;

@Getter
@Setter
@Entity
@Table(name = "song")
public class Song {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "idsong", nullable = false)
    private Integer id;

    @Size(max = 255)
    @NotNull
    @ColumnDefault("'0'")
    @Column(name = "title", nullable = false)
    private String title;

    @NotNull
    @ColumnDefault("'00:00:00'")  // Sửa default hợp lý cho TIME
    @Column(name = "duration", nullable = false)
    private LocalTime duration;

    @Column(name = "releasedate")
    private LocalDate releasedate;

    @NotNull
    @ColumnDefault("0")  // Default INT là 0, không cần quote
    @Column(name = "views", nullable = false)
    private Integer views;

    @Size(max = 255)
    @NotNull
    @ColumnDefault("'0'")
    @Column(name = "avatar", nullable = false)
    private String avatar;

    @Size(max = 255)
    @NotNull
    @ColumnDefault("'0'")
    @Column(name = "path", nullable = false)
    private String path;

    @Size(max = 255)
    @NotNull
    @ColumnDefault("'0'")
    @Column(name = "lyrics", nullable = false)
    private String lyrics;

    // SỬA: Làm optional (join Album, nhưng cho phép null)
    @ManyToOne(fetch = FetchType.LAZY)  // Bỏ optional=false
    @JoinColumn(name = "idalbum", nullable = true)  // Cho phép null
    // Bỏ @NotNull và @ColumnDefault("(0)")
    private Album idalbum;

    // Các relation giữ nguyên
    @ManyToMany(mappedBy = "songs", fetch = FetchType.LAZY)
    private Set<Playlist> playlists = new HashSet<>();

    @ManyToMany(mappedBy = "favorites", fetch = FetchType.LAZY)
    private Set<User> favouritedBy = new HashSet<>();

    @ManyToMany(mappedBy = "songs", fetch = FetchType.LAZY)
    private Set<Genre> genres = new HashSet<>();
}