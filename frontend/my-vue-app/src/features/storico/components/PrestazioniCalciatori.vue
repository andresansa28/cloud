<script setup lang="ts">
import axios from 'axios'
import { computed, ref, watch } from 'vue'
import { Radar } from 'vue-chartjs'
import {
  Chart as ChartJS,
  RadialLinearScale,
  PointElement,
  LineElement,
  Filler,
  Tooltip,
  Legend
} from 'chart.js'
import type { ApiFootballPlayerResponse } from '../../../shared/types/ApiFootball'

ChartJS.register(RadialLinearScale, PointElement, LineElement, Filler, Tooltip, Legend)

const props = defineProps<{
  leagueId: number
  season: number
  teamId: number
}>()

const calciatori = ref<ApiFootballPlayerResponse[]>([])
const caricamento = ref(true)
const errore = ref<string | null>(null)

const filtroNome = ref('')
const filtroRuolo = ref<string | null>(null)
const colonnaSorted = ref('appearences')
const sortAscending = ref(false)

const dialogGiocatore = ref(false)
const giocatoreSelezionato = ref<ApiFootballPlayerResponse | null>(null)

const RUOLI = [
  { title: 'Tutti', value: null },
  { title: 'Attaccanti', value: 'Attacker' },
  { title: 'Centrocampisti', value: 'Midfielder' },
  { title: 'Difensori', value: 'Defender' },
  { title: 'Portieri', value: 'Goalkeeper' }
]

async function caricaTuttiICalciatori() {
  caricamento.value = true
  errore.value = null
  calciatori.value = []

  try {
    const primaRisposta = await axios.get('http://localhost:8080/api/apifootball/players', {
      params: {
        league: props.leagueId,
        season: props.season,
        team: props.teamId,
        page: 1
      }
    })

    let tutti: ApiFootballPlayerResponse[] = primaRisposta.data.response ?? []
    const pagineTotali: number = primaRisposta.data.paging?.total ?? 1

    if (pagineTotali > 1) {
      const richiesteRimanenti = []
      for (let p = 2; p <= pagineTotali; p++) {
        richiesteRimanenti.push(
          axios.get('http://localhost:8080/api/apifootball/players', {
            params: {
              league: props.leagueId,
              season: props.season,
              team: props.teamId,
              page: p
            }
          })
        )
      }

      const altreRisposte = await Promise.all(richiesteRimanenti)
      for (const res of altreRisposte) {
        tutti = [...tutti, ...(res.data.response ?? [])]
      }
    }

    const unici = new Map<number, ApiFootballPlayerResponse>()
    for (const item of tutti) {
      unici.set(item.player.id, item)
    }

    calciatori.value = Array.from(unici.values())
  } catch (err) {
    errore.value = 'Impossibile caricare i dati dei calciatori.'
    console.error('Errore calciatori:', err)
  } finally {
    caricamento.value = false
  }
}

watch(
  () => [props.leagueId, props.season, props.teamId],
  () => {
    caricaTuttiICalciatori()
  },
  { immediate: true }
)

// Estrae la prima statistica del calciatore (relativa al campionato/stagione richiesto)
const getStat = (giocatore: ApiFootballPlayerResponse) =>
  giocatore.statistics[0] ?? null

// Filtraggio e ordinamento
const calciatoriFiltrati = computed(() => {
  const lista = calciatori.value.filter(g => {
    const stat = getStat(g)
    if (!stat) return false

    const nomeMatch = !filtroNome.value ||
      g.player.name.toLowerCase().includes(filtroNome.value.toLowerCase())

    const ruoloMatch = !filtroRuolo.value ||
      stat.games.position === filtroRuolo.value

    return nomeMatch && ruoloMatch
  })

  lista.sort((a, b) => {
    const statA = getStat(a)
    const statB = getStat(b)
    if (!statA || !statB) return 0

    let valA = 0, valB = 0
    switch (colonnaSorted.value) {
      case 'appearences': valA = statA.games.appearences ?? 0; valB = statB.games.appearences ?? 0; break
      case 'minutes': valA = statA.games.minutes ?? 0; valB = statB.games.minutes ?? 0; break
      case 'rating': valA = parseFloat(statA.games.rating ?? '0'); valB = parseFloat(statB.games.rating ?? '0'); break
      case 'goals': valA = statA.goals.total ?? 0; valB = statB.goals.total ?? 0; break
      case 'assists': valA = statA.goals.assists ?? 0; valB = statB.goals.assists ?? 0; break
      case 'shots': valA = statA.shots.total ?? 0; valB = statB.shots.total ?? 0; break
      case 'keyPasses': valA = statA.passes.key ?? 0; valB = statB.passes.key ?? 0; break
      case 'tackles': valA = statA.tackles.total ?? 0; valB = statB.tackles.total ?? 0; break
      default: valA = statA.games.appearences ?? 0; valB = statB.games.appearences ?? 0
    }

    return sortAscending.value ? valA - valB : valB - valA
  })

  return lista
})

