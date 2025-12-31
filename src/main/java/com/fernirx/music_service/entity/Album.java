package com.fernirx.music_service.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.ColumnDefault;

@Getter
@Setter
@Entity
@Table(name = "album")
public class Album {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "idalbum", nullable = false)
    private Integer id;

    @Size(max = 255)
    @NotNull
    @ColumnDefault("'0'")
    @Column(name = "albumname", nullable = false)
    private String albumname;

    @NotNull
    @ColumnDefault("(0)")
    @Column(name = "releaseyear", nullable = false)
    private Integer releaseyear;

    @NotNull
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @ColumnDefault("(0)")
    @JoinColumn(name = "idartist", nullable = false)
    private Artist idartist;

}