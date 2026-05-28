package it.bieda.hetmanbot.repository;

import it.bieda.hetmanbot.entity.Player;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

public interface PlayerRepository extends JpaRepository<Player, Long> {
    @Query("SELECT p.fideId FROM Player p")
    List<String> findAllFideIds();
}
