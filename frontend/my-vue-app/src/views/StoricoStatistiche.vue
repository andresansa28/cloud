<script setup lang="ts">
import axios from 'axios'
import { computed, ref, watch } from 'vue'
import type { ApiFootballStandingRow, ApiFootballStandingTeam } from '../types/ApiFootball'
import StatisticheSquadra from '../components/storico/StatisticheSquadra.vue'
import PrestazioniCalciatori from '../components/storico/PrestazioniCalciatori.vue'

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

function selezionaSquadra(team: ApiFootballStandingTeam) {
  idSquadraSelezionata.value = team.id
  tabAnalisi.value = 'statistiche'
}

const opzioniSquadre = computed(() =>
  classifica.value.map(r => ({ title: r.team.name, value: r.team.id }))
)

const getColorePosizione = (posizione: number, totale: number) => {
  if (posizione === 1) return 'amber-darken-2'
  if (posizione <= 4) return 'primary'
  if (posizione > totale - 3) return 'error'
  return undefined
}

const getChipForma = (lettera: string) => {
  switch (lettera) {
    case 'W': return { label: 'V', color: 'success' }
    case 'D': return { label: 'N', color: 'grey' }
    case 'L': return { label: 'P', color: 'error' }
    default: return { label: lettera, color: 'grey' }
  }
}

const nomeCampionato = computed(() =>
  CAMPIONATI.find(c => c.value === campionatoSelezionato.value)?.title ?? ''
)
</script>

<template>
  <v-container class="py-6" style="max-width: 1200px;">
    <!-- Intestazione -->
    <div class="mb-6">
      <h1 class="text-h4 font-weight-bold">Storico & Stats</h1>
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

      <!-- Tabella Classifica Storica -->
      <v-card variant="flat" border rounded="lg" class="mb-6 overflow-hidden">
        <div class="d-flex align-center justify-space-between pa-4 pb-0 mb-6">
          <div class="text-overline text-primary font-weight-bold">
            Classifica {{ nomeCampionato }} — Stagione {{ stagioneSelezionata }}/{{ stagioneSelezionata + 1 }}
          </div>
          <v-chip color="primary" variant="tonal" size="small">
            {{ classifica.length }} squadre
          </v-chip>
        </div>

        <v-table hover density="comfortable">
          <thead>
            <tr class="bg-grey-lighten-4">
              <th class="text-center font-weight-bold" style="width: 60px;">#</th>
              <th class="text-left font-weight-bold">Squadra</th>
              <th class="text-center font-weight-bold" title="Partite Giocate">PG</th>
              <th class="text-center font-weight-bold text-success" title="Vittorie">V</th>
              <th class="text-center font-weight-bold text-medium-emphasis" title="Pareggi">N</th>
              <th class="text-center font-weight-bold text-error" title="Sconfitte">P</th>
              <th class="text-center font-weight-bold d-none d-sm-table-cell" title="Gol Fatti">GF</th>
              <th class="text-center font-weight-bold d-none d-sm-table-cell" title="Gol Subiti">GS</th>
              <th class="text-center font-weight-bold d-none d-md-table-cell" title="Differenza Reti">DR</th>
              <th class="text-center font-weight-bold text-primary" style="width: 75px;">PT</th>
              <th class="text-center font-weight-bold d-none d-lg-table-cell">Forma</th>
            </tr>
          </thead>
          <tbody>
            <tr
              v-for="riga in classifica"
              :key="riga.team.id"
              @click="selezionaSquadra(riga.team)"
              style="cursor: pointer;"
              :class="{ 'bg-blue-lighten-5': idSquadraSelezionata === riga.team.id }"
            >
              <td class="text-center">
                <v-chip
                  size="x-small"
                  :color="getColorePosizione(riga.rank, classifica.length)"
                  :variant="getColorePosizione(riga.rank, classifica.length) ? 'flat' : 'text'"
                  class="font-weight-bold"
                >
                  {{ riga.rank }}
                </v-chip>
              </td>
              <td>
                <div class="d-flex align-center py-2">
                  <v-avatar size="28" rounded="0" class="mr-3 bg-transparent">
                    <v-img :src="riga.team.logo" :alt="riga.team.name">
                      <template #error>
                        <v-icon icon="mdi-shield-outline" size="22" color="grey" />
                      </template>
                    </v-img>
                  </v-avatar>
                  <span class="font-weight-medium text-body-1">
                    {{ riga.team.name }}
                  </span>
                </div>
              </td>
              <td class="text-center">{{ riga.all.played }}</td>
              <td class="text-center">{{ riga.all.win }}</td>
              <td class="text-center">{{ riga.all.draw }}</td>
              <td class="text-center">{{ riga.all.lose }}</td>
              <td class="text-center d-none d-sm-table-cell text-medium-emphasis">
                {{ riga.all.goals.for }}
              </td>
              <td class="text-center d-none d-sm-table-cell text-medium-emphasis">
                {{ riga.all.goals.against }}
              </td>
              <td class="text-center d-none d-md-table-cell font-weight-medium">
                {{ riga.goalsDiff > 0 ? `+${riga.goalsDiff}` : riga.goalsDiff }}
              </td>
              <td class="text-center">
                <span class="text-body-1 font-weight-bold text-primary">{{ riga.points }}</span>
              </td>
              <td class="text-center d-none d-lg-table-cell">
                <div v-if="riga.form" class="d-flex justify-center ga-1">
                  <v-chip
                    v-for="(lettera, idx) in riga.form.split('')"
                    :key="idx"
                    size="x-small"
                    :color="getChipForma(lettera).color"
                    variant="flat"
                    class="font-weight-bold"
                    style="min-width: 22px;"
                  >
                    {{ getChipForma(lettera).label }}
                  </v-chip>
                </div>
              </td>
            </tr>
          </tbody>
        </v-table>
      </v-card>

      <!-- Legenda -->
      <div class="d-flex align-center flex-wrap ga-4 mb-6 text-caption text-medium-emphasis">
        <div class="d-flex align-center">
          <v-icon icon="mdi-circle" color="amber-darken-2" size="10" class="mr-1" />
          1° Posto
        </div>
        <div class="d-flex align-center">
          <v-icon icon="mdi-circle" color="primary" size="10" class="mr-1" />
          Zona Coppe / Playoff
        </div>
        <div class="d-flex align-center">
          <v-icon icon="mdi-circle" color="error" size="10" class="mr-1" />
          Zona Retrocessione
        </div>
      </div>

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
              Statistiche & Grafici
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
