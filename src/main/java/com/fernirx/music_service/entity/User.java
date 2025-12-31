package com.fernirx.music_service.entity;

import com.fernirx.music_service.converter.StringToEnumConverter;
import com.fernirx.music_service.enums.Role;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.*;
import org.hibernate.annotations.ColumnDefault;

import java.util.HashSet;
import java.util.Set;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Entity
@Table(name = "user")
public class User {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "iduser", nullable = false)
    private Integer id;

    @Size(max = 255)
    @NotNull
    @ColumnDefault("'0'")
    @Column(name = "username", nullable = false)
    private String username;

    @Size(max = 255)
    @NotNull
    @ColumnDefault("'0'")
    @Column(name = "password", nullable = false)
    private String password;

    @Size(max = 255)
    @NotNull
    @ColumnDefault("'0'")
    @Column(name = "email", nullable = false)
    private String email;


    @Column(name = "role", nullable = false, columnDefinition = "ENUM('user', 'admin') DEFAULT 'user'")
    @Convert(converter = StringToEnumConverter.class)
    private Role role = Role.USER;

    @ManyToMany(fetch = FetchType.LAZY)
    @JoinTable(
            name = "favouritelist",
            joinColumns = @JoinColumn(name = "iduser"),
            inverseJoinColumns = @JoinColumn(name = "idsong")
    )
    private Set<Song> favorites = new HashSet<>();
}