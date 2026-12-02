package br.com.pokedex.dto;

import java.util.List;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Size;

/**
 * Corpo das requisições POST e PUT de /api/pokemons.
 *
 * O id é opcional no POST: se não for informado, o próximo número livre é usado.
 * No PUT o id vem da URL e o deste corpo é ignorado.
 */
public record PokemonRequest(
        @Min(value = 1, message = "O ID deve ser maior que zero")
        Integer id,

        @NotBlank(message = "O nome é obrigatório")
        @Size(max = 30, message = "O nome deve ter no máximo 30 caracteres")
        String name,

        @Min(value = 1, message = "HP deve estar entre 1 e 255")
        @Max(value = 255, message = "HP deve estar entre 1 e 255")
        int hp,

        @Min(value = 1, message = "Attack deve estar entre 1 e 255")
        @Max(value = 255, message = "Attack deve estar entre 1 e 255")
        int attack,

        @Min(value = 1, message = "Defense deve estar entre 1 e 255")
        @Max(value = 255, message = "Defense deve estar entre 1 e 255")
        int defense,

        @Min(value = 1, message = "Special Attack deve estar entre 1 e 255")
        @Max(value = 255, message = "Special Attack deve estar entre 1 e 255")
        int specialAttack,

        @Min(value = 1, message = "Special Defense deve estar entre 1 e 255")
        @Max(value = 255, message = "Special Defense deve estar entre 1 e 255")
        int specialDefense,

        @Min(value = 1, message = "Speed deve estar entre 1 e 255")
        @Max(value = 255, message = "Speed deve estar entre 1 e 255")
        int speed,

        @NotEmpty(message = "Informe pelo menos um tipo")
        @Size(max = 2, message = "Um Pokémon pode ter no máximo 2 tipos")
        List<String> types,

        @Size(max = 500, message = "A URL da imagem deve ter no máximo 500 caracteres")
        String imageUrl
) {
}
