<script setup lang="ts">
import type { ApiFootballLineup } from '../../../../shared/types/ApiFootball'

defineProps<{
  formazioni: ApiFootballLineup[]
}>()

const getInfoRuolo = (pos: string) => {
  switch (pos) {
    case 'G':
      return { label: 'POR', color: 'amber-darken-2' }
    case 'D':
      return { label: 'DIF', color: 'blue-darken-1' }
    case 'M':
      return { label: 'CEN', color: 'green-darken-1' }
    case 'F':
      return { label: 'ATT', color: 'red-darken-1' }
    default:
      return { label: pos || '-', color: 'grey' }
  }
}
</script>

<template>
  <v-card
    v-if="formazioni.length < 2"
    variant="flat"
    border
    rounded="lg"
    class="pa-10 text-center"
  >
    <v-icon icon="mdi-clipboard-text-clock-outline" size="56" color="grey-lighten-1" class="mb-3" />
    <h3 class="text-h6 font-weight-bold mb-1">
      Formazioni ufficiali non ancora disponibili
    </h3>
    <p class="text-body-2 text-medium-emphasis">
      Le distinte ufficiali con titolari, panchina e modulo vengono pubblicate circa 30–45 minuti prima del calcio d'inizio.
    </p>
  </v-card>

  <v-row v-else>
    <v-col v-for="squadra in formazioni" :key="squadra.team.id" cols="12" md="6">
      <v-card variant="flat" border rounded="lg" class="pa-5 h-100">
        <div class="d-flex align-center justify-space-between pb-4 mb-4 border-b">
          <div class="d-flex align-center">
            <v-avatar size="38" rounded="0" class="mr-3 bg-transparent">
              <v-img :src="squadra.team.logo" :alt="squadra.team.name" />
            </v-avatar>
            <div>
              <div class="text-subtitle-1 font-weight-bold lh-1">
                {{ squadra.team.name }}
              </div>
              <div v-if="squadra.coach?.name" class="text-caption text-medium-emphasis">
                All. {{ squadra.coach.name }}
              </div>
            </div>
          </div>

          <v-chip
            v-if="squadra.formation"
            color="primary"
            variant="tonal"
            size="small"
            class="font-weight-bold"
          >
            {{ squadra.formation }}
          </v-chip>
        </div>

        <div class="text-overline text-primary font-weight-bold mb-2">
          Titolari ({{ squadra.startXI.length }})
        </div>
        <v-list density="compact" class="pa-0 mb-5">
          <v-list-item
            v-for="item in squadra.startXI"
            :key="item.player.id"
            class="px-2 rounded-lg"
          >
            <template #prepend>
              <v-avatar size="26" color="grey-lighten-3" class="mr-3 text-caption font-weight-bold">
                {{ item.player.number }}
              </v-avatar>
            </template>

            <v-list-item-title class="text-body-2 font-weight-medium">
              {{ item.player.name }}
            </v-list-item-title>

            <template #append>
              <v-chip
                size="x-small"
                :color="getInfoRuolo(item.player.pos).color"
                variant="tonal"
                class="font-weight-bold"
              >
                {{ getInfoRuolo(item.player.pos).label }}
              </v-chip>
            </template>
          </v-list-item>
        </v-list>

        <v-divider class="mb-4" />
        <div class="text-overline text-medium-emphasis font-weight-bold mb-2">
          Panchina ({{ squadra.substitutes.length }})
        </div>
        <v-list density="compact" class="pa-0">
          <v-list-item
            v-for="item in squadra.substitutes"
            :key="item.player.id"
            class="px-2 rounded-lg"
          >
            <template #prepend>
              <v-avatar size="24" variant="text" class="mr-3 text-caption text-medium-emphasis">
                {{ item.player.number }}
              </v-avatar>
            </template>

            <v-list-item-title class="text-body-2 text-medium-emphasis">
              {{ item.player.name }}
            </v-list-item-title>

            <template #append>
              <span class="text-caption text-medium-emphasis">
                {{ getInfoRuolo(item.player.pos).label }}
              </span>
            </template>
          </v-list-item>
        </v-list>
      </v-card>
    </v-col>
  </v-row>
</template>
