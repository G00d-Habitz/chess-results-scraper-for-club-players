package it.bieda.hetmanbot.controller;


import it.bieda.hetmanbot.entity.Player;
import it.bieda.hetmanbot.entity.dto.PlayerDto;
import it.bieda.hetmanbot.service.PlayerService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.io.IOException;
import java.util.List;

@RestController()
@RequestMapping("/player")
public class PlayerController {

    private final PlayerService playerService;

    public PlayerController(PlayerService playerService) {
        this.playerService = playerService;
    }

    @GetMapping()
    public List<PlayerDto> getAllPlayers() {
        return playerService.listPlayerDtos();
    }

    @GetMapping("update")
    public List<PlayerDto> updatePlayers() throws IOException, InterruptedException {
        playerService.updatePlayers();
        return playerService.listPlayerDtos();
    }

}
