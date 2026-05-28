package it.bieda.hetmanbot.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;
import java.util.List;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Entity
public class Player {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String names;
    private String fideId;
    private Boolean isHetman;
    @OneToMany(mappedBy = "player")
    private List<Performance> performances;
    private LocalDateTime lastChessResultsScan;


}
