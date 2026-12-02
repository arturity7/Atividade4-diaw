package br.com.pokedex.service;

import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.function.Function;
import java.util.stream.Collectors;

import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import br.com.pokedex.dto.TrainerResponse;
import br.com.pokedex.exception.ResourceNotFoundException;
import br.com.pokedex.model.Pokemon;
import br.com.pokedex.model.Trainer;
import br.com.pokedex.repository.PokemonRepository;
import br.com.pokedex.repository.TrainerRepository;

@Service
public class TrainerService {

    private final TrainerRepository trainerRepository;
    private final PokemonRepository pokemonRepository;

    public TrainerService(TrainerRepository trainerRepository, PokemonRepository pokemonRepository) {
        this.trainerRepository = trainerRepository;
        this.pokemonRepository = pokemonRepository;
    }

    public List<TrainerResponse> findAll() {
        return toResponses(trainerRepository.findAll(Sort.by("id")));
    }

    public TrainerResponse findById(Integer id) {
        Trainer trainer = trainerRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Treinador " + id + " não encontrado"));
        return toResponses(List.of(trainer)).get(0);
    }

    /** Treinadores que possuem o Pokémon informado. */
    public List<TrainerResponse> findByPokemon(Integer pokemonId) {
        return toResponses(trainerRepository.findByPokemonIdsContaining(pokemonId));
    }

    /** Busca todos os Pokémon referenciados de uma vez (uma única consulta) e monta as respostas. */
    private List<TrainerResponse> toResponses(List<Trainer> trainers) {
        var ids = new HashSet<Integer>();
        trainers.forEach(t -> ids.addAll(t.getPokemonIds()));

        Map<Integer, Pokemon> pokemonsById = pokemonRepository.findAllById(ids).stream()
                .collect(Collectors.toMap(Pokemon::getId, Function.identity()));

        return trainers.stream()
                .map(t -> new TrainerResponse(
                        t.getId(),
                        t.getName(),
                        t.getBadges(),
                        t.getPokemonIds(),
                        t.getPokemonIds().stream()
                                .map(pokemonsById::get)
                                .filter(Objects::nonNull)
                                .toList()))
                .toList();
    }
}
