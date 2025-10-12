import axios from 'axios' 
import router from './router'

// Base URL dinâmica: '/' em produção, localhost:8090 só em desenvolvimento
const baseURL = import.meta.env.MODE === 'development' ? 'http://localhost:8180' : ''

const instance = axios.create({
  baseURL,
})

instance.interceptors.request.use(config => {
  const token = localStorage.getItem('token')
  if (token) {
    config.headers = config.headers || {}
    config.headers['Authorization'] = `Bearer ${token}`
  }
  return config
})

instance.interceptors.response.use(
  response => response,
  error => {
    if (error.response && (error.response.status === 403 || error.response.status === 500)) {
      localStorage.removeItem('token')
      router.push('/login')
    }
    return Promise.reject(error)
  }
)

export default instance
