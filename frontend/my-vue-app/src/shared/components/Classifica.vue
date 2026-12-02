<script setup lang="ts">
import type { RigaClassificaUnificata } from '../types/RigaClassificaUnificata';



const props = withDefaults(
  defineProps<{
    righe: RigaClassificaUnificata[]
    selectedTeamId?: number | null
    titolo?: string
    mostraConteggio?: boolean
    mostraLegenda?: boolean
  }>(),
  {
    selectedTeamId: null,
    titolo: '',
    mostraConteggio: false,
    mostraLegenda: true
  }
)

const emit = defineEmits<{
  selectTeam: [riga: RigaClassificaUnificata]
}>()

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

// Gestisce sia "W,D,L" (football-data.org) sia "WDL" (API-Football)
const parseForma = (forma?: string | null): string[] => {
  if (!forma) return []
  return forma.replace(/,/g, '').split('').filter(Boolean)
}
</script>

<template>
  <div>
    <v-card variant="flat" border rounded="lg" class="overflow-hidden">
      <div
        v-if="titolo || mostraConteggio"
        class="d-flex align-center justify-space-between pa-4 pb-3"
      >
        <div v-if="titolo" class="text-overline text-primary font-weight-bold">
          {{ titolo }}
        </div>
        <v-chip v-if="mostraConteggio" color="primary" variant="tonal" size="small">
          {{ righe.length }} squadre
        </v-chip>
      </div>

      <v-table hover density="comfortable">
        <thead>
          <tr>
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
            v-for="riga in righe"
            :key="riga.squadraId"
            class="team-row"
            :class="{ 'selected-row': selectedTeamId === riga.squadraId }"
            tabindex="0"
            role="button"
            :aria-label="`Seleziona ${riga.squadraNome}`"
            @click="emit('selectTeam', riga)"
            @keydown.enter="emit('selectTeam', riga)"
            @keydown.space.prevent="emit('selectTeam', riga)"
          >
            <td class="text-center">
              <v-chip
                size="x-small"
                :color="getColorePosizione(riga.posizione, righe.length)"
                :variant="getColorePosizione(riga.posizione, righe.length) ? 'flat' : 'text'"
                class="font-weight-bold"
              >
                {{ riga.posizione }}
              </v-chip>
            </td>

            <td class="text-left">
              <div class="d-flex align-center py-2">
                <v-avatar size="28" rounded="0" class="mr-3 bg-transparent">
                  <v-img :src="riga.squadraLogo" :alt="riga.squadraNome">
                    <template #error>
                      <v-icon icon="mdi-shield-outline" size="22" color="grey" />
                    </template>
                  </v-img>
                </v-avatar>
                <span class="font-weight-medium text-body-1">
                  {{ riga.squadraNome }}
                </span>
              </div>
            </td>

            <td class="text-center">{{ riga.partiteGiocate }}</td>
            <td class="text-center">{{ riga.vittorie }}</td>
            <td class="text-center">{{ riga.pareggi }}</td>
            <td class="text-center">{{ riga.sconfitte }}</td>
            <td class="text-center d-none d-sm-table-cell text-medium-emphasis">
              {{ riga.golFatti }}
            </td>
            <td class="text-center d-none d-sm-table-cell text-medium-emphasis">
              {{ riga.golSubiti }}
            </td>
            <td class="text-center d-none d-md-table-cell font-weight-medium">
              {{ riga.differenzaReti > 0 ? `+${riga.differenzaReti}` : riga.differenzaReti }}
            </td>
            <td class="text-center">
              <span class="text-body-1 font-weight-bold text-primary">{{ riga.punti }}</span>
            </td>
            <td class="text-center d-none d-lg-table-cell">
              <div v-if="parseForma(riga.forma).length" class="d-flex justify-center ga-1">
                <v-chip
                  v-for="(lettera, idx) in parseForma(riga.forma)"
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
              <span v-else class="text-caption text-medium-emphasis">—</span>
            </td>
          </tr>
        </tbody>
      </v-table>
    </v-card>

    <div
      v-if="mostraLegenda"
      class="d-flex align-center flex-wrap ga-4 mt-4 text-caption text-medium-emphasis"
    >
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
  </div>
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

.selected-row {
  background-color: rgba(var(--v-theme-primary), 0.14);
}
</style>