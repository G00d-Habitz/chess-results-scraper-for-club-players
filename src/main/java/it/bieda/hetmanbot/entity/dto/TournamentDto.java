package it.bieda.hetmanbot.entity.dto;

import java.time.LocalDate;

public record TournamentDto(Long id,
         String name,
         String url,
         LocalDate date) {
}
