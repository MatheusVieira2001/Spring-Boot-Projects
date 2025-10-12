import api from './axios'

export function apiLogin(username: string, password: string) {
  return api.post('/auth/signin', { username, password }, {
    headers: { 'Content-Type': 'application/json' }
  })
}

export function apiScheduleTransfer(payload: any) {
  return api.post('/transfers', payload)
}

export function apiCalculateFee(payload: any) {
  return api.post('/transfers/calculate-fee', payload)
}
