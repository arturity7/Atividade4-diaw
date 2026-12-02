import { useCallback, useEffect, useMemo, useState } from 'react'
import Header from './components/Header'
import SearchBar from './components/SearchBar'
import TypeFilter from './components/TypeFilter'
import Toolbar from './components/Toolbar'
import PokemonList from './components/PokemonList'
import PokemonDetails from './components/PokemonDetails'
import PokemonForm from './components/PokemonForm'
import ConfirmDialog from './components/ConfirmDialog'
import TrainerList from './components/TrainerList'
import StatusMessage from './components/StatusMessage'
import Toast from './components/Toast'
import { api } from './services/api'
import { useDebounce } from './hooks/useDebounce'
import { useTheme } from './hooks/useTheme'
import { sortPokemons } from './utils/pokemon'
import './css/App.css'

function App() {
  const { theme, toggleTheme } = useTheme()
  const [view, setView] = useState('pokedex')

  // Dados vindos da API
  const [pokemons, setPokemons] = useState([])
  const [types, setTypes] = useState([])
  const [trainers, setTrainers] = useState([])
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState('')
  const [reloadKey, setReloadKey] = useState(0)

  // Filtros
  const [search, setSearch] = useState('')
  const [selectedType, setSelectedType] = useState('')
  const [sortBy, setSortBy] = useState('id')
  const [direction, setDirection] = useState('asc')
  const debouncedSearch = useDebounce(search.trim(), 300)

  // Modais e avisos
  const [selected, setSelected] = useState(null) // Pokémon com detalhes abertos
  const [form, setForm] = useState(null) // { pokemon } (edição) ou { pokemon: null } (cadastro)
  const [toDelete, setToDelete] = useState(null)
  const [toast, setToast] = useState(null)

  const reload = () => setReloadKey((key) => key + 1)
  const closeToast = useCallback(() => setToast(null), [])
  const closeDetails = useCallback(() => setSelected(null), [])
  const closeForm = useCallback(() => setForm(null), [])
  const closeConfirm = useCallback(() => setToDelete(null), [])

  // Tipos (filtro e formulário) — GET /api/types
  useEffect(() => {
    const controller = new AbortController()
    api
      .getTypes(controller.signal)
      .then(setTypes)
      .catch(() => {}) // o erro de conexão já aparece na lista de Pokémon
    return () => controller.abort()
  }, [reloadKey])

  // Treinadores — GET /api/trainers (recarrega após alterações, pois exibem os Pokémon)
  useEffect(() => {
    const controller = new AbortController()
    api
      .getTrainers(controller.signal)
      .then(setTrainers)
      .catch(() => {})
    return () => controller.abort()
  }, [reloadKey])

  // Pokémon — GET /api/pokemons?search=&type= (a pesquisa e o filtro são feitos no MongoDB)
  useEffect(() => {
    const controller = new AbortController()
    setLoading(true)
    setError('')
    api
      .getPokemons({ search: debouncedSearch, type: selectedType }, controller.signal)
      .then((data) => {
        setPokemons(data)
        setLoading(false)
      })
      .catch((err) => {
        if (err.name === 'AbortError') return
        setError(err.message)
        setPokemons([])
        setLoading(false)
      })
    return () => controller.abort()
  }, [debouncedSearch, selectedType, reloadKey])

  const visiblePokemons = useMemo(() => sortPokemons(pokemons, sortBy, direction), [pokemons, sortBy, direction])

  const pickRandom = () => {
    if (!visiblePokemons.length) return
    setSelected(visiblePokemons[Math.floor(Math.random() * visiblePokemons.length)])
  }

  // POST / PUT
  const handleSave = async (payload) => {
    const editing = form.pokemon
    const saved = editing ? await api.updatePokemon(editing.id, payload) : await api.createPokemon(payload)
    setForm(null)
    setSelected(saved)
    setToast({ message: editing ? `${saved.name} atualizado!` : `${saved.name} cadastrado com o número ${saved.id}!` })
    reload()
  }

  // DELETE
  const handleDelete = async () => {
    const pokemon = toDelete
    await api.deletePokemon(pokemon.id)
    setToDelete(null)
    setSelected(null)
    setToast({ message: `${pokemon.name} foi removido da Pokédex.` })
    reload()
  }

  const clearFilters = () => {
    setSearch('')
    setSelectedType('')
  }

  return (
    <div className="app">
      <Header
        view={view}
        onChangeView={setView}
        theme={theme}
        onToggleTheme={toggleTheme}
        trainerCount={trainers.length}
      />

      <main className="app__main">
        {view === 'pokedex' ? (
          <>
            <section className="filters">
              <SearchBar value={search} onChange={setSearch} />
              <TypeFilter types={types} selected={selectedType} onSelect={setSelectedType} />
            </section>

            <Toolbar
              sortBy={sortBy}
              direction={direction}
              onSortChange={setSortBy}
              onDirectionToggle={() => setDirection((d) => (d === 'asc' ? 'desc' : 'asc'))}
              onRandom={pickRandom}
              onCreate={() => setForm({ pokemon: null })}
              resultCount={visiblePokemons.length}
              loading={loading}
            />

            {error ? (
              <StatusMessage
                type="error"
                title="Erro ao carregar os Pokémon"
                action={
                  <button type="button" className="btn btn--primary" onClick={reload}>
                    Tentar novamente
                  </button>
                }
              >
                {error}
              </StatusMessage>
            ) : loading && pokemons.length === 0 ? (
              <StatusMessage type="loading" title="Carregando Pokémon..." />
            ) : visiblePokemons.length === 0 ? (
              <StatusMessage
                title="Nenhum Pokémon encontrado"
                action={
                  <button type="button" className="btn btn--ghost" onClick={clearFilters}>
                    Limpar filtros
                  </button>
                }
              >
                Tente outro nome, número ou tipo.
              </StatusMessage>
            ) : (
              <PokemonList pokemons={visiblePokemons} onSelect={setSelected} />
            )}
          </>
        ) : trainers.length === 0 ? (
          <StatusMessage title="Nenhum treinador encontrado">Verifique se a API está rodando.</StatusMessage>
        ) : (
          <TrainerList trainers={trainers} onSelectPokemon={setSelected} />
        )}
      </main>

      <footer className="app__footer">
        Dados: Script_Pokedex.sql → MongoDB → Spring Boot. Imagens:{' '}
        <a href="https://github.com/PokeAPI/sprites" target="_blank" rel="noreferrer">
          PokéAPI sprites
        </a>
        .
      </footer>

      {selected && !form && !toDelete && (
        <PokemonDetails
          pokemon={selected}
          onClose={closeDetails}
          onEdit={(pokemon) => setForm({ pokemon })}
          onDelete={setToDelete}
        />
      )}

      {form && <PokemonForm pokemon={form.pokemon} types={types} onSubmit={handleSave} onClose={closeForm} />}

      {toDelete && (
        <ConfirmDialog
          title={`Excluir ${toDelete.name}?`}
          message={`O Pokémon #${toDelete.id} será removido do MongoDB e dos times dos treinadores.`}
          confirmLabel="Excluir"
          onConfirm={handleDelete}
          onClose={closeConfirm}
        />
      )}

      {toast && <Toast message={toast.message} type={toast.type} onDone={closeToast} />}
    </div>
  )
}

export default App
