import { typeColor } from '../utils/pokemon'

function TypeBadge({ type, small = false }) {
  return (
    <span className={`type-badge ${small ? 'type-badge--small' : ''}`} style={{ '--type-color': typeColor(type) }}>
      {type}
    </span>
  )
}

export default TypeBadge
