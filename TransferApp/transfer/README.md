# Transfer API

Sistema para agendamento e transferência bancária, com autenticação JWT e documentação automática via Swagger/OpenAPI.

---

## Visão Geral
API REST desenvolvida em Spring Boot para:
- Agendamento de transferências bancárias
- Autenticação de usuários
- Cálculo de taxas baseado em regras de negócio

---

## Documentação Interativa das Rotas

Assim que rodar o projeto, acesse a documentação Swagger:
- [http://localhost:8180/swagger-ui.html](http://localhost:8180/swagger-ui.html)
- ou [http://localhost:8180/swagger-ui/index.html](http://localhost:8180/swagger-ui/index.html)

Você pode explorar, testar e visualizar a descrição dos endpoints da API diretamente pela interface.

---

## Principais Endpoints

### Autenticação
- `POST /auth/signin` — Autentica usuário, retorna token JWT.

### Transferências
- `POST /transfers` — Agenda uma nova transferência.
- `GET /transfers` — Lista todas transferências.
- `POST /transfers/calculate-fee` — Calcula a taxa para um agendamento, sem efetivá-lo.

Obs: O endpoint `/login` é interno/redirecionado e não aparece na documentação Swagger.

---

## Como rodar o projeto
1. **Requisitos**: Java 11+, Maven 3.6+
2. **Build:**
   ```sh
   mvn clean install
   ```
3. **Executar:**
   ```sh
   mvn spring-boot:run
   ```
4. Acesse:
   - Aplicação: `http://localhost:8180/`
      User: 1, Pass: 123456
   - Swagger: `http://localhost:8180/swagger-ui.html`

---

## Configuração
- As configurações principais estão no arquivo `src/main/resources/application.properties`.
- Banco de dados embarcado H2 utilizado em ambiente de desenvolvimento.

---

## Dependências principais
- **Spring Boot**
- **Spring Data JPA**
- **Spring Security** (JWT)
- **Springdoc OpenAPI/Swagger**
- **log4j2**
- **H2 Database (dev)**
- **Lombok**

---

## Estrutura do Projeto
- `controller/` — Controllers REST
- `service/` — Regras de negócio
- `repository/` — Acesso à base (JPA)
- `dto/` — Objetos de transferência
- `entity/` — Entidades persistidas

---

## Testes Automatizados

- Foram implementados **testes unitários**, cobrindo:
  - Cálculo das taxas conforme regras de negócio (`TaxRuleTest.java`)
  - Lógica de agendamento de transferências e exceções (`TransferServiceTest.java`), usando **Mockito** para simulação dos repositórios.
- As classes de teste estão em `src/test/java/com/matheus/transfer/`.
- O framework utilizado é **JUnit 5**.

---

## Observações
- Recomenda-se testar autenticação via Swagger usando um JWT válido.
- Para ambiente produtivo, adaptar configs de banco, segurança e origem via properties/profiles.

