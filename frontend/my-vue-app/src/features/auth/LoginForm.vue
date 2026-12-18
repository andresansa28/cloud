<script setup lang="ts">
import { ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { useAuth } from '../../shared/composables/useAuth'
import { usePreferiti } from '../../shared/composables/usePreferiti'
import type { UtenteResponseDto } from '../../shared/types/BackendDto'

const username = ref('')
const password = ref('')
const message = ref('')
const messageType = ref<'success' | 'error' | 'info'>('info')
const isLoading = ref(false)
const route = useRoute()
const router = useRouter()
const { impostaUtente } = useAuth()
const { caricaPreferiti } = usePreferiti()

const isUtenteResponseDto = (valore: unknown): valore is UtenteResponseDto =>
  typeof valore === 'object' &&
  valore !== null &&
  'id' in valore &&
  typeof valore.id === 'number' &&
  'username' in valore &&
  typeof valore.username === 'string' &&
  Boolean(valore.username)

const loginUser = async () => {
  isLoading.value = true
  message.value = ''
  
  try {
    // Spring Security formLogin richiede i dati come form URL-encoded
    const params = new URLSearchParams()
    params.append('username', username.value)
    params.append('password', password.value)

    const response = await fetch('http://localhost:8080/api/auth/login', {
      method: 'POST',
      headers: {
        'Content-Type': 'application/x-www-form-urlencoded'
      },
      body: params,
      credentials: 'include' // Fondamentale per ricevere e salvare il cookie di sessione
    })

    if (response.ok) {
      let data: unknown
      try {
        data = await response.json()
      } catch {
        message.value = 'Risposta non valida dal server durante il login.'
        messageType.value = 'error'
        return
      }

      if (!isUtenteResponseDto(data)) {
        message.value = 'Risposta non valida dal server durante il login.'
        messageType.value = 'error'
        return
      }

      impostaUtente(data)
      try {
        await caricaPreferiti(true)
      } catch (err) {
        console.error('Errore caricamento preferiti dopo il login:', err)
      }

      const redirect = route.query.redirect
      const destinazione =
        typeof redirect === 'string' && redirect.startsWith('/') && !redirect.startsWith('//')
          ? redirect
          : '/preferiti'
      await router.replace(destinazione)
    } else if (response.status === 401) {
      message.value = 'Credenziali non valide. Riprova.'
      messageType.value = 'error'
    } else {
      message.value = 'Errore durante il login.'
      messageType.value = 'error'
    }
  } catch (err) {
    message.value = 'Errore di connessione al server.'
    messageType.value = 'error'
  } finally {
    isLoading.value = false
  }
}
</script>

<template>
  <v-card class="pa-5" width="400" elevation="4">
    <v-card-title class="text-h5 text-center mb-4">Accesso</v-card-title>
    
    <v-form @submit.prevent="loginUser">
      <v-text-field
        v-model="username"
        label="Username"
        variant="outlined"
        required
      ></v-text-field>

      <v-text-field
        v-model="password"
        label="Password"
        type="password"
        variant="outlined"
        required
      ></v-text-field>

      <v-btn 
        type="submit" 
        color="success" 
        block 
        class="mt-4"
        :loading="isLoading"
      >
        Accedi
      </v-btn>
    </v-form>

    <v-alert v-if="message" class="mt-4" :type="messageType" variant="tonal">
      {{ message }}
    </v-alert>
  </v-card>
</template>