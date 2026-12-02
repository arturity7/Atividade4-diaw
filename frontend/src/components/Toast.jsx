import { useEffect } from 'react'
import '../css/Toast.css'

function Toast({ message, type = 'success', onDone }) {
  useEffect(() => {
    const timer = setTimeout(onDone, 3500)
    return () => clearTimeout(timer)
  }, [message, onDone])

  return (
    <div className={`toast toast--${type}`} role="status">
      {message}
    </div>
  )
}

export default Toast
