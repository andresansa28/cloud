<script setup lang="ts">
import { ref } from 'vue'

const username = ref('')
const password = ref('')
const message = ref('')
const messageType = ref<'success' | 'error'>('success')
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
      messageType.value = 'success'
      username.value = ''
      password.value = ''
    } else {
      message.value = 'Errore durante la registrazione.'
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
        <v-icon icon="mdi-account-plus-outline" size="28" />
      </v-avatar>
      <div>
        <div class="text-overline text-primary font-weight-bold">CLOUDAPP CALCIO</div>
        <h1 class="text-h5 font-weight-bold mb-1">Crea il tuo account</h1>
        <p class="text-body-2 text-medium-emphasis">Segui squadre e competizioni che ti interessano.</p>
      </div>
    </div>

    <v-form class="d-flex flex-column ga-2" @submit.prevent="registerUser">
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
        autocomplete="new-password"
        rounded="lg"
        required
      />

      <v-btn
        type="submit"
        color="primary"
        prepend-icon="mdi-account-plus-outline"
        block
        size="large"
        rounded="lg"
        class="mt-2"
        :loading="isLoading"
      >
        Crea account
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
      <span class="text-medium-emphasis">Hai già un account?</span>
      <v-btn to="/login" color="secondary" variant="text" size="small">
        Accedi
      </v-btn>
    </div>
  </v-card>
</template>