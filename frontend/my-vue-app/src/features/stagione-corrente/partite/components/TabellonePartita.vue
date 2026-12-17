<script setup lang="ts">
import { computed } from 'vue'
import type { ApiFootballEvent, ApiFootballMatch } from '../../../../shared/types/ApiFootball'

const props = defineProps<{
  match: ApiFootballMatch
}>()

interface Marcatore {
  nome: string
  minuto: number
  extra?: number | null
  detail: string
}

const STATI_IN_CORSO = new Set(['1H', 'HT', '2H', 'ET', 'P', 'BT'])
const STATI_FINITI = new Set(['FT', 'AET', 'PEN'])

const infoStato = computed(() => {
  const { short, elapsed } = props.match.fixture.status

  if (short === 'HT') {
    return { testo: 'INTERVALLO', colore: 'warning' }
  }
  if (STATI_IN_CORSO.has(short)) {
    return { testo: elapsed != null ? `LIVE • ${elapsed}'` : 'LIVE', colore: 'success' }
  }
  if (STATI_FINITI.has(short)) {
    return { testo: 'FINALE', colore: 'grey-darken-1' }
  }
  if (short === 'PST') {
    return { testo: 'RINVIATA', colore: 'error' }
  }
  if (short === 'CANC' || short === 'ABD') {
    return { testo: 'ANNULLATA', colore: 'error' }
  }

  const data = new Date(props.match.fixture.date)
  return {
    testo: data.toLocaleTimeString('it-IT', { hour: '2-digit', minute: '2-digit' }),
    colore: 'primary'
  }
})

const dataFormattata = computed(() => {
  const data = new Date(props.match.fixture.date)
  return data.toLocaleDateString('it-IT', {
    day: '2-digit',
    month: '2-digit',
    year: 'numeric'
  })
})

const estraiMarcatori = (teamId: number): Marcatore[] => {
  const eventi = props.match.events ?? []

  return eventi
    .filter(
      (ev: ApiFootballEvent) =>
        ev.type === 'Goal' &&
        ev.detail !== 'Missed Penalty' &&
        ev.team.id === teamId &&
        Boolean(ev.player?.name)
    )
    .sort(
      (a, b) =>
        a.time.elapsed - b.time.elapsed || (a.time.extra ?? 0) - (b.time.extra ?? 0)
    )
    .map((ev) => ({
      nome: ev.player!.name!,
      minuto: ev.time.elapsed,
      extra: ev.time.extra,
      detail: ev.detail
    }))
}

const marcatoriCasa = computed<Marcatore[]>(() =>
  estraiMarcatori(props.match.teams.home.id)
)

const marcatoriTrasferta = computed<Marcatore[]>(() =>
  estraiMarcatori(props.match.teams.away.id)
)

const formattaMinuto = (m: Marcatore): string => {
  const base = m.extra ? `${m.minuto}+${m.extra}'` : `${m.minuto}'`
  if (m.detail === 'Penalty') return `${base} (rig.)`
  if (m.detail === 'Own Goal') return `${base} (aut.)`
  return base
}

const haParzialePrimoTempo = computed(
  () =>
    props.match.score?.halftime?.home !== null &&
    props.match.score?.halftime?.home !== undefined &&
    props.match.score?.halftime?.away !== null &&
    props.match.score?.halftime?.away !== undefined
)
</script>

