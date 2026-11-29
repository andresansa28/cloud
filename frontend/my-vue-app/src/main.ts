import { createApp } from 'vue'
import './style.css'
import App from './App.vue'
import router from './router/index.ts'

// Vuetify
import 'vuetify/styles'
import { createVuetify } from 'vuetify'
import * as components from 'vuetify/components'
import * as directives from 'vuetify/directives'
import '@mdi/font/css/materialdesignicons.css' // Icone Material Design

const vuetify = createVuetify({
  components,
  directives,
  theme: {
    defaultTheme: 'dark', // o 'light' a seconda delle tue preferenze
  },
})

const app = createApp(App)
app.use(router)
app.use(vuetify)
app.mount('#app')