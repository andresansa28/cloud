<script setup lang="ts">
import { onMounted, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { useAuth } from './shared/composables/useAuth'
import { usePreferiti } from './shared/composables/usePreferiti'

const backendMessage = ref('Caricamento in corso...')
const menuMobileAperto = ref(false)
const route = useRoute()
const router = useRouter()
const { utenteCorrente, isLoggato, logout } = useAuth()
const { caricaPreferiti, svuotaPreferiti } = usePreferiti()

const vociNavigazione = [
  { titolo: 'Partite', icona: 'mdi-soccer-field', rotta: '/partite' },
  { titolo: 'Campionati', icona: 'mdi-trophy-outline', rotta: '/campionati' },
  { titolo: 'Statistiche', icona: 'mdi-chart-box-outline', rotta: '/storico' },
  { titolo: 'Utenti', icona: 'mdi-account-group-outline', rotta: '/utenti' }
]

const rottaAttiva = (rotta: string) =>
  route.path === rotta ||
  (rotta === '/campionati' && route.path.startsWith('/competizione/'))

const esci = async () => {
  menuMobileAperto.value = false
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
    <v-app-bar class="football-navbar" height="76" flat>
      <div class="navbar-inner">
        <router-link to="/partite" class="brand-link" aria-label="CloudApp Calcio, vai alle partite">
          <span class="brand-mark">
            <v-icon icon="mdi-soccer" size="26" />
          </span>
          <span class="brand-copy">
            <span class="brand-name">CloudApp <strong>Calcio</strong></span>
            <span class="brand-caption">Il gioco, letto meglio</span>
          </span>
        </router-link>

        <nav class="desktop-nav" aria-label="Navigazione principale">
          <v-btn
            v-for="voce in vociNavigazione"
            :key="voce.rotta"
            :to="voce.rotta"
            :prepend-icon="voce.icona"
            variant="text"
            :class="['nav-link', { 'nav-link--active': rottaAttiva(voce.rotta) }]"
          >
            {{ voce.titolo }}
          </v-btn>
        </nav>

        <div class="navbar-actions">
          <template v-if="isLoggato">
            <v-btn
              to="/preferiti"
              prepend-icon="mdi-star"
              variant="flat"
              class="favorites-button"
              aria-label="Apri i preferiti"
            >
              <span class="favorites-label">Preferiti</span>
            </v-btn>

            <v-divider vertical class="account-divider" />

            <div class="user-identity">
              <v-avatar size="34" class="user-avatar">
                <v-icon icon="mdi-account" size="19" />
              </v-avatar>
              <span class="user-name">{{ utenteCorrente?.username }}</span>
            </div>

            <v-tooltip text="Esci">
              <template #activator="{ props }">
                <v-btn
                  v-bind="props"
                  icon="mdi-logout"
                  variant="text"
                  class="logout-button"
                  aria-label="Esci"
                  @click="esci"
                />
              </template>
            </v-tooltip>
          </template>

          <template v-else>
            <v-btn to="/register" variant="text" class="register-button">
              Registrati
            </v-btn>
            <v-btn
              to="/login"
              prepend-icon="mdi-login"
              variant="flat"
              class="login-button"
            >
              Accedi
            </v-btn>
          </template>

          <v-menu v-model="menuMobileAperto" location="bottom end" offset="12">
            <template #activator="{ props }">
              <v-btn
                v-bind="props"
                icon="mdi-menu"
                variant="text"
                class="mobile-menu-button"
                aria-label="Apri il menu di navigazione"
              />
            </template>

            <v-list class="mobile-nav-menu" nav>
              <v-list-item
                v-for="voce in vociNavigazione"
                :key="voce.rotta"
                :to="voce.rotta"
                :prepend-icon="voce.icona"
                :title="voce.titolo"
                :active="rottaAttiva(voce.rotta)"
                @click="menuMobileAperto = false"
              />
              <template v-if="isLoggato">
                <v-divider class="my-2" />
                <v-list-item
                  to="/preferiti"
                  prepend-icon="mdi-star-outline"
                  title="Preferiti"
                  @click="menuMobileAperto = false"
                />
                <v-list-item
                  prepend-icon="mdi-logout"
                  title="Esci"
                  @click="esci"
                />
              </template>
              <template v-else>
                <v-divider class="my-2" />
                <v-list-item
                  to="/login"
                  prepend-icon="mdi-login"
                  title="Accedi"
                  @click="menuMobileAperto = false"
                />
                <v-list-item
                  to="/register"
                  prepend-icon="mdi-account-plus-outline"
                  title="Registrati"
                  @click="menuMobileAperto = false"
                />
              </template>
            </v-list>
          </v-menu>
        </div>
      </div>
    </v-app-bar>

    <!-- Contenuto Principale Dinamico -->
    <v-main>
      <v-alert
        v-if="backendMessage"
        color="info"
        variant="tonal"
        density="compact"
        border="start"
        icon="mdi-cloud-outline"
        class="api-status mx-auto mt-4"
      >
        Backend: {{ backendMessage }}
      </v-alert>

      <v-container class="d-flex justify-center mt-6">
        <router-view></router-view>
      </v-container>
    </v-main>
  </v-app>
</template>

<style scoped>
.football-navbar {
  color: #243b2e;
  background:
    radial-gradient(ellipse at 18% -85%, rgba(91, 143, 99, 0.12), transparent 58%),
    linear-gradient(112deg, #e5ece3 0%, #eef2ea 55%, #e8eee5 100%);
  border-bottom: 1px solid rgba(49, 87, 61, 0.15);
  box-shadow: 0 8px 24px rgba(31, 60, 44, 0.08);
}

.navbar-inner {
  display: flex;
  align-items: center;
  width: 100%;
  max-width: 1380px;
  height: 100%;
  margin: 0 auto;
  padding: 0 28px;
  box-sizing: border-box;
  gap: 30px;
}

.brand-link {
  display: inline-flex;
  align-items: center;
  flex: 0 0 auto;
  gap: 11px;
  color: inherit;
  text-decoration: none;
}

.brand-mark {
  display: grid;
  width: 42px;
  height: 42px;
  place-items: center;
  color: #f4f8f2;
  background: linear-gradient(145deg, #467d5d, #2f654a);
  border: 1px solid rgba(255, 255, 255, 0.32);
  border-radius: 14px;
  box-shadow: 0 5px 14px rgba(47, 101, 74, 0.18);
  transform: rotate(-5deg);
}

.brand-copy {
  display: flex;
  flex-direction: column;
  line-height: 1.15;
}

.brand-name {
  color: #243b2e;
  font-size: 16px;
  font-weight: 650;
  letter-spacing: 0.1px;
  white-space: nowrap;
}

.brand-name strong {
  color: #3e7659;
  font-weight: 750;
}

.brand-caption {
  margin-top: 4px;
  color: #687c70;
  font-size: 10px;
  font-weight: 600;
  letter-spacing: 1.35px;
  text-transform: uppercase;
  white-space: nowrap;
}

.desktop-nav {
  display: flex;
  align-items: center;
  justify-content: center;
  flex: 1 1 auto;
  gap: 3px;
}

.nav-link {
  position: relative;
  min-width: 0;
  padding: 0 13px;
  color: #52675b;
  font-size: 13px;
  font-weight: 550;
  letter-spacing: 0.05px;
  text-transform: none;
  transition: color 160ms ease, background-color 160ms ease;
}

.nav-link:hover {
  color: #294735;
  background: rgba(46, 102, 70, 0.07);
}

.nav-link--active {
  color: #2f684d;
  background: rgba(130, 201, 154, 0.2);
}

.nav-link--active::after {
  position: absolute;
  right: 14px;
  bottom: 3px;
  left: 14px;
  height: 2px;
  background: #356d52;
  border-radius: 2px;
  content: '';
}

.navbar-actions {
  display: flex;
  align-items: center;
  flex: 0 0 auto;
  gap: 11px;
}

.favorites-button {
  min-height: 38px;
  padding: 0 15px;
  color: #28523a;
  background: #dcebd4;
  border-radius: 12px;
  font-size: 13px;
  font-weight: 700;
  letter-spacing: 0;
  text-transform: none;
  box-shadow: 0 4px 14px rgba(53, 109, 82, 0.16);
}

.favorites-button:hover {
  background: #d0e4c5;
}

.account-divider {
  height: 28px;
  border-color: rgba(40, 75, 53, 0.16);
}

.user-identity {
  display: flex;
  align-items: center;
  gap: 9px;
  max-width: 170px;
}

.user-avatar {
  color: #356d52;
  background: rgba(130, 201, 154, 0.2);
  border: 1px solid rgba(53, 109, 82, 0.18);
}

.user-name {
  overflow: hidden;
  color: #30463a;
  font-size: 13px;
  font-weight: 600;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.logout-button {
  width: 38px;
  height: 38px;
  color: #52675b;
  border-radius: 12px;
}

.logout-button:hover {
  color: #294735;
  background: rgba(46, 102, 70, 0.08);
}

.register-button {
  color: #52675b;
  font-size: 13px;
  font-weight: 600;
  letter-spacing: 0;
  text-transform: none;
}

.register-button:hover {
  color: #294735;
  background: rgba(46, 102, 70, 0.07);
}

.login-button {
  min-height: 40px;
  padding: 0 17px;
  color: #f7fbf7;
  background: #356d52;
  border: 1px solid rgba(53, 109, 82, 0.2);
  border-radius: 12px;
  font-size: 13px;
  font-weight: 700;
  letter-spacing: 0;
  text-transform: none;
  box-shadow: 0 5px 16px rgba(53, 109, 82, 0.16);
}

.login-button:hover {
  background: #2d6048;
}

.mobile-menu-button {
  display: none;
  color: #42594b;
  border: 1px solid rgba(40, 75, 53, 0.16);
  border-radius: 12px;
}

.mobile-nav-menu {
  min-width: 230px;
  padding: 8px;
  border: 1px solid rgba(40, 75, 53, 0.14);
  border-radius: 16px;
  box-shadow: 0 14px 32px rgba(31, 60, 44, 0.14);
}

.api-status {
  max-width: 1080px;
  border-radius: 12px;
}

@media (max-width: 1100px) {
  .navbar-inner {
    gap: 18px;
    padding-right: 20px;
    padding-left: 20px;
    justify-content: space-between;
  }

  .desktop-nav,
  .register-button,
  .login-button {
    display: none;
  }

  .navbar-actions {
    gap: 8px;
    margin-left: auto;
  }

  .mobile-menu-button {
    display: inline-flex;
  }
}

@media (max-width: 480px) {
  .navbar-inner {
    padding-right: 14px;
    padding-left: 14px;
  }

  .brand-mark {
    width: 38px;
    height: 38px;
    border-radius: 12px;
  }

  .brand-name {
    font-size: 14px;
  }

  .brand-caption {
    font-size: 9px;
    letter-spacing: 1px;
  }

  .navbar-actions {
    gap: 5px;
  }

  .favorites-button {
    width: 38px;
    min-width: 38px;
    height: 38px;
    padding: 0;
  }

  .favorites-label,
  .user-name,
  .account-divider {
    display: none;
  }
}

@media (prefers-reduced-motion: reduce) {
  .nav-link {
    transition: none;
  }
}
</style>