<script setup lang="ts">
import axios from 'axios'
import { computed, onMounted, ref } from 'vue'
import { Bar } from 'vue-chartjs'
import {
  Chart as ChartJS,
  CategoryScale,
  LinearScale,
  BarElement,
  Title,
  Tooltip,
  Legend
} from 'chart.js'
import type { StatisticaSquadraDto } from '../../../shared/types/BackendDto'

ChartJS.register(CategoryScale, LinearScale, BarElement, Title, Tooltip, Legend)

const props = defineProps<{
  leagueId: number
  season: number
  teamId: number
}>()

const stats = ref<StatisticaSquadraDto | null>(null)
const caricamento = ref(true)
const errore = ref<string | null>(null)

onMounted(async () => {
  try {
    const response = await axios.get<StatisticaSquadraDto | null>(
      'http://localhost:8080/api/storico/squadre/statistiche',
      {
        params: { league: props.leagueId, season: props.season, team: props.teamId }
      }
    )
    stats.value = response.data || null
  } catch (err) {
    errore.value = 'Impossibile caricare le statistiche della squadra.'
    console.error('Errore statistiche squadra:', err)
  } finally {
    caricamento.value = false
  }
})

// Chip forma (W/D/L)
const chipForma = computed(() => {
  if (!stats.value?.forma) return []
  return stats.value.forma.split('').map(l => {
    switch (l) {
      case 'W': return { label: 'V', color: 'success' }
      case 'D': return { label: 'N', color: 'grey' }
      case 'L': return { label: 'P', color: 'error' }
      default: return { label: l, color: 'grey' }
    }
  })
})

// Dati per il grafico a barre: Gol fatti vs subiti per fascia oraria
const FASCE_MINUTI = ['0-15', '16-30', '31-45', '46-60', '61-75', '76-90']

const barData = computed(() => {
  if (!stats.value) return null

  return {
    labels: FASCE_MINUTI,
    datasets: [
      {
        label: 'Gol Fatti',
        data: stats.value.golFattiPerFascia,
        backgroundColor: 'rgba(33, 150, 243, 0.7)',
        borderColor: 'rgb(33, 150, 243)',
        borderWidth: 1
      },
      {
        label: 'Gol Subiti',
        data: stats.value.golSubitiPerFascia,
        backgroundColor: 'rgba(244, 67, 54, 0.7)',
        borderColor: 'rgb(244, 67, 54)',
        borderWidth: 1
      }
    ]
  }
})

const barOptions = {
  responsive: true,
  maintainAspectRatio: true,
  plugins: {
    legend: { position: 'bottom' as const },
    title: { display: true, text: 'Distribuzione Gol per Fascia Oraria (minuti)' }
  },
  scales: {
    y: { beginAtZero: true, ticks: { stepSize: 2 } }
  }
}
</script>

