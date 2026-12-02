package br.com.pokedex.seed;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.Test;

import br.com.pokedex.model.Pokemon;
import br.com.pokedex.model.Trainer;

class PokedexSeedDataTest {

    private static String loadScript() throws IOException {
        try (InputStream in = PokedexSeedDataTest.class.getResourceAsStream("/data/Script_Pokedex.sql")) {
            return new String(in.readAllBytes(), StandardCharsets.UTF_8);
        }
    }

    @Test
    void converteOScriptCompleto() throws IOException {
        PokedexSeedData data = PokedexSeedData.fromSql(loadScript());

        assertEquals(18, data.types().size());
        assertEquals(151, data.pokemons().size());
        assertEquals(12, data.trainers().size());

        Pokemon pikachu = data.pokemons().stream().filter(p -> p.getId() == 25).findFirst().orElseThrow();
        assertEquals("Pikachu", pikachu.getName());
        assertEquals(35, pikachu.getHp());
        assertEquals(55, pikachu.getAttack());
        assertEquals(90, pikachu.getSpeed());
        assertEquals(List.of("Electric"), pikachu.getTypes());

        Pokemon bulbasaur = data.pokemons().get(0);
        assertEquals(List.of("Grass", "Poison"), bulbasaur.getTypes());

        Pokemon farfetchd = data.pokemons().stream().filter(p -> p.getId() == 83).findFirst().orElseThrow();
        assertEquals("Farfetch'd", farfetchd.getName());

        Pokemon mew = data.pokemons().stream().filter(p -> p.getId() == 151).findFirst().orElseThrow();
        assertEquals(List.of("Typeless"), mew.getTypes());

        Trainer koga = data.trainers().stream().filter(t -> t.getName().equals("Koga")).findFirst().orElseThrow();
        assertEquals(5, koga.getBadges());
        assertEquals(List.of(48, 48, 48, 49), koga.getPokemonIds());
    }

    @Test
    void parserEntendeAspasEscapadasENull() {
        String sql = """
                CREATE TABLE T (`a` int, `b` varchar(20));
                INSERT INTO T (`a`, `b`) VALUES (1, 'O''Brien'), (2, NULL), (3, 'a, (b); c');
                SELECT * FROM T;
                """;
        Map<String, List<Map<String, Object>>> tables = SqlInsertParser.parse(sql);
        List<Map<String, Object>> rows = tables.get("T");

        assertEquals(3, rows.size());
        assertEquals(1L, rows.get(0).get("a"));
        assertEquals("O'Brien", rows.get(0).get("b"));
        assertNull(rows.get(1).get("b"));
        assertEquals("a, (b); c", rows.get(2).get("b"));
    }

    @Test
    void parserRejeitaQuantidadeErradaDeValores() {
        String sql = "INSERT INTO T (`a`, `b`) VALUES (1);";
        assertThrows(IllegalArgumentException.class, () -> SqlInsertParser.parse(sql));
    }
}
