<script setup lang="ts">
import axios from 'axios'
import { ref, onMounted } from 'vue'

// Dichiara il tipo degli utenti (opzionale ma consigliato con TypeScript)
interface Utente {
  id: number
  username: string
  password?: string
  role: string
}

const data = ref<Utente[]>([])
const caricamento = ref(true)
const errore = ref<string | null>(null)
let message=""


onMounted(async () => {
  try {
    const response = await axios.get<Utente[]>('http://localhost:8080/api/utenti')
    data.value = response.data
    console.log('Utenti ricevuti:', data.value)
  } catch (err) {
    if(data.value.length == 0)
      errore.value = null;
    else{
    errore.value = 'Impossibile recuperare gli utenti dal backend.'
    console.error('Errore Axios:', err)
    }
  } finally {
    caricamento.value = false
  }
})




const eliminaUtente = async (id:any) => {
    
    try {
        await axios.delete(`http://localhost:8080/api/utenti/elimina/${id}`);
        data.value = data.value.filter(utente => utente.id !== id);
        message = "Utente eliminato con successo"
    } catch (error) {
        console.log(error);
    }
}


</script>

<template>
  <v-container>
    <!-- Stato di caricamento -->
    <v-progress-circular v-if="caricamento" indeterminate color="primary"></v-progress-circular>

    <!-- Messaggio d'errore -->
    <v-alert v-else-if="errore" type="error" variant="tonal" class="mb-4">
      {{ errore }}
    </v-alert>

    <!-- Lista di schede utenti -->
    <div v-else>
      <v-card v-for="utente in data" :key="utente.id" class="mb-4 justify-content-center" elevation="2">
        <v-card-text>
          <div class="text-subtitle-2 text-medium-emphasis mb-1">Utente Registrato</div>

          <div class="text-h5 font-weight-bold mb-2">
            {{ utente.username }} <br>id:{{ utente.id }}
          </div>

          <div class="text-body-2 text-grey-darken-1">
            Password: {{ utente.role }}
          </div>
        </v-card-text>

        <v-card-actions class="">
          <v-btn @click="eliminaUtente(utente.id)" color="deep-purple-accent-4" text="Elimina utente" variant="text"></v-btn>
        </v-card-actions>
      </v-card>

      <v-alert v-if="data.length === 0" type="info" variant="tonal" >
        Nessun utente trovato.
      </v-alert>
      <v-alert v-if="message" class="mt-4" type="info" variant="tonal" :timeout="2000">
      {{ message }}
    </v-alert>
    </div>
  </v-container>
</template>