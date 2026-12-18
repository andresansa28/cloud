<script setup lang="ts">
import { onMounted, ref } from 'vue'
import { useAuth } from '../../shared/composables/useAuth'
import { usePreferiti } from '../../shared/composables/usePreferiti'

const { utenteCorrente, isLoggato } = useAuth()
const {
  squadrePreferite,
  competizioniPreferite,
  caricamentoPreferiti,
  caricaPreferiti,
  toggleSquadraPreferita,
  toggleCompetizionePreferita
} = usePreferiti()

const errore = ref<string | null>(null)
const snackbar = ref(false)
const snackbarMessage = ref('')
const snackbarColor = ref<'success' | 'error'>('success')

const mostraSnackbar = (messaggio: string, colore: 'success' | 'error' = 'success') => {
  snackbarMessage.value = messaggio
  snackbarColor.value = colore
  snackbar.value = true
}

const rimuoviSquadra = async (id: number, nome: string) => {
  try {
    const squadra = squadrePreferite.value.find((elemento) => elemento.footballDataTeamId === id)
    if (!squadra) return
    await toggleSquadraPreferita(squadra)
    mostraSnackbar(`${nome} rimossa dai preferiti.`)
  } catch (err) {
    console.error('Errore rimozione squadra preferita:', err)
    mostraSnackbar('Impossibile rimuovere la squadra dai preferiti.', 'error')
  }
}

const rimuoviCompetizione = async (id: number, nome: string) => {
  try {
    const competizione = competizioniPreferite.value.find((elemento) => elemento.competitionId === id)
    if (!competizione) return
    await toggleCompetizionePreferita(competizione)
    mostraSnackbar(`${nome} rimossa dai preferiti.`)
  } catch (err) {
    console.error('Errore rimozione competizione preferita:', err)
    mostraSnackbar('Impossibile rimuovere la competizione dai preferiti.', 'error')
  }
}

onMounted(async () => {
  if (!isLoggato.value) return
  errore.value = null
  try {
    await caricaPreferiti()
  } catch (err) {
    errore.value = 'Impossibile caricare i preferiti. Riprova più tardi.'
    console.error('Errore caricamento preferiti:', err)
  }
})
</script>

