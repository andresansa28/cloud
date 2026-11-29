<script setup lang="ts">
import { ref } from 'vue'

const username = ref('')
const password = ref('')
const message = ref('')
const messageType = ref<'success' | 'error' | 'info'>('info')
const isLoading = ref(false)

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
      message.value = 'Login effettuato con successo!'
      messageType.value = 'success'
      // Qui potrai fare un redirect tramite vue-router, ad es: router.push('/dashboard')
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