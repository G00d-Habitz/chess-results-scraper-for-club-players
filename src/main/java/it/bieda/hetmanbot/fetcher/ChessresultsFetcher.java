package it.bieda.hetmanbot.fetcher;
import it.bieda.hetmanbot.entity.Performance;
import it.bieda.hetmanbot.entity.Player;
import it.bieda.hetmanbot.entity.Tournament;
import it.bieda.hetmanbot.service.TournamentService;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.firefox.FirefoxDriver;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;

@Service
public class ChessresultsFetcher implements Fetcher {

    private final TournamentService tournamentService;

    private static final String START_URL = "https://s2.chess-results.com/SpielerSuche.aspx?lan=1&SNode=S0";
    private static final String BASE_URL = "https://chess-results.com/";
    private final WebDriver driver = new FirefoxDriver();

    public ChessresultsFetcher(TournamentService tournamentService) {
        this.tournamentService = tournamentService;
    }

    public List<Performance> process(List<Player> players, int days) {
        List<Performance> performances = new ArrayList<>();
        players.removeIf(player -> player.getFideId().equals("0"));
        players.forEach((player -> {
            try {
                performances.addAll(fetchPerformancesForPlayer(player, days));
            } catch (InterruptedException e) {
                // TODO
                System.out.println("Error while processing " + player.toString());
            }
        }));

            for (Performance p : performances) {
                try {
                enrichPerformance(p);
                } catch (InterruptedException e) {
                    // TODO
                    System.out.println("Error while processing enrichments, trying again for performance: " + p.getId());
                    try {
                        enrichPerformance(p);
                    } catch (InterruptedException ex) {
                        System.out.println("Second error while processing enrichments for performance: " + p.getId());
                    }
                }
            }

        return performances;
    }

    public List<Performance> process(Player player, int days) {
        List<Performance> performances = new ArrayList<>();
        if (player.getFideId().equals("0")) return null;
        try {
            performances.addAll(fetchPerformancesForPlayer(player, days));
        } catch (InterruptedException e) {
            // TODO
            System.out.println("Error while processing " + player.toString());
        }

        for (Performance p : performances) {
            try {
                enrichPerformance(p);
            } catch (InterruptedException e) {
                // TODO
                System.out.println("Error while processing enrichments, trying again for performance: " + p.getId());
                try {
                    enrichPerformance(p);
                } catch (InterruptedException ex) {
                    System.out.println("Second error while processing enrichments for performance: " + p.getId());
                }
            }
        }

        return performances;
    }



    private List<Performance> fetchPerformancesForPlayer(Player player, int days) throws InterruptedException {
        List<Tournament> tournaments = new ArrayList<>();
        List<Performance> performances = new ArrayList<>();

        driver.get(START_URL);
        Thread.sleep(1250);
        try {
            driver.findElement(By.xpath("//*[@id=\"CybotCookiebotDialogBodyLevelButtonLevelOptinAllowAll\"]")).click();
        } catch (Exception e) {
            //TODO
            System.out.println("INFO: Allow All Button not found");
        }
        driver.findElement(By.xpath("//*[@id=\"P1_txt_fideID\"]")).sendKeys(player.getFideId());
        Thread.sleep(2850);
        driver.findElement(By.xpath("//*[@id=\"P1_cb_suchen\"]")).click();
        Thread.sleep(500);
        List<WebElement> elements = driver.findElements(By.xpath("//table[@class='CRs2']//tr"));
        if (!elements.isEmpty()) elements.removeFirst();
        elements.forEach((data) -> {
            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy/MM/dd");
            Tournament tournament = new Tournament(
                    null,
                    data.findElements(By.tagName("td")).get(5).getText(),
                    //TODO url
                    data.findElements(By.tagName("td")).get(5).findElements(By.tagName("a")).getFirst().getAttribute("href"),
                    LocalDate.parse(data.findElements(By.tagName("td")).get(6).getText(), formatter),
                    //TODO performances lol
                    null
            );
            // TODO Checking one day after now just to make sure everything's covered. May need to test what to actually do here
            if (tournament.getDate().isAfter(LocalDate.now().minusDays(days))
                    && tournament.getDate().isBefore(LocalDate.now().plusDays(1))) {
                tournaments.add(tournamentService.addIfTournamentNotExists(tournament));
            }
        });


        tournaments.forEach(t -> {
            performances.add(new Performance(
                    null,
                    player,
                    t,
                    0.0,
                    0,
                    0,
                    0,
                    0,
                    false
            ));
        });

        return performances;
    }

