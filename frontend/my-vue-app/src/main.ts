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
    defaultTheme: 'light',
    themes: {
      light: {
        colors: {
          background: '#e2e8e1',
          'on-background': '#24352b',
          surface: '#ffffff',
          'on-surface': '#26382e',
          'surface-variant': '#f0f3ee',
          'on-surface-variant': '#48594e',
          primary: '#356d52',
          'on-primary': '#ffffff',
          secondary: '#826a3a',
          'on-secondary': '#ffffff',
          success: '#3b7856',
          'on-success': '#ffffff',
          info: '#3d758c',
          'on-info': '#ffffff',
          warning: '#946a1b',
          'on-warning': '#ffffff',
          error: '#a74444',
          'on-error': '#ffffff'
        }
      }
    }
  },
})

const app = createApp(App)
app.use(router)
app.use(vuetify)
app.mount('#app')