<template>
  <div class="schedule-container">
    <div class="page-header">
      <div class="header-content">
        <div class="header-icon">
          <svg width="32" height="32" viewBox="0 0 24 24" fill="none" xmlns="http://www.w3.org/2000/svg">
            <path d="M12 2L2 7L12 12L22 7L12 2Z" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"/>
            <path d="M2 17L12 22L22 17" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"/>
            <path d="M2 12L12 17L22 12" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"/>
          </svg>
        </div>
        <div class="header-text">
          <h1 class="page-title">{{ $t('agendar.title') }}</h1> 
        </div>
      </div>
    </div>

    <div class="form-container">
      <form @submit.prevent="submitTransfer" class="schedule-form">
        <div class="form-section"> 
          
          <div class="form-row">
            <div class="form-group">
              <label for="sourceAccount" class="form-label">
                <svg width="16" height="16" viewBox="0 0 24 24" fill="none" xmlns="http://www.w3.org/2000/svg">
                  <path d="M20 21V19C20 17.9391 19.5786 16.9217 18.8284 16.1716C18.0783 15.4214 17.0609 15 16 15H8C6.93913 15 5.92172 15.4214 5.17157 16.1716C4.42143 16.9217 4 17.9391 4 19V21" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"/>
                  <circle cx="12" cy="7" r="4" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"/>
                </svg>
                {{ $t('agendar.origem') }}
              </label>
              <div class="input-group">
                <input
                  ref="sourceAccountInput"
                  id="sourceAccount"
                  v-model="form.sourceAccount"
                  type="text"
                  class="form-input"
                  :class="{'is-invalid': invalidAccount}"
                  required
                  :placeholder="$t('agendar.placeholderOrigem')"
                  maxlength="10"
                  :autofocus="invalidAccount"
                  @keydown.enter.prevent="invalidAccount && focusOrigem()"
                >
                <div class="input-icon">
                  <svg width="20" height="20" viewBox="0 0 24 24" fill="none" xmlns="http://www.w3.org/2000/svg">
                    <rect x="2" y="3" width="20" height="14" rx="2" ry="2" stroke="currentColor" stroke-width="2"/>
                    <line x1="8" y1="21" x2="16" y2="21" stroke="currentColor" stroke-width="2"/>
                    <line x1="12" y1="17" x2="12" y2="21" stroke="currentColor" stroke-width="2"/>
                  </svg>
                </div>
              </div>
              <div class="invalid-feedback" v-if="invalidAccount">
                {{ $t('agendar.contasIguais') }}
              </div>
            </div>

            <div class="form-group">
              <label for="destinationAccount" class="form-label">
                <svg width="16" height="16" viewBox="0 0 24 24" fill="none" xmlns="http://www.w3.org/2000/svg">
                  <path d="M20 21V19C20 17.9391 19.5786 16.9217 18.8284 16.1716C18.0783 15.4214 17.0609 15 16 15H8C6.93913 15 5.92172 15.4214 5.17157 16.1716C4.42143 16.9217 4 17.9391 4 19V21" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"/>
                  <circle cx="12" cy="7" r="4" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"/>
                </svg>
                {{ $t('agendar.destino') }}
              </label>
              <div class="input-group">
                <input 
                  id="destinationAccount" 
                  v-model="form.destinationAccount" 
                  type="text" 
                  class="form-input" 
                  required 
                  :placeholder="$t('agendar.placeholderDestino')" 
                  maxlength="10" 
                  @blur="validateAccounts"
                >
                <div class="input-icon">
                  <svg width="20" height="20" viewBox="0 0 24 24" fill="none" xmlns="http://www.w3.org/2000/svg">
                    <path d="M17 21V19C17 17.9391 16.5786 16.9217 15.8284 16.1716C15.0783 15.4214 14.0609 15 13 15H5C3.93913 15 2.92172 15.4214 2.17157 16.1716C1.42143 16.9217 1 17.9391 1 19V21" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"/>
                    <circle cx="9" cy="7" r="4" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"/>
                    <path d="M23 21V19C23 18.1645 22.7155 17.3541 22.2094 16.6977C21.7033 16.0413 20.9999 15.5719 20.2 15.36" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"/>
                    <path d="M16 3.13C16.8604 3.35031 17.623 3.85071 18.1676 4.55232C18.7122 5.25392 19.0078 6.11683 19.0078 7.005C19.0078 7.89317 18.7122 8.75608 18.1676 9.45768C17.623 10.1593 16.8604 10.6597 16 10.88" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"/>
                  </svg>
                </div>
              </div>
            </div>
          </div>

          <div class="form-row">
            <div class="form-group">
              <label for="amount" class="form-label">
                <svg width="16" height="16" viewBox="0 0 24 24" fill="none" xmlns="http://www.w3.org/2000/svg">
                  <line x1="12" y1="1" x2="12" y2="23" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"/>
                  <path d="M17 5H9.5C8.57174 5 7.6815 5.36875 7.02513 6.02513C6.36875 6.6815 6 7.57174 6 8.5C6 9.42826 6.36875 10.3185 7.02513 10.9749C7.6815 11.6312 8.57174 12 9.5 12H14.5C15.4283 12 16.3185 12.3687 16.9749 13.0251C17.6312 13.6815 18 14.5717 18 15.5C18 16.4283 17.6312 17.3185 16.9749 17.9749C16.3185 18.6312 15.4283 19 14.5 19H6" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"/>
                </svg>
                {{ $t('agendar.valor') }}
              </label>
              <div class="input-group">
                <input 
                  id="amount" 
                  v-model.number="form.amount" 
                  type="number" 
                  min="0.01" 
                  step="0.01" 
                  class="form-input" 
                  required
                  :placeholder="$t('agendar.placeholderValor')"
                >
                <div class="input-icon">
                  <svg width="20" height="20" viewBox="0 0 24 24" fill="none" xmlns="http://www.w3.org/2000/svg">
                    <circle cx="12" cy="12" r="10" stroke="currentColor" stroke-width="2"/>
                    <path d="M16 8L8 16" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"/>
                    <path d="M8 8L16 16" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"/>
                  </svg>
                </div>
              </div>
            </div>

            <div class="form-group">
              <label for="transferDate" class="form-label">
                <svg width="16" height="16" viewBox="0 0 24 24" fill="none" xmlns="http://www.w3.org/2000/svg">
                  <rect x="3" y="4" width="18" height="18" rx="2" ry="2" stroke="currentColor" stroke-width="2"/>
                  <line x1="16" y1="2" x2="16" y2="6" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"/>
                  <line x1="8" y1="2" x2="8" y2="6" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"/>
                  <line x1="3" y1="10" x2="21" y2="10" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"/>
                </svg>
                {{ $t('agendar.data') }}
              </label>
              <div class="input-group">
                <input 
                  id="transferDate" 
                  v-model="form.transferDate" 
                  type="date" 
                  class="form-input" 
                  required 
                  :min="today"
                >
                <div class="input-icon">
                  <svg width="20" height="20" viewBox="0 0 24 24" fill="none" xmlns="http://www.w3.org/2000/svg">
                    <rect x="3" y="4" width="18" height="18" rx="2" ry="2" stroke="currentColor" stroke-width="2"/>
                    <line x1="16" y1="2" x2="16" y2="6" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"/>
                    <line x1="8" y1="2" x2="8" y2="6" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"/>
                    <line x1="3" y1="10" x2="21" y2="10" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"/>
                  </svg>
                </div>
              </div>
            </div>
          </div>
        </div>

        <div class="form-section">
          <h3 class="section-title">{{ $t('agendar.resumo') }}</h3>
          
          <div class="summary-card">
            <div class="summary-item">
              <span class="summary-label">{{ $t('agendar.taxa') }}</span>
              <span class="summary-value tax">
                {{ tax !== null ? tax.toLocaleString(locale, { style: 'currency', currency: currency }) : '...' }}
              </span>
            </div>
            <div class="summary-item">
              <span class="summary-label">{{ $t('agendar.valorTotal') }}</span>
              <span class="summary-value total">
                {{ form.amount && tax !== null ? (form.amount + tax).toLocaleString(locale, { style: 'currency', currency: currency }) : 'R$ 0,00' }}
              </span>
            </div>
          </div>
        </div>

        <div class="form-actions">
          <button type="submit" class="submit-button" :disabled="!taxValid || invalidAccount">
            <svg width="20" height="20" viewBox="0 0 24 24" fill="none" xmlns="http://www.w3.org/2000/svg">
              <path d="M9 12L11 14L15 10" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"/>
              <path d="M21 12C21 16.9706 16.9706 21 12 21C7.02944 21 3 16.9706 3 12C3 7.02944 7.02944 3 12 3C16.9706 3 21 7.02944 21 12Z" stroke="currentColor" stroke-width="2"/>
            </svg>
            {{ $t('agendar.agendar') }}
          </button>
        </div>
      </form>
    </div>

    <!-- Toast de alerta -->
    <div v-if="alertShow" class="toast-container">
      <div class="toast show">
        <div class="toast-content">
          <div class="toast-icon">
            <svg width="20" height="20" viewBox="0 0 24 24" fill="none" xmlns="http://www.w3.org/2000/svg">
              <circle cx="12" cy="12" r="10" stroke="currentColor" stroke-width="2"/>
              <line x1="15" y1="9" x2="9" y2="15" stroke="currentColor" stroke-width="2"/>
              <line x1="9" y1="9" x2="15" y2="15" stroke="currentColor" stroke-width="2"/>
            </svg>
          </div>
          <div class="toast-message">{{ alertMsg }}</div>
          <button type="button" class="toast-close" @click="alertShow = false">
            <svg width="16" height="16" viewBox="0 0 24 24" fill="none" xmlns="http://www.w3.org/2000/svg">
              <line x1="18" y1="6" x2="6" y2="18" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"/>
              <line x1="6" y1="6" x2="18" y2="18" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"/>
            </svg>
          </button>
        </div>
      </div>
    </div>
  </div>
