import { useEffect } from 'react'
import '../css/Modal.css'

/** Janela modal genérica: fecha com Esc, clique fora ou no botão ✕. */
function Modal({ title, onClose, children, size = 'md', accent }) {
  useEffect(() => {
    const onKeyDown = (event) => {
      if (event.key === 'Escape') onClose()
    }
    document.addEventListener('keydown', onKeyDown)
    document.body.classList.add('no-scroll')
    return () => {
      document.removeEventListener('keydown', onKeyDown)
      document.body.classList.remove('no-scroll')
    }
  }, [onClose])

  return (
    <div className="modal-overlay" onMouseDown={(event) => event.target === event.currentTarget && onClose()}>
      <div
        className={`modal modal--${size}`}
        role="dialog"
        aria-modal="true"
        aria-label={title}
        style={accent ? { '--modal-accent': accent } : undefined}
      >
        <button type="button" className="modal__close" onClick={onClose} aria-label="Fechar">
          ✕
        </button>
        {children}
      </div>
    </div>
  )
}

export default Modal
