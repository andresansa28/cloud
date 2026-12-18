import { computed, readonly, ref } from 'vue'
import type { UtenteResponseDto } from '../types/BackendDto'

const storageKey = 'utenteCorrente'

const leggiUtenteSalvato = (): UtenteResponseDto | null => {
  if (typeof window === 'undefined') return null

  try {
    const valore = window.localStorage.getItem(storageKey)
    if (!valore) return null

    const utente: unknown = JSON.parse(valore)
    if (
      typeof utente === 'object' &&
      utente !== null &&
      'id' in utente &&
      typeof utente.id === 'number' &&
      'username' in utente &&
      typeof utente.username === 'string' &&
      Boolean(utente.username)
    ) {
      return { id: utente.id, username: utente.username }
    }

    window.localStorage.removeItem(storageKey)
  } catch {
    window.localStorage.removeItem(storageKey)
  }

  return null
}

const utenteCorrente = ref<UtenteResponseDto | null>(leggiUtenteSalvato())
const isLoggato = computed(() => utenteCorrente.value !== null)

const impostaUtente = (utente: UtenteResponseDto) => {
  utenteCorrente.value = utente
  if (typeof window !== 'undefined') {
    window.localStorage.setItem(storageKey, JSON.stringify(utente))
  }
}

const logout = () => {
  utenteCorrente.value = null
  if (typeof window !== 'undefined') {
    window.localStorage.removeItem(storageKey)
  }
}

export const useAuth = () => ({
  utenteCorrente: readonly(utenteCorrente),
  isLoggato,
  impostaUtente,
  logout
})
