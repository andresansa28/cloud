<script setup lang="ts">
import { onMounted, ref } from 'vue'
import { useRouter } from 'vue-router'
import { useAuth } from './shared/composables/useAuth'
import { usePreferiti } from './shared/composables/usePreferiti'

const backendMessage = ref('Caricamento in corso...')
const router = useRouter()
const { utenteCorrente, isLoggato, logout } = useAuth()
const { caricaPreferiti, svuotaPreferiti } = usePreferiti()

const esci = async () => {
  logout()
  svuotaPreferiti()
  await router.push('/')
}

onMounted(async () => {
  if (utenteCorrente.value) {
    void caricaPreferiti().catch((err) => {
      console.error("Errore caricamento preferiti all'avvio:", err)
    })
  }

  try {
    const response = await fetch('http://localhost:8080/api/football')
    if (!response.ok) throw new Error('Errore HTTP')
    backendMessage.value = await response.text()
  } catch (err) {
    backendMessage.value = 'Errore di connessione con Spring Boot!'
  }
})
</script>

<template>
  <v-app>
    <v-app-bar color="primary" density="compact">
      <v-app-bar-title>CloudApp Calcio</v-app-bar-title>

      <v-spacer></v-spacer>

      <v-btn v-if="!isLoggato" variant="text" to="/login">Login</v-btn>
      <v-btn v-if="!isLoggato" variant="text" to="/register">Registrati</v-btn>
      <v-btn v-if="isLoggato" variant="text" prepend-icon="mdi-star-outline" to="/preferiti">
        Preferiti
      </v-btn>
      <v-btn variant="text" to="/utenti">Utenti</v-btn>
      <v-btn variant="text" to="/partite">Partite</v-btn>
      <v-btn variant="text" to="/campionati">Campionati</v-btn>
      <v-btn variant="text" to="/storico">Storico & Stats</v-btn>
      <v-chip v-if="isLoggato" size="small" variant="tonal" class="ml-2">
        {{ utenteCorrente?.username }}
      </v-chip>
      <v-btn v-if="isLoggato" variant="text" @click="esci">Esci</v-btn>

    </v-app-bar>

    <!-- Contenuto Principale Dinamico -->
    <v-main>
      <v-banner color="warning" class="text-center" v-if="backendMessage">
        API Test: {{ backendMessage }}
      </v-banner>

      <v-container class="d-flex justify-center mt-6">
        <router-view></router-view>
      </v-container>
    </v-main>
  </v-app>
</template>