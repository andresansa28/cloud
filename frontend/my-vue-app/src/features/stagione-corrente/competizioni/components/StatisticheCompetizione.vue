<script setup lang="ts">
import { computed } from 'vue'
import { Bar, Doughnut, Line } from 'vue-chartjs'
import {
  ArcElement,
  BarElement,
  CategoryScale,
  Chart as ChartJS,
  Filler,
  Legend,
  LinearScale,
  LineElement,
  PointElement,
  Title,
  Tooltip
} from 'chart.js'
import type { ChartData, ChartOptions } from 'chart.js'
import type { RigaClassifica } from '../../../../shared/types/RigaClassifica'
import type { FootballDataMatch } from '../../../../shared/types/FootballData'

ChartJS.register(
  CategoryScale,
  LinearScale,
  BarElement,
  PointElement,
  LineElement,
  ArcElement,
  Title,
  Tooltip,
  Legend,
  Filler
)

const props = defineProps<{
  classifica: RigaClassifica[]
  stagione: { currentMatchday: number; startDate: string; endDate: string } | null
  partite: FootballDataMatch[] | null
  errorePartite: string | null
}>()

const riepilogo = computed(() => {
  const sommaPartiteGiocate = props.classifica.reduce((acc, r) => acc + r.playedGames, 0)
  const totalePartite = props.partite?.length ?? Math.round(sommaPartiteGiocate / 2)
  const totaleGol =
    props.partite !== null
      ? props.partite.reduce(
          (acc, match) => acc + (match.score.fullTime.home ?? 0) + (match.score.fullTime.away ?? 0),
          0
        )
      : props.classifica.reduce((acc, r) => acc + r.goalsFor, 0)
  const mediaGolPartita = totalePartite > 0 ? (totaleGol / totalePartite).toFixed(2) : '0.00'

  return {
    totalePartite,
    totaleGol,
    mediaGolPartita
  }
})

const topAttacco = computed(() =>
  [...props.classifica].sort((a, b) => b.goalsFor - a.goalsFor).slice(0, 3)
)

const topDifesa = computed(() =>
  [...props.classifica]
    .filter((r) => r.playedGames > 0)
    .sort((a, b) => a.goalsAgainst - b.goalsAgainst)
    .slice(0, 3)
)

const topVittorie = computed(() =>
  [...props.classifica].sort((a, b) => b.won - a.won).slice(0, 3)
)

const topDifferenzaReti = computed(() =>
  [...props.classifica].sort((a, b) => b.goalDifference - a.goalDifference).slice(0, 3)
)

const esitiPartite = computed(() => {
  const esiti = { HOME_TEAM: 0, DRAW: 0, AWAY_TEAM: 0 }
  for (const match of props.partite ?? []) {
    if (match.score.winner === 'HOME_TEAM') esiti.HOME_TEAM += 1
    if (match.score.winner === 'DRAW') esiti.DRAW += 1
    if (match.score.winner === 'AWAY_TEAM') esiti.AWAY_TEAM += 1
  }
  return esiti
})

const datiEsiti = computed<ChartData<'doughnut'>>(() => ({
  labels: ['Vittorie Casa (1)', 'Pareggi (X)', 'Vittorie Trasferta (2)'],
  datasets: [
    {
      data: [
        esitiPartite.value.HOME_TEAM,
        esitiPartite.value.DRAW,
        esitiPartite.value.AWAY_TEAM
      ],
      backgroundColor: ['#4caf50', '#9e9e9e', '#2196f3']
    }
  ]
}))

const datiAttaccoDifesa = computed<ChartData<'bar'>>(() => ({
  labels: props.classifica.map((row) => row.team.shortName || row.team.name),
  datasets: [
    {
      label: 'Gol Fatti',
      data: props.classifica.map((row) => row.goalsFor),
      backgroundColor: 'rgba(76, 175, 80, 0.8)'
    },
    {
      label: 'Gol Subiti',
      data: props.classifica.map((row) => row.goalsAgainst),
      backgroundColor: 'rgba(244, 67, 54, 0.8)'
    }
  ]
}))

const golPerGiornata = computed(() => {
  const giornate = new Map<number, number>()
  for (const match of props.partite ?? []) {
    if (match.matchday === null) continue
    const gol = (match.score.fullTime.home ?? 0) + (match.score.fullTime.away ?? 0)
    giornate.set(match.matchday, (giornate.get(match.matchday) ?? 0) + gol)
  }
  return [...giornate.entries()].sort(([a], [b]) => a - b)
})

const datiGolPerGiornata = computed<ChartData<'line'>>(() => ({
  labels: golPerGiornata.value.map(([giornata]) => `Giornata ${giornata}`),
  datasets: [
    {
      label: 'Gol segnati',
      data: golPerGiornata.value.map(([, gol]) => gol),
      borderColor: 'rgb(33, 150, 243)',
      backgroundColor: 'rgba(33, 150, 243, 0.2)',
      fill: true,
      tension: 0.25
    }
  ]
}))

