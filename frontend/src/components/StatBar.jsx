import { MAX_STAT } from '../utils/pokemon'

/** Barra de progresso de um atributo. A cor vai do vermelho (baixo) ao verde/azul (alto). */
function StatBar({ label, icon, value }) {
  const percent = Math.min(100, (value / MAX_STAT) * 100)
  const hue = Math.min(200, Math.round((value / 150) * 120))

  return (
    <div className="stat-bar">
      <span className="stat-bar__label">
        <span aria-hidden="true">{icon}</span> {label}
      </span>
      <span className="stat-bar__value">{value}</span>
      <div className="stat-bar__track" role="meter" aria-valuenow={value} aria-valuemin={0} aria-valuemax={MAX_STAT} aria-label={label}>
        <div className="stat-bar__fill" style={{ width: `${percent}%`, '--bar-color': `hsl(${hue} 75% 50%)` }} />
      </div>
    </div>
  )
}

export default StatBar
