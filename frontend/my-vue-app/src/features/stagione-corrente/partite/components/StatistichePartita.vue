<script setup lang="ts">
import { computed } from 'vue'
import type { ApiFootballTeamStatistics } from '../../../../shared/types/ApiFootball'

const props = defineProps<{
  statistics: ApiFootballTeamStatistics[]
  homeTeamId: number
  awayTeamId: number
}>()

const VOCI_STATISTICHE = [
  { key: 'Ball Possession', label: 'Possesso Palla' },
  { key: 'Total Shots', label: 'Tiri Totali' },
  { key: 'Shots on Goal', label: 'Tiri in Porta' },
  { key: 'expected_goals', label: 'Expected Goals (xG)' },
  { key: 'Total passes', label: 'Passaggi Totali' },
  { key: 'Passes accurate', label: 'Passaggi Riusciti' },
  { key: 'Corner Kicks', label: "Calci d'Angolo" },
  { key: 'Fouls', label: 'Falli' },
  { key: 'Yellow Cards', label: 'Cartellini Gialli' }
] as const

const statsCasa = computed(
  () => props.statistics.find((s) => s.team.id === props.homeTeamId) ?? props.statistics[0]
)

const statsTrasferta = computed(
  () => props.statistics.find((s) => s.team.id === props.awayTeamId) ?? props.statistics[1]
)

const parseValoreNumerico = (val: string | number | null | undefined): number => {
  if (val === null || val === undefined) return 0
  const num = parseFloat(String(val).replace('%', ''))
  return Number.isFinite(num) ? num : 0
}

const formattaValore = (val: string | number | null | undefined): string => {
  if (val === null || val === undefined) return '0'
  return String(val)
}

const righeConfronto = computed(() => {
  if (!statsCasa.value || !statsTrasferta.value) return []

  const mappaCasa = new Map(statsCasa.value.statistics.map((item) => [item.type, item.value]))
  const mappaTrasferta = new Map(
    statsTrasferta.value.statistics.map((item) => [item.type, item.value])
  )

  return VOCI_STATISTICHE.map((voce) => {
    const rawHome = mappaCasa.get(voce.key)
    const rawAway = mappaTrasferta.get(voce.key)
    const numHome = parseValoreNumerico(rawHome)
    const numAway = parseValoreNumerico(rawAway)

    return {
      label: voce.label,
      displayHome: formattaValore(rawHome),
      displayAway: formattaValore(rawAway),
      percentualeHome: numHome + numAway > 0 ? (numHome / (numHome + numAway)) * 100 : 50
    }
  })
})
</script>

<template>
  <v-card
    v-if="statistics.length < 2 || !statsCasa || !statsTrasferta"
    variant="flat"
    border
    rounded="lg"
    class="pa-10 text-center"
  >
    <v-icon icon="mdi-chart-bar" size="56" color="grey-lighten-1" class="mb-3" />
    <h3 class="text-h6 font-weight-bold mb-1">
      Statistiche non disponibili
    </h3>
    <p class="text-body-2 text-medium-emphasis">
      I dati statistici dell'incontro saranno disponibili all'inizio o al termine della gara.
    </p>
  </v-card>

  <v-card v-else variant="flat" border rounded="lg" class="pa-6">
    <!-- Intestazione Squadre -->
    <div class="d-flex justify-space-between align-center pb-4 mb-6 border-b">
      <div class="d-flex align-center">
        <v-avatar size="28" rounded="0" class="mr-2 bg-transparent">
          <v-img :src="statsCasa.team.logo" :alt="statsCasa.team.name" />
        </v-avatar>
        <span class="text-subtitle-2 font-weight-bold text-primary">
          {{ statsCasa.team.name }}
        </span>
      </div>

      <span class="text-overline text-medium-emphasis">Statistiche Match</span>

      <div class="d-flex align-center">
        <span class="text-subtitle-2 font-weight-bold text-secondary">
          {{ statsTrasferta.team.name }}
        </span>
        <v-avatar size="28" rounded="0" class="ml-2 bg-transparent">
          <v-img :src="statsTrasferta.team.logo" :alt="statsTrasferta.team.name" />
        </v-avatar>
      </div>
    </div>

    <!-- Barre comparative -->
    <div v-for="voce in righeConfronto" :key="voce.label" class="mb-5">
      <div class="d-flex justify-space-between align-center mb-1">
        <span class="text-subtitle-2 font-weight-bold text-primary">
          {{ voce.displayHome }}
        </span>
        <span class="text-caption font-weight-medium text-medium-emphasis text-uppercase">
          {{ voce.label }}
        </span>
        <span class="text-subtitle-2 font-weight-bold text-secondary">
          {{ voce.displayAway }}
        </span>
      </div>

      <v-progress-linear
        :model-value="voce.percentualeHome"
        color="primary"
        bg-color="secondary"
        bg-opacity="0.35"
        height="8"
        rounded
      />
    </div>
  </v-card>
</template>
