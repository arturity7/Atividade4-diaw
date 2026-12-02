import { formatId, handleImageError, pokemonImage, pokemonTypes, typeColor } from '../utils/pokemon'
import '../css/Trainers.css'

function TrainerCard({ trainer, onSelectPokemon }) {
  return (
    <article className="trainer-card">
      <header className="trainer-card__header">
        <div className="trainer-card__avatar" aria-hidden="true">
          {trainer.name.charAt(0)}
        </div>
        <div>
          <h3>{trainer.name}</h3>
          <p className="trainer-card__badges" title={`${trainer.badges} insígnias`}>
            {trainer.badges > 0 ? '🏅'.repeat(Math.min(trainer.badges, 9)) : 'Nenhuma insígnia'}
            <span>{trainer.badges} insígnia{trainer.badges === 1 ? '' : 's'}</span>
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
                style={{ '--slot-color': typeColor(pokemonTypes(pokemon)[0]) }}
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
