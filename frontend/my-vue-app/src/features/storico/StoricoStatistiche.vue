<script setup lang="ts">
import axios from 'axios'
import { computed, ref, watch } from 'vue'
import type { ApiFootballStandingRow } from '../../shared/types/ApiFootball'
import type { RigaClassificaUnificata } from '../../shared/types/RigaClassificaUnificata.ts' 
import Classifica from '../../shared/components/Classifica.vue'
import StatisticheSquadra from './components/StatisticheSquadra.vue'
import PrestazioniCalciatori from './components/PrestazioniCalciatori.vue'

const CAMPIONATI = [
  { title: 'Serie A', value: 135 },
  { title: 'Serie B', value: 136 },
  { title: 'Premier League', value: 39 },
  { title: 'Championship', value: 40 },
  { title: 'La Liga', value: 140 },
  { title: 'Bundesliga', value: 78 },
  { title: 'Ligue 1', value: 61 },
  { title: 'Champions League', value: 2 },
  { title: 'Europa League', value: 3 },
  { title: 'Brasileirão', value: 71 }
]

const STAGIONI = [2024, 2023, 2022]

const campionatoSelezionato = ref<number>(135)
const stagioneSelezionata = ref<number>(2024)
const classifica = ref<ApiFootballStandingRow[]>([])
const caricamento = ref(false)
const errore = ref<string | null>(null)

const idSquadraSelezionata = ref<number | null>(null)
const tabAnalisi = ref('statistiche')

const classificaUnificata = computed<RigaClassificaUnificata[]>(() =>
  classifica.value.map((r) => ({
    posizione: r.rank,
    squadraId: r.team.id,
    squadraNome: r.team.name,
    squadraLogo: r.team.logo,
    partiteGiocate: r.all.played,
    vittorie: r.all.win,
    pareggi: r.all.draw,
    sconfitte: r.all.lose,
    golFatti: r.all.goals.for,
    golSubiti: r.all.goals.against,
    differenzaReti: r.goalsDiff,
    punti: r.points,
    forma: r.form
  }))
)

const squadraSelezionata = computed(() => {
  if (!idSquadraSelezionata.value) return null
  return classifica.value.find(r => r.team.id === idSquadraSelezionata.value)?.team ?? null
})

async function caricaClassifica() {
  caricamento.value = true
  errore.value = null
  idSquadraSelezionata.value = null

  try {
    const response = await axios.get('http://localhost:8080/api/apifootball/standings', {
      params: { league: campionatoSelezionato.value, season: stagioneSelezionata.value }
    })
    classifica.value = response.data.response?.[0]?.league?.standings?.[0] ?? []
  } catch (err) {
    errore.value = 'Impossibile recuperare la classifica storica.'
    console.error('Errore classifica storica:', err)
  } finally {
    caricamento.value = false
  }
}

watch([campionatoSelezionato, stagioneSelezionata], () => caricaClassifica(), { immediate: true })

function onSelectSquadra(riga: RigaClassificaUnificata) {
  idSquadraSelezionata.value = riga.squadraId
  tabAnalisi.value = 'statistiche'
}

const opzioniSquadre = computed(() =>
  classifica.value.map(r => ({ title: r.team.name, value: r.team.id }))
)

const nomeCampionato = computed(() =>
  CAMPIONATI.find(c => c.value === campionatoSelezionato.value)?.title ?? ''
)
</script>

