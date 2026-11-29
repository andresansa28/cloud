import { createRouter, createWebHistory } from 'vue-router'
import LoginForm from '../components/LoginForm.vue'
import RegisterForm from '../components/RegisterForm.vue'
import UtentiProva from '../components/UtentiProva.vue'
import HomePartite from '../components/HomePartite.vue'
import ListaCampionati from '../components/ListaCampionati.vue'
import DettaglioCompetizione from '../components/DettaglioCompetizione.vue'
import DettaglioPartita from '../components/DettaglioPartita.vue'
import StoricoStatistiche from '../views/StoricoStatistiche.vue'
import DettaglioSquadra from '../views/DettaglioSquadra.vue'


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
    { path: '/squadra/:id', component: DettaglioSquadra}
  ]
})

export default router