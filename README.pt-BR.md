# Figure Timer

**Gerenciamento adaptativo de gravações e turnos para operadores de coleta de dados.**

[English](README.md) · [Histórico de versões](CHANGELOG.md)

## Sobre

O Figure Timer ajuda operadores a organizar gravações, descansos e refeições de acordo com o horário real de início e a meta diária, acompanhando o tempo gravado e o desempenho ao longo da semana.

## Screenshots

<table>
  <tr>
    <td align="center">
      <img src="assets/screenshots/splash-screen.png" width="220" alt="Tela de abertura do Figure Timer" />
      <br />
      <sub>Tela de abertura</sub>
    </td>
    <td align="center">
      <img src="assets/screenshots/shift-selection.png" width="220" alt="Tela de escolha de turno" />
      <br />
      <sub>Escolha de turno</sub>
    </td>
    <td align="center">
      <img src="assets/screenshots/performance-weekly.png" width="220" alt="Painel de desempenho semanal" />
      <br />
      <sub>Painel de desempenho semanal</sub>
    </td>
  </tr>
</table>

## Funcionalidades

- Seleção de turno da manhã ou tarde.
- Planejamento adaptativo e acompanhamento de metas.
- Descansos e refeições configuráveis.
- Limite automático de gravação e aviso de meta inviável.
- Histórico diário e semanal.
- Serviço nativo de timer e comandos de voz no Android.

| Turno | Jornada | Limite de gravação |
| --- | --- | --- |
| Manhã | 05:30–14:30 | 14:00 |
| Tarde | 14:15–23:05 | 22:40 |

## Instalação para desenvolvimento

Requer Node.js/npm e Android Studio ou macOS com Xcode.

```sh
npm ci
```

Android:

```sh
npx cap sync android
npx cap open android
```

iOS (macOS):

```sh
npx cap sync ios
npx cap open ios
```

Configure a assinatura no ambiente correspondente antes de distribuir o aplicativo.

## Testes

```sh
node tests/shifts.cjs
```

## Situação do projeto

Versão piloto. A lógica compartilhada está disponível nos dois projetos nativos. No iOS, recursos de segundo plano, alertas com tela bloqueada e comandos de voz não possuem paridade confirmada com Android. É necessário validar em aparelhos reais antes da distribuição em produção.

## Estrutura do projeto

| Caminho | Finalidade |
| --- | --- |
| `www/` | Interface compartilhada e lógica do timer |
| `android/` | Aplicação nativa Android |
| `ios/` | Aplicação nativa iOS |
| `tests/` | Testes da lógica de turnos |
| `assets/screenshots/` | Capturas usadas no README |

## Autor

Desenvolvido por **Lucas Torres** como iniciativa independente de produtividade para coleta de dados. O projeto não implica endosso oficial da Figure. Distribuição interna e uso da marca dependem de aprovação.
