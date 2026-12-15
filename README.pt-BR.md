<div align="center">

# FIGURE TIMER

### Orquestração inteligente de gravações para operações de coleta de dados

Um sistema moderno, orientado por turnos, criado para ajudar operadores a planejar gravações, controlar pausas, respeitar limites operacionais e acompanhar o desempenho semanal com o mínimo de atrito.

![Android](https://img.shields.io/badge/Android-supported-3DDC84?style=for-the-badge&logo=android&logoColor=white)
![iOS](https://img.shields.io/badge/iOS-project%20available-111111?style=for-the-badge&logo=apple&logoColor=white)
![Capacitor](https://img.shields.io/badge/Capacitor-9-119EFF?style=for-the-badge&logo=capacitor&logoColor=white)
![Status](https://img.shields.io/badge/Status-Pilot-orange?style=for-the-badge)
![Version](https://img.shields.io/badge/Version-v1.0.0--beta.1-6e56cf?style=for-the-badge)

[English](README.md) • [Histórico de versões](CHANGELOG.md)

</div>

---

## Visão do produto

O **Figure Timer** é um companheiro operacional leve para equipes de coleta de dados.
Ele foi criado para eliminar os cálculos manuais que operadores normalmente fazem ao longo do dia — quanto já foi gravado, quanto falta, se a meta ainda é possível e como pausas e refeições impactam o turno.

No lugar de planilhas, conta mental ou tentativa e erro, o Figure Timer entrega um **fluxo estruturado, adaptativo e orientado por turnos**.

---

## Por que isso importa

Rotinas de coleta de dados normalmente dependem de:
- janelas rígidas de gravação,
- metas diárias ou semanais,
- múltiplas pausas,
- período de refeição,
- e regras de limite que precisam ser respeitadas.

O Figure Timer reúne essas restrições em uma única interface e transforma tudo isso em uma experiência prática para o operador.

---

## Capacidades principais

| Capacidade | Descrição |
| --- | --- |
| **Configuração por turno** | Suporta jornadas separadas de manhã e tarde com janelas operacionais próprias. |
| **Planejamento adaptativo** | Monta a rotina de gravações dinamicamente a partir do horário real de início. |
| **Orquestração de pausas** | Ajusta descansos e refeição para caber da forma mais realista no dia. |
| **Alertas de viabilidade** | Avisa quando a meta selecionada não cabe mais no tempo restante do turno. |
| **Limite automático de gravação** | Impede que a gravação continue além do limite permitido para o turno. |
| **Visibilidade de desempenho** | Acompanha resultados diários e semanais para mostrar o progresso em relação à meta. |
| **Base nativa mobile** | Entregue como aplicativo mobile com Capacitor, com funcionalidade nativa no Android e projeto disponível para iOS. |

---

## Modelo de turnos

| Turno | Jornada | Limite de gravação |
| --- | --- | --- |
| **Manhã** | 05:30–14:30 | 14:00 |
| **Tarde** | 14:15–23:05 | 22:40 |

O aplicativo só permite iniciar um turno quando o horário atual está dentro da janela válida de operação.

---

## Prévia da interface

<div align="center">
  <img src="assets/screenshots/splash-screen.png" width="230" alt="Tela de abertura do Figure Timer" />
  <img src="assets/screenshots/shift-selection.png" width="230" alt="Tela de escolha de turno do Figure Timer" />
  <img src="assets/screenshots/performance-weekly.png" width="230" alt="Tela de desempenho semanal do Figure Timer" />
</div>

<div align="center">
  <sub>Tela de abertura • Escolha de turno • Painel de desempenho semanal</sub>
</div>

---

## Destaques da experiência

### 1) Configuração operacional guiada
O usuário escolhe o turno e configura o dia em um fluxo orientado.

### 2) Planejamento inteligente
O aplicativo calcula a estrutura mais realista para blocos de gravação, pausas e refeição com base no horário real de início.

### 3) Execução ao vivo
O timer acompanha o progresso em tempo real e garante que a sessão respeite as restrições operacionais.

### 4) Acompanhamento semanal
Um painel dedicado consolida os resultados da semana e mostra o quão perto o operador está da meta.

---

## Stack de tecnologia

| Camada | Tecnologia |
| --- | --- |
| **Shell mobile** | Capacitor |
| **Frontend** | HTML, CSS, JavaScript |
| **Android** | Projeto Android nativo via Capacitor |
| **iOS** | Projeto iOS nativo via Capacitor |
| **Testes** | Testes da lógica de turnos com Node.js |

---

## Estrutura do projeto

```text
figure-timer/
├── android/                 # Projeto nativo Android
├── ios/                     # Projeto nativo iOS
├── tests/                   # Testes da lógica de turnos
├── www/                     # Interface compartilhada e lógica do timer
├── assets/
│   └── screenshots/         # Screenshots usadas no README
├── CHANGELOG.md
├── README.md
└── README.pt-BR.md
```

---

## Configuração local

### Requisitos
- Node.js + npm
- Android Studio para builds Android
- macOS + Xcode para builds iOS

### Instalar dependências

```sh
npm ci
```

### Android

```sh
npx cap sync android
npx cap open android
```

### iOS

```sh
npx cap sync ios
npx cap open ios
```

Antes de distribuir, configure a assinatura no ambiente correspondente.

---

## Testes

```sh
node tests/shifts.cjs
```

---

## Situação das plataformas

| Plataforma | Status | Observações |
| --- | --- | --- |
| **Android** | Ativo | Inclui serviço nativo de timer e funcionalidade orientada a comandos de voz. |
| **iOS** | Projeto disponível | A lógica compartilhada está presente, mas comportamento em segundo plano, alertas com tela bloqueada e paridade dos recursos de voz ainda precisam ser validados em aparelhos reais. |

---

## Roadmap

- [x] Configuração com dois turnos
- [x] Planejamento adaptativo de gravações
- [x] Painel semanal de desempenho
- [x] Aplicação de limite automático
- [x] Integração nativa no Android
- [ ] Interface expandida de configurações
- [ ] Métricas adicionais no dashboard
- [ ] Validação ampliada em dispositivos
- [ ] Fluxo de distribuição em produção

---

## Autor

**Lucas Torres**  
Iniciativa independente de produtividade para fluxos de coleta de dados.

> Este repositório **não** implica endosso oficial da Figure. A distribuição interna, o uso do nome e o branding devem ser validados com a empresa antes de um lançamento público.