</template>
<script setup lang="ts">
import { ref, watch, onMounted, nextTick } from 'vue'
import { useI18n } from 'vue-i18n'
import { apiScheduleTransfer, apiCalculateFee } from '../api'

const { t, locale } = useI18n()
const today = new Date().toISOString().substring(0, 10)
const sourceAccountInput = ref<HTMLInputElement | null>(null)

const form = ref({
  sourceAccount: '',
  destinationAccount: '',
  amount: null as number|null,
  transferDate: today
})
const tax = ref<number|null>(null)
const taxValid = ref(false)
const alertShow = ref(false)
const alertMsg = ref('')
const invalidAccount = ref(false)
const currency = locale.value === 'en' ? 'USD' : (locale.value === 'es' ? 'EUR' : 'BRL')

onMounted(() => {
  form.value.transferDate = today
})

function showToast(msg: string) {
  alertMsg.value = msg
  alertShow.value = true
  setTimeout(() => { alertShow.value = false }, 3500)
}

function focusOrigem() {
  nextTick(() => {
    sourceAccountInput.value?.focus()
  })
}

function validateAccounts() {
  const sameAccount =
    form.value.sourceAccount &&
    form.value.destinationAccount &&
    form.value.sourceAccount === form.value.destinationAccount

  invalidAccount.value = Boolean(sameAccount)

  if (invalidAccount.value) {
    showToast(t('agendar.contasIguais'))
    focusOrigem()
  }
}


