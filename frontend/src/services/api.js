// Camada de acesso à API Spring Boot.
// Antes (Atividade 03): import data from './data/pokedex-data.json'
// Agora (Atividade 04): React → Spring Boot → MongoDB

const API_URL = (import.meta.env.VITE_API_URL || 'http://localhost:8080/api').replace(/\/$/, '')

/** Erro com a mensagem e os detalhes devolvidos pelo backend (ApiError). */
export class ApiError extends Error {
  constructor(message, status, details = []) {
    super(message)
    this.status = status
    this.details = details
  }
}

async function request(path, { method = 'GET', body, signal } = {}) {
  let response
  try {
    response = await fetch(`${API_URL}${path}`, {
      method,
      signal,
      headers: body ? { 'Content-Type': 'application/json' } : undefined,
      body: body ? JSON.stringify(body) : undefined,
    })
  } catch (error) {
    if (error.name === 'AbortError') throw error
    throw new ApiError(
      `Não foi possível conectar à API em ${API_URL}. Verifique se o backend está rodando.`,
      0,
    )
  }

  if (response.status === 204) return null

  const data = await response.json().catch(() => null)

  if (!response.ok) {
    throw new ApiError(
      data?.message || `Erro ${response.status} ao chamar a API`,
      response.status,
      data?.details || [],
    )
  }
  return data
}

export const api = {
  /** GET /api/pokemons?search=&type= */
  getPokemons({ search, type } = {}, signal) {
    const params = new URLSearchParams()
    if (search) params.set('search', search)
    if (type) params.set('type', type)
    const query = params.toString()
    return request(`/pokemons${query ? `?${query}` : ''}`, { signal })
  },

  /** GET /api/pokemons/{id} */
  getPokemon(id, signal) {
    return request(`/pokemons/${id}`, { signal })
  },

  /** GET /api/pokemons/{id}/trainers */
  getPokemonTrainers(id, signal) {
    return request(`/pokemons/${id}/trainers`, { signal })
  },

  /** POST /api/pokemons */
  createPokemon(pokemon) {
    return request('/pokemons', { method: 'POST', body: pokemon })
  },

  /** PUT /api/pokemons/{id} */
  updatePokemon(id, pokemon) {
    return request(`/pokemons/${id}`, { method: 'PUT', body: pokemon })
  },

  /** DELETE /api/pokemons/{id} */
  deletePokemon(id) {
    return request(`/pokemons/${id}`, { method: 'DELETE' })
  },

  /** GET /api/types */
  getTypes(signal) {
    return request('/types', { signal })
  },

  /** GET /api/trainers */
  getTrainers(signal) {
    return request('/trainers', { signal })
  },
}
