# 💸 Sistema de Transferências Bancárias

Um sistema moderno e responsivo para agendamento e visualização de transferências bancárias, desenvolvido com Vue 3, TypeScript e design system atual.

## 📋 Índice

- [Visão Geral](#visão-geral)
- [Tecnologias Utilizadas](#tecnologias-utilizadas)
- [Arquitetura do Projeto](#arquitetura-do-projeto)
- [Funcionalidades](#funcionalidades)
- [Instalação e Configuração](#instalação-e-configuração)
- [Estrutura de Arquivos](#estrutura-de-arquivos)
- [Configuração de Desenvolvimento](#configuração-de-desenvolvimento)
- [API e Integração](#api-e-integração)
- [Internacionalização](#internacionalização)
- [Design System](#design-system)
- [Roteamento](#roteamento)
- [Autenticação](#autenticação)
- [Build e Deploy](#build-e-deploy)

## 🎯 Visão Geral

Este projeto é uma aplicação web moderna para gerenciamento de transferências bancárias, oferecendo uma interface intuitiva e responsiva para:

- **Autenticação de usuários** com sistema de login seguro
- **Agendamento de transferências** com cálculo automático de taxas
- **Visualização de histórico** de transferências realizadas
- **Interface multilíngue** (Português, Espanhol, Inglês)
- **Design responsivo** otimizado para desktop e mobile

## 🛠 Tecnologias Utilizadas

### Frontend
- **Vue 3** - Framework JavaScript reativo
- **TypeScript** - Tipagem estática para JavaScript
- **Vue Router 4** - Roteamento SPA
- **Vue I18n** - Internacionalização
- **Axios** - Cliente HTTP para APIs
- **Bootstrap 5** - Framework CSS (base)
- **CSS3** - Estilos customizados modernos

### Ferramentas de Desenvolvimento
- **Vite** - Build tool e dev server
- **Vue TSC** - TypeScript compiler para Vue
- **ESLint** - Linting de código
- **Prettier** - Formatação de código

### Node.js
- **Node.js 20.19.0+** ou **22.12.0+**

## 🏗 Arquitetura do Projeto

```
src/
├── api.ts              # Configuração das chamadas da API
├── axios.ts            # Configuração do cliente HTTP
├── main.ts             # Ponto de entrada da aplicação
├── App.vue             # Componente raiz
├── router/
│   └── index.ts        # Configuração de rotas
├── views/
│   ├── Login.vue       # Tela de autenticação
│   ├── ScheduleTransfer.vue  # Tela de agendamento
│   └── TransferList.vue      # Tela de histórico
└── locales/
    ├── en.ts           # Traduções em inglês
    ├── es.ts           # Traduções em espanhol
    └── pt.ts           # Traduções em português
```

## ✨ Funcionalidades

### 🔐 Autenticação
- Login seguro com validação de credenciais
- Gerenciamento de sessão com localStorage
- Redirecionamento automático para usuários autenticados
- Interface moderna com animações e feedback visual

### 💰 Agendamento de Transferências
- Formulário intuitivo com validação em tempo real
- Cálculo automático de taxas baseado nos parâmetros
- Validação de contas (origem ≠ destino)
- Preview do resumo da transferência
- Notificações toast para feedback do usuário

### 📊 Histórico de Transferências
- Listagem em cards responsivos
- Informações detalhadas de cada transferência
- Estados de loading e empty state
- Botão de refresh para atualizar dados
- Design otimizado para diferentes tamanhos de tela

### 🌍 Internacionalização
- Suporte a 3 idiomas (PT, ES, EN)
- Troca de idioma em tempo real
- Formatação de moeda baseada no idioma selecionado

## 🚀 Instalação e Configuração

### Pré-requisitos
- Node.js 20.19.0+ ou 22.12.0+
- npm ou yarn
- Backend API funcionando

### Passos de Instalação

1. **Clone o repositório**
```bash
git clone <repository-url>
cd transfer_front
```

2. **Instale as dependências**
```bash
npm install
```

3. **Configure as variáveis de ambiente**
```bash
# Troque a URL quando ambiente de desenvolvimento caso não queira adicionar manualmente crie um .env e troque
const baseURL = import.meta.env.MODE === 'development' ? 'http://localhost:8180' : ''
```

4. **Execute o projeto em modo desenvolvimento**
```bash
npm run dev
```

5. **Acesse a aplicação**
```
http://localhost:5173
```

## 📁 Estrutura de Arquivos

### Arquivos de Configuração
- `package.json` - Dependências e scripts do projeto
- `vite.config.ts` - Configuração do Vite
- `tsconfig.json` - Configuração do TypeScript
- `index.html` - Template HTML principal

### Componentes Principais

#### `App.vue`
Componente raiz que gerencia:
- Estado de autenticação
- Navegação principal
- Seletor de idioma
- Layout responsivo

#### `Login.vue`
Tela de autenticação com:
- Design moderno com gradientes
- Validação de formulário
- Estados de loading
- Feedback de erro
- Animações suaves

#### `ScheduleTransfer.vue`
Formulário de agendamento com:
- Validação em tempo real
- Cálculo automático de taxas
- Preview do resumo
- Notificações toast
- Design responsivo

#### `TransferList.vue`
Listagem de transferências com:
- Cards informativos
- Estados de loading/empty
- Botão de refresh
- Layout em grid responsivo

## ⚙️ Configuração de Desenvolvimento

### Scripts Disponíveis

```bash
# Desenvolvimento
npm run dev          # Inicia servidor de desenvolvimento

# Build
npm run build        # Gera build de produção
npm run build-only   # Build sem verificação de tipos
npm run preview      # Preview do build de produção

# Verificação de tipos
npm run type-check   # Verifica tipos TypeScript
```

### Configuração do Vite

```typescript
// vite.config.ts
export default defineConfig({
  plugins: [vue()],
  resolve: {
    alias: {
      '@': path.resolve(__dirname, './src'),
    },
  },
  server: {
    port: 5173,
    host: true,
  },
})
```

## 🔌 API e Integração

### Configuração do Axios

```typescript
// axios.ts
const api = axios.create({
  baseURL: import.meta.env.VITE_API_BASE_URL,
  timeout: 10000,
})

// Interceptor para adicionar token de autenticação
api.interceptors.request.use((config) => {
  const token = localStorage.getItem('token')
  if (token) {
    config.headers.Authorization = `Bearer ${token}`
  }
  return config
})
```

### Endpoints da API

```typescript
// api.ts
export const apiLogin = (username: string, password: string) =>
  api.post('/auth/login', { username, password })

export const apiScheduleTransfer = (data: TransferData) =>
  api.post('/transfers', data)

export const apiCalculateFee = (data: FeeCalculationData) =>
  api.post('/transfers/calculate-fee', data)

export const apiGetTransfers = () =>
  api.get('/transfers')
```

## 🌐 Internacionalização

### Configuração do Vue I18n

```typescript
// main.ts
import { createI18n } from 'vue-i18n'
import pt from './locales/pt'
import en from './locales/en'
import es from './locales/es'

const i18n = createI18n({
  locale: 'pt',
  fallbackLocale: 'pt',
  messages: { pt, en, es }
})
```

### Estrutura das Traduções

```typescript
// locales/pt.ts
export default {
  login: {
    title: 'Entrar',
    user: 'Usuário',
    password: 'Senha',
    enter: 'Entrar',
    error: 'Credenciais inválidas'
  },
  agendar: {
    title: 'Agendar Transferência',
    origem: 'Conta Origem',
    destino: 'Conta Destino',
    valor: 'Valor',
    data: 'Data da Transferência',
    taxa: 'Taxa',
    agendar: 'Agendar',
    // ... mais traduções
  }
}
```

## 🎨 Design System

### Paleta de Cores
- **Primária**: Gradiente `#667eea` → `#764ba2`
- **Sucesso**: `#059669`
- **Erro**: `#dc2626`
- **Neutros**: Escala de cinzas do Tailwind CSS

### Tipografia
- **Títulos**: Font-weight 700, gradiente de texto
- **Subtítulos**: Font-weight 400, cor neutra
- **Labels**: Font-weight 600, uppercase com letter-spacing

### Componentes Visuais
- **Cards**: Border-radius 16-24px, sombras suaves
- **Botões**: Gradientes, hover effects, estados disabled
- **Inputs**: Bordas arredondadas, focus states, ícones
- **Toast**: Animações slide-in, cores contextuais

### Responsividade
- **Mobile First**: Design otimizado para dispositivos móveis
- **Breakpoints**: 768px para tablets, 1024px para desktop
- **Grid System**: CSS Grid para layouts complexos

## 🛣 Roteamento

### Estrutura de Rotas

```typescript
// router/index.ts
const routes = [
  { path: '/login', name: 'Login', component: Login },
  { path: '/', redirect: '/home' },
  { path: '/home', name: 'Home', component: ScheduleTransfer },
  { path: '/extrato', name: 'Extrato', component: TransferList },
]
```

### Guards de Rota

```typescript
router.beforeEach((to, from, next) => {
  const publicPages = ['/login']
  const authRequired = !publicPages.includes(to.path)
  const token = localStorage.getItem('token')

  if (to.path === '/login' && token) {
    return next('/home')
  }
  if (authRequired && !token) {
    return next('/login')
  }
  next()
})
```

## 🔒 Autenticação

### Fluxo de Autenticação

1. **Login**: Usuário insere credenciais
2. **Validação**: API valida e retorna token
3. **Armazenamento**: Token salvo no localStorage
4. **Redirecionamento**: Usuário redirecionado para `/home`
5. **Proteção**: Rotas protegidas verificam token

### Gerenciamento de Estado

```typescript
// App.vue
const isLogged = ref(!!localStorage.getItem('token'))

function checkLogin() {
  isLogged.value = !!localStorage.getItem('token')
}

function logout() {
  localStorage.removeItem('token')
  router.push('/login')
}
```

## 📦 Build e Deploy

### Build de Produção

```bash
npm run build
```

### Otimizações do Build
- **Code Splitting**: Divisão automática de código
- **Tree Shaking**: Remoção de código não utilizado
- **Minificação**: Compressão de CSS e JavaScript
- **Assets**: Otimização de imagens e recursos

### Deploy

O projeto gera arquivos estáticos na pasta `dist/` que podem ser servidos por qualquer servidor web:

```bash
# Servidor simples
npx serve dist

# Nginx
location / {
  root /path/to/dist;
  try_files $uri $uri/ /index.html;
}
```

## 🤝 Contribuição

### Padrões de Código
- **TypeScript**: Tipagem obrigatória
- **Vue 3 Composition API**: Uso do `<script setup>`
- **ESLint**: Linting automático
- **Prettier**: Formatação consistente

### Estrutura de Commits
```
feat: nova funcionalidade
fix: correção de bug
style: mudanças de estilo
refactor: refatoração de código
docs: atualização de documentação
```

### Processo de Contribuição
1. Fork do repositório
2. Criação de branch para feature
3. Desenvolvimento com testes
4. Pull request com descrição detalhada

## 📄 Licença

Este projeto está sob licença. Veja o arquivo `LICENSE` principal para mais detalhes.

---
<img width="1362" height="906" alt="image" src="https://github.com/user-attachments/assets/d69cf361-63d2-41eb-b64c-4b97bf720b20" />
<img width="1347" height="958" alt="image" src="https://github.com/user-attachments/assets/0c3ade1a-3573-4754-a417-5170d8c8e76a" />
<img width="1488" height="947" alt="image" src="https://github.com/user-attachments/assets/c2a2f783-6929-4ff3-86a1-56ef0508ea0c" />


**Desenvolvido por Matheus Vieira usando Vue 3 + TypeScript**
