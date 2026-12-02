package br.com.pokedex.controller;

import java.util.List;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import br.com.pokedex.dto.TrainerResponse;
import br.com.pokedex.service.TrainerService;

@RestController
@RequestMapping("/api/trainers")
public class TrainerController {

    private final TrainerService trainerService;

    public TrainerController(TrainerService trainerService) {
        this.trainerService = trainerService;
    }

    /** GET /api/trainers — lista os treinadores com seus Pokémon. */
    @GetMapping
    public List<TrainerResponse> findAll() {
        return trainerService.findAll();
    }

    /** GET /api/trainers/{id} — busca um treinador pelo ID. */
    @GetMapping("/{id}")
    public TrainerResponse findById(@PathVariable Integer id) {
        return trainerService.findById(id);
    }
}
