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
import type { PrestazioneCalciatoreDto } from '../../../shared/types/BackendDto'

ChartJS.register(RadialLinearScale, PointElement, LineElement, Filler, Tooltip, Legend)

const props = defineProps<{
  leagueId: number
  season: number
  teamId: number
}>()

const calciatori = ref<PrestazioneCalciatoreDto[]>([])
const caricamento = ref(true)
const errore = ref<string | null>(null)

const filtroNome = ref('')
const filtroRuolo = ref<string | null>(null)
const colonnaSorted = ref('presenze')
const sortAscending = ref(false)

const dialogGiocatore = ref(false)
const giocatoreSelezionato = ref<PrestazioneCalciatoreDto | null>(null)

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
    const response = await axios.get<PrestazioneCalciatoreDto[]>(
      'http://localhost:8080/api/storico/calciatori',
      {
        params: {
          league: props.leagueId,
          season: props.season,
          team: props.teamId
        }
      }
    )

    calciatori.value = response.data ?? []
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

// Filtraggio e ordinamento
const calciatoriFiltrati = computed(() => {
  const lista = calciatori.value.filter(g => {
    const nomeMatch = !filtroNome.value ||
      g.nome.toLowerCase().includes(filtroNome.value.toLowerCase())

    const ruoloMatch = !filtroRuolo.value ||
      g.posizione === filtroRuolo.value

    return nomeMatch && ruoloMatch
  })

  lista.sort((a, b) => {
    let valA = 0, valB = 0
    switch (colonnaSorted.value) {
      case 'presenze': valA = a.presenze ?? 0; valB = b.presenze ?? 0; break
      case 'minuti': valA = a.minuti ?? 0; valB = b.minuti ?? 0; break
      case 'voto': valA = a.voto ?? 0; valB = b.voto ?? 0; break
      case 'gol': valA = a.gol ?? 0; valB = b.gol ?? 0; break
      case 'assist': valA = a.assist ?? 0; valB = b.assist ?? 0; break
      case 'tiri': valA = a.tiriTotali ?? 0; valB = b.tiriTotali ?? 0; break
      case 'passaggiChiave': valA = a.passaggiChiave ?? 0; valB = b.passaggiChiave ?? 0; break
      case 'contrasti': valA = a.contrasti ?? 0; valB = b.contrasti ?? 0; break
      default: valA = a.presenze ?? 0; valB = b.presenze ?? 0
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

function apriDettaglio(giocatore: PrestazioneCalciatoreDto) {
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

const normalizzaVoto = (voto: number | null): number => {
  if (!voto || voto <= 5.5) return 0
  return Math.min(100, Math.round(((voto - 5.5) / (8.5 - 5.5)) * 100))
}

// 1. Array reattivo con i valori reali esatti da mostrare nel tooltip
const valoriRealiRadar = computed<string[]>(() => {
  const g = giocatoreSelezionato.value
  if (!g) return []

  return [
    `${g.gol ?? 0}`,
    `${g.assist ?? 0}`,
    `${g.tiriInPorta ?? 0}`,
    `${g.passaggiChiave ?? 0}`,
    `${g.contrasti ?? 0}`,
    g.voto ? g.voto.toFixed(2) : 'N/D'
  ]
})

// 2. Dati normalizzati (0-100) per disegnare la forma del radar
const radarGiocatore = computed(() => {
  const g = giocatoreSelezionato.value
  if (!g) return null

  return {
    labels: ['Gol', 'Assist', 'Tiri in porta', 'Pass. chiave', 'Contrasti', 'Voto Medio'],
    datasets: [{
      label: g.nome,
      data: [
        normalizza(g.gol ?? 0, 30),
        normalizza(g.assist ?? 0, 15),
        normalizza(g.tiriInPorta ?? 0, 50),
        normalizza(g.passaggiChiave ?? 0, 70),
        normalizza(g.contrasti ?? 0, 60),
        normalizzaVoto(g.voto)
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
                @click="ordinaPer('presenze')"
                title="Presenze"
              >
                PR <v-icon v-if="getIconaSort('presenze')" :icon="getIconaSort('presenze')" size="14" />
              </th>
              <th
                class="text-center font-weight-bold sortable-header"
                @click="ordinaPer('minuti')"
                title="Minuti"
              >
                MIN <v-icon v-if="getIconaSort('minuti')" :icon="getIconaSort('minuti')" size="14" />
              </th>
              <th
                class="text-center font-weight-bold sortable-header"
                @click="ordinaPer('voto')"
                title="Voto Medio"
              >
                VOTO <v-icon v-if="getIconaSort('voto')" :icon="getIconaSort('voto')" size="14" />
              </th>
              <th
                class="text-center font-weight-bold sortable-header"
                @click="ordinaPer('gol')"
                title="Gol"
              >
                GOL <v-icon v-if="getIconaSort('gol')" :icon="getIconaSort('gol')" size="14" />
              </th>
              <th
                class="text-center font-weight-bold sortable-header"
                @click="ordinaPer('assist')"
                title="Assist"
              >
                ASS <v-icon v-if="getIconaSort('assist')" :icon="getIconaSort('assist')" size="14" />
              </th>
              <th
                class="text-center font-weight-bold d-none d-md-table-cell sortable-header"
                @click="ordinaPer('tiri')"
                title="Tiri"
              >
                TIR <v-icon v-if="getIconaSort('tiri')" :icon="getIconaSort('tiri')" size="14" />
              </th>
              <th
                class="text-center font-weight-bold d-none d-md-table-cell sortable-header"
                @click="ordinaPer('passaggiChiave')"
                title="Passaggi Chiave"
              >
                PK <v-icon v-if="getIconaSort('passaggiChiave')" :icon="getIconaSort('passaggiChiave')" size="14" />
              </th>
              <th
                class="text-center font-weight-bold d-none d-lg-table-cell sortable-header"
                @click="ordinaPer('contrasti')"
                title="Contrasti"
              >
                CON <v-icon v-if="getIconaSort('contrasti')" :icon="getIconaSort('contrasti')" size="14" />
              </th>
              <th class="text-center font-weight-bold d-none d-lg-table-cell" title="Cartellini Gialli">🟨</th>
              <th class="text-center font-weight-bold d-none d-lg-table-cell" title="Cartellini Rossi">🟥</th>
            </tr>
          </thead>
          <tbody>
            <tr
              v-for="g in calciatoriFiltrati"
              :key="g.calciatoreId"
              @click="apriDettaglio(g)"
              style="cursor: pointer;"
            >
              <td>
                <div class="d-flex align-center py-2">
                  <v-avatar size="34" class="mr-3">
                    <v-img v-if="g.photo" :src="g.photo" :alt="g.nome">
                      <template #error>
                        <v-icon icon="mdi-account-circle" size="34" color="grey" />
                      </template>
                    </v-img>
                    <v-icon v-else icon="mdi-account-circle" size="34" color="grey" />
                  </v-avatar>
                  <span class="font-weight-medium text-body-2">{{ g.nome }}</span>
                </div>
              </td>
              <td class="text-center">
                <v-chip
                  size="x-small"
                  :color="getRuoloLabel(g.posizione).color"
                  variant="tonal"
                  class="font-weight-bold"
                >
                  {{ getRuoloLabel(g.posizione).label }}
                </v-chip>
              </td>
              <td class="text-center">{{ g.presenze ?? 0 }}</td>
              <td class="text-center">{{ g.minuti ?? 0 }}</td>
              <td class="text-center">
                <v-chip size="x-small" color="amber-darken-2" variant="tonal" class="font-weight-bold">
                  {{ g.voto ? g.voto.toFixed(1) : '-' }}
                </v-chip>
              </td>
              <td class="text-center font-weight-bold">{{ g.gol ?? 0 }}</td>
              <td class="text-center">{{ g.assist ?? 0 }}</td>
              <td class="text-center d-none d-md-table-cell">{{ g.tiriTotali ?? 0 }}</td>
              <td class="text-center d-none d-md-table-cell">{{ g.passaggiChiave ?? 0 }}</td>
              <td class="text-center d-none d-lg-table-cell">{{ g.contrasti ?? 0 }}</td>
              <td class="text-center d-none d-lg-table-cell">{{ g.gialli ?? 0 }}</td>
              <td class="text-center d-none d-lg-table-cell">{{ g.rossi ?? 0 }}</td>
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
                v-if="giocatoreSelezionato.photo"
                :src="giocatoreSelezionato.photo"
                :alt="giocatoreSelezionato.nome"
              />
              <v-icon v-else icon="mdi-account-circle" size="72" color="grey" />
            </v-avatar>
            <div>
              <h2 class="text-h5 font-weight-bold">{{ giocatoreSelezionato.nome }}</h2>
              <div class="text-body-2 text-medium-emphasis">
                <span v-if="giocatoreSelezionato.nazionalita">
                  {{ giocatoreSelezionato.nazionalita }}
                </span>
                <span v-if="giocatoreSelezionato.eta"> • {{ giocatoreSelezionato.eta }} anni</span>
              </div>
              <v-chip
                v-if="giocatoreSelezionato.posizione"
                size="small"
                :color="getRuoloLabel(giocatoreSelezionato.posizione).color"
                variant="tonal"
                class="mt-1 font-weight-bold"
              >
                {{ giocatoreSelezionato.posizione }}
              </v-chip>
            </div>
          </div>
          <v-btn icon="mdi-close" variant="text" @click="dialogGiocatore = false" />
        </div>

        <!-- Statistiche rapide -->
        <v-row class="text-center mb-4">
          <v-col cols="4">
            <div class="text-h5 font-weight-bold text-primary">
              {{ giocatoreSelezionato.presenze ?? 0 }}
            </div>
            <div class="text-caption text-medium-emphasis">Presenze</div>
          </v-col>
          <v-col cols="4">
            <div class="text-h5 font-weight-bold text-success">
              {{ giocatoreSelezionato.gol ?? 0 }}
            </div>
            <div class="text-caption text-medium-emphasis">Gol</div>
          </v-col>
          <v-col cols="4">
            <div class="text-h5 font-weight-bold text-secondary">
              {{ giocatoreSelezionato.assist ?? 0 }}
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