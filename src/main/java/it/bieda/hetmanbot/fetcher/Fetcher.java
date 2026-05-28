package it.bieda.hetmanbot.fetcher;

import it.bieda.hetmanbot.entity.Performance;
import it.bieda.hetmanbot.entity.Player;

import java.util.List;

public interface Fetcher {
    List<Performance> process(List<Player> players, int days);
}
