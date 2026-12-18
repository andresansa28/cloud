import axios from 'axios'
import { readonly, ref } from 'vue'
import { useAuth } from './useAuth'
import type {
  CompetizionePreferitaDto,
  PreferitiUtenteDto,
  SquadraPreferitaDto
} from '../types/BackendDto'

const squadrePreferite = ref<SquadraPreferitaDto[]>([])
const competizioniPreferite = ref<CompetizionePreferitaDto[]>([])
const caricamentoPreferiti = ref(false)
const caricatoPerUtenteId = ref<number | null>(null)
let generazioneCaricamento = 0
let caricamentoInCorso: { utenteId: number; promise: Promise<void> } | null = null

const apiPreferiti = (utenteId: number) =>
  `http://localhost:8080/api/preferiti/${utenteId}`

const svuotaPreferiti = () => {
  generazioneCaricamento += 1
  squadrePreferite.value = []
  competizioniPreferite.value = []
  caricamentoPreferiti.value = false
  caricatoPerUtenteId.value = null
  caricamentoInCorso = null
}

const caricaPreferiti = async (forza = false) => {
  const { utenteCorrente } = useAuth()
  const utenteId = utenteCorrente.value?.id

  if (utenteId === undefined) {
    svuotaPreferiti()
    return
  }

  if (!forza && caricatoPerUtenteId.value === utenteId) return
  if (!forza && caricamentoInCorso?.utenteId === utenteId) {
    return caricamentoInCorso.promise
  }

  const generazione = ++generazioneCaricamento
  caricamentoPreferiti.value = true
  const promise = axios
    .get<PreferitiUtenteDto>(apiPreferiti(utenteId))
    .then(({ data }) => {
      if (generazione !== generazioneCaricamento) return
      squadrePreferite.value = data.squadre ?? []
      competizioniPreferite.value = data.competizioni ?? []
      caricatoPerUtenteId.value = utenteId
    })
    .catch((err: unknown) => {
      if (generazione === generazioneCaricamento) {
        caricatoPerUtenteId.value = null
      }
      throw err
    })
    .finally(() => {
      if (generazione === generazioneCaricamento) {
        caricamentoPreferiti.value = false
        caricamentoInCorso = null
      }
    })
  caricamentoInCorso = { utenteId, promise }
  return promise
}

const isSquadraPreferita = (footballDataTeamId: number) =>
  squadrePreferite.value.some((squadra) => squadra.footballDataTeamId === footballDataTeamId)

const isCompetizionePreferita = (competitionId: number) =>
  competizioniPreferite.value.some((competizione) => competizione.competitionId === competitionId)

const toggleSquadraPreferita = async (squadra: SquadraPreferitaDto) => {
  const { utenteCorrente } = useAuth()
  const utenteId = utenteCorrente.value?.id
  if (utenteId === undefined) throw new Error('È necessario accedere per modificare i preferiti.')

  const url = `${apiPreferiti(utenteId)}/squadre/${squadra.footballDataTeamId}`
  if (isSquadraPreferita(squadra.footballDataTeamId)) {
    await axios.delete(url)
    if (utenteCorrente.value?.id === utenteId) {
      squadrePreferite.value = squadrePreferite.value.filter(
        (elemento) => elemento.footballDataTeamId !== squadra.footballDataTeamId
      )
    }
    return
  }

  const response = await axios.post<SquadraPreferitaDto>(
    `${apiPreferiti(utenteId)}/squadre`,
    squadra
  )
  if (utenteCorrente.value?.id === utenteId) {
    squadrePreferite.value = [
      ...squadrePreferite.value.filter(
        (elemento) => elemento.footballDataTeamId !== squadra.footballDataTeamId
      ),
      response.data
    ]
  }
}

const toggleCompetizionePreferita = async (competizione: CompetizionePreferitaDto) => {
  const { utenteCorrente } = useAuth()
  const utenteId = utenteCorrente.value?.id
  if (utenteId === undefined) throw new Error('È necessario accedere per modificare i preferiti.')

  const url = `${apiPreferiti(utenteId)}/competizioni/${competizione.competitionId}`
  if (isCompetizionePreferita(competizione.competitionId)) {
    await axios.delete(url)
    if (utenteCorrente.value?.id === utenteId) {
      competizioniPreferite.value = competizioniPreferite.value.filter(
        (elemento) => elemento.competitionId !== competizione.competitionId
      )
    }
    return
  }

  const response = await axios.post<CompetizionePreferitaDto>(
    `${apiPreferiti(utenteId)}/competizioni`,
    competizione
  )
  if (utenteCorrente.value?.id === utenteId) {
    competizioniPreferite.value = [
      ...competizioniPreferite.value.filter(
        (elemento) => elemento.competitionId !== competizione.competitionId
      ),
      response.data
    ]
  }
}

export const usePreferiti = () => ({
  squadrePreferite: readonly(squadrePreferite),
  competizioniPreferite: readonly(competizioniPreferite),
  caricamentoPreferiti: readonly(caricamentoPreferiti),
  caricatoPerUtenteId: readonly(caricatoPerUtenteId),
  caricaPreferiti,
  svuotaPreferiti,
  isSquadraPreferita,
  isCompetizionePreferita,
  toggleSquadraPreferita,
  toggleCompetizionePreferita
})
