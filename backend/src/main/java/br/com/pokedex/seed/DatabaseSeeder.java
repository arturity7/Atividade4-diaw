package br.com.pokedex.seed;

import java.io.IOException;
import java.nio.charset.StandardCharsets;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Component;

import br.com.pokedex.repository.PokemonRepository;
import br.com.pokedex.repository.PokemonTypeRepository;
import br.com.pokedex.repository.TrainerRepository;

/**
 * Popula o MongoDB a partir do Script_Pokedex.sql quando a aplicação sobe.
 *
 * - Só insere dados em coleções vazias (não sobrescreve o que foi cadastrado/editado).
 * - Com app.seed.reset=true as coleções são apagadas e recriadas a partir do script.
 * - Com app.seed.enabled=false nada é feito.
 */
@Component
public class DatabaseSeeder implements ApplicationRunner {

    private static final Logger log = LoggerFactory.getLogger(DatabaseSeeder.class);

    private final PokemonRepository pokemonRepository;
    private final PokemonTypeRepository typeRepository;
    private final TrainerRepository trainerRepository;
    private final boolean enabled;
    private final boolean reset;
    private final Resource script;

    public DatabaseSeeder(PokemonRepository pokemonRepository,
                          PokemonTypeRepository typeRepository,
                          TrainerRepository trainerRepository,
                          @Value("${app.seed.enabled:true}") boolean enabled,
                          @Value("${app.seed.reset:false}") boolean reset,
                          @Value("${app.seed.script:classpath:data/Script_Pokedex.sql}") Resource script) {
        this.pokemonRepository = pokemonRepository;
        this.typeRepository = typeRepository;
        this.trainerRepository = trainerRepository;
        this.enabled = enabled;
        this.reset = reset;
        this.script = script;
    }

    @Override
    public void run(ApplicationArguments args) throws IOException {
        if (!enabled) {
            log.info("Carga inicial desativada (app.seed.enabled=false)");
            return;
        }

        if (reset) {
            log.warn("app.seed.reset=true: apagando as coleções pokemons, types e trainers");
            pokemonRepository.deleteAll();
            typeRepository.deleteAll();
            trainerRepository.deleteAll();
        }

        boolean needsTypes = typeRepository.count() == 0;
        boolean needsPokemons = pokemonRepository.count() == 0;
        boolean needsTrainers = trainerRepository.count() == 0;

        if (!needsTypes && !needsPokemons && !needsTrainers) {
            log.info("MongoDB já possui dados; carga inicial ignorada");
            return;
        }

        log.info("Lendo dados de {}", script.getDescription());
        PokedexSeedData data = PokedexSeedData.fromSql(script.getContentAsString(StandardCharsets.UTF_8));

        if (needsTypes) {
            typeRepository.saveAll(data.types());
            log.info("{} tipos inseridos na coleção types", data.types().size());
        }
        if (needsPokemons) {
            pokemonRepository.saveAll(data.pokemons());
            log.info("{} Pokémon inseridos na coleção pokemons", data.pokemons().size());
        }
        if (needsTrainers) {
            trainerRepository.saveAll(data.trainers());
            log.info("{} treinadores inseridos na coleção trainers", data.trainers().size());
        }
    }
}