watch(
  () => [form.value.sourceAccount, form.value.destinationAccount, form.value.amount, form.value.transferDate],
  async ([origem, destino, valor, data]) => { 
    invalidAccount.value = Boolean(origem && destino && origem === destino) 
    if (invalidAccount.value) {
      showToast(t('agendar.contasIguais'))
      focusOrigem()
      tax.value = null
      taxValid.value = false
      return
    }
    if (origem && destino && valor && data) {
      try {
        const res = await apiCalculateFee({
          ...form.value,
          schedulingDate: today
        })
        tax.value = res.data
        taxValid.value = tax.value !== null && tax.value >= 0
      } catch {
        tax.value = null
        taxValid.value = false
        showToast(t('agendar.taxaInvalida'))
      }
    } else {
      tax.value = null
      taxValid.value = false
    }
  },
  { immediate: true }
)

function submitTransfer() {
  if (invalidAccount.value) {
    alert(t('agendar.contasIguais'))
    focusOrigem()
    return
  }

  if (!taxValid.value || tax.value === null) {
    alert(t('agendar.taxaInvalida'))
    return
  }

  apiScheduleTransfer({
    ...form.value,
    tax: tax.value,
    schedulingDate: today
  })
    .then(() => {
      alert(t('agendar.sucesso'))
      form.value = { 
        sourceAccount: '', 
        destinationAccount: '', 
        amount: null, 
        transferDate: today 
      }
      tax.value = null
      taxValid.value = false
    })
    .catch(() => {
      alert(t('agendar.erro'))
    })
}

</script>

<style scoped>
.schedule-container {
  max-width: 800px;
  margin: 0 auto;
  padding: 0 20px;
}

.page-header {
  margin-bottom: 40px;
  padding: 32px 0;
  border-bottom: 1px solid #e5e7eb;
}

.header-content {
  display: flex;
  align-items: center;
  gap: 20px;
}

