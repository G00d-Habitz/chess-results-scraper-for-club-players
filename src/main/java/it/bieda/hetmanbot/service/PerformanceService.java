package it.bieda.hetmanbot.service;


import it.bieda.hetmanbot.entity.Performance;
import it.bieda.hetmanbot.entity.dto.PerformanceDto;
import it.bieda.hetmanbot.entity.dto.PlayerDto;
import it.bieda.hetmanbot.entity.dto.TournamentDto;
import it.bieda.hetmanbot.fetcher.ChessresultsFetcher;
import it.bieda.hetmanbot.repository.PerformanceRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class PerformanceService {
    private final PerformanceRepository performanceRepository;

    public PerformanceService(PerformanceRepository performanceRepository) {
        this.performanceRepository = performanceRepository;
    }

    public List<Performance> listPerformances() {
        return performanceRepository.findAll();
    }

    public List<PerformanceDto> listPerformanceDtos() {
        return performanceRepository.findAll().stream().map(this::mapToDto).toList();
    }

    public Performance addPerformance(Performance performance) {
        return performanceRepository.save(performance);
    }

    public Performance addPerformanceIfNotExists(Performance performance) {
        var Performances = listPerformances();
        for (Performance p : Performances) {
            if (p.getPlayer().getId().equals(performance.getPlayer().getId()) && p.getTournament().getId().equals(performance.getTournament().getId())) {
                return p;
            }
        }
        return performanceRepository.save(performance);
    }



    private PerformanceDto mapToDto(Performance p) {
        return new PerformanceDto(
                p.getId(),
                new PlayerDto(
                        p.getPlayer().getId(),
                        p.getPlayer().getNames(),
                        p.getPlayer().getFideId(),
                        p.getPlayer().getIsHetman(),
                        p.getPlayer().getLastChessResultsScan()
                ),
                new TournamentDto(
                        p.getTournament().getId(),
                        p.getTournament().getName(),
                        p.getTournament().getUrl(),
                        p.getTournament().getDate()
                        ),
                p.getScore(),
                p.getRounds(),
                p.getPlace(),
                p.getPerformanceRating(),
                p.getRatingChange()
        );
    }
}
