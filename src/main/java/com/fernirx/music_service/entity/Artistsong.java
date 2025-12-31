package com.fernirx.music_service.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Entity
@Table(name = "artistsong")
public class Artistsong {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "idartistsong", nullable = false)
    private Integer id;

    @Size(max = 255)
    @Column(name = "role")
    private String role;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "idartist")
    private Artist idartist;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "idsong")
    private com.fernirx.music_service.entity.Song idsong;

}