package it.bieda.hetmanbot.controller;

import it.bieda.hetmanbot.entity.dto.TournamentDto;
import it.bieda.hetmanbot.service.TournamentService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("tournament")
public class TournamentController {

    private final TournamentService tournamentService;


    public TournamentController(TournamentService tournamentService) {
        this.tournamentService = tournamentService;
    }

    @GetMapping
    public List<TournamentDto> listAllTournaments() {
        return tournamentService.listTournaments();
    }

}
