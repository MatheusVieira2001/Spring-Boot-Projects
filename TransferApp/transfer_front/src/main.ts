import 'bootstrap/dist/css/bootstrap.min.css'
import 'bootstrap/dist/js/bootstrap.bundle.min.js'
import { createApp } from 'vue'
import App from './App.vue'
import router from './router'
import { createI18n } from 'vue-i18n'
import pt from './locales/pt'
import es from './locales/es'
import en from './locales/en'

const messages = { pt, es, en }

const i18n = createI18n({
  legacy: false,
  locale: 'pt',
  fallbackLocale: 'pt',
  messages,
})

const app = createApp(App)
app.use(router)
app.use(i18n)
app.mount('#app')
