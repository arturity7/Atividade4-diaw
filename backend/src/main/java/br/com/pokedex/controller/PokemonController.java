package br.com.pokedex.controller;

import java.net.URI;
import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import br.com.pokedex.dto.PokemonRequest;
import br.com.pokedex.dto.TrainerResponse;
import br.com.pokedex.model.Pokemon;
import br.com.pokedex.service.PokemonService;
import br.com.pokedex.service.TrainerService;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/pokemons")
public class PokemonController {

    private final PokemonService pokemonService;
    private final TrainerService trainerService;

    public PokemonController(PokemonService pokemonService, TrainerService trainerService) {
        this.pokemonService = pokemonService;
        this.trainerService = trainerService;
    }

    /**
     * GET /api/pokemons — lista todos os Pokémon.
     * Filtros opcionais: ?search=pika (nome ou número) e ?type=Electric
     */
    @GetMapping
    public List<Pokemon> findAll(@RequestParam(required = false) String search,
                                 @RequestParam(required = false) String type) {
        return pokemonService.findAll(search, type);
    }

    /** GET /api/pokemons/{id} — busca um Pokémon pelo número. */
    @GetMapping("/{id}")
    public Pokemon findById(@PathVariable Integer id) {
        return pokemonService.findById(id);
    }

    /** GET /api/pokemons/{id}/trainers — treinadores que possuem o Pokémon. */
    @GetMapping("/{id}/trainers")
    public List<TrainerResponse> findTrainers(@PathVariable Integer id) {
        pokemonService.findById(id); // 404 se o Pokémon não existir
        return trainerService.findByPokemon(id);
    }

    /** POST /api/pokemons — cadastra um Pokémon. */
    @PostMapping
    public ResponseEntity<Pokemon> create(@Valid @RequestBody PokemonRequest request) {
        Pokemon created = pokemonService.create(request);
        return ResponseEntity.created(URI.create("/api/pokemons/" + created.getId())).body(created);
    }

    /** PUT /api/pokemons/{id} — atualiza um Pokémon. */
    @PutMapping("/{id}")
    public Pokemon update(@PathVariable Integer id, @Valid @RequestBody PokemonRequest request) {
        return pokemonService.update(id, request);
    }

    /** DELETE /api/pokemons/{id} — remove um Pokémon. */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Integer id) {
        pokemonService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