.header-icon {
  width: 72px;
  height: 72px;
  background: linear-gradient(135deg, #667eea, #764ba2);
  border-radius: 20px;
  display: flex;
  align-items: center;
  justify-content: center;
  color: white;
  box-shadow: 0 10px 20px rgba(102, 126, 234, 0.2);
}

.page-title {
  font-size: 36px;
  font-weight: 700;
  color: #1a1a1a;
  margin: 0 0 8px 0;
  background: linear-gradient(135deg, #667eea, #764ba2);
  -webkit-background-clip: text;
  -webkit-text-fill-color: transparent;
  background-clip: text;
}

.page-subtitle {
  color: #6b7280;
  font-size: 18px;
  margin: 0;
  font-weight: 400;
}

.form-container {
  background: white;
  border-radius: 24px;
  padding: 40px;
  box-shadow: 0 10px 30px rgba(0, 0, 0, 0.1);
  border: 1px solid #f3f4f6;
}

.schedule-form {
  display: flex;
  flex-direction: column;
  gap: 32px;
}

.form-section {
  display: flex;
  flex-direction: column;
  gap: 24px;
}

.section-title {
  font-size: 20px;
  font-weight: 600;
  color: #374151;
  margin: 0;
  padding-bottom: 12px;
  border-bottom: 2px solid #f3f4f6;
}

.form-row {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 24px;
}

.form-group {
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.form-label {
  display: flex;
  align-items: center;
  gap: 8px;
  font-weight: 600;
  color: #374151;
  font-size: 14px;
}

.form-label svg {
  color: #6b7280;
}

.input-group {
  position: relative;
  display: flex;
  align-items: center;
}

.input-icon {
  position: absolute;
  right: 16px;
  color: #9ca3af;
  z-index: 1;
}

.form-input {
  width: 100%;
  padding: 16px 48px 16px 16px;
  border: 2px solid #e5e7eb;
  border-radius: 12px;
  font-size: 16px;
  background: #fff;
  transition: all 0.3s ease;
  outline: none;
}

.form-input:focus {
  border-color: #667eea;
  box-shadow: 0 0 0 3px rgba(102, 126, 234, 0.1);
}

.form-input.is-invalid {
  border-color: #dc2626;
  box-shadow: 0 0 0 3px rgba(220, 38, 38, 0.1);
}

.form-input::placeholder {
  color: #9ca3af;
}

.invalid-feedback {
  color: #dc2626;
  font-size: 14px;
  font-weight: 500;
  margin-top: 4px;
}

.summary-card {
  background: #f8fafc;
  border: 1px solid #e2e8f0;
  border-radius: 16px;
  padding: 24px;
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.summary-item {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 12px 0;
  border-bottom: 1px solid #e2e8f0;
}

.summary-item:last-child {
  border-bottom: none;
  font-weight: 700;
}

.summary-label {
  font-size: 16px;
  font-weight: 500;
  color: #374151;
}

.summary-value {
  font-size: 18px;
  font-weight: 600;
}

.summary-value.tax {
  color: #dc2626;
}

.summary-value.total {
  color: #059669;
  font-size: 20px;
}

.form-actions {
  display: flex;
  justify-content: center;
  padding-top: 16px;
}

.submit-button {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 16px 32px;
  background: linear-gradient(135deg, #667eea, #764ba2);
  color: white;
  border: none;
  border-radius: 16px;
  font-size: 18px;
  font-weight: 600;
  cursor: pointer;
  transition: all 0.3s ease;
  min-width: 200px;
  justify-content: center;
}

.submit-button:hover:not(:disabled) {
  transform: translateY(-2px);
  box-shadow: 0 12px 24px rgba(102, 126, 234, 0.3);
}

.submit-button:active:not(:disabled) {
  transform: translateY(0);
}

.submit-button:disabled {
  opacity: 0.5;
  cursor: not-allowed;
  transform: none;
}

.toast-container {
  position: fixed;
  top: 20px;
  right: 20px;
  z-index: 2000;
}

.toast {
  background: #fef2f2;
  border: 1px solid #fecaca;
  border-radius: 12px;
  box-shadow: 0 10px 25px rgba(0, 0, 0, 0.1);
  animation: slideInRight 0.3s ease;
}

.toast.show {
  display: block;
}

.toast-content {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 16px 20px;
}

.toast-icon {
  color: #dc2626;
  flex-shrink: 0;
}

.toast-message {
  color: #dc2626;
  font-size: 14px;
  font-weight: 500;
  flex: 1;
}

.toast-close {
  background: none;
  border: none;
  color: #dc2626;
  cursor: pointer;
  padding: 4px;
  border-radius: 4px;
  transition: background-color 0.2s ease;
}

.toast-close:hover {
  background: rgba(220, 38, 38, 0.1);
}

@keyframes slideInRight {
  from {
    opacity: 0;
    transform: translateX(100%);
  }
  to {
    opacity: 1;
    transform: translateX(0);
  }
}

@media (max-width: 768px) {
  .schedule-container {
    padding: 0 16px;
  }
  
  .form-container {
    padding: 24px;
  }
  
  .form-row {
    grid-template-columns: 1fr;
    gap: 16px;
  }
  
  .header-content {
    flex-direction: column;
    text-align: center;
    gap: 16px;
  }
  
  .page-title {
    font-size: 28px;
  }
  
  .header-icon {
    width: 56px;
    height: 56px;
  }
  
  .toast-container {
    left: 16px;
    right: 16px;
    top: 16px;
  }
}
</style>
