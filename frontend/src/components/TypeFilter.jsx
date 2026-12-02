import { TYPE_ICONS, typeColor } from '../utils/pokemon'
import '../css/Filters.css'

function TypeFilter({ types, selected, onSelect }) {
  return (
    <div className="type-filter" role="group" aria-label="Filtrar por tipo">
      <button
        type="button"
        className={`type-filter__chip ${selected === '' ? 'active' : ''}`}
        onClick={() => onSelect('')}
      >
        Todos
      </button>
      {types.map((type) => (
        <button
          key={type.id}
          type="button"
          className={`type-filter__chip ${selected === type.name ? 'active' : ''}`}
          style={{ '--type-color': typeColor(type.name) }}
          onClick={() => onSelect(selected === type.name ? '' : type.name)}
          aria-pressed={selected === type.name}
        >
          {TYPE_ICONS[type.name]} {type.name}
        </button>
      ))}
    </div>
  )
}

export default TypeFilter
