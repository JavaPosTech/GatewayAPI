<div align="center"> <br>
  <img align="center" alt="gatewayapi-spring" height="150" width="150" src="https://cdn.jsdelivr.net/gh/devicons/devicon@latest/icons/spring/spring-original.svg" />
</div>

<br>

<div align="center">
  Microsserviço do Zelo, projeto do Hackathon da Fase 5 da Pós-Graduação em Arquitetura e Desenvolvimento em Java da FIAP (turma 12ADJT). A GatewayAPI é a porta de entrada única do Zelo: faz o login, emite o token JWT, confere o token em toda chamada e encaminha cada requisição para o serviço certo.
</div>

<br> <br>

## 🚀 Ferramentas Utilizadas

* 🌶️ Lombok

* 📜 Log4j2

* 📊 JaCoCo

* ☕️ Java 21

* 🧪 JUnit 5

* 🔧 Gradle 9.8.0

* 🐳 Docker Compose

* 🟢 Spring Boot 4.1.1

* ⚡ Spring WebFlux (reativo)

* ☁️ Spring Cloud Gateway (2025.1.5)

<br>

## 🎯 Objetivo

O Zelo acompanha cada paciente do SUS desde o exame alterado até o início do tratamento do câncer, contando os prazos da Lei dos 30 dias e da Lei dos 60 dias. Todo acesso de laboratórios, profissionais da UBS, navegadores e gestores passa pela GatewayAPI.

* **Autentica** o usuário e devolve um token JWT assinado (RS256) com o papel, a unidade e o município

* **Confere** a assinatura e a validade do token em toda chamada, menos no login

* **Encaminha** cada rota para a [LaudoAPI](https://github.com/JavaPosTech/LaudoAPI), a [JornadaAPI](https://github.com/JavaPosTech/JornadaAPI), a [AlertaAPI](https://github.com/JavaPosTech/AlertaAPI) ou a [IndicadorAPI](https://github.com/JavaPosTech/IndicadorAPI)

* **Limita** o número de requisições por cliente

<br>

## 📌 Status do Projeto

Este repositório está na base, criada a partir da LaudoAPI como primeira parte do **ZEL-51**: Gradle, Spring Cloud Gateway, Docker Compose, CI, log4j2 e o tratamento de erros reativo, no mesmo formato de erro dos outros serviços. Por isso, enquanto as rotas não entram, qualquer caminho responde `404`. O gateway é construído por último, quando todas as rotas já existem:

| Etapa | Tarefas | Resultado |
|---|---|---|
| 1. Porta única e login | ZEL-51 a ZEL-55 | Todo acesso ao Zelo passa pelo gateway, com login e token conferido em cada chamada |
| 2. Segurança nos serviços | ZEL-56 a ZEL-60 | Cada serviço confere o token sozinho e mostra a cada papel só o que ele pode ver |

<br>

## 🔎 Como Funciona

```
Laboratório, UBS, ──► GatewayAPI ──┬──► LaudoAPI (9101)       laudos e regras
navegador e gestor    (login JWT,  ├──► JornadaAPI (9102)     jornadas, pendências e fila
                       rotas)      ├──► AlertaAPI (9103)      notificações
                                   └──► IndicadorAPI (9104)   indicadores
```

| Papel | Quem é | O que pode fazer |
|---|---|---|
| 🧪 **LABORATORIO** | Sistema do laboratório | Só enviar laudos (`POST /v1/laudos`) |
| 🩺 **PROFISSIONAL_UBS** | Enfermeira ou médica da UBS | Jornadas e pendências da sua unidade |
| 🧭 **NAVEGADOR** | Navegador do município | Fila e jornadas do seu território |
| 📊 **GESTOR** | Gestão municipal | Só os indicadores agregados |

O gateway é reativo (Spring WebFlux) e não tem banco próprio.

<br>

## ⚙️ Pré-requisitos

* JDK 21 instalada

* Docker com Docker Compose

* As quatro APIs do Zelo rodando, para testar as rotas a partir do ZEL-51

<br>

## ▶️ Como Executar

```bash
# Roda o gateway no perfil de desenvolvimento (porta 9100)
./gradlew bootRun --args="--spring.profiles.active=dev"
```

Com o gateway rodando, a saúde dele fica em http://localhost:9100/actuator/health.

<br>

## 🧪 Testes e Build

Os testes sobem o contexto completo do Spring, sem banco. O `GatewayAPIApplicationTest` confere que o gateway responde no `/actuator/health` e que uma rota inexistente devolve `404` no formato de erro padrão.

```bash
# Roda os testes e gera o relatório do JaCoCo
./gradlew test

# Gera o build completo, com testes
./gradlew build
```

<br>

## 🐳 Docker

| Serviço | Porta | Para que serve |
|---|---|---|
| 🚪 **gatewayapi** | 9100 | O gateway empacotado, só com o perfil `api` |

```bash
# Constrói a imagem e sobe o gateway
docker compose --profile api up -d --build

# Para tudo
docker compose --profile api down
```

<br>

## 🤖 Integração Contínua

| Workflow | Gatilho | O que faz |
|---|---|---|
| `workflow.yml` | Pull Request e push na `main` | Roda `./gradlew build` e falha se algum teste quebrar |

<br>

## 🔌 API

Endpoints previstos no plano de trabalho, com a tarefa que entrega cada um:

| Método | Rota | O que faz | Tarefa |
|---|---|---|---|
| `GET` | `/swagger-ui.html` | Swagger agregado, com a documentação dos quatro serviços | ZEL-55 |
| `POST` | `/v1/auth/login` | Autentica o usuário e devolve o token JWT | ZEL-52 |
| Todos | `/v1/laudos/**` e `/v1/regras/**` | Encaminha para a LaudoAPI (porta 9101) | ZEL-51 |
| Todos | `/v1/jornadas/**`, `/v1/unidades/**` e `/v1/navegacao/**` | Encaminha para a JornadaAPI (porta 9102) | ZEL-51 |
| Todos | `/v1/notificacoes/**` | Encaminha para a AlertaAPI (porta 9103) | ZEL-51 |
| Todos | `/v1/indicadores/**` | Encaminha para a IndicadorAPI (porta 9104) | ZEL-51 |

Os erros seguem o mesmo formato dos outros serviços do Zelo:

```json
{
  "status": 404,
  "title": "Recurso Não Encontrado!",
  "instance": "/v1/rota-inexistente",
  "type": "/GatewayAPI/problems/recurso-nao-encontrado",
  "detail": "O endpoint informado não existe!",
  "timestamp": "08/12/2026 - 21:39:59"
}
```

<br>

## 🗺️ Plano de Trabalho

O arquivo [`Plano de Trabalho - GatewayAPI.pdf`](Plano%20de%20Trabalho%20-%20GatewayAPI.pdf) traz as duas etapas do gateway, as cinco tarefas de cada etapa, quem faz cada uma e o critério para considerar a etapa concluída.

<br>

## 📁 Estrutura

```
src/main/java/br/com/fiap/gatewayapi
├── GatewayAPIApplication.java   # Classe de inicialização
└── infra
    └── handler                  # Tratamento global de erros reativo
```
