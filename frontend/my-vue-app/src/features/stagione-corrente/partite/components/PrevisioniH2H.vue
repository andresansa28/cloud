<script setup lang="ts">
import axios from 'axios'
import { computed, onMounted, ref } from 'vue'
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
import type {
  ApiFootballComparison,
  ApiFootballMatch,
  ApiFootballPredictionResponse
} from '../../../../shared/types/ApiFootball'

ChartJS.register(RadialLinearScale, PointElement, LineElement, Filler, Tooltip, Legend)

const props = defineProps<{
  fixtureId: number
  homeTeamId: number
  awayTeamId: number
}>()

const previsione = ref<ApiFootballPredictionResponse | null>(null)
const scontriDiretti = ref<ApiFootballMatch[]>([])
const caricamento = ref(true)
const errorePrevisioni = ref<string | null>(null)
const erroreH2H = ref<string | null>(null)

onMounted(async () => {
  const [resPrev, resH2H] = await Promise.allSettled([
    axios.get(`http://localhost:8080/api/apifootball/predictions/${props.fixtureId}`),
    axios.get('http://localhost:8080/api/apifootball/headtohead', {
      params: { team1: props.homeTeamId, team2: props.awayTeamId }
    })
  ])

  if (resPrev.status === 'fulfilled') {
    previsione.value = resPrev.value.data.response?.[0] ?? null
  } else {
    errorePrevisioni.value = 'Impossibile caricare le previsioni algoritmiche.'
  }

  if (resH2H.status === 'fulfilled') {
    scontriDiretti.value = resH2H.value.data.response ?? []
    ordinaScontri(scontriDiretti.value);
  } else {
    erroreH2H.value = 'Impossibile caricare gli scontri diretti storici.'
  }

  caricamento.value = false
})

function ordinaScontri(scontriDiretti:ApiFootballMatch[]){
  scontriDiretti.sort((p1,p2) => new Date(p1.fixture.date).getTime() - new Date(p2.fixture.date).getTime());
}

const parsePercentuale = (val: string): number =>
  parseInt(val.replace('%', ''), 10) || 0

const percentuali = computed(() => {
  if (!previsione.value) return null
  const p = previsione.value.predictions.percent
  return {
    casa: parsePercentuale(p.home),
    pareggio: parsePercentuale(p.draw),
    trasferta: parsePercentuale(p.away)
  }
})

// Dati per il grafico Radar di confronto parametri
const radarData = computed(() => {
  if (!previsione.value) return null
  const comp = previsione.value.comparison
  const labels = ['Forma', 'Attacco', 'Difesa', 'Poisson', 'Scontri Diretti']
  const chiavi: (keyof ApiFootballComparison)[] = ['form', 'att', 'def', 'poisson_distribution', 'h2h']

  return {
    labels,
    datasets: [
      {
        label: 'Casa',
        data: chiavi.map(k => parsePercentuale(comp[k].home)),
        backgroundColor: 'rgba(33, 150, 243, 0.2)',
        borderColor: 'rgb(33, 150, 243)',
        pointBackgroundColor: 'rgb(33, 150, 243)'
      },
      {
        label: 'Trasferta',
        data: chiavi.map(k => parsePercentuale(comp[k].away)),
        backgroundColor: 'rgba(244, 67, 54, 0.2)',
        borderColor: 'rgb(244, 67, 54)',
        pointBackgroundColor: 'rgb(244, 67, 54)'
      }
    ]
  }
})

const radarOptions = {
  responsive: true,
  maintainAspectRatio: true,
  scales: {
    r: { beginAtZero: true, max: 100, ticks: { stepSize: 20 } }
  },
  plugins: {
    legend: { position: 'bottom' as const }
  }
}

const formattaDataH2H = (isoDate: string) =>
  new Date(isoDate).toLocaleDateString('it-IT', {
    day: '2-digit',
    month: '2-digit',
    year: 'numeric'
  })

const getBadgeVincitore = (match: ApiFootballMatch) => {
  if (match.teams.home.winner === true) return { testo: 'Casa', colore: 'primary' }
  if (match.teams.away.winner === true) return { testo: 'Ospite', colore: 'secondary' }
  return { testo: 'Pareggio', colore: 'grey' }
}
</script>

