import { SORT_OPTIONS } from '../utils/pokemon'
import '../css/Filters.css'

function Toolbar({ sortBy, direction, onSortChange, onDirectionToggle, onRandom, onCreate, resultCount, loading }) {
  return (
    <div className="toolbar">
      <span className="toolbar__count">
        {loading ? 'Carregando...' : `${resultCount} Pokémon encontrado${resultCount === 1 ? '' : 's'}`}
      </span>

      <div className="toolbar__actions">
        <label className="toolbar__sort">
          Ordenar por
          <select value={sortBy} onChange={(event) => onSortChange(event.target.value)}>
            {SORT_OPTIONS.map((option) => (
              <option key={option.value} value={option.value}>
                {option.label}
              </option>
            ))}
          </select>
        </label>
        <button
          type="button"
          className="btn btn--ghost"
          onClick={onDirectionToggle}
          title={direction === 'asc' ? 'Crescente' : 'Decrescente'}
          aria-label={direction === 'asc' ? 'Ordem crescente' : 'Ordem decrescente'}
        >
          {direction === 'asc' ? '⬆️' : '⬇️'}
        </button>
        <button type="button" className="btn btn--ghost" onClick={onRandom} disabled={!resultCount}>
          🎲 Aleatório
        </button>
        <button type="button" className="btn btn--primary" onClick={onCreate}>
          ➕ Novo Pokémon
        </button>
      </div>
    </div>
  )
}

export default Toolbar
