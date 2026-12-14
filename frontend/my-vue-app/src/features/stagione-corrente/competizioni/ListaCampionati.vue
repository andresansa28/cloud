<script setup lang="ts">
import axios from 'axios'
import { computed, onMounted, ref } from 'vue'
import type { FootballDataCompetition } from '../../../shared/types/FootballData'

const COMPETIZIONI_PREDEFINITE: FootballDataCompetition[] = [
  { id: 2019, name: 'Serie A', code: 'SA', type: 'LEAGUE', emblem: '', area: { id: 2114, name: 'Italy', code: 'ITA', flag: '' } },
  { id: 2021, name: 'Premier League', code: 'PL', type: 'LEAGUE', emblem: '', area: { id: 2072, name: 'England', code: 'ENG', flag: '' } },
  { id: 2001, name: 'UEFA Champions League', code: 'CL', type: 'CUP', emblem: '', area: { id: 2077, name: 'Europe', code: 'EUR', flag: '' } },
  { id: 2014, name: 'Primera Division', code: 'PD', type: 'LEAGUE', emblem: '', area: { id: 2224, name: 'Spain', code: 'ESP', flag: '' } },
  { id: 2002, name: 'Bundesliga', code: 'BL1', type: 'LEAGUE', emblem: '', area: { id: 2088, name: 'Germany', code: 'GER', flag: '' } },
  { id: 2015, name: 'Ligue 1', code: 'FL1', type: 'LEAGUE', emblem: '', area: { id: 2081, name: 'France', code: 'FRA', flag: '' } },
  { id: 2003, name: 'Eredivisie', code: 'DED', type: 'LEAGUE', emblem: '', area: { id: 2163, name: 'Netherlands', code: 'NLD', flag: '' } },
  { id: 2017, name: 'Primeira Liga', code: 'PPL', type: 'LEAGUE', emblem: '', area: { id: 2187, name: 'Portugal', code: 'POR', flag: '' } },
  { id: 2016, name: 'Championship', code: 'ELC', type: 'LEAGUE', emblem: '', area: { id: 2072, name: 'England', code: 'ENG', flag: '' } },
  { id: 2013, name: 'Campeonato Brasileiro Série A', code: 'BSA', type: 'LEAGUE', emblem: '', area: { id: 2032, name: 'Brazil', code: 'BRA', flag: '' } },
  { id: 2000, name: 'FIFA World Cup', code: 'WC', type: 'CUP', emblem: '', area: { id: 2267, name: 'World', code: 'INT', flag: '' } },
  { id: 2018, name: 'European Championship', code: 'EC', type: 'CUP', emblem: '', area: { id: 2077, name: 'Europe', code: 'EUR', flag: '' } }
]

const competizioni = ref<FootballDataCompetition[]>([])
const filtroRicerca = ref<string | null>('')
const caricamento = ref<boolean>(true)
const usatoFallback = ref<boolean>(false)

onMounted(async () => {
  try {
    const response = await axios.get('http://localhost:8080/api/football/competitions')
    const lista = response.data.competitions ?? response.data
    if (Array.isArray(lista) && lista.length > 0) {
      competizioni.value = lista
    } else {
      competizioni.value = COMPETIZIONI_PREDEFINITE
      usatoFallback.value = true
    }
  } catch (err) {
    console.warn('Endpoint /api/football/competitions non disponibile, uso lista predefinita:', err)
    competizioni.value = COMPETIZIONI_PREDEFINITE
    usatoFallback.value = true
  } finally {
    caricamento.value = false
  }
})

const competizioniFiltrate = computed(() => {
  const q = (filtroRicerca.value ?? '').trim().toLowerCase()
  if (!q) return competizioni.value

  return competizioni.value.filter(
    (c) =>
      c.name.toLowerCase().includes(q) ||
      c.code?.toLowerCase().includes(q) ||
      c.area?.name?.toLowerCase().includes(q)
  )
})
</script>

<template>
  <v-container class="py-6" style="max-width: 1100px;">
    <!-- Intestazione -->
    <div class="d-flex align-center justify-space-between flex-wrap ga-4 mb-6">
      <div>
        <h1 class="text-h4 font-weight-bold">Campionati e Competizioni</h1>
        <p class="text-body-2 text-medium-emphasis">
          Seleziona una competizione per visualizzare classifica e statistiche
        </p>
      </div>

      <v-chip v-if="!caricamento" color="primary" variant="tonal">
        {{ competizioniFiltrate.length }} competizioni
      </v-chip>
    </div>

    <!-- Barra di ricerca -->
    <v-text-field
      v-model="filtroRicerca"
      label="Cerca campionato o nazione..."
      prepend-inner-icon="mdi-magnify"
      variant="outlined"
      density="comfortable"
      clearable
      hide-details
      class="mb-6"
    />

    <!-- Avviso se si sta usando l'elenco predefinito -->
    <v-alert
      v-if="!caricamento && usatoFallback"
      type="info"
      variant="tonal"
      density="compact"
      class="mb-6"
    >
      Elenco predefinito delle competizioni principali (endpoint
      <code>/api/football/competitions</code> non disponibile).
    </v-alert>

    <!-- Caricamento -->
    <div v-if="caricamento" class="d-flex flex-column align-center justify-center my-16">
      <v-progress-circular indeterminate color="primary" size="56" width="5" />
      <span class="text-body-1 text-medium-emphasis mt-4">Caricamento campionati in corso...</span>
    </div>

    <!-- Nessun risultato dal filtro -->
    <v-alert v-else-if="competizioniFiltrate.length === 0" type="info" variant="tonal" class="my-6">
      Nessuna competizione trovata per "{{ filtroRicerca }}".
    </v-alert>

    <!-- Griglia Competizioni -->
    <v-row v-else>
      <v-col
        v-for="comp in competizioniFiltrate"
        :key="comp.id"
        cols="12"
        sm="6"
        md="4"
      >
        <v-card
          :to="`/competizione/${comp.id}`"
          hover
          variant="flat"
          border
          rounded="lg"
          class="pa-4 h-100 d-flex align-center transition-swing"
        >
          <v-avatar size="54" rounded="0" class="mr-4 bg-transparent">
            <v-img v-if="comp.emblem" :src="comp.emblem" :alt="comp.name">
              <template #error>
                <v-icon icon="mdi-trophy-outline" size="34" color="primary" />
              </template>
            </v-img>
            <v-icon v-else icon="mdi-trophy-outline" size="34" color="primary" />
          </v-avatar>

          <div class="flex-grow-1 text-truncate">
            <div v-if="comp.area?.name" class="text-overline text-medium-emphasis" style="line-height: 1.2;">
              {{ comp.area.name }}
            </div>
            <div class="text-subtitle-1 font-weight-bold text-truncate">
              {{ comp.name }}
            </div>
            <div class="d-flex align-center ga-2 mt-1">
              <v-chip v-if="comp.code" size="x-small" color="primary" variant="tonal" class="font-weight-bold">
                {{ comp.code }}
              </v-chip>
              <span class="text-caption text-medium-emphasis">
                {{ comp.type === 'CUP' ? 'Coppa' : 'Campionato' }}
              </span>
            </div>
          </div>

          <v-icon icon="mdi-chevron-right" color="medium-emphasis" class="ml-2" />
        </v-card>
      </v-col>
    </v-row>
  </v-container>
</template>
