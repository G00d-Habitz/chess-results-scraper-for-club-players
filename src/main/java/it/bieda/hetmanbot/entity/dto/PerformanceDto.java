package it.bieda.hetmanbot.entity.dto;

public record PerformanceDto(Long id,
                            PlayerDto player,
                            TournamentDto tournament,
                             Double score,
                             int rounds,
                             int place,
                             int performanceRating,
                             int ratingChange) {}
