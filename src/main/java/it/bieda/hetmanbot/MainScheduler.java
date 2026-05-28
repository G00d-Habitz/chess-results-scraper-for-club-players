package it.bieda.hetmanbot;

import it.bieda.hetmanbot.entity.Performance;
import it.bieda.hetmanbot.entity.Player;
import it.bieda.hetmanbot.fetcher.ChessarbiterFetcher;
import it.bieda.hetmanbot.fetcher.ChessresultsFetcher;
import it.bieda.hetmanbot.service.PerformanceService;
import it.bieda.hetmanbot.service.PlayerService;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

@Component
public class MainScheduler {

    private final PlayerService playerService;
    private final ChessresultsFetcher chessresultsFetcher;
    private final ChessarbiterFetcher chessarbiterFetcher;
    private final PerformanceService performanceService;

    public MainScheduler(PlayerService playerService, ChessresultsFetcher chessresultsFetcher, ChessarbiterFetcher chessarbiterFetcher, PerformanceService performanceService) {
        this.playerService = playerService;
        this.chessresultsFetcher = chessresultsFetcher;
        this.chessarbiterFetcher = chessarbiterFetcher;
        this.performanceService = performanceService;
    }

    @Scheduled(cron = "0 43 4 * * *")
    public void chessResultsScan() {
        System.out.println("INFO: Started chessresults scan");
        List<Player> players = playerService.listPlayers().stream().filter(player -> !player.getFideId().equals("0")).toList();
        List<Performance> performances = new ArrayList<>();
        for (Player player : players) {
            try {
                performances.addAll(chessresultsFetcher.process(player, 7));
                player.setLastChessResultsScan(LocalDateTime.now());
                // TODO THIS IS JUST AN UPDATE
                playerService.addPlayer(player);
            } catch (Exception e) {
                System.out.println("AASSDD - could not finish scanning chessresults for player " + player.getId());
                System.out.println(e.getMessage());
                System.out.println(Arrays.toString(e.getStackTrace()));
            }
        }
        performances.forEach(performanceService::addPerformanceIfNotExists);
        System.out.println("INFO: Finished chessresults scan");

    }

    @Scheduled(cron = "0 22 19 * * *")
    public void chessArbiterScan() {
        System.out.println("INFO: Started Chessarbiter scan");
        List<Player> players = playerService.listPlayers();
        List<Performance> performances = chessarbiterFetcher.process(players, 4);
        performances.forEach(performanceService::addPerformanceIfNotExists);
        System.out.println("INFO: Finished Chessarbiter scan");
    }


}