function ordinaPer(colonna: string) {
  if (colonnaSorted.value === colonna) {
    sortAscending.value = !sortAscending.value
  } else {
    colonnaSorted.value = colonna
    sortAscending.value = false
  }
}

function getIconaSort(colonna: string) {
  if (colonnaSorted.value !== colonna) return ''
  return sortAscending.value ? 'mdi-arrow-up' : 'mdi-arrow-down'
}

function apriDettaglio(giocatore: ApiFootballPlayerResponse) {
  giocatoreSelezionato.value = giocatore
  dialogGiocatore.value = true
}

const getRuoloLabel = (position: string | null) => {
  switch (position) {
    case 'Attacker': return { label: 'ATT', color: 'red-darken-1' }
    case 'Midfielder': return { label: 'CEN', color: 'green-darken-1' }
    case 'Defender': return { label: 'DIF', color: 'blue-darken-1' }
    case 'Goalkeeper': return { label: 'POR', color: 'amber-darken-2' }
    default: return { label: position ?? '-', color: 'grey' }
  }
}

const normalizza = (valore: number, maxRealistico: number): number =>
  Math.min(100, Math.max(0, Math.round((valore / maxRealistico) * 100)))

const normalizzaVoto = (ratingStr: string | null): number => {
  const voto = parseFloat(ratingStr ?? '0')
  if (!voto || voto <= 5.5) return 0
  return Math.min(100, Math.round(((voto - 5.5) / (8.5 - 5.5)) * 100))
}

// 1. Array reattivo con i valori reali esatti da mostrare nel tooltip
const valoriRealiRadar = computed<string[]>(() => {
  if (!giocatoreSelezionato.value) return []
  const stat = getStat(giocatoreSelezionato.value)
  if (!stat) return []

  return [
    `${stat.goals.total ?? 0}`,
    `${stat.goals.assists ?? 0}`,
    `${stat.shots.on ?? 0}`,
    `${stat.passes.key ?? 0}`,
    `${stat.tackles.total ?? 0}`,
    stat.games.rating ? parseFloat(stat.games.rating).toFixed(2) : 'N/D'
  ]
})

// 2. Dati normalizzati (0-100) per disegnare la forma del radar
const radarGiocatore = computed(() => {
  if (!giocatoreSelezionato.value) return null
  const stat = getStat(giocatoreSelezionato.value)
  if (!stat) return null

  return {
    labels: ['Gol', 'Assist', 'Tiri in porta', 'Pass. chiave', 'Contrasti', 'Voto Medio'],
    datasets: [{
      label: giocatoreSelezionato.value.player.name,
      data: [
        normalizza(stat.goals.total ?? 0, 30),
        normalizza(stat.goals.assists ?? 0, 15),
        normalizza(stat.shots.on ?? 0, 50),
        normalizza(stat.passes.key ?? 0, 70),
        normalizza(stat.tackles.total ?? 0, 60),
        normalizzaVoto(stat.games.rating)
      ],
      backgroundColor: 'rgba(33, 150, 243, 0.25)',
      borderColor: 'rgb(33, 150, 243)',
      borderWidth: 2,
      pointBackgroundColor: 'rgb(33, 150, 243)',
      pointRadius: 4,
      pointHoverRadius: 6
    }]
  }
})

// 3. Opzioni con tooltip che legge direttamente da valoriRealiRadar
const radarOptions = {
  responsive: true,
  maintainAspectRatio: true,
  scales: {
    r: {
      min: 0,
      max: 100,
      ticks: {
        display: false,
        stepSize: 25
      },
      grid: {
        color: 'rgba(255, 255, 255, 0.15)'
      },
      angleLines: {
        color: 'rgba(255, 255, 255, 0.15)'
      },
      pointLabels: {
        color: '#E0E0E0',
        font: {
          size: 12,
          weight: 'bold' as const
        }
      }
    }
  },
  plugins: {
    legend: { display: false },
    tooltip: {
      callbacks: {
        label: (ctx: any) => {
          const reale = valoriRealiRadar.value[ctx.dataIndex] ?? ctx.raw
          return ` ${ctx.label}: ${reale}`
        }
      }
    }
  }
}
</script>

