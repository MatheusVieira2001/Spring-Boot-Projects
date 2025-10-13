# 💸 ATransfer

ATransfer é um sistema simples para transferências financeiras agendadas, composto por backend em Spring Boot e frontend em Vue.js.  
O projeto implementa regras de cálculo de taxa baseadas em dias de agendamento, conforme tabela de referência abaixo.

---

## 📂 Estrutura do Repositório

### Backend – `transfer/`
Aplicação Java (Spring Boot) responsável por:
- Gerenciar autenticação e autorização com JWT (JSON Web Token);
- Controlar regras de negócio e cálculo de taxas;
- Persistir dados de agendamentos e transferências no banco de dados;
- Expor APIs REST para integração com o frontend.

### Frontend – `transfer_front/`
Interface Vue.js que permite ao usuário:
- Realizar login e autenticação segura via JWT;
- Agendar transferências informando conta de origem, destino, valor e data;
- Visualizar histórico e extrato de agendamentos;
- Receber alertas em caso de erro de taxa ou dados inválidos.

---

## ⚙️ Cálculo da Taxa de Transferência

O cálculo da taxa sobre o valor a ser transferido depende da diferença entre a data de agendamento e a data da transferência, conforme tabela abaixo:

| Dias Transferência | Valor Fixo (R$) | Taxa (%) |
|---------------------|----------------:|---------:|
| 0                   | 3,00            | 2,5%     |
| 1 – 10              | 12,00           | 0,0%     |
| 11 – 20             | 0,00            | 8,2%     |
| 21 – 30             | 0,00            | 6,9%     |
| 31 – 40             | 0,00            | 4,7%     |
| 41 – 50             | 0,00            | 1,7%     |

💡 Observação:
Caso não exista taxa aplicável para o intervalo informado, o sistema deve exibir um alerta e impedir o agendamento.

---

## 🧾 Funcionalidades Principais

- Cadastro de transferências com cálculo automático de taxa;
- Validação de regras conforme a tabela de dias de agendamento;
- Armazenamento e listagem de todos os agendamentos cadastrados;
- Comunicação entre frontend e backend via JSON com autenticação JWT;

---

## 📘 Finalidade

Este repositório tem fins técnicos, educacionais e de experimentação, explorando conceitos como:
- Integração entre Spring Boot + Vue.js;
- Autenticação e segurança com JWT;
- Manipulação de datas e regras de negócio;
- Boas práticas de desenvolvimento full stack.
