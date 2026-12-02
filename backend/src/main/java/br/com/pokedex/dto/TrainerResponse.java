package br.com.pokedex.dto;

import java.util.List;

import br.com.pokedex.model.Pokemon;

/**
 * Treinador com os Pokémon já resolvidos a partir de pokemonIds,
 * para o frontend não precisar fazer uma requisição por Pokémon.
 */
public record TrainerResponse(
        Integer id,
        String name,
        int badges,
        List<Integer> pokemonIds,
        List<Pokemon> pokemons
) {
}
