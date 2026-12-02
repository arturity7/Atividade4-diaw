import { useState } from 'react'
import Modal from './Modal'
import { STATS, MAX_STAT, handleImageError, pokemonImage, typeColor } from '../utils/pokemon'
import '../css/PokemonForm.css'

const EMPTY = {
  id: '',
  name: '',
  hp: 50,
  attack: 50,
  defense: 50,
  specialAttack: 50,
  specialDefense: 50,
  speed: 50,
  type1: '',
  type2: '',
  imageUrl: '',
}

function toFormState(pokemon) {
  if (!pokemon) return EMPTY
  const types = pokemon.types || []
  return {
    ...EMPTY,
    ...Object.fromEntries(STATS.map(({ key }) => [key, pokemon[key]])),
    id: pokemon.id,
    name: pokemon.name,
    type1: types[0] || '',
    type2: types[1] || '',
    imageUrl: pokemon.imageUrl || '',
  }
}

/** Mesmas regras do backend (PokemonRequest), para avisar antes de enviar. */
function validate(form, isEdit) {
  const errors = []
  if (!isEdit && form.id !== '' && (!Number.isInteger(Number(form.id)) || Number(form.id) < 1)) {
    errors.push('O número deve ser um inteiro maior que zero')
  }
  if (!form.name.trim()) errors.push('O nome é obrigatório')
  if (form.name.trim().length > 30) errors.push('O nome deve ter no máximo 30 caracteres')
  STATS.forEach(({ key, label }) => {
    const value = Number(form[key])
    if (!Number.isInteger(value) || value < 1 || value > MAX_STAT) {
      errors.push(`${label} deve ser um número inteiro entre 1 e ${MAX_STAT}`)
    }
  })
  if (!form.type1) errors.push('Escolha o tipo principal')
  if (form.type2 && form.type2 === form.type1) errors.push('Os dois tipos devem ser diferentes')
  return errors
}

function PokemonForm({ pokemon, types, onSubmit, onClose }) {
  const isEdit = Boolean(pokemon)
  const [form, setForm] = useState(() => toFormState(pokemon))
  const [errors, setErrors] = useState([])
  const [saving, setSaving] = useState(false)

  const update = (field) => (event) => setForm((current) => ({ ...current, [field]: event.target.value }))

  const handleSubmit = async (event) => {
    event.preventDefault()
    const validationErrors = validate(form, isEdit)
    setErrors(validationErrors)
    if (validationErrors.length) return

    const payload = {
      ...(isEdit || form.id === '' ? {} : { id: Number(form.id) }),
      name: form.name.trim(),
      ...Object.fromEntries(STATS.map(({ key }) => [key, Number(form[key])])),
      types: [form.type1, form.type2].filter(Boolean),
      imageUrl: form.imageUrl.trim() || null,
    }

    setSaving(true)
    try {
      await onSubmit(payload)
    } catch (error) {
      setErrors([error.message, ...(error.details || [])])
      setSaving(false)
    }
  }

  const previewId = isEdit ? pokemon.id : Number(form.id) || null

  return (
    <Modal title={isEdit ? `Editar ${pokemon.name}` : 'Novo Pokémon'} onClose={onClose} size="lg" accent={typeColor(form.type1)}>
      <form className="pokemon-form" onSubmit={handleSubmit} noValidate>
        <h2>{isEdit ? `✏️ Editar ${pokemon.name}` : '➕ Novo Pokémon'}</h2>

        <div className="pokemon-form__grid">
          <div className="pokemon-form__preview" style={{ '--preview-color': typeColor(form.type1) }}>
            <img
              key={`${previewId}-${form.imageUrl}`}
              src={pokemonImage({ id: previewId, imageUrl: form.imageUrl.trim() })}
              alt="Pré-visualização"
              onError={handleImageError}
            />
          </div>

          <div className="pokemon-form__fields">
            <label>
              Número
              <input
                type="number"
                min="1"
                value={form.id}
                onChange={update('id')}
                disabled={isEdit}
                placeholder="Automático"
              />
            </label>

            <label>
              Nome *
              <input type="text" value={form.name} onChange={update('name')} maxLength={30} required autoFocus />
            </label>

            <label>
              Tipo principal *
              <select value={form.type1} onChange={update('type1')} required>
                <option value="">Selecione...</option>
                {types.map((type) => (
                  <option key={type.id} value={type.name}>
                    {type.name}
                  </option>
                ))}
              </select>
            </label>

            <label>
              Tipo secundário
              <select value={form.type2} onChange={update('type2')}>
                <option value="">Nenhum</option>
                {types
                  .filter((type) => type.name !== form.type1)
                  .map((type) => (
                    <option key={type.id} value={type.name}>
                      {type.name}
                    </option>
                  ))}
              </select>
            </label>

            <label className="pokemon-form__full">
              URL da imagem (opcional)
              <input type="url" value={form.imageUrl} onChange={update('imageUrl')} placeholder="https://..." />
            </label>
          </div>
        </div>

        <fieldset className="pokemon-form__stats">
          <legend>📊 Atributos</legend>
          {STATS.map(({ key, label, icon }) => (
            <label key={key} className="pokemon-form__stat">
              <span>
                {icon} {label}
              </span>
              <input type="range" min="1" max={MAX_STAT} value={form[key]} onChange={update(key)} aria-label={label} />
              <input type="number" min="1" max={MAX_STAT} value={form[key]} onChange={update(key)} aria-label={`${label} (valor)`} />
            </label>
          ))}
        </fieldset>

        {errors.length > 0 && (
          <ul className="form-error" role="alert">
            {errors.map((error) => (
              <li key={error}>{error}</li>
            ))}
          </ul>
        )}

        <div className="pokemon-form__actions">
          <button type="button" className="btn btn--ghost" onClick={onClose} disabled={saving}>
            Cancelar
          </button>
          <button type="submit" className="btn btn--primary" disabled={saving}>
            {saving ? 'Salvando...' : isEdit ? 'Salvar alterações' : 'Cadastrar'}
          </button>
        </div>
      </form>
    </Modal>
  )
}

export default PokemonForm
