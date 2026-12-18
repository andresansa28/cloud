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
  <v-card
    class="auth-card pa-6 pa-sm-8"
    width="100%"
    max-width="460"
    variant="flat"
    border
    rounded="xl"
  >
    <div class="d-flex align-center ga-4 mb-7">
      <v-avatar size="56" color="primary" variant="tonal" rounded="lg">
        <v-icon icon="mdi-soccer" size="30" />
      </v-avatar>
      <div>
        <div class="text-overline text-primary font-weight-bold">CLOUDAPP CALCIO</div>
        <h1 class="text-h5 font-weight-bold mb-1">Bentornato</h1>
        <p class="text-body-2 text-medium-emphasis">Accedi al tuo account.</p>
      </div>
    </div>

    <v-form class="d-flex flex-column ga-2" @submit.prevent="loginUser">
      <v-text-field
        v-model="username"
        label="Username"
        prepend-inner-icon="mdi-account-outline"
        variant="outlined"
        color="primary"
        autocomplete="username"
        rounded="lg"
        required
      />

      <v-text-field
        v-model="password"
        label="Password"
        type="password"
        prepend-inner-icon="mdi-lock-outline"
        variant="outlined"
        color="primary"
        autocomplete="current-password"
        rounded="lg"
        required
      />

      <v-btn
        type="submit"
        color="primary"
        prepend-icon="mdi-login"
        block
        size="large"
        rounded="lg"
        class="mt-2"
        :loading="isLoading"
      >
        Accedi
      </v-btn>

      <v-alert
        v-if="message"
        class="mt-3"
        :type="messageType"
        variant="tonal"
        border="start"
        rounded="lg"
        density="comfortable"
      >
        {{ message }}
      </v-alert>
    </v-form>

    <v-divider class="my-6" />
    <div class="d-flex align-center justify-center flex-wrap ga-1 text-body-2">
      <span class="text-medium-emphasis">Non hai ancora un account?</span>
      <v-btn to="/register" color="secondary" variant="text" size="small">
        Registrati
      </v-btn>
    </div>
  </v-card>
</template>