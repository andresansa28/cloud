<script setup lang="ts">
import axios from 'axios'
import { computed, onMounted, ref } from 'vue'
import type { ApiFootballLeague, ApiFootballMatch } from '../../../shared/types/ApiFootball'

interface GruppoCompetizione {
  league: ApiFootballLeague
  partite: ApiFootballMatch[]
}

interface GiornoOption {
  label: string
  value: string
}

const TOP_LEAGUES = new Set([2, 3, 848, 135, 136, 137, 39, 40, 140, 78, 61, 71])

const MAPPA_CLASSIFICHE: Record<number, string> = {
  2: 'CL',
  39: 'PL',
  40: 'ELC',
  61: 'FL1',
  71: 'BSA',
  78: 'BL1',
  88: 'DED',
  94: 'PPL',
  135: 'SA',
  140: 'PD'
}

const STATI_IN_CORSO = new Set(['1H', 'HT', '2H', 'ET', 'P', 'BT'])
const STATI_FINITI = new Set(['FT', 'AET', 'PEN'])
const STATI_NON_INIZIATI = new Set(['NS', 'TBD'])

const toLocalISODate = (d: Date): string => {
  const anno = d.getFullYear()
  const mese = String(d.getMonth() + 1).padStart(2, '0')
  const giorno = String(d.getDate()).padStart(2, '0')
  return `${anno}-${mese}-${giorno}`
}

const partite = ref<ApiFootballMatch[]>([])
const errore = ref<string | null>(null)
const caricamento = ref<boolean>(true)
const giorni = ref<GiornoOption[]>([])
const giornoPerQueryParita = ref<string>(toLocalISODate(new Date()))

function inizializzaGiorni() {
  const opzioni: Intl.DateTimeFormatOptions = {
    day: '2-digit',
    month: '2-digit'
  }

  const nomiGiorni: Record<number, string> = {
    [-1]: 'Ieri',
    [0]: 'Oggi',
    [1]: 'Domani'
  }

  const oggi = new Date()
  giorni.value = []

  for (let i = -1; i <= 1; i++) {
    const corrente = new Date(oggi)
    corrente.setDate(oggi.getDate() + i)
    const dataFormattata = corrente.toLocaleDateString('it-IT', opzioni)

    giorni.value.push({
      label: `${nomiGiorni[i]} (${dataFormattata})`, // Es: "Oggi (26/11)"
      value: toLocalISODate(corrente)
    })
  }
}

async function caricaPartitePerData(valore: string) {
  giornoPerQueryParita.value = valore
  caricamento.value = true
  errore.value = null

  try {
    const response = await axios.get('http://localhost:8080/api/apifootball/matches', {
      params: { date: giornoPerQueryParita.value }
    })
    const lista: ApiFootballMatch[] = response.data.response ?? []
    partite.value = lista.filter((item) => TOP_LEAGUES.has(item.league.id))
    console.log(partite.value)
  } catch (err) {
    errore.value = 'Impossibile recuperare le partite al momento. Riprova più tardi.'
    console.error('Errore Axios:', err)
  } finally {
    caricamento.value = false
  }
}

onMounted(async () => {
  inizializzaGiorni()
  await caricaPartitePerData(giornoPerQueryParita.value)
})

// Raggruppa automaticamente le partite filtrate per ID campionato
const partitePerCompetizione = computed<GruppoCompetizione[]>(() => {
  const mappa = new Map<number, GruppoCompetizione>()

  for (const partita of partite.value) {
    const leagueId = partita.league.id

    if (!mappa.has(leagueId)) {
      mappa.set(leagueId, {
        league: partita.league,
        partite: []
      })
    }

    mappa.get(leagueId)!.partite.push(partita)
  }

  return Array.from(mappa.values())
})

// --- FUNZIONI DI UTILITÀ PER LA GRAFICA ---

const isInCorso = (statusShort: string) => STATI_IN_CORSO.has(statusShort)
const isFinita = (statusShort: string) => STATI_FINITI.has(statusShort)

const formattaOra = (isoDate: string) => {
  const data = new Date(isoDate)
  return data.toLocaleTimeString('it-IT', { hour: '2-digit', minute: '2-digit' })
}

