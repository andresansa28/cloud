<script setup lang="ts">
import { ref } from 'vue'

const username = ref('')
const password = ref('')
const message = ref('')
const isLoading = ref(false)

const registerUser = async () => {
  isLoading.value = true
  message.value = ''
  
  try {
    const response = await fetch('http://localhost:8080/api/auth/register', {
      method: 'POST',
      headers: {
        'Content-Type': 'application/json'
      },
      body: JSON.stringify({ 
        username: username.value, 
        password: password.value,
        role: 'ROLE_USER' 
      })
    })

    if (response.ok) {
      message.value = 'Registrazione completata con successo!'
      username.value = ''
      password.value = ''
    } else {
      message.value = 'Errore durante la registrazione.'
    }
  } catch (err) {
    message.value = 'Errore di connessione al server.'
  } finally {
    isLoading.value = false
  }
}
</script>

<template>
  <v-card class="pa-5" width="400" elevation="4">
    <v-card-title class="text-h5 text-center mb-4">Registrazione</v-card-title>
    
    <v-form @submit.prevent="registerUser">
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
        color="primary" 
        block 
        class="mt-4"
        :loading="isLoading"
      >
        Registrati
      </v-btn>
    </v-form>

    <v-alert v-if="message" class="mt-4" type="info" variant="tonal">
      {{ message }}
    </v-alert>
  </v-card>
</template>