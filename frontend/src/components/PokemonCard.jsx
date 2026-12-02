import TypeBadge from './TypeBadge'
import { STATS, formatId, handleImageError, pokemonImage, pokemonTypes, typeColor } from '../utils/pokemon'
import '../css/PokemonCard.css'

function PokemonCard({ pokemon, onSelect }) {
  const types = pokemonTypes(pokemon)

  return (
    <button
      type="button"
      className="pokemon-card"
      style={{ '--card-color': typeColor(types[0]), '--card-color-2': typeColor(types[1] || types[0]) }}
      onClick={() => onSelect(pokemon)}
      aria-label={`Ver detalhes de ${pokemon.name}`}
    >
      <span className="pokemon-card__id">{formatId(pokemon.id)}</span>

      <div className="pokemon-card__image">
        <img src={pokemonImage(pokemon)} alt={pokemon.name} loading="lazy" onError={handleImageError} />
      </div>

      <h3 className="pokemon-card__name">{pokemon.name}</h3>

      <div className="pokemon-card__types">
        {types.map((type) => (
          <TypeBadge key={type} type={type} small />
        ))}
      </div>

      <dl className="pokemon-card__stats">
        {STATS.map(({ key, short }) => (
          <div key={key}>
            <dt>{short}</dt>
            <dd>{pokemon[key]}</dd>
          </div>
        ))}
      </dl>
    </button>
  )
}

export default PokemonCard
