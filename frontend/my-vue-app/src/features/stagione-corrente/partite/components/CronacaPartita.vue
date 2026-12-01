<script setup lang="ts">
import type { ApiFootballEvent } from '../../../../shared/types/ApiFootball'

const props = defineProps<{
  events: ApiFootballEvent[]
  homeTeamId: number
}>()

const formattaMinuto = (event: ApiFootballEvent) => {
  const { elapsed, extra } = event.time
  return extra ? `${elapsed}+${extra}'` : `${elapsed}'`
}

const getInfoEvento = (event: ApiFootballEvent) => {
  if (event.type === 'Goal') {
    if (event.detail === 'Own Goal') {
      return { icon: 'mdi-soccer', color: 'error', etichetta: 'Autogol' }
    }
    if (event.detail === 'Penalty') {
      return { icon: 'mdi-soccer', color: 'success', etichetta: 'Rigore' }
    }
    return { icon: 'mdi-soccer', color: 'success', etichetta: 'Gol' }
  }

  if (event.type === 'Card') {
    if (event.detail === 'Red Card' || event.detail === 'Second Yellow card') {
      return {
        icon: 'mdi-card',
        color: 'error',
        etichetta: event.detail === 'Second Yellow card' ? 'Espulsione (2° Giallo)' : 'Cartellino Rosso'
      }
    }
    return { icon: 'mdi-card', color: 'amber-darken-2', etichetta: 'Cartellino Giallo' }
  }

  if (event.type === 'subst') {
    return { icon: 'mdi-swap-horizontal', color: 'info', etichetta: 'Sostituzione' }
  }

  return { icon: 'mdi-information-outline', color: 'grey', etichetta: event.detail || event.type }
}

const isCasa = (event: ApiFootballEvent) => event.team.id === props.homeTeamId
</script>

<template>
  <v-card
    v-if="events.length === 0"
    variant="flat"
    border
    rounded="lg"
    class="pa-10 text-center"
  >
    <v-icon icon="mdi-timeline-text-outline" size="56" color="grey-lighten-1" class="mb-3" />
    <h3 class="text-h6 font-weight-bold mb-1">
      Nessun evento registrato
    </h3>
    <p class="text-body-2 text-medium-emphasis">
      Gol, cartellini e sostituzioni appariranno qui in ordine cronologico durante la partita.
    </p>
  </v-card>

  <v-card v-else variant="flat" border rounded="lg" class="pa-5">
    <v-timeline density="compact" side="end" truncate-line="both">
      <v-timeline-item
        v-for="(event, idx) in events"
        :key="`${event.time.elapsed}-${event.type}-${event.player.id ?? idx}-${idx}`"
        :dot-color="getInfoEvento(event).color"
        :icon="getInfoEvento(event).icon"
        size="small"
      >
        <div class="d-flex align-center justify-space-between flex-wrap ga-2 py-1">
          <div class="d-flex align-center ga-3">
            <v-chip size="x-small" color="primary" variant="tonal" class="font-weight-bold">
              {{ formattaMinuto(event) }}
            </v-chip>

            <v-avatar size="22" rounded="0" class="bg-transparent">
              <v-img :src="event.team.logo" :alt="event.team.name" />
            </v-avatar>

            <div>
              <!-- Sostituzione -->
              <template v-if="event.type === 'subst'">
                <div class="text-body-2 font-weight-medium">
                  <span class="text-success font-weight-bold">↑ {{ event.assist?.name || '-' }}</span>
                  <span class="text-medium-emphasis mx-2">/</span>
                  <span class="text-error">↓ {{ event.player?.name || '-' }}</span>
                </div>
              </template>

              <!-- Gol, Cartellini o altri eventi -->
              <template v-else>
                <div class="text-body-2 font-weight-bold">
                  {{ event.player?.name || 'Giocatore' }}
                </div>
                <div
                  v-if="event.type === 'Goal' && event.detail !== 'Own Goal' && event.assist?.name"
                  class="text-caption text-medium-emphasis"
                >
                  Assist: {{ event.assist.name }}
                </div>
              </template>
            </div>
          </div>

          <div class="d-flex align-center ga-2">
            <v-chip
              size="x-small"
              :color="getInfoEvento(event).color"
              variant="tonal"
              class="font-weight-bold"
            >
              {{ getInfoEvento(event).etichetta }}
            </v-chip>
            <v-chip
              size="x-small"
              :color="isCasa(event) ? 'primary' : 'secondary'"
              variant="outlined"
            >
              {{ isCasa(event) ? 'CASA' : 'OSPITE' }}
            </v-chip>
          </div>
        </div>
      </v-timeline-item>
    </v-timeline>
  </v-card>
</template>
