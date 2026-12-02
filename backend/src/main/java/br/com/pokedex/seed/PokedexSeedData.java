package br.com.pokedex.seed;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import br.com.pokedex.model.Pokemon;
import br.com.pokedex.model.PokemonType;
import br.com.pokedex.model.Trainer;

/**
 * Converte as tabelas relacionais do Script_Pokedex.sql para o modelo de documentos.
 *
 *   Types                      → coleção "types"
 *   Pokemon + Rel_Pokemon_Type → coleção "pokemons" (tipos embutidos como lista de nomes)
 *   Trainers + Rel_Trainer_Pokemon → coleção "trainers" (lista de IDs de Pokémon)
 */
public record PokedexSeedData(List<PokemonType> types, List<Pokemon> pokemons, List<Trainer> trainers) {

    /** Tipo usado quando o script não relaciona nenhum tipo ao Pokémon (caso do Mew). */
    static final String TYPELESS = "Typeless";

    public static PokedexSeedData fromSql(String sql) {
        Map<String, List<Map<String, Object>>> tables = SqlInsertParser.parse(sql);

        // Types
        List<PokemonType> types = new ArrayList<>();
        Map<Integer, String> typeNameById = new LinkedHashMap<>();
        for (Map<String, Object> row : table(tables, "Types")) {
            int id = intValue(row, "ID_Type");
            String name = stringValue(row, "Type");
            types.add(new PokemonType(id, name));
            typeNameById.put(id, name);
        }

        // Rel_Pokemon_Type → tipos de cada Pokémon, na ordem do script e sem repetição
        Map<Integer, List<String>> typesByPokemon = new LinkedHashMap<>();
        for (Map<String, Object> row : table(tables, "Rel_Pokemon_Type")) {
            int pokemonId = intValue(row, "ID_Pokemon");
            int typeId = intValue(row, "ID_Type");
            String typeName = typeNameById.get(typeId);
            if (typeName == null) {
                throw new IllegalArgumentException("Tipo " + typeId + " não existe na tabela Types");
            }
            List<String> list = typesByPokemon.computeIfAbsent(pokemonId, k -> new ArrayList<>());
            if (!list.contains(typeName)) {
                list.add(typeName);
            }
        }

        // Pokemon
        List<Pokemon> pokemons = new ArrayList<>();
        for (Map<String, Object> row : table(tables, "Pokemon")) {
            int id = intValue(row, "ID_Pokemon");
            List<String> pokemonTypes = typesByPokemon.getOrDefault(id, new ArrayList<>(List.of(TYPELESS)));
            pokemons.add(new Pokemon(
                    id,
                    stringValue(row, "Pokemon"),
                    intValue(row, "HP"),
                    intValue(row, "Attack"),
                    intValue(row, "Defense"),
                    intValue(row, "Special_Attack"),
                    intValue(row, "Special_Defense"),
                    intValue(row, "Speed"),
                    pokemonTypes));
        }

        // Rel_Trainer_Pokemon → IDs de cada treinador (repetições mantidas: o Koga tem 3 Venonat)
        Map<Integer, List<Integer>> pokemonsByTrainer = new LinkedHashMap<>();
        for (Map<String, Object> row : table(tables, "Rel_Trainer_Pokemon")) {
            pokemonsByTrainer
                    .computeIfAbsent(intValue(row, "ID_Trainer"), k -> new ArrayList<>())
                    .add(intValue(row, "ID_Pokemon"));
        }

        // Trainers
        List<Trainer> trainers = new ArrayList<>();
        for (Map<String, Object> row : table(tables, "Trainers")) {
            int id = intValue(row, "ID_Trainer");
            trainers.add(new Trainer(
                    id,
                    stringValue(row, "Trainer"),
                    intValue(row, "Badges"),
                    pokemonsByTrainer.getOrDefault(id, new ArrayList<>())));
        }

        return new PokedexSeedData(types, pokemons, trainers);
    }

    private static List<Map<String, Object>> table(Map<String, List<Map<String, Object>>> tables, String name) {
        return tables.entrySet().stream()
                .filter(e -> e.getKey().equalsIgnoreCase(name))
                .map(Map.Entry::getValue)
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Tabela " + name + " não encontrada no script SQL"));
    }

    private static int intValue(Map<String, Object> row, String column) {
        Object value = row.get(column);
        if (!(value instanceof Number number)) {
            throw new IllegalArgumentException("Coluna " + column + " deveria ser numérica: " + row);
        }
        return number.intValue();
    }

    private static String stringValue(Map<String, Object> row, String column) {
        Object value = row.get(column);
        return value == null ? null : value.toString();
    }
}
