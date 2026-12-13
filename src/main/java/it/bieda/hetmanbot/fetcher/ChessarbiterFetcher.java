package it.bieda.hetmanbot.fetcher;

import it.bieda.hetmanbot.entity.Performance;
import it.bieda.hetmanbot.entity.Player;
import it.bieda.hetmanbot.entity.Tournament;
import it.bieda.hetmanbot.service.TournamentService;
import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.jsoup.parser.Parser;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.firefox.FirefoxDriver;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Service
public class ChessarbiterFetcher implements Fetcher {
    private static final String BASE_URL = "https://www.chessarbiter.com/";
    private static final String TOURNAMENT_LIST = "index.php?rok=2026&miesiac=0&idz=Wy%C5%9Bwietl";
    private static final String LIST_OF_PLAYERS = "list_of_players.html";
    private static final String ALTERNATIVE_LIST_OF_PLAYERS = "results.html?l=pl&tb=2_";

    private final WebDriver driver = new FirefoxDriver();
    private final TournamentService tournamentService;

    public ChessarbiterFetcher(TournamentService tournamentService) {
        this.tournamentService = tournamentService;
    }
//
//    public ChessarbiterFetcher(WebDriver driver) {
//        this.driver = driver;
//    }

    public List<Performance> process(List<Player> players, int days) {
        List<Tournament> tournamentsUnchecked = null;
        List<Performance> result = new ArrayList<>();
        try {
            tournamentsUnchecked = fetchAllTournaments();
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
        tournamentsUnchecked.removeIf(tournament -> tournament.getDate().isBefore(LocalDate.now().minusDays(days)) || tournament.getDate().isAfter(LocalDate.now().plusDays(1)));
        tournamentsUnchecked.forEach(tournament -> {
            try {
                System.out.println("Checking: " + tournament.getName());
                result.addAll(searchPlayersInTournament(players, tournament));
            } catch (IOException e) {
                //TODO
                System.out.println(e.getMessage());
            } catch (InterruptedException e) {
                //TODO
                System.out.println(e.getMessage());
            }
        });
        return result;
    }




    private List<Performance> searchPlayersInTournament(List<Player> players, Tournament tournament) throws IOException, InterruptedException {
        List<Performance> result = new ArrayList<>();
        Tournament databaseTournament = null;
        String tournamentId = tournament.getUrl().split("\\?turn=")[1].split("&")[0]; // tournament id used to create an url, it's a part of the original found url
        Document doc = null;
        final String page;  // final dla lambdy...
        doc = Jsoup.connect(createLink(tournamentId, LIST_OF_PLAYERS)).ignoreHttpErrors(true).get();
        if (doc.body().toString().contains("<h1>Not Found</h1>")) {
            driver.get(createLink(tournamentId, ALTERNATIVE_LIST_OF_PLAYERS));
            Thread.sleep(1000);
            page = driver.getPageSource();
        } else { // "Normalna" ścieżka
            String rawHtml = doc.body().toString();
            page = Parser.unescapeEntities(rawHtml, false);
        }


        for (Player player : players) {
            // Tutaj zmieniana jest wersja imienia i nazwiska, która jest w bazie danych i na stronie Pzszach na taką, która jest używana na chessarbitrze
            if (page.toLowerCase().contains(player.getNames().replace(" ", ", ").toLowerCase())
                    && page.toLowerCase().contains("wrocławski")
            ) {
                if (databaseTournament == null) {
                    databaseTournament = tournamentService.addIfTournamentNotExists(tournament);
                }
                result.add(
                        new Performance(
                                null,
                                player,
                                databaseTournament,
                                0.0,
                                0,
                                0,
                                0,
                                0,
                                false
                        )
                );
            }
        }

        return result;
    }

    private static List<Tournament> fetchAllTournaments() throws IOException {
        List<Tournament> tournaments = new ArrayList<>();
        Document doc = Jsoup.connect(BASE_URL + TOURNAMENT_LIST).maxBodySize(0).get();
        var rows = doc.select("tr");

        rows.forEach(row -> {
            String[] stringDate = row.select("td[style=\"text-align:center\"]").text().split(" ")[0].split("-");
            if (stringDate.length == 2) {
                LocalDate date = LocalDate.of(LocalDate.now().getYear(), Integer.parseInt(stringDate[1]), Integer.parseInt(stringDate[0]));
                tournaments.add(
                        new Tournament(
                                null,
                                row.select("a[href]").text(),
                                row.select("a[href]").attr("href"),
                                date,
                                null));
            }
        });
        return tournaments;
    }

    private static String createLink(String tournamentId, String resultsVersion) {
        return BASE_URL + "turnieje/" + tournamentId + "/" + resultsVersion;
    }
}

