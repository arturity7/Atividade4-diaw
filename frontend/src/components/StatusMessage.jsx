import pokeball from '../assets/images/pokeball.svg'
import '../css/App.css'

/** Mensagens de carregamento, erro e lista vazia. */
function StatusMessage({ type = 'info', title, children, action }) {
  return (
    <div className={`status-message status-message--${type}`} role={type === 'error' ? 'alert' : 'status'}>
      <img src={pokeball} alt="" className={type === 'loading' ? 'spin' : ''} />
      <h2>{title}</h2>
      {children && <p>{children}</p>}
      {action}
    </div>
  )
}

export default StatusMessage
