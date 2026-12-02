import pokeball from '../assets/images/pokeball.svg'

/** Atributos exibidos nas barras, no formulário e na ordenação. */
export const STATS = [
  { key: 'hp', label: 'HP', short: 'HP', icon: '❤️' },
  { key: 'attack', label: 'Attack', short: 'ATK', icon: '⚔️' },
  { key: 'defense', label: 'Defense', short: 'DEF', icon: '🛡️' },
  { key: 'specialAttack', label: 'Special Attack', short: 'SP.ATK', icon: '✨' },
  { key: 'specialDefense', label: 'Special Defense', short: 'SP.DEF', icon: '🔰' },
  { key: 'speed', label: 'Speed', short: 'SPD', icon: '💨' },
]

/** Maior valor possível de um atributo (usado para a largura das barras). */
export const MAX_STAT = 255

export const TYPE_COLORS = {
  Typeless: '#9e9e9e',
  Normal: '#a8a77a',
  Fire: '#ee8130',
  Water: '#6390f0',
  Grass: '#7ac74c',
  Electric: '#f7d02c',
  Ice: '#96d9d6',
  Fighting: '#c22e28',
  Poison: '#a33ea1',
  Ground: '#e2bf65',
  Flying: '#a98ff3',
  Psychic: '#f95587',
  Bug: '#a6b91a',
  Rock: '#b6a136',
  Ghost: '#735797',
  Dark: '#705746',
  Dragon: '#6f35fc',
  Steel: '#b7b7ce',
}

export const TYPE_ICONS = {
  Typeless: '❔',
  Normal: '⚪',
  Fire: '🔥',
  Water: '💧',
  Grass: '🌱',
  Electric: '⚡',
  Ice: '❄️',
  Fighting: '🥊',
  Poison: '☠️',
  Ground: '⛰️',
  Flying: '🕊️',
  Psychic: '🧠',
  Bug: '🐛',
  Rock: '🪨',
  Ghost: '👻',
  Dark: '🌑',
  Dragon: '🐉',
  Steel: '⚙️',
}

export const typeColor = (type) => TYPE_COLORS[type] || TYPE_COLORS.Typeless

export const FALLBACK_IMAGE = pokeball

/**
 * Imagem do Pokémon: a URL cadastrada ou a arte oficial da PokéAPI (sprites hospedados no GitHub).
 * Para números que não existem na PokéAPI, usa a Pokébola local.
 */
export function pokemonImage(pokemon) {
  if (pokemon?.imageUrl) return pokemon.imageUrl
  if (pokemon?.id >= 1 && pokemon.id <= 1025) {
    return `https://raw.githubusercontent.com/PokeAPI/sprites/master/sprites/pokemon/other/official-artwork/${pokemon.id}.png`
  }
  return FALLBACK_IMAGE
}

/** Troca a imagem quebrada pela Pokébola (evita loop caso a própria Pokébola falhe). */
export function handleImageError(event) {
  const img = event.currentTarget
  if (img.dataset.fallback) return
  img.dataset.fallback = 'true'
  img.src = FALLBACK_IMAGE
}

export const formatId = (id) => `#${String(id).padStart(3, '0')}`

export const totalStats = (pokemon) => STATS.reduce((sum, { key }) => sum + (pokemon[key] || 0), 0)

/** Garante que Pokémon sem tipo apareçam como Typeless. */
export const pokemonTypes = (pokemon) => (pokemon.types?.length ? pokemon.types : ['Typeless'])

export const SORT_OPTIONS = [
  { value: 'id', label: 'Número' },
  { value: 'name', label: 'Nome' },
  { value: 'total', label: 'Total' },
  ...STATS.map(({ key, label }) => ({ value: key, label })),
]

export function sortPokemons(list, sortBy, direction) {
  const factor = direction === 'desc' ? -1 : 1
  return [...list].sort((a, b) => {
    let result
    if (sortBy === 'name') result = a.name.localeCompare(b.name)
    else if (sortBy === 'total') result = totalStats(a) - totalStats(b)
    else result = (a[sortBy] ?? 0) - (b[sortBy] ?? 0)
    return result * factor || a.id - b.id
  })
}