<template>
  <!-- HERO TABELLONE PARTITA -->
  <v-card variant="flat" border rounded="lg" class="pa-6 mb-6">
    <!-- Intestazione Lega & Turno -->
    <div class="d-flex align-center justify-center ga-2 flex-wrap mb-4 text-center">
      <v-avatar v-if="match.league.logo" size="22" rounded="0" class="bg-transparent">
        <v-img :src="match.league.logo" :alt="match.league.name" />
      </v-avatar>
      <span class="text-overline text-medium-emphasis">
        {{ match.league.name }} • {{ match.league.round }} • {{ dataFormattata }}
      </span>
    </div>

    <v-row align="center" justify="center" class="text-center">
      <!-- Squadra Casa -->
      <v-col cols="4">
        <v-avatar size="68" rounded="0" class="mb-2 bg-transparent">
          <v-img v-if="match.teams.home.logo" :src="match.teams.home.logo" :alt="match.teams.home.name">
            <template #error>
              <v-icon icon="mdi-shield-outline" size="48" color="grey" />
            </template>
          </v-img>
          <v-icon v-else icon="mdi-shield-outline" size="48" color="grey" />
        </v-avatar>
        <h2 class="text-h6 font-weight-bold">{{ match.teams.home.name }}</h2>
      </v-col>

      <!-- Risultato & Stato -->
      <v-col cols="4">
        <div class="text-h3 font-weight-bold">
          {{ match.goals.home ?? '-' }} : {{ match.goals.away ?? '-' }}
        </div>

        <v-chip
          size="x-small"
          :color="infoStato.colore"
          :variant="STATI_IN_CORSO.has(match.fixture.status.short) ? 'flat' : 'tonal'"
          class="mt-2 font-weight-bold"
        >
          {{ infoStato.testo }}
        </v-chip>

        <div v-if="haParzialePrimoTempo" class="text-caption text-medium-emphasis mt-2">
          1° Tempo: {{ match.score.halftime.home }} - {{ match.score.halftime.away }}
        </div>
      </v-col>

      <!-- Squadra Trasferta -->
      <v-col cols="4">
        <v-avatar size="68" rounded="0" class="mb-2 bg-transparent">
          <v-img v-if="match.teams.away.logo" :src="match.teams.away.logo" :alt="match.teams.away.name">
            <template #error>
              <v-icon icon="mdi-shield-outline" size="48" color="grey" />
            </template>
          </v-img>
          <v-icon v-else icon="mdi-shield-outline" size="48" color="grey" />
        </v-avatar>
        <h2 class="text-h6 font-weight-bold">{{ match.teams.away.name }}</h2>
      </v-col>
    </v-row>

    <!-- Marcatori sotto le rispettive squadre -->
    <v-row
      v-if="marcatoriCasa.length > 0 || marcatoriTrasferta.length > 0"
      align="start"
      justify="center"
      class="text-center mt-0"
    >
      <v-col cols="4" class="pt-1 pb-0">
        <div
          v-for="(m, idx) in marcatoriCasa"
          :key="`home-${m.minuto}-${m.extra ?? 0}-${m.nome}-${idx}`"
          class="d-flex align-center justify-center ga-1 text-caption text-medium-emphasis mb-1"
        >
          <v-icon
            icon="mdi-soccer"
            size="13"
            :color="m.detail === 'Own Goal' ? 'error' : 'success'"
          />
          <span class="font-weight-medium text-high-emphasis">{{ m.nome }}</span>
          <span>{{ formattaMinuto(m) }}</span>
        </div>
      </v-col>

      <v-col cols="4" class="pa-0" />

      <v-col cols="4" class="pt-1 pb-0">
        <div
          v-for="(m, idx) in marcatoriTrasferta"
          :key="`away-${m.minuto}-${m.extra ?? 0}-${m.nome}-${idx}`"
          class="d-flex align-center justify-center ga-1 text-caption text-medium-emphasis mb-1"
        >
          <v-icon
            icon="mdi-soccer"
            size="13"
            :color="m.detail === 'Own Goal' ? 'error' : 'success'"
          />
          <span class="font-weight-medium text-high-emphasis">{{ m.nome }}</span>
          <span>{{ formattaMinuto(m) }}</span>
        </div>
      </v-col>
    </v-row>

    <!-- Stadio e Arbitro -->
    <div
      v-if="match.fixture.venue?.name || match.fixture.referee"
      class="d-flex justify-center align-center flex-wrap ga-4 mt-5 pt-4 border-t text-caption text-medium-emphasis"
    >
      <div v-if="match.fixture.venue?.name" class="d-flex align-center">
        <v-icon icon="mdi-stadium-variant" size="16" class="mr-1" />
        <span>
          {{ match.fixture.venue.name }}<template v-if="match.fixture.venue.city">, {{ match.fixture.venue.city }}</template>
        </span>
      </div>

      <div v-if="match.fixture.referee" class="d-flex align-center">
        <v-icon icon="mdi-whistle-outline" size="16" class="mr-1" />
        <span>Arbitro: {{ match.fixture.referee }}</span>
      </div>
    </div>
  </v-card>
</template>