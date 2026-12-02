import { TYPE_ICONS, typeColor } from '../utils/pokemon'

function TypeBadge({ type, small = false }) {
  return (
    <span className={`type-badge ${small ? 'type-badge--small' : ''}`} style={{ '--type-color': typeColor(type) }}>
      {TYPE_ICONS[type]} {type}
    </span>
  )
}

export default TypeBadge
