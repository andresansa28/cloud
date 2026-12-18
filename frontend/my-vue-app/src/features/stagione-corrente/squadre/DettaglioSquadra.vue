<script setup lang="ts">
import axios from 'axios'
import {
  BarElement,
  CategoryScale,
  Chart as ChartJS,
  Legend,
  LinearScale,
  LineElement,
  PointElement,
  Title,
  Tooltip
} from 'chart.js'
import type { ChartData, ChartOptions } from 'chart.js'
import { computed, ref, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { Bar, Line } from 'vue-chartjs'
import { useAuth } from '../../../shared/composables/useAuth'
import { usePreferiti } from '../../../shared/composables/usePreferiti'
import type {
  FootballDataTeamDetails,
  FootballDataTeamMatch,
  FootballDataTeamMatchesResponse
} from '../../../shared/types/FootballData'

ChartJS.register(CategoryScale, LinearScale, PointElement, LineElement, BarElement, Title, Tooltip, Legend)

type PlayerRole = 'Portiere' | 'Difensore' | 'Centrocampista' | 'Attaccante' | 'Altro'
type MatchOutcome = 'V' | 'N' | 'P'

const route = useRoute()
const router = useRouter()
const { isLoggato } = useAuth()
const {
  isSquadraPreferita,
  toggleSquadraPreferita
} = usePreferiti()
const team = ref<FootballDataTeamDetails | null>(null)
const matches = ref<FootballDataTeamMatch[]>([])
const loading = ref(true)
const error = ref<string | null>(null)
const activeTab = ref('performance')
const selectedCompetition = ref('all')
const playerSearch = ref('')
const selectedRole = ref('all')
const salvataggioPreferito = ref(false)
const snackbar = ref(false)
const snackbarMessage = ref('')
const snackbarColor = ref<'success' | 'error' | 'info'>('success')
const snackbarLogin = ref(false)
let currentRequest = 0

const matchCompetitions = computed(() => team.value?.runningCompetitions ?? [])
const squadraNeiPreferiti = computed(() =>
  team.value ? isSquadraPreferita(team.value.id) : false
)
const competitionOptions = computed(() => [
  { title: 'Tutte le competizioni', value: 'all' },
  ...matchCompetitions.value.map((competition) => ({
    title: competition.name,
    value: String(competition.id)
  }))
])

const finishedMatches = computed(() =>
  matches.value
    .filter((match) => match.status === 'FINISHED')
    .filter((match) =>
      selectedCompetition.value === 'all' ||
      String(match.competition.id) === selectedCompetition.value
    )
    .sort((a, b) => Date.parse(a.utcDate) - Date.parse(b.utcDate))
)

const scoredMatches = computed(() =>
  finishedMatches.value.filter(
    (match) => match.score.fullTime.home !== null && match.score.fullTime.away !== null
  )
)

const upcomingMatches = computed(() =>
  matches.value
    .filter((match) => match.status === 'SCHEDULED' || match.status === 'TIMED')
    .sort((a, b) => Date.parse(a.utcDate) - Date.parse(b.utcDate))
)

const resultsInReverse = computed(() => [...finishedMatches.value].reverse())

const getOutcome = (match: FootballDataTeamMatch): MatchOutcome | null => {
  const homeGoals = match.score.fullTime.home
  const awayGoals = match.score.fullTime.away
  if (homeGoals === null || awayGoals === null || !team.value) return null

  const teamIsHome = match.homeTeam.id === team.value.id
  const goalsFor = teamIsHome ? homeGoals : awayGoals
  const goalsAgainst = teamIsHome ? awayGoals : homeGoals
  return goalsFor > goalsAgainst ? 'V' : goalsFor === goalsAgainst ? 'N' : 'P'
}

const getOutcomeColor = (outcome: MatchOutcome | null) => {
  if (outcome === 'V') return 'success'
  if (outcome === 'P') return 'error'
  return 'grey'
}

const recentForm = computed(() => scoredMatches.value.slice(-5).reverse())
const totalGoalsFor = computed(() =>
  scoredMatches.value.reduce((sum, match) => {
    const goals = match.homeTeam.id === team.value?.id
      ? match.score.fullTime.home
      : match.score.fullTime.away
    return sum + (goals ?? 0)
  }, 0)
)
const totalGoalsAgainst = computed(() =>
  scoredMatches.value.reduce((sum, match) => {
    const goals = match.homeTeam.id === team.value?.id
      ? match.score.fullTime.away
      : match.score.fullTime.home
    return sum + (goals ?? 0)
  }, 0)
)
const wins = computed(() => scoredMatches.value.filter((match) => getOutcome(match) === 'V').length)
const draws = computed(() => scoredMatches.value.filter((match) => getOutcome(match) === 'N').length)
const losses = computed(() => scoredMatches.value.filter((match) => getOutcome(match) === 'P').length)
const cleanSheets = computed(() =>
  scoredMatches.value.filter((match) => {
    const conceded = match.homeTeam.id === team.value?.id
      ? match.score.fullTime.away
      : match.score.fullTime.home
    return conceded === 0
  }).length
)

const homeMatches = computed(() =>
  scoredMatches.value.filter((match) => match.homeTeam.id === team.value?.id)
)
const awayMatches = computed(() =>
  scoredMatches.value.filter((match) => match.awayTeam.id === team.value?.id)
)
const countOutcome = (selectedMatches: FootballDataTeamMatch[], outcome: MatchOutcome) =>
  selectedMatches.filter((match) => getOutcome(match) === outcome).length
const pointsFrom = (selectedMatches: FootballDataTeamMatch[]) =>
  countOutcome(selectedMatches, 'V') * 3 + countOutcome(selectedMatches, 'N')

const lineChartData = computed<ChartData<'line'>>(() => {
  let points = 0
  let goalsFor = 0
  let goalsAgainst = 0
  const recentMatches = scoredMatches.value.slice(-20)

  return {
    labels: recentMatches.map((match) =>
      match.matchday ? `G${match.matchday}` : formatDate(match.utcDate)
    ),
    datasets: [
      {
        label: 'Punti cumulativi',
        data: recentMatches.map((match) => {
          const outcome = getOutcome(match)
          points += outcome === 'V' ? 3 : outcome === 'N' ? 1 : 0
          return points
        }),
        borderColor: '#42a5f5',
        backgroundColor: '#42a5f5',
        tension: 0.3
      },
      {
        label: 'Gol fatti cumulativi',
        data: recentMatches.map((match) => {
          goalsFor += match.homeTeam.id === team.value?.id
            ? match.score.fullTime.home ?? 0
            : match.score.fullTime.away ?? 0
          return goalsFor
        }),
        borderColor: '#66bb6a',
        backgroundColor: '#66bb6a',
        tension: 0.3
      },
      {
        label: 'Gol subiti cumulativi',
        data: recentMatches.map((match) => {
          goalsAgainst += match.homeTeam.id === team.value?.id
            ? match.score.fullTime.away ?? 0
            : match.score.fullTime.home ?? 0
          return goalsAgainst
        }),
        borderColor: '#ef5350',
        backgroundColor: '#ef5350',
        tension: 0.3
      }
    ]
  }
})

const barChartData = computed<ChartData<'bar'>>(() => {
  const aggregate = (selectedMatches: FootballDataTeamMatch[]) => {
    const forGoals = selectedMatches.reduce((sum, match) =>
      sum + (match.homeTeam.id === team.value?.id
        ? match.score.fullTime.home ?? 0
        : match.score.fullTime.away ?? 0), 0)
    const againstGoals = selectedMatches.reduce((sum, match) =>
      sum + (match.homeTeam.id === team.value?.id
        ? match.score.fullTime.away ?? 0
        : match.score.fullTime.home ?? 0), 0)
    return [
      countOutcome(selectedMatches, 'V'),
      countOutcome(selectedMatches, 'N'),
      countOutcome(selectedMatches, 'P'),
      forGoals,
      againstGoals
    ]
  }

  return {
    labels: ['Vittorie', 'Pareggi', 'Sconfitte', 'Gol fatti', 'Gol subiti'],
    datasets: [
      { label: 'Casa', data: aggregate(homeMatches.value), backgroundColor: '#42a5f5' },
      { label: 'Trasferta', data: aggregate(awayMatches.value), backgroundColor: '#ffb74d' }
    ]
  }
})

const lineChartOptions: ChartOptions<'line'> = {
  responsive: true,
  maintainAspectRatio: false,
  plugins: { legend: { position: 'bottom' } }
}
const barChartOptions: ChartOptions<'bar'> = {
  responsive: true,
  maintainAspectRatio: false,
  plugins: { legend: { position: 'bottom' } }
}

const getPlayerRole = (position?: string | null): PlayerRole => {
  const normalized = position?.toLowerCase() ?? ''
  if (normalized.includes('goalkeeper')) return 'Portiere'
  if (normalized.includes('defence') || normalized.includes('defender') || normalized.includes('back')) {
    return 'Difensore'
  }
  if (normalized.includes('midfield')) return 'Centrocampista'
  if (
    normalized.includes('offence') ||
    normalized.includes('forward') ||
    normalized.includes('winger') ||
    normalized.includes('striker')
  ) return 'Attaccante'
  return 'Altro'
}

const roleColor = (role: PlayerRole) => ({
  Portiere: 'amber-darken-2',
  Difensore: 'blue',
  Centrocampista: 'teal',
  Attaccante: 'deep-orange',
  Altro: 'grey'
}[role])

const playerRoles = ['Portiere', 'Difensore', 'Centrocampista', 'Attaccante']
const filteredPlayers = computed(() =>
  (team.value?.squad ?? []).filter((player) => {
    const matchesName = player.name.toLowerCase().includes(playerSearch.value.trim().toLowerCase())
    const matchesRole = selectedRole.value === 'all' || getPlayerRole(player.position) === selectedRole.value
    return matchesName && matchesRole
  }).sort((a, b) => a.name.localeCompare(b.name))
)

const getAge = (dateOfBirth?: string | null) => {
  if (!dateOfBirth) return '—'
  const birthDate = new Date(dateOfBirth)
  if (Number.isNaN(birthDate.getTime())) return '—'
  const today = new Date()
  let age = today.getFullYear() - birthDate.getFullYear()
  const hasHadBirthday =
    today.getMonth() > birthDate.getMonth() ||
    (today.getMonth() === birthDate.getMonth() && today.getDate() >= birthDate.getDate())
  if (!hasHadBirthday) age -= 1
  return age >= 0 ? age : '—'
}

const formatDate = (date: string) => {
  const parsedDate = new Date(date)
  return Number.isNaN(parsedDate.getTime())
    ? 'Data non disponibile'
    : new Intl.DateTimeFormat('it-IT', { day: '2-digit', month: '2-digit', year: 'numeric' }).format(parsedDate)
}

const formatDateTime = (date: string) => {
  const parsedDate = new Date(date)
  return Number.isNaN(parsedDate.getTime())
    ? 'Data non disponibile'
    : new Intl.DateTimeFormat('it-IT', {
      dateStyle: 'medium',
      timeStyle: 'short',
      timeZone: 'Europe/Rome'
    }).format(parsedDate)
}

const mostraSnackbar = (
  messaggio: string,
  tipo: 'success' | 'error' | 'info' = 'success'
) => {
  snackbarMessage.value = messaggio
  snackbarColor.value = tipo
  snackbarLogin.value = tipo === 'info'
  snackbar.value = true
}

const vaiAlLogin = () => {
  void router.push({ path: '/login', query: { redirect: route.fullPath } })
}

const gestisciPreferitoSquadra = async () => {
  const squadra = team.value
  if (!squadra) return
  if (!isLoggato.value) {
    mostraSnackbar('Accedi per salvare questa squadra nei preferiti', 'info')
    return
  }

  const eraNeiPreferiti = squadraNeiPreferiti.value
  salvataggioPreferito.value = true
  try {
    const competitionCode =
      typeof route.query.competition === 'string'
        ? route.query.competition
        : squadra.runningCompetitions?.find((competition) => competition.code)?.code ?? null
    await toggleSquadraPreferita({
      footballDataTeamId: squadra.id,
      nome: squadra.name,
      stemma: squadra.crest || null,
      competitionCode
    })
    mostraSnackbar(
      eraNeiPreferiti ? 'Squadra rimossa dai preferiti.' : 'Squadra aggiunta ai preferiti.'
    )
  } catch (err) {
    console.error('Errore aggiornamento squadra preferita:', err)
    mostraSnackbar('Impossibile aggiornare i preferiti.', 'error')
  } finally {
    salvataggioPreferito.value = false
  }
}

const loadTeam = async (id: string | string[]) => {
  const requestId = ++currentRequest
  const teamId = encodeURIComponent(String(id))
  loading.value = true
  error.value = null
  team.value = null
  matches.value = []
  selectedCompetition.value = 'all'
  playerSearch.value = ''
  selectedRole.value = 'all'

  try {
    const [teamResponse, matchesResponse] = await Promise.all([
      axios.get<FootballDataTeamDetails>(`http://localhost:8080/api/football/team/${teamId}`),
      axios.get<FootballDataTeamMatchesResponse>(`http://localhost:8080/api/football/team/${teamId}/matches`)
    ])
    if (requestId !== currentRequest) return
    team.value = teamResponse.data
    matches.value = matchesResponse.data.matches ?? []
  } catch (err) {
    if (requestId !== currentRequest) return
    error.value = 'Impossibile caricare i dati della squadra e le partite della stagione.'
    console.error('Errore caricamento dettaglio squadra:', err)
  } finally {
    if (requestId === currentRequest) loading.value = false
  }
}

watch(() => route.params.id, (id) => {
  if (id) void loadTeam(id)
}, { immediate: true })
</script>

<template>
  <v-container class="py-6 team-page">
    <div class="mb-4">
      <v-btn variant="text" prepend-icon="mdi-arrow-left" color="primary" @click="router.back()">
        Torna indietro
      </v-btn>
    </div>

    <div v-if="loading" class="d-flex flex-column align-center justify-center my-16">
      <v-progress-circular indeterminate color="primary" size="56" width="5" />
      <span class="text-body-1 text-medium-emphasis mt-4">Caricamento dati della squadra...</span>
    </div>

    <v-alert v-else-if="error" type="error" variant="tonal" border="start" class="my-6">
      {{ error }}
    </v-alert>

    <template v-else-if="team">
      <v-card variant="flat" border rounded="lg" class="pa-5 mb-6">
        <div class="d-flex align-center flex-wrap ga-5">
          <v-avatar size="112" rounded="0" class="bg-transparent">
            <v-img :src="team.crest" :alt="`Stemma ${team.name}`">
              <template #error>
                <v-icon icon="mdi-shield-outline" size="72" color="grey" />
              </template>
            </v-img>
          </v-avatar>
          <div class="flex-grow-1">
            <div class="d-flex align-center flex-wrap ga-3">
              <h1 class="text-h4 font-weight-bold">{{ team.name }}</h1>
              <v-btn
                :icon="squadraNeiPreferiti ? 'mdi-star' : 'mdi-star-outline'"
                :color="squadraNeiPreferiti ? 'amber-darken-2' : undefined"
                variant="text"
                size="small"
                :loading="salvataggioPreferito"
                :aria-label="squadraNeiPreferiti ? 'Nei preferiti' : 'Aggiungi ai preferiti'"
                :title="squadraNeiPreferiti ? 'Nei preferiti' : 'Aggiungi ai preferiti'"
                @click="gestisciPreferitoSquadra"
              />
              <v-chip v-if="team.tla" color="primary" variant="tonal">{{ team.tla }}</v-chip>
            </div>
            <div class="d-flex flex-wrap ga-x-5 ga-y-2 mt-3 text-body-2 text-medium-emphasis">
              <span v-if="team.venue"><v-icon icon="mdi-stadium" class="mr-1" />{{ team.venue }}</span>
              <span v-if="team.founded"><v-icon icon="mdi-calendar" class="mr-1" />Fondata nel {{ team.founded }}</span>
              <span v-if="team.clubColors"><v-icon icon="mdi-palette" class="mr-1" />{{ team.clubColors }}</span>
              <span>
                <v-icon icon="mdi-whistle" class="mr-1" />
                Allenatore: {{ team.coach?.name || 'Non disponibile' }}
                <template v-if="team.coach?.nationality">({{ team.coach.nationality }})</template>
              </span>
            </div>
            <div v-if="matchCompetitions.length" class="d-flex align-center flex-wrap ga-2 mt-4">
              <span class="text-caption text-medium-emphasis mr-1">Competizioni in corso</span>
              <v-chip
                v-for="competition in matchCompetitions"
                :key="competition.id"
                variant="tonal"
                size="small"
                class="competition-chip"
              >
                <v-avatar v-if="competition.emblem" start size="20" rounded="0">
                  <v-img :src="competition.emblem" :alt="competition.name" />
                </v-avatar>
                {{ competition.name }}
              </v-chip>
            </div>
          </div>
        </div>
      </v-card>

      <v-card variant="flat" border rounded="lg" class="mb-6 overflow-hidden">
        <v-tabs v-model="activeTab" color="primary" align-tabs="center" grow>
          <v-tab value="performance" prepend-icon="mdi-chart-line">Rendimento &amp; Grafici</v-tab>
          <v-tab value="calendar" prepend-icon="mdi-calendar">Calendario &amp; Risultati</v-tab>
          <v-tab value="squad" prepend-icon="mdi-account-group">Rosa Attuale</v-tab>
        </v-tabs>
      </v-card>

      <v-window v-model="activeTab">
        <v-window-item value="performance">
          <div class="d-flex justify-end mb-4">
            <v-select
              v-model="selectedCompetition"
              :items="competitionOptions"
              label="Competizione"
              variant="plain"
              density="comfortable"
              hide-details
              style="max-width: 320px;"
            />
          </div>

          <div class="kpi-grid mb-6">
            <v-card variant="flat" border rounded="lg" class="pa-4">
              <div class="text-subtitle-2 text-medium-emphasis">Bilancio stagionale</div>
              <div class="text-h5 font-weight-bold mt-2">{{ scoredMatches.length }} <span class="text-body-2">PG</span></div>
              <div class="d-flex flex-wrap ga-2 mt-2">
                <v-chip size="x-small" color="success" variant="tonal">V {{ wins }}</v-chip>
                <v-chip size="x-small" color="grey" variant="tonal">N {{ draws }}</v-chip>
                <v-chip size="x-small" color="error" variant="tonal">P {{ losses }}</v-chip>
              </div>
              <div class="d-flex ga-1 mt-3" aria-label="Ultime cinque partite">
                <v-chip
                  v-for="match in recentForm"
                  :key="match.id"
                  :color="getOutcomeColor(getOutcome(match))"
                  size="x-small"
                  variant="flat"
                  :title="`${match.competition.name} - ${formatDate(match.utcDate)}`"
                >
                  {{ getOutcome(match) }}
                </v-chip>
                <span v-if="!recentForm.length" class="text-caption text-medium-emphasis">Nessun risultato</span>
              </div>
            </v-card>

            <v-card variant="flat" border rounded="lg" class="pa-4">
              <div class="text-subtitle-2 text-medium-emphasis">Gol fatti / subiti</div>
              <div class="text-h5 font-weight-bold mt-2">{{ totalGoalsFor }} / {{ totalGoalsAgainst }}</div>
              <div class="text-caption text-medium-emphasis mt-2">
                Media {{ scoredMatches.length ? (totalGoalsFor / scoredMatches.length).toFixed(2) : '0.00' }} fatti
                · {{ scoredMatches.length ? (totalGoalsAgainst / scoredMatches.length).toFixed(2) : '0.00' }} subiti
              </div>
            </v-card>

            <v-card variant="flat" border rounded="lg" class="pa-4">
              <div class="text-subtitle-2 text-medium-emphasis">Clean sheet</div>
              <div class="text-h4 font-weight-bold mt-3">{{ cleanSheets }}</div>
              <div class="text-caption text-medium-emphasis mt-1">Partite senza gol subiti</div>
            </v-card>

            <v-card variant="flat" border rounded="lg" class="pa-4">
              <div class="text-subtitle-2 text-medium-emphasis">Casa vs trasferta</div>
              <div class="d-flex justify-space-between mt-3">
                <div>
                  <div class="text-caption text-medium-emphasis">Casa</div>
                  <div class="font-weight-bold">{{ pointsFrom(homeMatches) }} pt · {{ countOutcome(homeMatches, 'V') }} V</div>
                </div>
                <v-divider vertical class="mx-3" />
                <div>
                  <div class="text-caption text-medium-emphasis">Trasferta</div>
                  <div class="font-weight-bold">{{ pointsFrom(awayMatches) }} pt · {{ countOutcome(awayMatches, 'V') }} V</div>
                </div>
              </div>
            </v-card>
          </div>

          <v-row>
            <v-col cols="12" lg="7">
              <v-card variant="flat" border rounded="lg" class="pa-4 h-100">
                <h2 class="text-h6 mb-4">Andamento punti e gol</h2>
                <div class="chart-container">
                  <Line v-if="scoredMatches.length" :data="lineChartData" :options="lineChartOptions" />
                  <div v-else class="d-flex align-center justify-center h-100 text-medium-emphasis">
                    Nessuna partita conclusa disponibile.
                  </div>
                </div>
              </v-card>
            </v-col>
            <v-col cols="12" lg="5">
              <v-card variant="flat" border rounded="lg" class="pa-4 h-100">
                <h2 class="text-h6 mb-4">Confronto casa e trasferta</h2>
                <div class="chart-container">
                  <Bar v-if="scoredMatches.length" :data="barChartData" :options="barChartOptions" />
                  <div v-else class="d-flex align-center justify-center h-100 text-medium-emphasis">
                    Nessuna partita conclusa disponibile.
                  </div>
                </div>
              </v-card>
            </v-col>
          </v-row>
        </v-window-item>

        <v-window-item value="calendar">
          <section class="mb-8">
            <h2 class="text-h5 mb-4">Prossime partite</h2>
            <v-alert v-if="!upcomingMatches.length" type="info" variant="tonal">
              Non ci sono partite in programma.
            </v-alert>
            <v-row v-else>
              <v-col v-for="match in upcomingMatches" :key="match.id" cols="12" md="6">
                <v-card variant="flat" border rounded="lg" class="pa-4 h-100">
                  <div class="d-flex align-center justify-space-between mb-4">
                    <div class="d-flex align-center ga-2 text-body-2">
                      <v-avatar v-if="match.competition.emblem" size="24" rounded="0">
                        <v-img :src="match.competition.emblem" :alt="match.competition.name" />
                      </v-avatar>
                      <span>{{ match.competition.name }}</span>
                    </div>
                    <span class="text-caption text-medium-emphasis">{{ formatDateTime(match.utcDate) }}</span>
                  </div>
                  <div class="d-flex align-center justify-space-between ga-3">
                    <div class="d-flex align-center ga-2">
                      <v-avatar size="28" rounded="0"><v-img :src="match.homeTeam.crest" /></v-avatar>
                      <span class="font-weight-medium">{{ match.homeTeam.shortName }}</span>
                    </div>
                    <span class="text-caption text-medium-emphasis">vs</span>
                    <div class="d-flex align-center ga-2 text-right">
                      <span class="font-weight-medium">{{ match.awayTeam.shortName }}</span>
                      <v-avatar size="28" rounded="0"><v-img :src="match.awayTeam.crest" /></v-avatar>
                    </div>
                  </div>
                </v-card>
              </v-col>
            </v-row>
          </section>

          <section>
            <h2 class="text-h5 mb-4">Risultati stagione</h2>
            <v-alert v-if="!resultsInReverse.length" type="info" variant="tonal">
              Non ci sono risultati conclusi disponibili.
            </v-alert>
            <v-card v-else variant="flat" border rounded="lg" class="overflow-hidden">
              <v-table>
                <thead>
                  <tr>
                    <th>Data</th>
                    <th>Competizione</th>
                    <th>Partita</th>
                    <th class="text-center">Risultato</th>
                    <th class="text-center">Esito</th>
                  </tr>
                </thead>
                <tbody>
                  <tr v-for="match in resultsInReverse" :key="match.id">
                    <td>{{ formatDate(match.utcDate) }}</td>
                    <td>
                      <div class="d-flex align-center ga-2">
                        <v-avatar v-if="match.competition.emblem" size="22" rounded="0">
                          <v-img :src="match.competition.emblem" :alt="match.competition.name" />
                        </v-avatar>
                        {{ match.competition.name }}
                      </div>
                    </td>
                    <td>{{ match.homeTeam.shortName }} - {{ match.awayTeam.shortName }}</td>
                    <td class="text-center font-weight-bold">
                      {{ match.score.fullTime.home ?? '—' }} - {{ match.score.fullTime.away ?? '—' }}
                    </td>
                    <td class="text-center">
                      <v-chip :color="getOutcomeColor(getOutcome(match))" size="small" variant="tonal">
                        {{ getOutcome(match) ?? '—' }}
                      </v-chip>
                    </td>
                  </tr>
                </tbody>
              </v-table>
            </v-card>
          </section>
        </v-window-item>

        <v-window-item value="squad">
          <div class="d-flex flex-wrap ga-4 mb-4">
            <v-text-field
              v-model="playerSearch"
              label="Cerca giocatore"
              prepend-inner-icon="mdi-magnify"
              variant="outlined"
              density="comfortable"
              hide-details
              clearable
              class="filter-field"
            />
            <v-select
              v-model="selectedRole"
              :items="[{ title: 'Tutti i reparti', value: 'all' }, ...playerRoles.map((role) => ({ title: role, value: role }))]"
              label="Reparto"
              variant="plain"
              density="comfortable"
              hide-details
              class="filter-field"
            />
          </div>

          <v-card variant="flat" border rounded="lg" class="overflow-hidden">
            <v-table hover density="comfortable">
  <thead>
    <tr>
      <th class="text-left" style="width: 35%;">Giocatore</th>
      <th class="text-left" style="width: 25%;">Ruolo</th>
      <th class="text-left" style="width: 25%;">Nazionalità</th>
      <th class="text-center" style="width: 15%;">Età</th>
    </tr>
  </thead>
  <tbody>
    <tr v-for="player in filteredPlayers" :key="player.id">
      <td class="text-left font-weight-medium">{{ player.name }}</td>
      <td class="text-left">
        <v-chip :color="roleColor(getPlayerRole(player.position))" size="small" variant="tonal">
          {{ getPlayerRole(player.position) || 'Non specificato' }}
        </v-chip>
      </td>
      <td class="text-left">{{ player.nationality || '—' }}</td>
      <td class="text-center">{{ getAge(player.dateOfBirth) }}</td>
    </tr>
    <tr v-if="!filteredPlayers.length">
      <td colspan="4" class="text-center text-medium-emphasis py-8">
        {{ team.squad?.length ? 'Nessun giocatore corrisponde ai filtri.' : 'Rosa non disponibile.' }}
      </td>
    </tr>
  </tbody>
</v-table>
          </v-card>
        </v-window-item>
      </v-window>
    </template>

    <v-snackbar
      v-model="snackbar"
      :color="snackbarColor"
      :class="['feedback-snackbar', `feedback-snackbar--${snackbarColor}`]"
      timeout="4000"
    >
      {{ snackbarMessage }}
      <template #actions>
        <v-btn v-if="snackbarLogin" variant="text" @click="vaiAlLogin">Accedi</v-btn>
      </template>
    </v-snackbar>
  </v-container>
</template>

<style scoped>
.team-page {
  max-width: 1200px;
}

.kpi-grid {
  display: grid;
  grid-template-columns: repeat(4, minmax(0, 1fr));
  gap: 16px;
}

.chart-container {
  height: 320px;
}

.filter-field {
  max-width: 320px;
}

@media (max-width: 960px) {
  .kpi-grid {
    grid-template-columns: repeat(2, minmax(0, 1fr));
  }
}

@media (max-width: 600px) {
  .kpi-grid {
    grid-template-columns: 1fr;
  }

  .filter-field {
    max-width: none;
    width: 100%;
  }
}
</style>