<template>
  <!-- Caricamento -->
  <div v-if="caricamento" class="d-flex flex-column align-center justify-center my-16">
    <v-progress-circular indeterminate color="primary" size="56" width="5" />
    <span class="text-body-1 text-medium-emphasis mt-4">Caricamento previsioni e scontri diretti...</span>
  </div>

  <div v-else>
    <!-- SEZIONE PREVISIONI ALGORITMICHE -->
    <v-alert v-if="errorePrevisioni" type="warning" variant="tonal" class="mb-6">
      {{ errorePrevisioni }}
    </v-alert>

    <template v-else-if="previsione">
      <!-- Card Consiglio -->
      <v-card variant="flat" border rounded="lg" class="pa-5 mb-6">
        <div class="text-overline text-primary font-weight-bold mb-3">
          Previsioni Algoritmiche
        </div>

        <v-alert
          v-if="previsione.predictions.advice"
          type="info"
          variant="tonal"
          density="compact"
          class="mb-4"
        >
          <span class="font-weight-bold">Consiglio:</span> {{ previsione.predictions.advice }}
        </v-alert>

        <div
          v-if="previsione.predictions.winner"
          class="d-flex align-center ga-2 mb-4"
        >
          <v-icon icon="mdi-trophy" color="amber-darken-2" />
          <span class="text-body-1">
            Vincitore stimato: <strong>{{ previsione.predictions.winner.name }}</strong>
          </span>
          <v-chip v-if="previsione.predictions.winner.comment" size="small" variant="tonal">
            {{ previsione.predictions.winner.comment }}
          </v-chip>
        </div>

        <!-- Barre Probabilità 1/X/2 -->
        <template v-if="percentuali">
          <div class="mb-3">
            <div class="d-flex justify-space-between mb-1">
              <span class="text-body-2 font-weight-medium">1 (Casa)</span>
              <span class="text-body-2 font-weight-bold text-primary">{{ percentuali.casa }}%</span>
            </div>
            <v-progress-linear :model-value="percentuali.casa" color="primary" height="10" rounded />
          </div>

          <div class="mb-3">
            <div class="d-flex justify-space-between mb-1">
              <span class="text-body-2 font-weight-medium">X (Pareggio)</span>
              <span class="text-body-2 font-weight-bold text-grey-darken-1">{{ percentuali.pareggio }}%</span>
            </div>
            <v-progress-linear :model-value="percentuali.pareggio" color="grey" height="10" rounded />
          </div>

          <div>
            <div class="d-flex justify-space-between mb-1">
              <span class="text-body-2 font-weight-medium">2 (Trasferta)</span>
              <span class="text-body-2 font-weight-bold text-secondary">{{ percentuali.trasferta }}%</span>
            </div>
            <v-progress-linear :model-value="percentuali.trasferta" color="secondary" height="10" rounded />
          </div>
        </template>
      </v-card>

      <!-- Grafico Radar Confronto Parametri -->
      <v-card v-if="radarData" variant="flat" border rounded="lg" class="pa-5 mb-6">
        <div class="text-overline text-primary font-weight-bold mb-3">
          Confronto Parametri
        </div>
        <div style="max-width: 500px; margin: 0 auto;">
          <Radar :data="radarData" :options="radarOptions" />
        </div>
      </v-card>
    </template>

    <!-- SEZIONE SCONTRI DIRETTI (H2H) -->
    <v-alert v-if="erroreH2H" type="warning" variant="tonal" class="mb-6">
      {{ erroreH2H }}
    </v-alert>

    <v-card v-else variant="flat" border rounded="lg" class="pa-5">
      <div class="d-flex align-center justify-space-between mb-4">
        <div class="text-overline text-primary font-weight-bold">
          Scontri Diretti Storici
        </div>
        <v-chip size="small" color="primary" variant="tonal">
          {{ scontriDiretti.length }} precedenti
        </v-chip>
      </div>

      <v-alert v-if="scontriDiretti.length === 0" type="info" variant="tonal">
        Nessun precedente trovato tra queste due squadre.
      </v-alert>

      <div v-else>
        <v-card
          v-for="partita in scontriDiretti"
          :key="partita.fixture.id"
          variant="flat"
          border
          rounded="lg"
          class="pa-3 mb-3"
        >
          <div class="d-flex align-center justify-space-between flex-wrap ga-2">
            <!-- Data e Competizione -->
            <div class="text-caption text-medium-emphasis" style="min-width: 120px;">
              {{ formattaDataH2H(partita.fixture.date) }}<br />
              {{ partita.league.name }}
            </div>

            <!-- Squadra Casa -->
            <div class="d-flex align-center ga-2 flex-grow-1 justify-end">
              <span
                class="text-body-2 text-truncate"
                :class="{ 'font-weight-bold': partita.teams.home.winner }"
              >
                {{ partita.teams.home.name }}
              </span>
              <v-avatar size="24" rounded="0" class="bg-transparent">
                <v-img :src="partita.teams.home.logo" :alt="partita.teams.home.name" />
              </v-avatar>
            </div>

            <!-- Risultato -->
            <div class="text-h6 font-weight-bold text-center" style="min-width: 60px;">
              {{ partita.goals.home ?? '-' }} - {{ partita.goals.away ?? '-' }}
            </div>

            <!-- Squadra Trasferta -->
            <div class="d-flex align-center ga-2 flex-grow-1">
              <v-avatar size="24" rounded="0" class="bg-transparent">
                <v-img :src="partita.teams.away.logo" :alt="partita.teams.away.name" />
              </v-avatar>
              <span
                class="text-body-2 text-truncate"
                :class="{ 'font-weight-bold': partita.teams.away.winner }"
              >
                {{ partita.teams.away.name }}
              </span>
            </div>

            <!-- Badge Vincitore -->
            <v-chip
              size="x-small"
              :color="getBadgeVincitore(partita).colore"
              variant="tonal"
              class="font-weight-bold"
              style="min-width: 70px;"
            >
              {{ getBadgeVincitore(partita).testo }}
            </v-chip>
          </div>
        </v-card>
      </div>
    </v-card>
  </div>
</template>
