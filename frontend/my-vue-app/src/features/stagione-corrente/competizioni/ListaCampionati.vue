<script setup lang="ts">
import axios from 'axios'
import { computed, onMounted, ref } from 'vue'
import type { CompetizioneDto } from '../../../shared/types/BackendDto'

const competizioni = ref<CompetizioneDto[]>([])
const filtroRicerca = ref<string | null>('')
const caricamento = ref<boolean>(true)
const errore = ref<string | null>(null)

onMounted(async () => {
  try {
    const response = await axios.get<CompetizioneDto[]>(
      'http://localhost:8080/api/storico/competizioni'
    )
    competizioni.value = response.data ?? []
  } catch (err) {
    errore.value = 'Impossibile recuperare l\'elenco delle competizioni.'
    console.error('Errore caricamento competizioni:', err)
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

      <v-chip v-if="!caricamento && !errore" color="primary" variant="tonal">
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

    <!-- Caricamento -->
    <div v-if="caricamento" class="d-flex flex-column align-center justify-center my-16">
      <v-progress-circular indeterminate color="primary" size="56" width="5" />
      <span class="text-body-1 text-medium-emphasis mt-4">Caricamento campionati in corso...</span>
    </div>

    <!-- Errore -->
    <v-alert v-else-if="errore" type="error" variant="tonal" border="start" class="my-6">
      {{ errore }}
    </v-alert>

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