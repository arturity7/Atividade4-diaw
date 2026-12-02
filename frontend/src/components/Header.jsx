import pokeball from '../assets/images/pokeball.svg'
import '../css/Header.css'

function Header({ view, onChangeView, theme, onToggleTheme, trainerCount }) {
  return (
    <header className="header">
      <div className="header__brand">
        <img src={pokeball} alt="" className="header__logo" />
        <div>
          <h1>Pokédex</h1>
          <p>React + Spring Boot + MongoDB</p>
        </div>
      </div>

      <nav className="header__nav" aria-label="Seções">
        <button
          type="button"
          className={view === 'pokedex' ? 'active' : ''}
          onClick={() => onChangeView('pokedex')}
        >
          Pokémon
        </button>
        <button
          type="button"
          className={view === 'trainers' ? 'active' : ''}
          onClick={() => onChangeView('trainers')}
        >
          Treinadores {trainerCount > 0 && <span className="header__count">{trainerCount}</span>}
        </button>
      </nav>

      <button
        type="button"
        className="header__theme"
        onClick={onToggleTheme}
        aria-label={theme === 'dark' ? 'Usar tema claro' : 'Usar tema escuro'}
        title={theme === 'dark' ? 'Tema claro' : 'Tema escuro'}
      >
        {theme === 'dark' ? 'Tema claro' : 'Tema escuro'}
      </button>
    </header>
  )
}

export default Header
