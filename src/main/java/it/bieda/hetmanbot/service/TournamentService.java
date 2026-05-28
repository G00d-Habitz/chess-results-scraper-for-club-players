package it.bieda.hetmanbot.service;


import it.bieda.hetmanbot.entity.Tournament;
import it.bieda.hetmanbot.entity.dto.TournamentDto;
import it.bieda.hetmanbot.repository.TournamentRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class TournamentService {
    private final TournamentRepository tournamentRepository;

    public TournamentService(TournamentRepository tournamentRepository) {
        this.tournamentRepository = tournamentRepository;
    }

    public List<TournamentDto> listTournaments() {
        return tournamentRepository.findAll().stream().map(this::mapToDto).toList();
    }

    private Tournament addTournament(Tournament tournament) {
        return tournamentRepository.save(tournament);
    }

    /**
     * A method to find out if a Tournament with given Name, Url and Date already exists in database.
     * This should be enough to not have duplicates, as we need to correctly assign Performances to Tournaments.
     */
    public Tournament addIfTournamentNotExists(Tournament tournament) {
        var tournaments = tournamentRepository.findAll();
        for (Tournament t : tournaments) {
            if (t.getName().equals(tournament.getName())
                    && t.getUrl().equals(tournament.getUrl())
                    && t.getDate().equals(tournament.getDate())) {
                return t;
            }
        }
        return addTournament(tournament);
    }


    private TournamentDto mapToDto(Tournament t) {
        return new TournamentDto(
                t.getId(),
                t.getName(),
                t.getUrl(),
                t.getDate()
        );
    }

}
