<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { useI18n } from 'vue-i18n'

const isLogged = ref(!!localStorage.getItem('token'))
const route = useRoute()
const router = useRouter()
const { locale, t } = useI18n()

function checkLogin() {
  isLogged.value = !!localStorage.getItem('token')
}

function logout() {
  localStorage.removeItem('token')
  router.push('/login')
}

function goTo(path: string) {
  if (route.path !== path) router.push(path)
}

function changeLang(lang: string) {
  locale.value = lang
}

onMounted(() => {
  router.afterEach(() => {
    checkLogin()
  })
})
</script>

<template>
  <div>
    <!-- Navbar moderna -->
    <nav v-if="isLogged" class="navbar navbar-expand-lg navbar-dark bg-primary">
      <div class="container">
        <a class="navbar-brand fw-bold fs-4" @click.prevent="goTo('/home')" href="#">💸 ATransfer</a>
        <button class="navbar-toggler" type="button" data-bs-toggle="collapse" data-bs-target="#navbarNav" aria-controls="navbarNav" aria-expanded="false" aria-label="Toggle navigation">
          <span class="navbar-toggler-icon"></span>
        </button>
        <div class="collapse navbar-collapse" id="navbarNav">
          <ul class="navbar-nav ms-auto align-items-center">
            <li class="nav-item me-2">
              <select class="form-select form-select-sm"  v-model="locale">
                <option value="pt">Português</option>
                <option value="es">Español</option>
                <option value="en">English</option>
              </select>
            </li>
            <li class="nav-item d-flex align-items-center">
              <span class="me-3 text-white-50">Usuário</span>
              <button @click="logout" class="btn btn-outline-light btn-sm">{{ $t('menu.logout') }}</button>
            </li>
          </ul>
        </div>
      </div>
    </nav>
    <div v-if="isLogged" class="bg-white border-bottom shadow-sm">
      <div class="container">
        <div class="nav nav-tabs justify-content-center flex-nowrap">
          <a :class="['nav-link', route.path === '/home' ? 'active fw-bold' : '']" @click.prevent="goTo('/home')" href="#">{{ $t('menu.transfer') }}</a>
          <a :class="['nav-link', route.path === '/extrato' ? 'active fw-bold' : '']" @click.prevent="goTo('/extrato')" href="#">{{ $t('menu.extract') }}</a>
        </div>
      </div>
    </div>
    <div class="container mt-4 mb-5" :class="{ 'bg-white rounded shadow-sm p-4': isLogged }">
      <router-view />
    </div>
  </div>
</template>

<style>
/* Estilo global para o background padrão */
body {
  /*background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);*/
  background: #f8f9fa;
  min-height: 100vh;
  margin: 0;
  padding: 0;
}
</style>

<style scoped>
.navbar-nav .nav-item .btn {
  margin-left: 0.5rem;
}
.bg-light {
  background: linear-gradient(120deg, #fcfcfc 70%, #e3f2fd 100%);
}
.card {
  border-radius: 1.4rem;
}
.btn-lg {
  border-radius: 0.75rem;
  box-shadow: 0 2px 12px rgba(33,37,41,0.04);
  transition: transform 0.09s;
}
.btn-lg:active {
  transform: scale(0.98);
}
.nav-tabs .nav-link.active {
  background-color: #e3f2fd;
  border-color: #e3f2fd #e3f2fd #fff;
  color: #0d6efd;
}
</style>
