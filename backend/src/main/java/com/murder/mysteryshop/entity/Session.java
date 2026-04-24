package com.murder.mysteryshop.entity;

import jakarta.persistence.*;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.LocalDateTime;

@Data
@Entity
@Table(name = "t_session")
public class Session {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private Long scriptId;

    @Transient
    private String scriptName;

    private LocalDate date;

    private LocalTime startTime;

    private LocalTime endTime;

    private String room;

    private BigDecimal price;

    private Integer maxPlayers;

    private Integer bookedPlayers;

    private Integer status;

    private String dm;

    private LocalDateTime createTime;

    private LocalDateTime updateTime;

    @PrePersist
    public void prePersist() {
        this.createTime = LocalDateTime.now();
        this.updateTime = LocalDateTime.now();
        if (this.status == null) {
            this.status = 1;
        }
        if (this.bookedPlayers == null) {
            this.bookedPlayers = 0;
        }
    }

    @PreUpdate
    public void preUpdate() {
        this.updateTime = LocalDateTime.now();
    }
}
