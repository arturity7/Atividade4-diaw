import '../css/App.css'

/** Mensagens de carregamento, erro e lista vazia. */
function StatusMessage({ type = 'info', title, children, action }) {
  return (
    <div className={`status-message status-message--${type}`} role={type === 'error' ? 'alert' : 'status'}>
      <h2>{title}</h2>
      {children && <p>{children}</p>}
      {action}
    </div>
  )
}

export default StatusMessage
