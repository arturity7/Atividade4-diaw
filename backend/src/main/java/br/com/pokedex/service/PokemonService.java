package br.com.pokedex.service;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

import org.springframework.data.domain.Sort;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import br.com.pokedex.dto.PokemonRequest;
import br.com.pokedex.exception.BadRequestException;
import br.com.pokedex.exception.ConflictException;
import br.com.pokedex.exception.ResourceNotFoundException;
import br.com.pokedex.model.Pokemon;
import br.com.pokedex.model.PokemonType;
import br.com.pokedex.model.Trainer;
import br.com.pokedex.repository.PokemonRepository;
import br.com.pokedex.repository.PokemonTypeRepository;
import br.com.pokedex.repository.TrainerRepository;

@Service
public class PokemonService {

    private final PokemonRepository pokemonRepository;
    private final PokemonTypeRepository typeRepository;
    private final TrainerRepository trainerRepository;
    private final MongoTemplate mongoTemplate;

    public PokemonService(PokemonRepository pokemonRepository,
                          PokemonTypeRepository typeRepository,
                          TrainerRepository trainerRepository,
                          MongoTemplate mongoTemplate) {
        this.pokemonRepository = pokemonRepository;
        this.typeRepository = typeRepository;
        this.trainerRepository = trainerRepository;
        this.mongoTemplate = mongoTemplate;
    }

    /**
     * Lista os Pokémon ordenados pelo número da Pokédex.
     *
     * @param search filtro opcional: parte do nome (sem diferenciar maiúsculas)
     *               ou o número exato quando for numérico
     * @param type   filtro opcional por tipo (ex.: "Fire")
     */
    public List<Pokemon> findAll(String search, String type) {
        List<Criteria> filters = new ArrayList<>();

        if (StringUtils.hasText(search)) {
            String term = search.trim();
            Criteria byName = Criteria.where("name").regex(escapeRegex(term), "i");
            if (term.matches("\\d{1,9}")) {
                Criteria byId = Criteria.where("id").is(Integer.parseInt(term));
                filters.add(new Criteria().orOperator(byName, byId));
            } else {
                filters.add(byName);
            }
        }

        if (StringUtils.hasText(type)) {
            // "types" é um array: a condição vale se algum elemento casar
            filters.add(Criteria.where("types").regex("^" + escapeRegex(type.trim()) + "$", "i"));
        }

        Query query = new Query().with(Sort.by(Sort.Direction.ASC, "id"));
        if (!filters.isEmpty()) {
            query.addCriteria(new Criteria().andOperator(filters));
        }
        return mongoTemplate.find(query, Pokemon.class);
    }

    public Pokemon findById(Integer id) {
        return pokemonRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Pokémon " + id + " não encontrado"));
    }

    public Pokemon create(PokemonRequest request) {
        Integer id = request.id();
        if (id == null) {
            id = pokemonRepository.findTopByOrderByIdDesc().map(p -> p.getId() + 1).orElse(1);
        } else if (pokemonRepository.existsById(id)) {
            throw new ConflictException("Já existe um Pokémon com o ID " + id);
        }

        ensureNameIsAvailable(request.name(), null);

        Pokemon pokemon = new Pokemon();
        pokemon.setId(id);
        apply(request, pokemon);
        return pokemonRepository.save(pokemon);
    }

    public Pokemon update(Integer id, PokemonRequest request) {
        Pokemon pokemon = findById(id);
        ensureNameIsAvailable(request.name(), id);
        apply(request, pokemon);
        return pokemonRepository.save(pokemon);
    }

    public void delete(Integer id) {
        Pokemon pokemon = findById(id);
        pokemonRepository.delete(pokemon);

        // Mantém a relação treinador → Pokémon consistente
        List<Trainer> owners = trainerRepository.findByPokemonIdsContaining(id);
        for (Trainer trainer : owners) {
            trainer.getPokemonIds().removeIf(id::equals);
        }
        trainerRepository.saveAll(owners);
    }

    // ---------------------------------------------------------------------

    private void apply(PokemonRequest request, Pokemon pokemon) {
        pokemon.setName(request.name().trim());
        pokemon.setHp(request.hp());
        pokemon.setAttack(request.attack());
        pokemon.setDefense(request.defense());
        pokemon.setSpecialAttack(request.specialAttack());
        pokemon.setSpecialDefense(request.specialDefense());
        pokemon.setSpeed(request.speed());
        pokemon.setTypes(normalizeTypes(request.types()));
        pokemon.setImageUrl(StringUtils.hasText(request.imageUrl()) ? request.imageUrl().trim() : null);
    }

    /** Confere se os tipos existem na coleção "types" e usa a grafia oficial (ex.: "fire" → "Fire"). */
    private List<String> normalizeTypes(List<String> types) {
        Set<String> normalized = new LinkedHashSet<>();
        for (String type : types) {
            if (!StringUtils.hasText(type)) {
                throw new BadRequestException("Tipo vazio não é permitido");
            }
            String officialName = typeRepository.findByNameIgnoreCase(type.trim())
                    .map(PokemonType::getName)
                    .orElseThrow(() -> new BadRequestException("Tipo desconhecido: " + type));
            if (!normalized.add(officialName)) {
                throw new BadRequestException("Tipo repetido: " + officialName);
            }
        }
        return new ArrayList<>(normalized);
    }

    private void ensureNameIsAvailable(String name, Integer currentId) {
        Query query = new Query(Criteria.where("name").regex("^" + escapeRegex(name.trim()) + "$", "i"));
        Pokemon existing = mongoTemplate.findOne(query, Pokemon.class);
        if (existing != null && !existing.getId().equals(currentId)) {
            throw new ConflictException("Já existe um Pokémon chamado " + existing.getName());
        }
    }

    /** Escapa caracteres especiais para usar texto digitado pelo usuário dentro de uma regex. */
    static String escapeRegex(String text) {
        return text.replaceAll("[\\\\^$.|?*+()\\[\\]{}]", "\\\\$0");
    }
}
