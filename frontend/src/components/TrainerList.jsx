import { formatId, handleImageError, pokemonImage } from '../utils/pokemon'
import '../css/Trainers.css'

function TrainerCard({ trainer, onSelectPokemon }) {
  return (
    <article className="trainer-card">
      <header className="trainer-card__header">
        <div>
          <h3>{trainer.name}</h3>
          <p className="trainer-card__badges" title={`${trainer.badges} insígnias`}>
            {trainer.badges} insígnia{trainer.badges === 1 ? '' : 's'}
          </p>
        </div>
      </header>

      {trainer.pokemons.length === 0 ? (
        <p className="muted">Nenhum Pokémon.</p>
      ) : (
        <ul className="trainer-card__team">
          {trainer.pokemons.map((pokemon, index) => (
            <li key={`${pokemon.id}-${index}`}>
              <button
                type="button"
                onClick={() => onSelectPokemon(pokemon)}
                title={`${formatId(pokemon.id)} ${pokemon.name}`}
              >
                <img src={pokemonImage(pokemon)} alt="" loading="lazy" onError={handleImageError} />
                <span>{pokemon.name}</span>
              </button>
            </li>
          ))}
        </ul>
      )}
    </article>
  )
}

function TrainerList({ trainers, onSelectPokemon }) {
  return (
    <section className="trainer-list" aria-label="Treinadores">
      {trainers.map((trainer) => (
        <TrainerCard key={trainer.id} trainer={trainer} onSelectPokemon={onSelectPokemon} />
      ))}
    </section>
  )
}

export default TrainerList