<template>
  <!-- Caricamento -->
  <div v-if="caricamento" class="d-flex flex-column align-center justify-center my-10">
    <v-progress-circular indeterminate color="primary" size="48" width="4" />
    <span class="text-body-2 text-medium-emphasis mt-3">Caricamento rosa completa...</span>
  </div>

  <!-- Errore -->
  <v-alert v-else-if="errore" type="error" variant="tonal" border="start" class="my-4">
    {{ errore }}
  </v-alert>

  <div v-else>
    <!-- Filtri -->
    <v-row class="mb-4">
      <v-col cols="12" sm="6">
        <v-text-field
          v-model="filtroNome"
          label="Cerca giocatore..."
          prepend-inner-icon="mdi-magnify"
          variant="outlined"
          density="comfortable"
          clearable
          hide-details
        />
      </v-col>
      <v-col cols="12" sm="6">
        <v-select
          v-model="filtroRuolo"
          :items="RUOLI"
          label="Filtra per ruolo"
          variant="outlined"
          density="comfortable"
          hide-details
        />
      </v-col>
    </v-row>

    <!-- Info risultati -->
    <div class="d-flex align-center justify-space-between mb-3">
      <span class="text-body-2 text-medium-emphasis">
        {{ calciatoriFiltrati.length }} calciatori trovati
      </span>
    </div>

    <!-- Tabella Calciatori -->
    <v-card variant="flat" border rounded="lg" class="mb-4 overflow-hidden">
      <div style="overflow-x: auto;">
        <v-table hover density="comfortable">
          <thead>
            <tr class="bg-grey-lighten-4">
              <th class="text-left font-weight-bold" style="min-width: 200px;">Giocatore</th>
              <th class="text-center font-weight-bold">Ruolo</th>
              <th
                class="text-center font-weight-bold sortable-header"
                @click="ordinaPer('appearences')"
                title="Presenze"
              >
                PR <v-icon v-if="getIconaSort('appearences')" :icon="getIconaSort('appearences')" size="14" />
              </th>
              <th
                class="text-center font-weight-bold sortable-header"
                @click="ordinaPer('minutes')"
                title="Minuti"
              >
                MIN <v-icon v-if="getIconaSort('minutes')" :icon="getIconaSort('minutes')" size="14" />
              </th>
              <th
                class="text-center font-weight-bold sortable-header"
                @click="ordinaPer('rating')"
                title="Voto Medio"
              >
                VOTO <v-icon v-if="getIconaSort('rating')" :icon="getIconaSort('rating')" size="14" />
              </th>
              <th
                class="text-center font-weight-bold sortable-header"
                @click="ordinaPer('goals')"
                title="Gol"
              >
                GOL <v-icon v-if="getIconaSort('goals')" :icon="getIconaSort('goals')" size="14" />
              </th>
              <th
                class="text-center font-weight-bold sortable-header"
                @click="ordinaPer('assists')"
                title="Assist"
              >
                ASS <v-icon v-if="getIconaSort('assists')" :icon="getIconaSort('assists')" size="14" />
              </th>
              <th
                class="text-center font-weight-bold d-none d-md-table-cell sortable-header"
                @click="ordinaPer('shots')"
                title="Tiri"
              >
                TIR <v-icon v-if="getIconaSort('shots')" :icon="getIconaSort('shots')" size="14" />
              </th>
              <th
                class="text-center font-weight-bold d-none d-md-table-cell sortable-header"
                @click="ordinaPer('keyPasses')"
                title="Passaggi Chiave"
              >
                PK <v-icon v-if="getIconaSort('keyPasses')" :icon="getIconaSort('keyPasses')" size="14" />
              </th>
              <th
                class="text-center font-weight-bold d-none d-lg-table-cell sortable-header"
                @click="ordinaPer('tackles')"
                title="Contrasti"
              >
                CON <v-icon v-if="getIconaSort('tackles')" :icon="getIconaSort('tackles')" size="14" />
              </th>
              <th class="text-center font-weight-bold d-none d-lg-table-cell" title="Cartellini Gialli">🟨</th>
              <th class="text-center font-weight-bold d-none d-lg-table-cell" title="Cartellini Rossi">🟥</th>
            </tr>
          </thead>
          <tbody>
            <tr
              v-for="g in calciatoriFiltrati"
              :key="g.player.id"
              @click="apriDettaglio(g)"
              style="cursor: pointer;"
            >
              <td>
                <div class="d-flex align-center py-2">
                  <v-avatar size="34" class="mr-3">
                    <v-img v-if="g.player.photo" :src="g.player.photo" :alt="g.player.name">
                      <template #error>
                        <v-icon icon="mdi-account-circle" size="34" color="grey" />
                      </template>
                    </v-img>
                    <v-icon v-else icon="mdi-account-circle" size="34" color="grey" />
                  </v-avatar>
                  <span class="font-weight-medium text-body-2">{{ g.player.name }}</span>
                </div>
              </td>
              <td class="text-center">
                <v-chip
                  size="x-small"
                  :color="getRuoloLabel(getStat(g)?.games.position ?? null).color"
                  variant="tonal"
                  class="font-weight-bold"
                >
                  {{ getRuoloLabel(getStat(g)?.games.position ?? null).label }}
                </v-chip>
              </td>
              <td class="text-center">{{ getStat(g)?.games.appearences ?? 0 }}</td>
              <td class="text-center">{{ getStat(g)?.games.minutes ?? 0 }}</td>
              <td class="text-center">
                <v-chip size="x-small" color="amber-darken-2" variant="tonal" class="font-weight-bold">
                  {{ getStat(g)?.games.rating ? parseFloat(getStat(g)!.games.rating!).toFixed(1) : '-' }}
                </v-chip>
              </td>
              <td class="text-center font-weight-bold">{{ getStat(g)?.goals.total ?? 0 }}</td>
              <td class="text-center">{{ getStat(g)?.goals.assists ?? 0 }}</td>
              <td class="text-center d-none d-md-table-cell">{{ getStat(g)?.shots.total ?? 0 }}</td>
              <td class="text-center d-none d-md-table-cell">{{ getStat(g)?.passes.key ?? 0 }}</td>
              <td class="text-center d-none d-lg-table-cell">{{ getStat(g)?.tackles.total ?? 0 }}</td>
              <td class="text-center d-none d-lg-table-cell">{{ getStat(g)?.cards.yellow ?? 0 }}</td>
              <td class="text-center d-none d-lg-table-cell">{{ getStat(g)?.cards.red ?? 0 }}</td>
            </tr>
          </tbody>
        </v-table>
      </div>
    </v-card>

    <!-- Dialog Dettaglio Giocatore -->
    <v-dialog v-model="dialogGiocatore" max-width="600">
      <v-card v-if="giocatoreSelezionato" rounded="lg" class="pa-6">
        <div class="d-flex justify-space-between align-start mb-4">
          <div class="d-flex align-center ga-4">
            <v-avatar size="72">
              <v-img
                v-if="giocatoreSelezionato.player.photo"
                :src="giocatoreSelezionato.player.photo"
                :alt="giocatoreSelezionato.player.name"
              />
              <v-icon v-else icon="mdi-account-circle" size="72" color="grey" />
            </v-avatar>
            <div>
              <h2 class="text-h5 font-weight-bold">{{ giocatoreSelezionato.player.name }}</h2>
              <div class="text-body-2 text-medium-emphasis">
                <span v-if="giocatoreSelezionato.player.nationality">
                  {{ giocatoreSelezionato.player.nationality }}
                </span>
                <span v-if="giocatoreSelezionato.player.age"> • {{ giocatoreSelezionato.player.age }} anni</span>
              </div>
              <v-chip
                v-if="getStat(giocatoreSelezionato)?.games.position"
                size="small"
                :color="getRuoloLabel(getStat(giocatoreSelezionato)?.games.position ?? null).color"
                variant="tonal"
                class="mt-1 font-weight-bold"
              >
                {{ getStat(giocatoreSelezionato)?.games.position }}
              </v-chip>
            </div>
          </div>
          <v-btn icon="mdi-close" variant="text" @click="dialogGiocatore = false" />
        </div>

        <!-- Statistiche rapide -->
        <v-row class="text-center mb-4" v-if="getStat(giocatoreSelezionato)">
          <v-col cols="4">
            <div class="text-h5 font-weight-bold text-primary">
              {{ getStat(giocatoreSelezionato)?.games.appearences ?? 0 }}
            </div>
            <div class="text-caption text-medium-emphasis">Presenze</div>
          </v-col>
          <v-col cols="4">
            <div class="text-h5 font-weight-bold text-success">
              {{ getStat(giocatoreSelezionato)?.goals.total ?? 0 }}
            </div>
            <div class="text-caption text-medium-emphasis">Gol</div>
          </v-col>
          <v-col cols="4">
            <div class="text-h5 font-weight-bold text-secondary">
              {{ getStat(giocatoreSelezionato)?.goals.assists ?? 0 }}
            </div>
            <div class="text-caption text-medium-emphasis">Assist</div>
          </v-col>
        </v-row>

        <!-- Grafico Radar -->
        <div v-if="radarGiocatore" style="max-width: 400px; margin: 0 auto;">
          <Radar :data="radarGiocatore" :options="radarOptions" />
        </div>
      </v-card>
    </v-dialog>
  </div>
</template>

<style scoped>
.sortable-header {
  cursor: pointer;
  user-select: none;
}
.sortable-header:hover {
  color: rgb(var(--v-theme-primary));
}
</style>