import { useEffect, useState } from 'react'
import Modal from './Modal'
import StatBar from './StatBar'
import TypeBadge from './TypeBadge'
import { api } from '../services/api'
import {
  STATS,
  formatId,
  handleImageError,
  pokemonImage,
  pokemonTypes,
  totalStats,
  typeColor,
} from '../utils/pokemon'
import '../css/PokemonDetails.css'

/**
 * Detalhes do Pokémon: busca os dados atualizados em GET /api/pokemons/{id}
 * e os treinadores em GET /api/pokemons/{id}/trainers.
 */
function PokemonDetails({ pokemon: initial, onClose, onEdit, onDelete }) {
  const [pokemon, setPokemon] = useState(initial)
  const [trainers, setTrainers] = useState(null)
  const [error, setError] = useState('')

  useEffect(() => {
    const controller = new AbortController()
    setPokemon(initial)
    setTrainers(null)
    setError('')

    Promise.all([api.getPokemon(initial.id, controller.signal), api.getPokemonTrainers(initial.id, controller.signal)])
      .then(([fresh, owners]) => {
        setPokemon(fresh)
        setTrainers(owners)
      })
      .catch((err) => {
        if (err.name !== 'AbortError') setError(err.message)
      })

    return () => controller.abort()
  }, [initial])

  const types = pokemonTypes(pokemon)

  return (
    <Modal title={`Detalhes de ${pokemon.name}`} onClose={onClose} accent={typeColor(types[0])}>
      <div className="details">
        <div
          className="details__hero"
          style={{ '--hero-1': typeColor(types[0]), '--hero-2': typeColor(types[1] || types[0]) }}
        >
          <span className="details__id">{formatId(pokemon.id)}</span>
          <img
            key={`${pokemon.id}-${pokemon.imageUrl || ''}`}
            src={pokemonImage(pokemon)}
            alt={pokemon.name}
            onError={handleImageError}
          />
        </div>

        <div className="details__body">
          <h2>{pokemon.name}</h2>
          <div className="details__types">
            {types.map((type) => (
              <TypeBadge key={type} type={type} />
            ))}
          </div>

          {error && <p className="form-error">{error}</p>}

          <h3>📊 Atributos</h3>
          <div className="details__stats">
            {STATS.map(({ key, label, icon }) => (
              <StatBar key={key} label={label} icon={icon} value={pokemon[key]} />
            ))}
          </div>
          <p className="details__total">
            Total: <strong>{totalStats(pokemon)}</strong>
          </p>

          <h3>🧑‍🚀 Treinadores</h3>
          {trainers === null && !error && <p className="muted">Carregando...</p>}
          {trainers?.length === 0 && <p className="muted">Nenhum treinador possui este Pokémon.</p>}
          {trainers?.length > 0 && (
            <ul className="details__trainers">
              {trainers.map((trainer) => {
                const count = trainer.pokemonIds.filter((id) => id === pokemon.id).length
                return (
                  <li key={trainer.id}>
                    {trainer.name} <span className="muted">🏅 {trainer.badges}</span>
                    {count > 1 && <span className="details__qty">×{count}</span>}
                  </li>
                )
              })}
            </ul>
          )}

          <div className="details__actions">
            <button type="button" className="btn btn--ghost" onClick={() => onEdit(pokemon)}>
              ✏️ Editar
            </button>
            <button type="button" className="btn btn--danger" onClick={() => onDelete(pokemon)}>
              🗑️ Excluir
            </button>
          </div>
        </div>
      </div>
    </Modal>
  )
}

export default PokemonDetails
