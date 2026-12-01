<script setup lang="ts">
import { computed, ref } from 'vue'
import { Bar } from 'vue-chartjs'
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
import type { FootballDataScorer } from '../../../../shared/types/FootballData'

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
  marcatori: FootballDataScorer[]
  caricamento: boolean
  errore: string | null
}>()

const modalita = ref<'goals' | 'assists' | 'contributions'>('goals')

const classifica = computed(() => {
  const rows = props.marcatori.filter((row) =>
    modalita.value === 'assists' ? (row.assists ?? 0) > 0 : true
  )

  return rows.sort((a, b) => {
    if (modalita.value === 'goals') {
      return b.goals - a.goals || a.playedMatches - b.playedMatches
    }
    if (modalita.value === 'assists') {
      return (b.assists ?? 0) - (a.assists ?? 0) || a.playedMatches - b.playedMatches
    }
    return (
      b.goals + (b.assists ?? 0) - (a.goals + (a.assists ?? 0)) ||
      a.playedMatches - b.playedMatches
    )
  })
})

const miglioriDieci = computed(() => classifica.value.slice(0, 10))

const datiGrafico = computed<ChartData<'bar'>>(() => ({
  labels: miglioriDieci.value.map((row) => row.player.name),
  datasets:
    modalita.value === 'contributions'
      ? [
          {
            label: 'Gol',
            data: miglioriDieci.value.map((row) => row.goals),
            backgroundColor: 'rgba(76, 175, 80, 0.8)'
          },
          {
            label: 'Assist',
            data: miglioriDieci.value.map((row) => row.assists ?? 0),
            backgroundColor: 'rgba(33, 150, 243, 0.8)'
          }
        ]
      : [
          {
            label: modalita.value === 'assists' ? 'Assist' : 'Gol',
            data: miglioriDieci.value.map((row) =>
              modalita.value === 'assists' ? row.assists ?? 0 : row.goals
            ),
            backgroundColor: 'rgba(33, 150, 243, 0.8)'
          }
        ]
}))

const opzioniGrafico: ChartOptions<'bar'> = {
  indexAxis: 'y',
  responsive: true,
  maintainAspectRatio: false,
  scales: {
    x: { beginAtZero: true, stacked: true, ticks: { precision: 0 } },
    y: { stacked: true }
  },
  plugins: {
    legend: { position: 'bottom' },
    title: { display: true, text: 'Top 10 giocatori' }
  }
}
</script>

<template>
  <div>
    <v-btn-toggle
      v-model="modalita"
      color="primary"
      mandatory
      divided
      class="mb-5 flex-wrap"
      aria-label="Modalità classifica marcatori"
    >
      <v-btn value="goals">Marcatori (Gol)</v-btn>
      <v-btn value="assists">Assist-man (Assist)</v-btn>
      <v-btn value="contributions">Contributi Gol (G + A)</v-btn>
    </v-btn-toggle>

    <v-alert v-if="errore" type="error" variant="tonal" border="start" class="mb-4">
      {{ errore }}
    </v-alert>
    <div v-if="caricamento" class="d-flex justify-center py-10">
      <v-progress-circular indeterminate color="primary" />
    </div>
    <v-alert v-else-if="!marcatori.length && !errore" type="info" variant="tonal" class="mb-4">
      Non sono disponibili marcatori per questa competizione.
    </v-alert>
    <template v-else>
      <v-card variant="flat" border rounded="lg" class="pa-4 mb-6">
        <div style="height: 380px">
          <Bar :data="datiGrafico" :options="opzioniGrafico" />
        </div>
      </v-card>

      <v-card variant="flat" border rounded="lg" class="overflow-x-auto">
        <v-table hover density="comfortable">
          <thead>
            <tr>
              <th class="text-left">#</th>
              <th class="text-left">Giocatore</th>
              <th class="text-left" style="min-width: 170px;">Squadra</th>
              <th class="text-center">Presenze</th>
              <th class="text-center">Gol</th>
              <th class="text-center">Assist</th>
              <th class="text-center">Rigori</th>
              <th class="text-center">Media gol/partita</th>
            </tr>
          </thead>
          <tbody>
            <tr v-for="(row, index) in classifica" :key="row.player.id">
              <td>{{ index + 1 }}</td>
              <td>
                <div class="font-weight-medium">{{ row.player.name }}</div>
                <div class="text-caption text-medium-emphasis">
                  {{ row.player.nationality || 'Nazionalità non disponibile' }}
                </div>
              </td>
              <td>
                <div class="d-flex align-center ga-3">
                  <v-avatar size="24" rounded="0" class="bg-transparent flex-shrink-0">
                    <v-img :src="row.team.crest" :alt="row.team.shortName" contain>
                      <template #error>
                        <v-icon icon="mdi-shield-outline" size="20" color="grey" />
                      </template>
                    </v-img>
                  </v-avatar>
                  <span class="text-no-wrap">{{ row.team.shortName }}</span>
                </div>
              </td>
              <td class="text-center">{{ row.playedMatches }}</td>
              <td class="text-center font-weight-bold">{{ row.goals }}</td>
              <td class="text-center">{{ row.assists ?? 0 }}</td>
              <td class="text-center">{{ row.penalties ?? 0 }}</td>
              <td class="text-center">
                {{ (row.playedMatches > 0 ? row.goals / row.playedMatches : 0).toFixed(2) }}
              </td>
            </tr>
          </tbody>
        </v-table>
      </v-card>
    </template>
  </div>
</template>
