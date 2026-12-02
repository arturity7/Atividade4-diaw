import { MAX_STAT } from '../utils/pokemon'

/** Barra de progresso de um atributo. */
function StatBar({ label, value }) {
  const percent = Math.min(100, (value / MAX_STAT) * 100)

  return (
    <div className="stat-bar">
      <span className="stat-bar__label">{label}</span>
      <span className="stat-bar__value">{value}</span>
      <div className="stat-bar__track" role="meter" aria-valuenow={value} aria-valuemin={0} aria-valuemax={MAX_STAT} aria-label={label}>
        <div className="stat-bar__fill" style={{ width: `${percent}%` }} />
      </div>
    </div>
  )
}

export default StatBar
