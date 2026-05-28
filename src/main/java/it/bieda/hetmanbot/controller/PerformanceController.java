package it.bieda.hetmanbot.controller;


import it.bieda.hetmanbot.entity.Performance;
import it.bieda.hetmanbot.entity.dto.PerformanceDto;
import it.bieda.hetmanbot.fetcher.ChessresultsFetcher;
import it.bieda.hetmanbot.service.EmailSenderService;
import it.bieda.hetmanbot.service.PerformanceService;
import it.bieda.hetmanbot.service.PlayerService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController()
@RequestMapping("/performance")
public class PerformanceController {

    private final PlayerService playerService;
    private final PerformanceService performanceService;
    private final ChessresultsFetcher chessresultsFetcher;
    private final EmailSenderService emailSenderService;

    public PerformanceController(PlayerService playerService, PerformanceService performanceService, ChessresultsFetcher chessresultsFetcher, EmailSenderService emailSenderService) {
        this.playerService = playerService;
        this.performanceService = performanceService;
        this.chessresultsFetcher = chessresultsFetcher;
        this.emailSenderService = emailSenderService;
    }

    private static final String MAIL_MESSAGE = """
                Cześć,
                
                znalazłem nowe wyniki zawodników Hetmana, poniżej przesyłam listę posortowaną pod względem rankingu uzyskanego.
                Proszę jednak, żebyście zwrócili uwagę na wszystkie wyniki. W przypadkach, w których nie uda mi się poprawnie pobrać wyników - wartości będą ustawione na "0". Tak się (na tę chwilę) dzieje np. dla każdego turnieju z serwisu chessarbiter.
                
                To wiadomość wygenerowana automatycznie w programie stworzonym przez Tomka Chmielewskiego, z sugestiami kontaktujcie sie na tego maila lub przez whatsapp/numer: 535 468 293.
                Na tę chwilę sprawdzane serwisy to Chess-results i Chessarbiter. Kod pod Chessmanagera jest teoretyczie gotowy, ale niestabilny. 
                
                Wyniki zawodników:
                """;

    @GetMapping()
    public List<PerformanceDto> getAll() {
        return performanceService.listPerformanceDtos();
    }


    @GetMapping("search/{days}")
    public void searchPerformances(@PathVariable int days) {
        List<Performance> performances = chessresultsFetcher.process(playerService.listPlayers(), days);
        performances.forEach(performanceService::addPerformance);}


    @GetMapping("mail")
    public String mail() {
        List<Performance> unmailed = performanceService.listPerformances().stream().filter(performance -> performance.isWasMailed()).sorted((p1, p2) -> p2.getPerformanceRating()-p1.getPerformanceRating()).toList();
        StringBuilder message = new StringBuilder(MAIL_MESSAGE);
        unmailed.forEach(performanceService::addPerformance);

        for (int i = 0; i < unmailed.size(); i++) {
            message.append("\n__________\n");
            message.append(i+1).append(": ").append(unmailed.get(i).getPlayer().getNames()).append(" zajął " + unmailed.get(i).getPlace() + " miejsce w turnieju ").append(unmailed.get(i).getTournament().getName());
            message.append("\n W dniu: " + unmailed.get(i).getTournament().getDate());
            message.append("\n Link do turnieju: " + unmailed.get(i).getTournament().getUrl());
            message.append("\n Wynik: " + unmailed.get(i).getScore() + "/" + unmailed.get(i).getRounds());
            message.append("\n Ranking uzyskany: " + unmailed.get(i).getPerformanceRating());
            message.append("\n Zmiana rankingu: " + unmailed.get(i).getRatingChange());
        }
        message.append("\n\n Serdecznie pozdrawiam\nRobot Hetman");


        System.out.println(message);

        emailSenderService.sendEmail("wkszhetman@gmail.com", "hetmanbot@gmail.com", "Wyniki zawodników", message.toString());
        unmailed.forEach(performance -> performance.setWasMailed(true));
        return message.toString();
    }
}
