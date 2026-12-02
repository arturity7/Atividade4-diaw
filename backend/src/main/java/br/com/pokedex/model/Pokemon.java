package br.com.pokedex.model;

import java.util.ArrayList;
import java.util.List;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

/**
 * Documento da coleção "pokemons".
 *
 * As tabelas Pokemon + Rel_Pokemon_Type + Types do Script_Pokedex.sql
 * foram desnormalizadas em um único documento: os tipos ficam embutidos
 * como uma lista de nomes, que é o que a aplicação precisa para exibir e filtrar.
 *
 * Exemplo:
 * { "_id": 25, "name": "Pikachu", "hp": 35, ..., "types": ["Electric"] }
 */
@Document(collection = "pokemons")
public class Pokemon {

    /** Número da Pokédex (ID_Pokemon no script SQL). */
    @Id
    private Integer id;

    @Indexed
    private String name;

    private int hp;
    private int attack;
    private int defense;
    private int specialAttack;
    private int specialDefense;
    private int speed;

    @Indexed
    private List<String> types = new ArrayList<>();

    /** URL opcional de imagem (útil para Pokémon cadastrados pelo usuário). */
    private String imageUrl;

    public Pokemon() {
    }

    public Pokemon(Integer id, String name, int hp, int attack, int defense,
                   int specialAttack, int specialDefense, int speed, List<String> types) {
        this.id = id;
        this.name = name;
        this.hp = hp;
        this.attack = attack;
        this.defense = defense;
        this.specialAttack = specialAttack;
        this.specialDefense = specialDefense;
        this.speed = speed;
        this.types = types;
    }

    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public int getHp() { return hp; }
    public void setHp(int hp) { this.hp = hp; }

    public int getAttack() { return attack; }
    public void setAttack(int attack) { this.attack = attack; }

    public int getDefense() { return defense; }
    public void setDefense(int defense) { this.defense = defense; }

    public int getSpecialAttack() { return specialAttack; }
    public void setSpecialAttack(int specialAttack) { this.specialAttack = specialAttack; }

    public int getSpecialDefense() { return specialDefense; }
    public void setSpecialDefense(int specialDefense) { this.specialDefense = specialDefense; }

    public int getSpeed() { return speed; }
    public void setSpeed(int speed) { this.speed = speed; }

    public List<String> getTypes() { return types; }
    public void setTypes(List<String> types) { this.types = types; }

    public String getImageUrl() { return imageUrl; }
    public void setImageUrl(String imageUrl) { this.imageUrl = imageUrl; }
}
