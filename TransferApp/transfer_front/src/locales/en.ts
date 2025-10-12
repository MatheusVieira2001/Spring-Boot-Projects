export default {
  login: {
    title: 'Login',
    user: 'User',
    password: 'Password',
    enter: 'Sign In',
    error: 'Invalid username or password!',
    subtitle: 'Access your account to continue',
    placeholderUser: 'Enter your username',
    placeholderPassword: 'Enter your password'
  },
  agendar: {
    title: 'Schedule Transfer',
    origem: 'Source Account',
    destino: 'Destination Account',
    valor: 'Transfer Amount',
    data: 'Transfer Date',
    taxa: 'Fee',
    agendar: 'Schedule',
    sucesso: 'Transfer scheduled successfully!',
    erro: 'Error scheduling transfer.',
    taxaInvalida: 'No valid fee for the selected interval.',
    contasIguais: 'Destination account cannot be the same as source account.',
    placeholderOrigem: 'Enter source account number',
    placeholderDestino: 'Enter destination account number',
    placeholderValor: '0.00',
    resumo: 'Transfer Summary',
    valorTotal: 'Total Amount'
  },
  extrato: {
    title: 'Scheduled Transfers',
    origem: 'Source Account',
    destino: 'Destination Account',
    valor: 'Value',
    taxa: 'Fee',
    agendamento: 'Scheduling Date',
    transferencia: 'Transfer Date',
    erro: 'Error getting transfer extract.',
    carregando: 'Loading transfers...',
    nenhumaEncontrada: 'No transfers found',
    nenhumaRegistrada: 'You don\'t have any registered transfers yet.',
    id: 'ID',
    concluida: 'Completed'
  },
  menu: {
    transfer: 'Schedule Transfer',
    extract: 'Scheduled Transfers',
    logout: 'Logout',
    welcome: 'Welcome!'
  }
}