    private Performance enrichPerformance(Performance p) throws InterruptedException {

        driver.get(p.getTournament().getUrl()+"&zeilen=99999");
        Thread.sleep(1250);
        try {
            driver.findElement(By.xpath("//*[@id=\"cb_alleDetails\"]")).click();
        } catch (Exception e) {
            //TODO
            System.out.println("INFO: Tournament Details Button not found");
        }
//        Thread.sleep(1000);
//        try {
//            driver.findElement(By.xpath("//*[@id=\"F7\"]/div[4]/p/a")).click();
//        } catch (Exception e) {
//            //TODO
//            System.out.println("INFO: show all button not found, tournament list possibly shorter than 150");
//        }
        List<WebElement> elements = driver.findElements(By.xpath("//table[@class='CRs1']//tr"));
        if (!elements.isEmpty()) elements.removeFirst();
        for (WebElement we : elements) {
            if (we.getText().contains(p.getPlayer().getFideId())) {
                System.out.println(we.findElements(By.tagName("td")).get(3).findElements(By.tagName("a")).getFirst().getAttribute("href"));
                driver.get(we.findElements(By.tagName("td")).get(3).findElements(By.tagName("a")).getFirst().getAttribute("href"));
                Thread.sleep(800);
                try {
                    driver.findElement(By.xpath("//*[@id=\"CybotCookiebotDialogBodyLevelButtonLevelOptinAllowAll\"]")).click();
                } catch (Exception e) {
                    //TODO
                    System.out.println("INFO: Allow All Button not found");
                }
                WebElement element = driver.findElement(By.cssSelector("table.CRs1:nth-child(3)"));
                // TODO set rounds by checking number of rows on that page - header (1)
//                p.setRounds(driver.findElement(By.cssSelector("table.CRs1:nth-child(5) > tbody:nth-child(1)")).findElements(By.tagName("tr")).size()-1);
                int rounds = driver.findElements(
                        By.xpath("//*[text()='Rd.']/ancestor::table[1]//tr/td[1][string(number(text())) != 'NaN']")
                ).size();

                p.setRounds(rounds);


                List<WebElement> rows = element.findElements(By.tagName("tr"));

                for (WebElement tr : rows) {
                    List<WebElement> tds = tr.findElements(By.tagName("td"));
                    if (tds.size() < 2) continue;

                    String key = tds.get(0).getText().trim();
                    String value = tds.get(1).getText().trim();

                    switch (key) {
                        case "Points" -> {
                            try {
                                // replace , with . so it turns to Double
                                p.setScore(Double.parseDouble(value.replace(',', '.')));
                            } catch (Exception ignored) {
                            }
                        }
                        case "Rank" -> {
                            try {
                                p.setPlace(Integer.parseInt(value));
                            } catch (Exception ignored) {
                            }
                        }
                        case "Performance rating" -> {
                            try {
                                p.setPerformanceRating(Integer.parseInt(value));
                            } catch (Exception ignored) {
                            }
                        }
                        case "FIDE rtg +/-" -> {
                            try {
                                p.setRatingChange(Integer.parseInt(value));
                            } catch (Exception ignored) {
                            }
                        }

                    }
                }
                break;
                }
        }
        return p;
    }
}

