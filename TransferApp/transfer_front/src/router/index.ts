import { createRouter, createWebHistory } from 'vue-router'
import ScheduleTransfer from '../views/ScheduleTransfer.vue'
import TransferList from '../views/TransferList.vue'
import Login from '../views/Login.vue'

const router = createRouter({
  history: createWebHistory(import.meta.env.BASE_URL),
  routes: [
    { path: '/login', name: 'Login', component: Login },
    { path: '/', redirect: '/home' },
    { path: '/home', name: 'Home', component: ScheduleTransfer },
    { path: '/extrato', name: 'Extrato', component: TransferList },
  ],
})

router.beforeEach((to, from, next) => {
  const publicPages = ['/login']
  const authRequired = !publicPages.includes(to.path)
  const token = localStorage.getItem('token')

  if (to.path === '/login' && token) {
    // Usuário já autenticado, vai direto para tela principal
    return next('/home')
  }
  if (authRequired && !token) {
    // Bloqueia acesso a qualquer rota privada
    return next('/login')
  }
  next()
})

export default router