const opzioniDoughnut: ChartOptions<'doughnut'> = {
  responsive: true,
  maintainAspectRatio: false,
  plugins: { legend: { position: 'bottom' } }
}

const opzioniBarre: ChartOptions<'bar'> = {
  responsive: true,
  maintainAspectRatio: false,
  scales: { y: { beginAtZero: true } },
  plugins: { legend: { position: 'bottom' } }
}

const opzioniLinea: ChartOptions<'line'> = {
  responsive: true,
  maintainAspectRatio: false,
  scales: { y: { beginAtZero: true } },
  plugins: { legend: { position: 'bottom' } }
}
</script>

<template>
  <div>
    <!-- Panoramica Stagione -->
    <v-card variant="flat" border rounded="lg" class="pa-5 mb-6">
      <div class="d-flex align-center justify-space-between flex-wrap ga-2 mb-4">
        <div class="text-overline text-primary font-weight-bold">
          Panoramica Competizione
        </div>
        <div v-if="stagione" class="text-caption text-medium-emphasis">
          Stagione: {{ stagione.startDate }} → {{ stagione.endDate }}
        </div>
      </div>

      <v-row>
        <v-col cols="6" md="3">
          <v-card variant="tonal" color="primary" class="pa-4 h-100 text-center">
            <div class="text-h4 font-weight-bold">{{ riepilogo.totalePartite }}</div>
            <div class="text-caption">Partite giocate</div>
          </v-card>
        </v-col>
        <v-col cols="6" md="3">
          <v-card variant="tonal" color="success" class="pa-4 h-100 text-center">
            <div class="text-h4 font-weight-bold">{{ riepilogo.totaleGol }}</div>
            <div class="text-caption">{{ riepilogo.mediaGolPartita }} gol/match</div>
          </v-card>
        </v-col>
        <v-col cols="6" md="3">
          <v-card variant="tonal" color="success" class="pa-4 h-100 text-center">
            <div class="text-subtitle-1 font-weight-bold">
              {{ topAttacco[0]?.team.shortName || topAttacco[0]?.team.name || '—' }}
            </div>
            <div class="text-caption">Miglior attacco · {{ topAttacco[0]?.goalsFor ?? 0 }} gol</div>
          </v-card>
        </v-col>
        <v-col cols="6" md="3">
          <v-card variant="tonal" color="primary" class="pa-4 h-100 text-center">
            <div class="text-subtitle-1 font-weight-bold">
              {{ topDifesa[0]?.team.shortName || topDifesa[0]?.team.name || '—' }}
            </div>
            <div class="text-caption">Miglior difesa · {{ topDifesa[0]?.goalsAgainst ?? 0 }} subiti</div>
          </v-card>
        </v-col>
      </v-row>
    </v-card>

    <v-alert
      v-if="errorePartite"
      type="warning"
      variant="tonal"
      border="start"
      class="mb-6"
    >
      {{ errorePartite }}
    </v-alert>

    <v-row class="mb-2">
      <v-col cols="12" md="6">
        <v-card variant="flat" border rounded="lg" class="pa-4 h-100">
          <h3 class="text-subtitle-1 font-weight-bold mb-4">Distribuzione esiti 1 / X / 2</h3>
          <div style="height: 300px">
            <Doughnut :data="datiEsiti" :options="opzioniDoughnut" />
          </div>
        </v-card>
      </v-col>
      <v-col cols="12" md="6">
        <v-card variant="flat" border rounded="lg" class="pa-4 h-100">
          <h3 class="text-subtitle-1 font-weight-bold mb-4">Attacco vs difesa per squadra</h3>
          <div style="height: 300px">
            <Bar :data="datiAttaccoDifesa" :options="opzioniBarre" />
          </div>
        </v-card>
      </v-col>
      <v-col cols="12">
        <v-card variant="flat" border rounded="lg" class="pa-4">
          <h3 class="text-subtitle-1 font-weight-bold mb-4">Andamento gol per giornata</h3>
          <div style="height: 300px">
            <Line :data="datiGolPerGiornata" :options="opzioniLinea" />
          </div>
        </v-card>
      </v-col>
    </v-row>

    <!-- Classifiche di Rendimento (Top 3) -->
    <v-row>
      <!-- Miglior Attacco -->
      <v-col cols="12" md="6">
        <v-card variant="flat" border rounded="lg" class="pa-5 h-100">
          <div class="d-flex align-center mb-4">
            <v-icon icon="mdi-soccer" color="success" class="mr-2" />
            <h3 class="text-subtitle-1 font-weight-bold">Miglior Attacco (Gol Fatti)</h3>
          </div>

          <v-list density="compact" class="pa-0">
            <v-list-item v-for="(riga, idx) in topAttacco" :key="riga.team.id" class="px-1">
              <template #prepend>
                <span class="text-caption font-weight-bold text-medium-emphasis mr-3" style="width: 18px;">
                  {{ idx + 1 }}°
                </span>
                <v-avatar size="26" rounded="0" class="mr-3 bg-transparent">
                  <v-img :src="riga.team.crest" :alt="riga.team.name" />
                </v-avatar>
              </template>
              <v-list-item-title class="text-body-2 font-weight-medium">
                {{ riga.team.shortName || riga.team.name }}
              </v-list-item-title>
              <template #append>
                <v-chip size="small" color="success" variant="tonal" class="font-weight-bold">
                  {{ riga.goalsFor }} gol
                </v-chip>
              </template>
            </v-list-item>
          </v-list>
        </v-card>
      </v-col>

      <!-- Miglior Difesa -->
      <v-col cols="12" md="6">
        <v-card variant="flat" border rounded="lg" class="pa-5 h-100">
          <div class="d-flex align-center mb-4">
            <v-icon icon="mdi-shield-check-outline" color="primary" class="mr-2" />
            <h3 class="text-subtitle-1 font-weight-bold">Miglior Difesa (Meno Gol Subiti)</h3>
          </div>

          <v-list density="compact" class="pa-0">
            <v-list-item v-for="(riga, idx) in topDifesa" :key="riga.team.id" class="px-1">
              <template #prepend>
                <span class="text-caption font-weight-bold text-medium-emphasis mr-3" style="width: 18px;">
                  {{ idx + 1 }}°
                </span>
                <v-avatar size="26" rounded="0" class="mr-3 bg-transparent">
                  <v-img :src="riga.team.crest" :alt="riga.team.name" />
                </v-avatar>
              </template>
              <v-list-item-title class="text-body-2 font-weight-medium">
                {{ riga.team.shortName || riga.team.name }}
              </v-list-item-title>
              <template #append>
                <v-chip size="small" color="primary" variant="tonal" class="font-weight-bold">
                  {{ riga.goalsAgainst }} subiti
                </v-chip>
              </template>
            </v-list-item>
          </v-list>
        </v-card>
      </v-col>

      <!-- Più Vittorie -->
      <v-col cols="12" md="6">
        <v-card variant="flat" border rounded="lg" class="pa-5 h-100">
          <div class="d-flex align-center mb-4">
            <v-icon icon="mdi-trophy-award" color="amber-darken-2" class="mr-2" />
            <h3 class="text-subtitle-1 font-weight-bold">Più Vittorie</h3>
          </div>

          <v-list density="compact" class="pa-0">
            <v-list-item v-for="(riga, idx) in topVittorie" :key="riga.team.id" class="px-1">
              <template #prepend>
                <span class="text-caption font-weight-bold text-medium-emphasis mr-3" style="width: 18px;">
                  {{ idx + 1 }}°
                </span>
                <v-avatar size="26" rounded="0" class="mr-3 bg-transparent">
                  <v-img :src="riga.team.crest" :alt="riga.team.name" />
                </v-avatar>
              </template>
              <v-list-item-title class="text-body-2 font-weight-medium">
                {{ riga.team.shortName || riga.team.name }}
              </v-list-item-title>
              <template #append>
                <v-chip size="small" color="amber-darken-2" variant="tonal" class="font-weight-bold">
                  {{ riga.won }} V
                </v-chip>
              </template>
            </v-list-item>
          </v-list>
        </v-card>
      </v-col>

      <!-- Miglior Differenza Reti -->
      <v-col cols="12" md="6">
        <v-card variant="flat" border rounded="lg" class="pa-5 h-100">
          <div class="d-flex align-center mb-4">
            <v-icon icon="mdi-swap-vertical-bold" color="secondary" class="mr-2" />
            <h3 class="text-subtitle-1 font-weight-bold">Miglior Differenza Reti</h3>
          </div>

          <v-list density="compact" class="pa-0">
            <v-list-item v-for="(riga, idx) in topDifferenzaReti" :key="riga.team.id" class="px-1">
              <template #prepend>
                <span class="text-caption font-weight-bold text-medium-emphasis mr-3" style="width: 18px;">
                  {{ idx + 1 }}°
                </span>
                <v-avatar size="26" rounded="0" class="mr-3 bg-transparent">
                  <v-img :src="riga.team.crest" :alt="riga.team.name" />
                </v-avatar>
              </template>
              <v-list-item-title class="text-body-2 font-weight-medium">
                {{ riga.team.shortName || riga.team.name }}
              </v-list-item-title>
              <template #append>
                <v-chip size="small" color="secondary" variant="tonal" class="font-weight-bold">
                  {{ riga.goalDifference > 0 ? `+${riga.goalDifference}` : riga.goalDifference }}
                </v-chip>
              </template>
            </v-list-item>
          </v-list>
        </v-card>
      </v-col>
    </v-row>
  </div>
</template>
