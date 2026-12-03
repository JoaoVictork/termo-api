# Termo API

API desenvolvida em **Java 21** com **Spring Boot 3** para um jogo de adivinhação de palavras estilo **Termo** (5 letras, 6 tentativas), com arquitetura modular pronta para evoluir com novos modos de jogo, aplicativo mobile/web e fontes externas de dicionário.

## Tecnologias
- **Java 21**
- **Spring Boot 3.4** (Web, Data JPA, Validation)
- **H2 Database** (em memória para desenvolvimento inicial)
- **Maven**

## Estrutura do Projeto

```text
src/main/java/com/termo/api/
├── config/       # Configuração de CORS para consumo por apps web/mobile
├── controller/   # Endpoints REST (/api/games)
├── domain/       # Regras puras do Termo (sem dependência de Spring/JPA)
├── dto/          # Contratos de entrada e saída da API (Java Records)
├── exception/    # Exceções de negócio e tratamento global de erros HTTP
├── model/        # Entidades JPA (Word, Game, Guess)
├── repository/   # Repositórios Spring Data JPA
└── service/      # Orquestração de partidas, provedor de palavras e carga inicial
```

## Endpoints (Termo Padrão)

### 1. Iniciar uma nova partida
`POST /api/games`

Resposta (`201 Created`):
```json
{
  "gameId": "b9f8c2a1-...",
  "status": "IN_PROGRESS",
  "wordLength": 5,
  "maxAttempts": 6,
  "attemptsUsed": 0,
  "remainingAttempts": 6,
  "attempts": []
}
```

### 2. Enviar um palpite
`POST /api/games/{gameId}/guesses`

Body:
```json
{
  "word": "termo"
}
```
> Acentos e cedilha são opcionais no palpite (ex.: `"orgao"` é aceito e exibido como `"ÓRGÃO"`).

Resposta (`200 OK`):
```json
{
  "gameId": "b9f8c2a1-...",
  "status": "IN_PROGRESS",
  "wordLength": 5,
  "maxAttempts": 6,
  "attemptsUsed": 1,
  "remainingAttempts": 5,
  "attempts": [
    {
      "attemptNumber": 1,
      "word": "TERMO",
      "feedback": [
        { "letter": "T", "status": "ABSENT" },
        { "letter": "E", "status": "PRESENT" },
        { "letter": "R", "status": "CORRECT" },
        { "letter": "M", "status": "ABSENT" },
        { "letter": "O", "status": "ABSENT" }
      ]
    }
  ]
}
```
> O campo `secretWord` só é incluído na resposta quando `status` for `WON` ou `LOST`.

### 3. Consultar estado da partida
`GET /api/games/{gameId}`

## Como executar
```bash
mvn spring-boot:run
```

- **API**: `http://localhost:8080`
- **Console H2**: `http://localhost:8080/h2-console` (JDBC URL: `jdbc:h2:mem:termodb`, User: `sa`, Password: *(vazio)*)
