package it.bieda.hetmanbot.entity.dto;

import java.time.LocalDateTime;

public record PlayerDto(Long id,
                        String names,
                        String fideId,
                        Boolean isHetman,
                        LocalDateTime lastChessResultsScan) {
}
