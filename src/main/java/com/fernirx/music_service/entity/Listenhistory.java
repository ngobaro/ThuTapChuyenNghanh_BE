package com.fernirx.music_service.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.CreationTimestamp;  // Ghi chú: Auto-set thời gian tạo (import Hibernate)
import org.hibernate.annotations.OnDelete;
import org.hibernate.annotations.OnDeleteAction;

import java.time.LocalDateTime;  // Ghi chú: Type cho thời gian (import Java Time)

@Getter
@Setter
@Entity
@Table(name = "listenhistory")
public class Listenhistory {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "idlisten", nullable = false)
    private Integer id;

    @ManyToOne(fetch = FetchType.LAZY)
    @OnDelete(action = OnDeleteAction.SET_NULL)
    @JoinColumn(name = "iduser")
    private User iduser;  // Ghi chú: FK User (LAZY load để tiết kiệm)

    @ManyToOne(fetch = FetchType.LAZY)
    @OnDelete(action = OnDeleteAction.SET_NULL)
    @JoinColumn(name = "idsong")
    private Song idsong;  // Ghi chú: FK Song (LAZY load)

    @CreationTimestamp  // Ghi chú: Auto set = LocalDateTime.now() khi save lần đầu (Hibernate)
    @Column(name = "listen_date", nullable = false, updatable = false)  // Ghi chú: Column DB, không update sau
    private LocalDateTime listenDate;  // Ghi chú: Thời gian nghe bài hát (thêm để track history theo thời gian)
}