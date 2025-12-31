package com.fernirx.music_service.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Entity
@Table(name = "artist")
public class Artist {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "idartist", nullable = false)
    private Integer id;

    @Size(max = 255)
    @Column(name = "artistname")
    private String artistname;

    @Lob
    @Column(name = "infomation")
    private String infomation;

}