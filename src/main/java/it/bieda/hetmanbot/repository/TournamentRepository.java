package it.bieda.hetmanbot.repository;

import it.bieda.hetmanbot.entity.Tournament;
import org.springframework.data.jpa.repository.JpaRepository;

public interface TournamentRepository extends JpaRepository<Tournament, Long> {
}
