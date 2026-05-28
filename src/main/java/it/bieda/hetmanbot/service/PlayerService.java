package it.bieda.hetmanbot.service;


import it.bieda.hetmanbot.entity.Player;
import it.bieda.hetmanbot.entity.dto.PlayerDto;
import it.bieda.hetmanbot.repository.PlayerRepository;
import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.jsoup.select.Elements;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Service
public class PlayerService {

    private static final String BASE_URL = "https://www.cr-pzszach.pl/ew/";
    private static final String CLUB_PAGE = "https://www.cr-pzszach.pl/ew/viewpage.php?page_id=2&zwiazek=DS&klub_pers_id=10";


    private final PlayerRepository playerRepository;

    public PlayerService(PlayerRepository playerRepository) {
        this.playerRepository = playerRepository;
    }

    public List<PlayerDto> listPlayerDtos() {
        return playerRepository.findAll().stream().map(this::mapToDto).toList();
    }

    public List<Player> listPlayers() {
        return playerRepository.findAll();
    }

    public Player addPlayer(Player player) {
        return playerRepository.save(player);
    }

    public void updatePlayers() throws IOException, InterruptedException {
        List<Player> players = new ArrayList<>();
        List<String> existingFideIds = playerRepository.findAllFideIds();
        createListToCheck().forEach((playerString) -> {
            try {
                Player player = extractPlayer(playerString);
                players.add(player);
            } catch (IOException e) {
                throw new RuntimeException(e);
            }
        });

        players.removeIf(p -> existingFideIds.contains(p.getFideId()));

        players.forEach(this::addPlayer);
    }


    private static Player extractPlayer(String urlEnd) throws IOException {
        Player player = new Player();
        Document doc = Jsoup.connect(BASE_URL + urlEnd).get();
        Matcher fide = Pattern.compile("FIDE.*\\n.*#(.*)<\\/td>").matcher(doc.body().toString());
        Matcher name = Pattern.compile("class=\"tbl2\"><b>(.* .*)<\\/b><\\/td>").matcher(doc.body().toString());

        if (name.find()) {
            player.setNames(name.group(1));
        }
        if (fide.find()) {
            player.setFideId(fide.group(1));
        }
        player.setIsHetman(true);
        return player;
    }

    private static List<String> createListToCheck() throws IOException, InterruptedException {
        Thread.sleep(500); // Sometimes it's blocked by status 500, maybe it will help, this taking long is not scary
        List<String> allPlayers = new ArrayList<>();
        Document doc = Jsoup.connect(CLUB_PAGE).get();
        Elements links = doc.select("a[href]");
        links.forEach((href) ->
        {
            if (href.toString().contains(";pers_id")) {
                allPlayers.add(href.toString()
                        .replace("<a href=\"", "")
                        .replace("amp;", "")
                        .split("\"")[0]);
            }
        });
        return allPlayers;
    }


    private PlayerDto mapToDto(Player p) {
        return new PlayerDto(
                p.getId(),
                p.getNames(),
                p.getFideId(),
                p.getIsHetman(),
                p.getLastChessResultsScan()
        );
    }


}
