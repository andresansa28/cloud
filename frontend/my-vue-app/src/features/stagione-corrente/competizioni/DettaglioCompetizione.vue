<script setup lang="ts">
import axios from 'axios'
import { computed, onMounted, ref, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import Classifica from '../../../shared/components/Classifica.vue'
import { useAuth } from '../../../shared/composables/useAuth'
import { usePreferiti } from '../../../shared/composables/usePreferiti'
import type { RigaClassificaDto } from '../../../shared/types/BackendDto'
import type {
  FootballDataCompetition,
  RigaClassifica,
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
const { isLoggato } = useAuth()
const {
  isCompetizionePreferita,
  toggleCompetizionePreferita
} = usePreferiti()

const tabAttivo = ref<string>('classifica')
const classifica = ref<RigaClassifica[]>([])
const classifiche = ref<Record<string, RigaClassifica[]>>({})
const tipoClassifica = ref<'TOTAL' | 'HOME' | 'AWAY'>('TOTAL')
const competizioneInfo = ref<FootballDataCompetition | null>(null)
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
const salvataggioPreferito = ref(false)
const snackbar = ref(false)
const snackbarMessage = ref('')
const snackbarColor = ref<'success' | 'error' | 'info'>('success')
const snackbarLogin = ref(false)

const competizioneNeiPreferiti = computed(() =>
  competizioneInfo.value ? isCompetizionePreferita(competizioneInfo.value.id) : false
)

const tipiClassificaDisponibili = computed(() =>
  (['TOTAL', 'HOME', 'AWAY'] as const).filter((type) => classifiche.value[type]?.length)
)

const classificaVisibile = computed(
  () => classifiche.value[tipoClassifica.value] ?? classifica.value
)

const classificaUnificata = computed<RigaClassificaDto[]>(() =>
  classificaVisibile.value.map((r) => ({
    posizione: r.position,
    squadraId: r.team.id,
    squadraNome: r.team.shortName || r.team.name,
    squadraLogo: r.team.crest,
    partiteGiocate: r.playedGames,
    vittorie: r.won,
    pareggi: r.draw,
    sconfitte: r.lost,
    golFatti: r.goalsFor,
    golSubiti: r.goalsAgainst,
    differenzaReti: r.goalDifference,
    punti: r.points,
    forma: r.form
  }))
)

const apriSquadra = (teamId: number) => {
  router.push({
    path: `/squadra/${teamId}`,
    query: competizioneInfo.value?.code ? { competition: competizioneInfo.value.code } : undefined
  })
}

const mostraSnackbar = (
  messaggio: string,
  tipo: 'success' | 'error' | 'info' = 'success'
) => {
  snackbarMessage.value = messaggio
  snackbarColor.value = tipo
  snackbarLogin.value = tipo === 'info'
  snackbar.value = true
}

const vaiAlLogin = () => {
  void router.push({ path: '/login', query: { redirect: route.fullPath } })
}

const gestisciPreferitoCompetizione = async () => {
  const competizione = competizioneInfo.value
  if (!competizione) return
  if (!isLoggato.value) {
    mostraSnackbar('Accedi per salvare questa competizione nei preferiti', 'info')
    return
  }

  const eraNeiPreferiti = competizioneNeiPreferiti.value
  salvataggioPreferito.value = true
  try {
    await toggleCompetizionePreferita({
      competitionId: competizione.id,
      code: competizione.code ?? null,
      name: competizione.name,
      emblem: competizione.emblem ?? null
    })
    mostraSnackbar(
      eraNeiPreferiti
        ? 'Competizione rimossa dai preferiti.'
        : 'Competizione aggiunta ai preferiti.'
    )
  } catch (err) {
    console.error('Errore aggiornamento competizione preferita:', err)
    mostraSnackbar('Impossibile aggiornare i preferiti.', 'error')
  } finally {
    salvataggioPreferito.value = false
  }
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
    console.log(classifica.value)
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
              <div class="d-flex align-center flex-wrap ga-2">
                <h1 class="text-h4 font-weight-bold">
                  {{ competizioneInfo.name }}
                </h1>
                <v-btn
                  :icon="competizioneNeiPreferiti ? 'mdi-star' : 'mdi-star-outline'"
                  :color="competizioneNeiPreferiti ? 'amber-darken-2' : undefined"
                  variant="text"
                  size="small"
                  :loading="salvataggioPreferito"
                  :disabled="!competizioneInfo"
                  :aria-label="competizioneNeiPreferiti ? 'Nei preferiti' : 'Aggiungi ai preferiti'"
                  :title="competizioneNeiPreferiti ? 'Nei preferiti' : 'Aggiungi ai preferiti'"
                  @click="gestisciPreferitoCompetizione"
                />
              </div>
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

          <Classifica
            :righe="classificaUnificata"
            @select-team="(riga) => apriSquadra(riga.squadraId)"
          />
        </v-window-item>

        <!-- TAB 2: MARCATORI & ASSIST -->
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

    <v-snackbar
      v-model="snackbar"
      :color="snackbarColor"
      :class="['feedback-snackbar', `feedback-snackbar--${snackbarColor}`]"
      timeout="4000"
    >
      {{ snackbarMessage }}
      <template #actions>
        <v-btn v-if="snackbarLogin" variant="text" @click="vaiAlLogin">Accedi</v-btn>
      </template>
    </v-snackbar>
  </v-container>
</template>