const getInfoStato = (partita: ApiFootballMatch) => {
  const { short, elapsed } = partita.fixture.status

  if (short === 'HT') {
    return { testo: 'INT', colore: 'warning' }
  }
  if (STATI_IN_CORSO.has(short)) {
    return { testo: elapsed != null ? `${elapsed}'` : 'LIVE', colore: 'success' }
  }
  if (STATI_FINITI.has(short)) {
    return { testo: 'FINALE', colore: 'grey-darken-1' }
  }
  if (STATI_NON_INIZIATI.has(short)) {
    return { testo: formattaOra(partita.fixture.date), colore: 'primary' }
  }
  if (short === 'PST') {
    return { testo: 'RINVIATA', colore: 'error' }
  }
  if (short === 'CANC' || short === 'ABD') {
    return { testo: 'ANNULLATA', colore: 'error' }
  }
  return { testo: short || formattaOra(partita.fixture.date), colore: 'grey' }
}

const getRigheSquadre = (partita: ApiFootballMatch) => [
  {
    team: partita.teams.home,
    goals: partita.goals.home,
    opponentWinner: partita.teams.away.winner
  },
  {
    team: partita.teams.away,
    goals: partita.goals.away,
    opponentWinner: partita.teams.home.winner
  }
]
</script>

<template>
  <v-container class="py-6">
    <!-- Intestazione Dashboard -->
    <div class="d-flex align-center justify-space-between mb-6">
      <div>
        <p class="text-body-2 text-medium-emphasis">
          Risultati in tempo reale e incontri in programma
        </p>
      </div>
      <v-chip v-if="!caricamento && !errore" color="primary" variant="tonal">
        {{ partite.length }} partite
      </v-chip>
    </div>

    <v-chip-group v-model="giornoPerQueryParita" column mandatory class="my-2 d-flex justify-center">
      <v-chip
        v-for="g in giorni"
        :key="g.value"
        :value="g.value"
        @click="caricaPartitePerData(g.value)"
        rounded="lg"
        variant="tonal"
        class="mx-1"
        :color="giornoPerQueryParita === g.value ? 'primary' : undefined"
      >
        {{ g.label }}
      </v-chip>
    </v-chip-group>

    <!-- STATO 1: Caricamento -->
    <div v-if="caricamento" class="d-flex flex-column align-center justify-center my-16">
      <v-progress-circular indeterminate color="primary" size="56" width="5" />
      <span class="text-body-1 text-medium-emphasis mt-4">Caricamento partite in corso...</span>
    </div>

    <!-- STATO 2: Errore -->
    <v-alert v-else-if="errore" type="error" variant="tonal" border="start" class="my-6">
      {{ errore }}
    </v-alert>

    <!-- STATO 3: Lista vuota dopo caricamento -->
    <v-alert v-else-if="partite.length === 0" type="info" variant="tonal" class="my-6">
      Nessuna partita in programma per la data selezionata.
    </v-alert>

    <!-- STATO 4: Dati pronti raggruppati per Competizione -->
    <div v-else>
      <div v-for="gruppo in partitePerCompetizione" :key="gruppo.league.id" class="mb-10">
        <!-- Header del Campionato (cliccabile solo se mappato su football-data.org) -->
        <router-link
          v-if="MAPPA_CLASSIFICHE[gruppo.league.id]"
          :to="`/competizione/${MAPPA_CLASSIFICHE[gruppo.league.id]}`"
          class="d-flex align-center justify-space-between mb-3 pb-2 border-b text-decoration-none text-high-emphasis"
        >
          <div class="d-flex align-center">
            <v-avatar size="80" rounded="0" class="mr-4 bg-transparent">
              <v-img
                v-if="gruppo.league.logo"
                :src="gruppo.league.logo"
                :alt="gruppo.league.name"
                contain
              >
                <template #error>
                  <v-icon icon="mdi-trophy-outline" size="40" color="grey" />
                </template>
              </v-img>
              <v-icon v-else icon="mdi-trophy-outline" size="40" color="grey" />
            </v-avatar>

            <div>
              <div class="text-overline text-medium-emphasis" style="line-height: 1.1;">
                {{ gruppo.league.country }}
              </div>
              <h2 class="text-h6 font-weight-bold">
                {{ gruppo.league.name }}
              </h2>
            </div>
          </div>

          <v-chip
            size="small"
            color="primary"
            variant="tonal"
            prepend-icon="mdi-trophy-outline"
            append-icon="mdi-chevron-right"
            class="font-weight-medium"
          >
            Classifica
          </v-chip>
        </router-link>

        <div
          v-else
          class="d-flex align-center mb-3 pb-2 border-b text-high-emphasis"
        >
          <v-avatar size="80" rounded="0" class="mr-4 bg-transparent">
            <v-img
              v-if="gruppo.league.logo"
              :src="gruppo.league.logo"
              :alt="gruppo.league.name"
              contain
            >
              <template #error>
                <v-icon icon="mdi-trophy-outline" size="40" color="grey" />
              </template>
            </v-img>
            <v-icon v-else icon="mdi-trophy-outline" size="40" color="grey" />
          </v-avatar>

          <div>
            <div class="text-overline text-medium-emphasis" style="line-height: 1.1;">
              {{ gruppo.league.country }}
            </div>
            <h2 class="text-h6 font-weight-bold">
              {{ gruppo.league.name }}
            </h2>
          </div>
        </div>

        <!-- Griglia delle Card Partita -->
        <v-row>
          <v-col v-for="partita in gruppo.partite" :key="partita.fixture.id" cols="12" md="6" lg="4">
            <v-card
              :to="`/dettaglioPartita/${partita.fixture.id}`"
              hover
              elevation="1"
              border
              rounded="lg"
              class="pa-4 h-100 d-flex flex-column justify-space-between transition-swing"
              :class="{ 'border-success': isInCorso(partita.fixture.status.short) }"
            >
              <!-- Riga Superiore: Turno e Badge Stato/Orario -->
              <div class="d-flex justify-space-between align-center mb-3">
                <span class="text-caption text-medium-emphasis text-truncate pr-2">
                  {{ partita.league.round }}
                </span>

                <v-chip
                  size="x-small"
                  :color="getInfoStato(partita).colore"
                  :variant="isInCorso(partita.fixture.status.short) ? 'flat' : 'tonal'"
                  class="font-weight-bold flex-shrink-0"
                >
                  <v-icon
                    v-if="isInCorso(partita.fixture.status.short)"
                    icon="mdi-circle"
                    size="8"
                    start
                    class="mr-1"
                  />
                  {{ getInfoStato(partita).testo }}
                </v-chip>
              </div>

              <!-- Corpo Card: Squadra Casa & Squadra Trasferta -->
              <div>
                <div
                  v-for="(riga, idx) in getRigheSquadre(partita)"
                  :key="riga.team.id"
                  class="d-flex align-center justify-space-between"
                  :class="{ 'mb-2': idx === 0 }"
                >
                  <div class="d-flex align-center text-truncate pr-2">
                    <v-avatar size="26" rounded="0" class="mr-3 bg-transparent">
                      <v-img :src="riga.team.logo" :alt="riga.team.name">
                        <template #error>
                          <v-icon icon="mdi-shield-outline" size="22" color="grey" />
                        </template>
                      </v-img>
                    </v-avatar>
                    <span
                      class="text-body-1 text-truncate"
                      :class="{
                        'font-weight-bold': riga.team.winner === true,
                        'text-medium-emphasis': isFinita(partita.fixture.status.short) && riga.opponentWinner === true
                      }"
                    >
                      {{ riga.team.name }}
                    </span>
                  </div>

                  <span
                    class="text-h6 font-weight-bold ml-2"
                    :class="{ 'text-success': isInCorso(partita.fixture.status.short) }"
                  >
                    {{ (isInCorso(partita.fixture.status.short) || isFinita(partita.fixture.status.short)) ? (riga.goals ?? 0) : '-' }}
                  </span>
                </div>
              </div>
            </v-card>
          </v-col>
        </v-row>
      </div>
    </div>
  </v-container>
</template>
