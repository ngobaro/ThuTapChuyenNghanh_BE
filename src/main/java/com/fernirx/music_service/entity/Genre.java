package com.fernirx.music_service.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.util.HashSet;
import java.util.Set;

@Getter
@Setter
@Entity
@Table(name = "genre")
public class Genre {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "idgenre")
    private Integer id;

    @Column(name = "genrename")
    private String genrename;

    @ManyToMany(fetch = FetchType.LAZY)
    @JoinTable(
            name = "genresong",
            joinColumns = @JoinColumn(name = "idgenre"),
            inverseJoinColumns = @JoinColumn(name = "idsong")
    )
    private Set<Song> songs = new HashSet<>();
}