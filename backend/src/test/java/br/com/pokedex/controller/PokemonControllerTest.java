package br.com.pokedex.controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.ArgumentMatchers.isNull;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.List;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import br.com.pokedex.dto.PokemonRequest;
import br.com.pokedex.exception.ResourceNotFoundException;
import br.com.pokedex.model.Pokemon;
import br.com.pokedex.service.PokemonService;
import br.com.pokedex.service.TrainerService;

@WebMvcTest(PokemonController.class)
class PokemonControllerTest {

    @Autowired
    private MockMvc mvc;

    @MockitoBean
    private PokemonService pokemonService;

    @MockitoBean
    private TrainerService trainerService;

    private static Pokemon pikachu() {
        return new Pokemon(25, "Pikachu", 35, 55, 30, 50, 40, 90, List.of("Electric"));
    }

    private static final String VALID_BODY = """
            {"name":"Pikachu","hp":35,"attack":55,"defense":30,
             "specialAttack":50,"specialDefense":40,"speed":90,"types":["Electric"]}
            """;

    @Test
    void listaComFiltros() throws Exception {
        when(pokemonService.findAll("pika", "Electric")).thenReturn(List.of(pikachu()));

        mvc.perform(get("/api/pokemons").param("search", "pika").param("type", "Electric"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(25))
                .andExpect(jsonPath("$[0].types[0]").value("Electric"));
    }

    @Test
    void buscaPorIdInexistenteRetorna404() throws Exception {
        when(pokemonService.findById(999)).thenThrow(new ResourceNotFoundException("Pokémon 999 não encontrado"));

        mvc.perform(get("/api/pokemons/999"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("Pokémon 999 não encontrado"));
    }

    @Test
    void cadastraRetorna201ComLocation() throws Exception {
        when(pokemonService.create(any(PokemonRequest.class))).thenReturn(pikachu());

        mvc.perform(post("/api/pokemons").contentType(MediaType.APPLICATION_JSON).content(VALID_BODY))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", "/api/pokemons/25"))
                .andExpect(jsonPath("$.name").value("Pikachu"));
    }

    @Test
    void cadastroInvalidoRetorna400() throws Exception {
        String body = """
                {"name":"","hp":0,"attack":55,"defense":30,
                 "specialAttack":50,"specialDefense":40,"speed":90,"types":[]}
                """;

        mvc.perform(post("/api/pokemons").contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.details.length()").value(3));
    }

    @Test
    void atualiza() throws Exception {
        when(pokemonService.update(eq(25), any(PokemonRequest.class))).thenReturn(pikachu());

        mvc.perform(put("/api/pokemons/25").contentType(MediaType.APPLICATION_JSON).content(VALID_BODY))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(25));
    }

    @Test
    void removeRetorna204() throws Exception {
        mvc.perform(delete("/api/pokemons/25"))
                .andExpect(status().isNoContent());

        verify(pokemonService).delete(25);
    }

    @Test
    void listaSemFiltros() throws Exception {
        when(pokemonService.findAll(isNull(), isNull())).thenReturn(List.of(pikachu()));

        mvc.perform(get("/api/pokemons"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1));
    }
}
