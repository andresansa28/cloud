<script setup lang="ts">
import axios from 'axios'
import { onMounted, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import type { ApiFootballMatch } from '../types/ApiFootball'
import CronacaPartita from './dettaglioPartita/CronacaPartita.vue'
import FormazioniPartita from './dettaglioPartita/FormazioniPartita.vue'
import StatistichePartita from './dettaglioPartita/StatistichePartita.vue'
import PrevisioniH2H from './dettaglioPartita/PrevisioniH2H.vue'
import TabellonePartita from './dettaglioPartita/TabellonePartita.vue'

const route = useRoute()
const router = useRouter()

const tabAttivo = ref<string>('formazioni')
const match = ref<ApiFootballMatch | null>(null)
const caricamento = ref<boolean>(true)
const errore = ref<string | null>(null)

onMounted(async () => {
  const idPartita = route.params.id

  try {
    const response = await axios.get(`http://localhost:8080/api/apifootball/lineups/${idPartita}`)
    match.value = response.data.response?.[0] ?? null

    if (!match.value) {
      errore.value = 'Dettagli della partita non disponibili.'
    }
  } catch (err) {
    errore.value = 'Impossibile recuperare i dettagli della partita al momento.'
    console.error('Errore Axios Dettaglio Partita:', err)
  } finally {
    caricamento.value = false
  }
})
</script>

<template>
  <v-container class="py-6" style="max-width: 1050px;">
    <!-- Bottone Indietro -->
    <div class="mb-4">
      <v-btn
        variant="text"
        prepend-icon="mdi-arrow-left"
        color="primary"
        @click="router.back()"
      >
        Torna alle partite
      </v-btn>
    </div>

    <!-- STATO 1: Caricamento -->
    <div v-if="caricamento" class="d-flex flex-column align-center justify-center my-16">
      <v-progress-circular indeterminate color="primary" size="56" width="5" />
      <span class="text-body-1 text-medium-emphasis mt-4">Caricamento dettagli partita...</span>
    </div>

    <!-- STATO 2: Errore o Partita non trovata -->
    <v-alert v-else-if="errore || !match" type="error" variant="tonal" border="start" class="my-6">
      {{ errore || 'Partita non trovata.' }}
    </v-alert>

    <!-- STATO 3: Contenuto Principale -->
    <div v-else>
      <!-- HERO TABELLONE PARTITA -->
      <TabellonePartita :match="match" />

      <!-- BARRA DEI 3 TAB -->
      <v-card variant="flat" border rounded="lg" class="mb-6 overflow-hidden">
        <v-tabs v-model="tabAttivo" color="primary" align-tabs="center" grow>
          <v-tab value="formazioni" prepend-icon="mdi-account-group-outline">
            Formazioni
          </v-tab>
          <v-tab value="cronaca" prepend-icon="mdi-timeline-text-outline">
            Cronaca
          </v-tab>
          <v-tab value="statistiche" prepend-icon="mdi-chart-bar">
            Statistiche
          </v-tab>
          <v-tab value="previsioni" prepend-icon="mdi-crystal-ball">
            Previsioni & H2H
          </v-tab>
        </v-tabs>
      </v-card>

      <!-- CONTENUTO DEI 3 TAB -->
      <v-window v-model="tabAttivo">
        <!-- TAB 1: FORMAZIONI -->
        <v-window-item value="formazioni">
          <FormazioniPartita :formazioni="match.lineups ?? []" />
        </v-window-item>

        <!-- TAB 2: CRONACA -->
        <v-window-item value="cronaca">
          <CronacaPartita
            :events="match.events ?? []"
            :home-team-id="match.teams.home.id"
          />
        </v-window-item>

        <!-- TAB 3: STATISTICHE -->
        <v-window-item value="statistiche">
          <StatistichePartita
            :statistics="match.statistics ?? []"
            :home-team-id="match.teams.home.id"
            :away-team-id="match.teams.away.id"
          />
        </v-window-item>

        <!-- TAB 4: PREVISIONI & H2H -->
        <v-window-item value="previsioni">
          <PrevisioniH2H
            v-if="tabAttivo === 'previsioni'"
            :fixture-id="match.fixture.id"
            :home-team-id="match.teams.home.id"
            :away-team-id="match.teams.away.id"
          />
        </v-window-item>
      </v-window>
    </div>
  </v-container>
</template>
