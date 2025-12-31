package com.fernirx.music_service.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.OnDelete;
import org.hibernate.annotations.OnDeleteAction;

import java.util.HashSet;
import java.util.Set;

@Getter
@Setter
@Entity
@Table(name = "playlist")
public class Playlist {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "idplaylist", nullable = false)
    private Integer id;

    @Size(max = 255)
    @Column(name = "nameplaylist")
    private String nameplaylist;

    @ManyToOne(fetch = FetchType.LAZY)
    @OnDelete(action = OnDeleteAction.SET_NULL)
    @JoinColumn(name = "iduser")
    private User iduser;

    // Quan hệ many-to-many với Song (tự động quản lý bảng playlistsong)
    @ManyToMany(fetch = FetchType.LAZY)
    @JoinTable(
            name = "playlistsong",
            joinColumns = @JoinColumn(name = "idplaylist"),
            inverseJoinColumns = @JoinColumn(name = "idsong")
    )
    @OnDelete(action = OnDeleteAction.CASCADE)  // Xóa liên kết khi xóa Playlist/Song
    private Set<Song> songs = new HashSet<>();
}