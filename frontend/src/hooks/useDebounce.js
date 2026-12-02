import { useEffect, useState } from 'react'

/** Devolve o valor só depois que ele parar de mudar por `delay` ms (evita uma requisição por tecla). */
export function useDebounce(value, delay = 300) {
  const [debounced, setDebounced] = useState(value)

  useEffect(() => {
    const timer = setTimeout(() => setDebounced(value), delay)
    return () => clearTimeout(timer)
  }, [value, delay])

  return debounced
}