<template>
  <v-container class="py-6" style="max-width: 1200px;">
    <!-- Intestazione -->
    <div class="mb-6">
      <h1 class="text-h4 font-weight-bold">Storico &amp; Stats</h1>
      <p class="text-body-2 text-medium-emphasis">
        Analisi storica delle stagioni 2022–2024: classifiche, statistiche squadra e prestazioni calciatori
      </p>
    </div>

    <!-- Barra Filtri -->
    <v-card variant="flat" border rounded="lg" class="pa-5 mb-6">
      <v-row align="center">
        <v-col cols="12" sm="6">
          <v-select
            v-model="campionatoSelezionato"
            :items="CAMPIONATI"
            label="Campionato"
            variant="outlined"
            density="comfortable"
            hide-details
            prepend-inner-icon="mdi-trophy-outline"
          />
        </v-col>
        <v-col cols="12" sm="6">
          <div class="text-caption text-medium-emphasis mb-2">Stagione</div>
          <v-chip-group v-model="stagioneSelezionata" mandatory>
            <v-chip
              v-for="s in STAGIONI"
              :key="s"
              :value="s"
              rounded="lg"
              variant="tonal"
              :color="stagioneSelezionata === s ? 'primary' : undefined"
            >
              {{ s }}/{{ s + 1 }}
            </v-chip>
          </v-chip-group>
        </v-col>
      </v-row>
    </v-card>

    <!-- Caricamento -->
    <div v-if="caricamento" class="d-flex flex-column align-center justify-center my-16">
      <v-progress-circular indeterminate color="primary" size="56" width="5" />
      <span class="text-body-1 text-medium-emphasis mt-4">Caricamento classifica storica...</span>
    </div>

    <!-- Errore -->
    <v-alert v-else-if="errore" type="error" variant="tonal" border="start" class="my-6">
      {{ errore }}
    </v-alert>

    <!-- Classifica vuota -->
    <v-alert v-else-if="classifica.length === 0" type="info" variant="tonal" class="my-6">
      Classifica non disponibile per questa combinazione campionato/stagione.
    </v-alert>

    <!-- Contenuto -->
    <div v-else>
      <!-- Selettore Squadra rapido -->
      <v-row class="mb-6" align="center">
        <v-col cols="12" sm="6">
          <v-select
            v-model="idSquadraSelezionata"
            :items="opzioniSquadre"
            label="Analizza Squadra"
            variant="outlined"
            density="comfortable"
            hide-details
            clearable
            prepend-inner-icon="mdi-shield-search"
            placeholder="Seleziona o clicca su una riga..."
          />
        </v-col>
        <v-col cols="12" sm="6">
          <div class="d-flex align-center ga-2 text-body-2 text-medium-emphasis">
            <v-icon icon="mdi-information-outline" size="18" />
            Clicca su una riga della classifica per analizzare la squadra
          </div>
        </v-col>
      </v-row>

      <!-- Tabella Classifica Storica condivisa -->
      <Classifica
        class="mb-6"
        :righe="classificaUnificata"
        :selected-team-id="idSquadraSelezionata"
        :titolo="`Classifica ${nomeCampionato} — Stagione ${stagioneSelezionata}/${stagioneSelezionata + 1}`"
        mostra-conteggio
        @select-team="onSelectSquadra"
      />

      <!-- PANNELLO ANALISI SQUADRA SELEZIONATA -->
      <template v-if="squadraSelezionata">
        <v-card variant="flat" border rounded="lg" class="pa-5 mb-6">
          <div class="d-flex align-center ga-3 mb-4">
            <v-avatar size="42" rounded="0" class="bg-transparent">
              <v-img :src="squadraSelezionata.logo" :alt="squadraSelezionata.name" />
            </v-avatar>
            <div>
              <div class="text-overline text-medium-emphasis">Analisi Approfondita</div>
              <h2 class="text-h5 font-weight-bold">{{ squadraSelezionata.name }}</h2>
            </div>
            <v-spacer />
            <v-chip color="primary" variant="tonal">
              {{ stagioneSelezionata }}/{{ stagioneSelezionata + 1 }}
            </v-chip>
          </div>

          <!-- Sub-tabs Analisi -->
          <v-tabs v-model="tabAnalisi" color="primary" class="mb-4">
            <v-tab value="statistiche" prepend-icon="mdi-chart-bar">
              Statistiche &amp; Grafici
            </v-tab>
            <v-tab value="calciatori" prepend-icon="mdi-account-group">
              Prestazioni Calciatori
            </v-tab>
          </v-tabs>

          <v-window v-model="tabAnalisi">
            <v-window-item value="statistiche">
              <StatisticheSquadra
                :key="`stats-${idSquadraSelezionata}-${campionatoSelezionato}-${stagioneSelezionata}`"
                :league-id="campionatoSelezionato"
                :season="stagioneSelezionata"
                :team-id="idSquadraSelezionata!"
              />
            </v-window-item>

            <v-window-item value="calciatori">
              <PrestazioniCalciatori
                :key="`players-${idSquadraSelezionata}-${campionatoSelezionato}-${stagioneSelezionata}`"
                :league-id="campionatoSelezionato"
                :season="stagioneSelezionata"
                :team-id="idSquadraSelezionata!"
              />
            </v-window-item>
          </v-window>
        </v-card>
      </template>
    </div>
  </v-container>
</template>