<template>
  <!-- Caricamento -->
  <div v-if="caricamento" class="d-flex flex-column align-center justify-center my-10">
    <v-progress-circular indeterminate color="primary" size="48" width="4" />
    <span class="text-body-2 text-medium-emphasis mt-3">Caricamento statistiche squadra...</span>
  </div>

  <!-- Errore -->
  <v-alert v-else-if="errore" type="error" variant="tonal" border="start" class="my-4">
    {{ errore }}
  </v-alert>

  <!-- Dati non disponibili -->
  <v-alert v-else-if="!stats" type="info" variant="tonal" class="my-4">
    Statistiche non disponibili per questa squadra nella stagione selezionata.
  </v-alert>

  <!-- Contenuto -->
  <div v-else>
    <!-- KPI Cards -->
    <v-row class="mb-6">
      <!-- Striscia di Forma -->
      <v-col cols="12">
        <v-card variant="flat" border rounded="lg" class="pa-4">
          <div class="text-overline text-medium-emphasis mb-2">Striscia di Forma</div>
          <div class="d-flex flex-wrap ga-1">
            <v-chip
              v-for="(chip, idx) in chipForma"
              :key="idx"
              size="small"
              :color="chip.color"
              variant="flat"
              class="font-weight-bold"
            >
              {{ chip.label }}
            </v-chip>
          </div>
        </v-card>
      </v-col>

      <!-- Partite Giocate -->
      <v-col cols="6" sm="3">
        <v-card variant="flat" border rounded="lg" class="pa-4 text-center">
          <div class="text-h4 font-weight-bold text-primary">{{ stats.giocateTotali }}</div>
          <div class="text-caption text-medium-emphasis">Partite Giocate</div>
          <div class="text-caption text-medium-emphasis">
            ({{ stats.giocateCasa }}C / {{ stats.giocateTrasferta }}T)
          </div>
        </v-card>
      </v-col>

      <!-- Vittorie -->
      <v-col cols="6" sm="3">
        <v-card variant="flat" border rounded="lg" class="pa-4 text-center">
          <div class="text-h4 font-weight-bold text-success">{{ stats.vittorieTotali }}</div>
          <div class="text-caption text-medium-emphasis">Vittorie</div>
          <div class="text-caption text-medium-emphasis">
            ({{ stats.vittorieCasa }}C / {{ stats.vittorieTrasferta }}T)
          </div>
        </v-card>
      </v-col>

      <!-- Pareggi -->
      <v-col cols="6" sm="3">
        <v-card variant="flat" border rounded="lg" class="pa-4 text-center">
          <div class="text-h4 font-weight-bold">{{ stats.pareggiTotali }}</div>
          <div class="text-caption text-medium-emphasis">Pareggi</div>
          <div class="text-caption text-medium-emphasis">
            ({{ stats.pareggiCasa }}C / {{ stats.pareggiTrasferta }}T)
          </div>
        </v-card>
      </v-col>

      <!-- Sconfitte -->
      <v-col cols="6" sm="3">
        <v-card variant="flat" border rounded="lg" class="pa-4 text-center">
          <div class="text-h4 font-weight-bold text-error">{{ stats.sconfitteTotali }}</div>
          <div class="text-caption text-medium-emphasis">Sconfitte</div>
          <div class="text-caption text-medium-emphasis">
            ({{ stats.sconfitteCasa }}C / {{ stats.sconfitteTrasferta }}T)
          </div>
        </v-card>
      </v-col>

      <!-- Clean Sheet -->
      <v-col cols="6" sm="3">
        <v-card variant="flat" border rounded="lg" class="pa-4 text-center">
          <div class="text-h4 font-weight-bold text-primary">{{ stats.cleanSheetTotali }}</div>
          <div class="text-caption text-medium-emphasis">Clean Sheet</div>
        </v-card>
      </v-col>

      <!-- Partite senza segnare -->
      <v-col cols="6" sm="3">
        <v-card variant="flat" border rounded="lg" class="pa-4 text-center">
          <div class="text-h4 font-weight-bold text-warning">{{ stats.senzaSegnareTotali }}</div>
          <div class="text-caption text-medium-emphasis">Senza segnare</div>
        </v-card>
      </v-col>

      <!-- Gol Fatti Totali -->
      <v-col cols="6" sm="3">
        <v-card variant="flat" border rounded="lg" class="pa-4 text-center">
          <div class="text-h4 font-weight-bold text-success">{{ stats.golFattiTotali }}</div>
          <div class="text-caption text-medium-emphasis">Gol Fatti</div>
          <div class="text-caption text-medium-emphasis">
            ({{ stats.golFattiCasa }}C / {{ stats.golFattiTrasferta }}T)
          </div>
        </v-card>
      </v-col>

      <!-- Gol Subiti Totali -->
      <v-col cols="6" sm="3">
        <v-card variant="flat" border rounded="lg" class="pa-4 text-center">
          <div class="text-h4 font-weight-bold text-error">{{ stats.golSubitiTotali }}</div>
          <div class="text-caption text-medium-emphasis">Gol Subiti</div>
          <div class="text-caption text-medium-emphasis">
            ({{ stats.golSubitiCasa }}C / {{ stats.golSubitiTrasferta }}T)
          </div>
        </v-card>
      </v-col>
    </v-row>

    <!-- Grafico a Barre: Gol per fasce di 15 minuti -->
    <v-card v-if="barData" variant="flat" border rounded="lg" class="pa-5 mb-6">
      <Bar :data="barData" :options="barOptions" />
    </v-card>

    <!-- Moduli Tattici Utilizzati -->
    <v-card v-if="stats.moduli.length > 0" variant="flat" border rounded="lg" class="pa-5">
      <div class="text-overline text-primary font-weight-bold mb-3">
        Moduli Tattici Utilizzati
      </div>
      <div class="d-flex flex-wrap ga-3">
        <v-chip
          v-for="m in stats.moduli"
          :key="m.modulo"
          color="primary"
          variant="tonal"
          size="default"
          class="font-weight-bold"
        >
          {{ m.modulo }}
          <template #append>
            <v-avatar size="22" color="primary" class="ml-2 text-caption font-weight-bold">
              {{ m.partiteGiocate }}
            </v-avatar>
          </template>
        </v-chip>
      </div>
    </v-card>
  </div>
</template>