<template>
  <v-container class="py-6" style="max-width: 1100px;">
    <v-card v-if="!isLoggato" variant="flat" border rounded="lg" class="pa-8 text-center">
      <v-icon icon="mdi-star-outline" size="56" color="amber-darken-2" class="mb-4" />
      <h1 class="text-h5 font-weight-bold mb-3">Accedi per gestire le tue squadre e competizioni preferite</h1>
      <v-btn color="primary" to="/login">Accedi</v-btn>
    </v-card>

    <template v-else-if="!errore">
      <div class="d-flex align-center justify-space-between flex-wrap ga-3 mb-6">
        <div>
          <h1 class="text-h4 font-weight-bold">I miei preferiti</h1>
          <p class="text-body-2 text-medium-emphasis mt-1">
            Ciao {{ utenteCorrente?.username }} · {{ squadrePreferite.length }} squadre e
            {{ competizioniPreferite.length }} competizioni salvate
          </p>
        </div>
      </div>

      <v-alert v-if="errore" type="error" variant="tonal" border="start" class="mb-6">
        {{ errore }}
      </v-alert>

      <div v-if="caricamentoPreferiti" class="d-flex justify-center py-10">
        <v-progress-circular indeterminate color="primary" size="48" />
      </div>

      <template v-else>
        <section class="mb-8">
          <div class="d-flex align-center justify-space-between mb-4">
            <h2 class="text-h5 font-weight-bold">Squadre Preferite</h2>
            <v-chip size="small" color="primary" variant="tonal">{{ squadrePreferite.length }}</v-chip>
          </div>

          <v-row v-if="squadrePreferite.length">
            <v-col
              v-for="squadra in squadrePreferite"
              :key="squadra.footballDataTeamId"
              cols="12"
              sm="6"
              md="4"
            >
              <v-card
                :to="{
                  path: `/squadra/${squadra.footballDataTeamId}`,
                  query: squadra.competitionCode ? { competition: squadra.competitionCode } : undefined
                }"
                hover
                variant="flat"
                border
                rounded="lg"
                class="pa-4 h-100 d-flex align-center"
              >
                <v-avatar size="52" rounded="0" class="mr-3 bg-transparent">
                  <v-img v-if="squadra.stemma" :src="squadra.stemma" :alt="squadra.nome">
                    <template #error><v-icon icon="mdi-shield-outline" size="34" /></template>
                  </v-img>
                  <v-icon v-else icon="mdi-shield-outline" size="34" color="grey" />
                </v-avatar>
                <div class="flex-grow-1 text-truncate">
                  <div class="font-weight-bold text-truncate">{{ squadra.nome }}</div>
                  <v-chip
                    v-if="squadra.competitionCode"
                    size="x-small"
                    color="primary"
                    variant="tonal"
                    class="mt-1"
                  >
                    {{ squadra.competitionCode }}
                  </v-chip>
                </div>
                <v-btn
                  icon="mdi-delete-outline"
                  variant="text"
                  color="error"
                  size="small"
                  aria-label="Rimuovi squadra dai preferiti"
                  @click.prevent.stop="rimuoviSquadra(squadra.footballDataTeamId, squadra.nome)"
                />
              </v-card>
            </v-col>
          </v-row>
          <v-card v-else variant="flat" border rounded="lg" class="pa-6 text-center">
            <p class="text-body-2 text-medium-emphasis mb-3">Non hai ancora salvato squadre.</p>
            <v-btn variant="text" color="primary" to="/">Esplora l'app</v-btn>
          </v-card>
        </section>

        <section>
          <div class="d-flex align-center justify-space-between mb-4">
            <h2 class="text-h5 font-weight-bold">Competizioni Preferite</h2>
            <v-chip size="small" color="primary" variant="tonal">{{ competizioniPreferite.length }}</v-chip>
          </div>

          <v-row v-if="competizioniPreferite.length">
            <v-col
              v-for="competizione in competizioniPreferite"
              :key="competizione.competitionId"
              cols="12"
              sm="6"
              md="4"
            >
              <v-card
                :to="`/competizione/${competizione.competitionId}`"
                hover
                variant="flat"
                border
                rounded="lg"
                class="pa-4 h-100 d-flex align-center"
              >
                <v-avatar size="52" rounded="0" class="mr-3 bg-transparent">
                  <v-img v-if="competizione.emblem" :src="competizione.emblem" :alt="competizione.name">
                    <template #error><v-icon icon="mdi-trophy-outline" size="34" /></template>
                  </v-img>
                  <v-icon v-else icon="mdi-trophy-outline" size="34" color="grey" />
                </v-avatar>
                <div class="flex-grow-1 text-truncate">
                  <div class="font-weight-bold text-truncate">{{ competizione.name }}</div>
                  <v-chip
                    v-if="competizione.code"
                    size="x-small"
                    color="primary"
                    variant="tonal"
                    class="mt-1"
                  >
                    {{ competizione.code }}
                  </v-chip>
                </div>
                <v-btn
                  icon="mdi-delete-outline"
                  variant="text"
                  color="error"
                  size="small"
                  aria-label="Rimuovi competizione dai preferiti"
                  @click.prevent.stop="rimuoviCompetizione(competizione.competitionId, competizione.name)"
                />
              </v-card>
            </v-col>
          </v-row>
          <v-card v-else variant="flat" border rounded="lg" class="pa-6 text-center">
            <p class="text-body-2 text-medium-emphasis mb-3">Non hai ancora salvato competizioni.</p>
            <v-btn variant="text" color="primary" to="/campionati">Esplora i campionati</v-btn>
          </v-card>
        </section>
      </template>
    </template>

    <v-snackbar
      v-model="snackbar"
      :color="snackbarColor"
      :class="['feedback-snackbar', `feedback-snackbar--${snackbarColor}`]"
      timeout="3000"
    >
      {{ snackbarMessage }}
    </v-snackbar>
  </v-container>
</template>
