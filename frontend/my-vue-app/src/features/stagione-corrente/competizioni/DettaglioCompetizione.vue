<script setup lang="ts">
import axios from 'axios'
import { computed, onMounted, ref, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import type { Competizione } from '../../../shared/types/Competizione'
import type { RigaClassifica } from '../../../shared/types/RigaClassifica'
import type {
  FootballDataMatchesResponse,
  FootballDataScorersResponse,
  FootballDataStandingsResponse,
  FootballDataMatch,
  FootballDataScorer
} from '../../../shared/types/FootballData'
import MarcatoriCompetizione from './components/MarcatoriCompetizione.vue'
import StatisticheCompetizione from './components/StatisticheCompetizione.vue'


const route = useRoute()
const router = useRouter()

const tabAttivo = ref<string>('classifica')
const classifica = ref<RigaClassifica[]>([])
const classifiche = ref<Record<string, RigaClassifica[]>>({})
const tipoClassifica = ref<'TOTAL' | 'HOME' | 'AWAY'>('TOTAL')
const competizioneInfo = ref<Competizione | null>(null)
const stagioneInfo = ref<{ currentMatchday: number; startDate: string; endDate: string } | null>(null)
const errore = ref<string | null>(null)
const caricamento = ref<boolean>(true)
const marcatori = ref<FootballDataScorer[]>([])
const caricamentoMarcatori = ref(false)
const marcatoriCaricati = ref(false)
const erroreMarcatori = ref<string | null>(null)
const partite = ref<FootballDataMatch[] | null>(null)
const errorePartite = ref<string | null>(null)
const partiteCaricate = ref(false)

const tipiClassificaDisponibili = computed(() =>
  (['TOTAL', 'HOME', 'AWAY'] as const).filter((type) => classifiche.value[type]?.length)
)
const classificaVisibile = computed(
  () => classifiche.value[tipoClassifica.value] ?? classifica.value
)

const apriSquadra = (teamId: number) => {
  router.push({
    path: `/squadra/${teamId}`,
    query: competizioneInfo.value?.code ? { competition: competizioneInfo.value.code } : undefined
  })
}

onMounted(async () => {
  const idCompetizione = String(route.params.id)

  try {
    const response = await axios.get<FootballDataStandingsResponse>(
      `http://localhost:8080/api/football/competition/${idCompetizione}/standings`
    )

    competizioneInfo.value = response.data.competition
    stagioneInfo.value = response.data.season
    classifiche.value = Object.fromEntries(
      response.data.standings.map(({ type, table }) => [type, table])
    )
    classifica.value =
      classifiche.value.TOTAL?.length
        ? classifiche.value.TOTAL
        : response.data.standings[0]?.table ?? []
    tipoClassifica.value =
      (['TOTAL', 'HOME', 'AWAY'] as const).find((type) => classifiche.value[type]?.length) ?? 'TOTAL'
  } catch (err) {
    errore.value = 'Impossibile recuperare la classifica per questa competizione.'
    console.error('Errore Axios:', err)
  } finally {
    caricamento.value = false
  }
})

watch(tabAttivo, async (tab) => {
  const idCompetizione = encodeURIComponent(String(route.params.id))

  if (tab === 'marcatori' && !marcatoriCaricati.value && !caricamentoMarcatori.value) {
    caricamentoMarcatori.value = true
    erroreMarcatori.value = null
    try {
      const response = await axios.get<FootballDataScorersResponse>(
        `http://localhost:8080/api/football/competition/${idCompetizione}/scorers`,
        { params: { limit: 50 } }
      )
      marcatori.value = response.data.scorers ?? []
      marcatoriCaricati.value = true
    } catch (err) {
      erroreMarcatori.value = 'Impossibile caricare marcatori e assist.'
      console.error('Errore marcatori competizione:', err)
    } finally {
      caricamentoMarcatori.value = false
    }
  }

  if (tab === 'metriche' && !partiteCaricate.value) {
    partiteCaricate.value = true
    errorePartite.value = null
    const [risultato] = await Promise.allSettled([
      axios.get<FootballDataMatchesResponse>(
        `http://localhost:8080/api/football/competition/${idCompetizione}/matches`,
        { params: { status: 'FINISHED' } }
      )
    ])

    if (risultato.status === 'fulfilled') {
      partite.value = risultato.value.data.matches ?? []
    } else {
      errorePartite.value = 'Partite concluse non disponibili: le metriche da classifica restano visibili.'
      console.error('Errore partite competizione:', risultato.reason)
    }
  }
})

// Colora il badge della posizione (prime 4 in evidenza, ultime 3 zona retrocessione)
const getColorePosizione = (posizione: number, totaleSquadre: number) => {
  if (posizione === 1) return 'amber-darken-2'
  if (posizione <= 4) return 'primary'
  if (posizione > totaleSquadre - 3) return 'error'
  return undefined
}
</script>

<template>
  <v-container class="py-6" style="max-width: 1000px;">
    <!-- Bottone Torna Indietro -->
    <div class="mb-4">
      <v-btn
        variant="text"
        prepend-icon="mdi-arrow-left"
        color="primary"
        @click="router.back()"
      >
        Indietro
      </v-btn>
    </div>

    <!-- STATO 1: Caricamento -->
    <div v-if="caricamento" class="d-flex flex-column align-center justify-center my-16">
      <v-progress-circular indeterminate color="primary" size="56" width="5" />
      <span class="text-body-1 text-medium-emphasis mt-4">Caricamento classifica in corso...</span>
    </div>

    <!-- STATO 2: Errore -->
    <v-alert v-else-if="errore" type="error" variant="tonal" border="start" class="my-6">
      {{ errore }}
    </v-alert>

    <!-- STATO 3: Classifica Vuota -->
    <v-alert v-else-if="classifica.length === 0" type="info" variant="tonal" class="my-6">
      Classifica non disponibile per questa competizione.
    </v-alert>

    <!-- STATO 4: Contenuto Principale -->
    <div v-else>
      <!-- Intestazione Competizione -->
      <v-card v-if="competizioneInfo" variant="flat" border rounded="lg" class="pa-5 mb-6">
        <div class="d-flex align-center justify-space-between flex-wrap ga-4">
          <div class="d-flex align-center">
            <v-avatar size="64" rounded="0" class="mr-4 bg-transparent">
              <v-img
                v-if="competizioneInfo.emblem"
                :src="competizioneInfo.emblem"
                :alt="competizioneInfo.name"
              >
                <template #error>
                  <v-icon icon="mdi-trophy-outline" size="40" color="grey" />
                </template>
              </v-img>
              <v-icon v-else icon="mdi-trophy-outline" size="40" color="grey" />
            </v-avatar>

            <div>
              <div class="text-overline text-medium-emphasis">
                Classifica Ufficiale
              </div>
              <h1 class="text-h4 font-weight-bold">
                {{ competizioneInfo.name }}
              </h1>
            </div>
          </div>

          <v-chip
            v-if="stagioneInfo?.currentMatchday"
            color="primary"
            variant="tonal"
            size="default"
            class="font-weight-medium"
          >
            Giornata {{ stagioneInfo.currentMatchday }}
          </v-chip>
        </div>
      </v-card>

      <!-- Barra dei Tab -->
      <v-card variant="flat" border rounded="lg" class="mb-6 overflow-hidden">
        <v-tabs v-model="tabAttivo" color="primary" align-tabs="center" grow>
          <v-tab value="classifica" prepend-icon="mdi-trophy-outline">
            Classifica
          </v-tab>
          <v-tab value="marcatori" prepend-icon="mdi-soccer">
            Marcatori &amp; Assist
          </v-tab>
          <v-tab value="metriche" prepend-icon="mdi-chart-bar">
            Metriche &amp; Grafici
          </v-tab>
        </v-tabs>
      </v-card>

      <v-window v-model="tabAttivo">
        <!-- TAB 1: CLASSIFICA -->
        <v-window-item value="classifica">
          <div v-if="tipiClassificaDisponibili.length > 1" class="d-flex justify-center mb-4">
            <v-btn-toggle
              v-model="tipoClassifica"
              color="primary"
              mandatory
              divided
              aria-label="Tipo di classifica"
            >
              <v-btn value="TOTAL">Totale</v-btn>
              <v-btn v-if="classifiche.HOME?.length" value="HOME">Casa</v-btn>
              <v-btn v-if="classifiche.AWAY?.length" value="AWAY">Trasferta</v-btn>
            </v-btn-toggle>
          </div>
          <!-- Tabella Classifica -->
          <v-card variant="flat" border rounded="lg" class="overflow-hidden">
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
                  <th class="text-center font-weight-bold d-none d-md-table-cell">Forma</th>
                </tr>
              </thead>

              <tbody>
                <tr
                  v-for="riga in classificaVisibile"
                  :key="riga.team.id"
                  class="team-row"
                  tabindex="0"
                  role="link"
                  :aria-label="`Apri i dati di ${riga.team.name}`"
                  @click="apriSquadra(riga.team.id)"
                  @keydown.enter="apriSquadra(riga.team.id)"
                  @keydown.space.prevent="apriSquadra(riga.team.id)"
                >
                  <!-- Posizione -->
                  <td class="text-center">
                    <v-chip
                      size="x-small"
                      :color="getColorePosizione(riga.position, classificaVisibile.length)"
                      :variant="getColorePosizione(riga.position, classificaVisibile.length) ? 'flat' : 'text'"
                      class="font-weight-bold"
                    >
                      {{ riga.position }}
                    </v-chip>
                  </td>

                  <!-- Logo e Nome Squadra -->
                  <td>
                    <div class="d-flex align-center py-2">
                      <v-avatar size="28" rounded="0" class="mr-3 bg-transparent">
                        <v-img :src="riga.team.crest" :alt="riga.team.name">
                          <template #error>
                            <v-icon icon="mdi-shield-outline" size="22" color="grey" />
                          </template>
                        </v-img>
                      </v-avatar>
                      <span class="font-weight-medium text-body-1">
                        {{ riga.team.shortName || riga.team.name }}
                      </span>
                    </div>
                  </td>

                  <!-- Statistiche -->
                  <td class="text-center">{{ riga.playedGames }}</td>
                  <td class="text-center">{{ riga.won }}</td>
                  <td class="text-center">{{ riga.draw }}</td>
                  <td class="text-center">{{ riga.lost }}</td>
                  <td class="text-center d-none d-sm-table-cell text-medium-emphasis">
                    {{ riga.goalsFor }}
                  </td>
                  <td class="text-center d-none d-sm-table-cell text-medium-emphasis">
                    {{ riga.goalsAgainst }}
                  </td>
                  <td class="text-center d-none d-md-table-cell font-weight-medium">
                    {{ riga.goalDifference > 0 ? `+${riga.goalDifference}` : riga.goalDifference }}
                  </td>

                  <!-- Punti -->
                  <td class="text-center">
                    <span class="text-body-1 font-weight-bold text-primary">
                      {{ riga.points }}
                    </span>
                  </td>
                  <td class="text-center text-caption text-medium-emphasis">
                    {{ riga.form || '—' }}
                  </td>
                </tr>
              </tbody>
            </v-table>
          </v-card>

          <!-- Legenda Colori -->
          <div class="d-flex align-center flex-wrap ga-4 mt-4 text-caption text-medium-emphasis">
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
        </v-window-item>

        <v-window-item value="marcatori">
          <MarcatoriCompetizione
            :marcatori="marcatori"
            :caricamento="caricamentoMarcatori"
            :errore="erroreMarcatori"
          />
        </v-window-item>

        <!-- TAB 3: METRICHE E GRAFICI -->
        <v-window-item value="metriche">
          <StatisticheCompetizione
            :classifica="classifica"
            :stagione="stagioneInfo"
            :partite="partite"
            :errore-partite="errorePartite"
          />
        </v-window-item>
      </v-window>
    </div>
  </v-container>
</template>

<style scoped>
.team-row {
  cursor: pointer;
}

.team-row:hover,
.team-row:focus-visible {
  background-color: rgba(var(--v-theme-primary), 0.08);
  outline: none;
}
</style>