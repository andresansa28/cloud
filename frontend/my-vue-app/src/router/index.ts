import { createRouter, createWebHistory } from 'vue-router'
import LoginForm from '../features/auth/LoginForm.vue'
import RegisterForm from '../features/auth/RegisterForm.vue'
import UtentiProva from '../features/auth/UtentiProva.vue'
import HomePartite from '../features/stagione-corrente/partite/HomePartite.vue'
import ListaCampionati from '../features/stagione-corrente/competizioni/ListaCampionati.vue'
import DettaglioCompetizione from '../features/stagione-corrente/competizioni/DettaglioCompetizione.vue'
import DettaglioPartita from '../features/stagione-corrente/partite/DettaglioPartita.vue'
import StoricoStatistiche from '../features/storico/StoricoStatistiche.vue'
import DettaglioSquadra from '../features/stagione-corrente/squadre/DettaglioSquadra.vue'
import PreferitiView from '../features/preferiti/PreferitiView.vue'


const router = createRouter({
  history: createWebHistory(),
  routes: [
    { path: '/', redirect: '/login' },
    { path: '/login', component: LoginForm },
    { path: '/register', component: RegisterForm },
    { path: '/utenti', component: UtentiProva },
    { path: '/partite', component: HomePartite},
    { path: '/campionati', component: ListaCampionati },
    { path: '/competizione/:id', component: DettaglioCompetizione},
    { path: '/dettaglioPartita/:id', component: DettaglioPartita},
    { path: '/storico', component: StoricoStatistiche},
    { path: '/squadra/:id', component: DettaglioSquadra},
    { path: '/preferiti', component: PreferitiView}
  ]
})

export default router