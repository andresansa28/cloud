<script setup lang="ts">
import { onMounted, ref } from 'vue'

const backendMessage = ref('Caricamento in corso...')

onMounted(async () => {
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

      <!-- Bottoni di navigazione gestiti da Vue Router tramite la prop "to" -->
      <v-btn variant="text" to="/login">Login</v-btn>
      <v-btn variant="text" to="/register">Registrati</v-btn>
      <v-btn variant="text" to="/utenti">Utenti</v-btn>
      <v-btn variant="text" to="/partite">Partite</v-btn>
      <v-btn variant="text" to="/campionati">Campionati</v-btn>
      <v-btn variant="text" to="/storico">Storico & Stats</v-btn>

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