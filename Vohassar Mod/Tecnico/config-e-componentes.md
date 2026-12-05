---
tipo: mecanica
status: em-andamento
verificacao: automatizada
atualizado: 2026-12-05
---
# Config e componentes

## Regra

Quatro opções em `Config`, todas com consumidor real e defaults iguais aos valores para os quais as mecânicas foram calibradas:

| Opção | Default | Consumidor |
|---|---|---|
| `halveVohasariteAnvilCost` | `true` | `VohasariteAnvilHandler` — bigorna cobra metade da XP ao encantar item de vohasarite |
| `highAltitudeY` | `100.0` | `BlinkWandHandler` — altura (Y) que concede "Voahassando Alto" |
| `blinkWandRechargeSeconds` | `10` | `BlinkWandItem` (e o HUD e o tooltip) |
| `blinkWandDurabilityPerUse` | `1` | `BlinkWandItem` |

Os data components ficam em `ModDataComponents` e guardam estado no próprio stack: `DASH_RECHARGES` (lista de tempos absolutos de recarga, uma por carga) e `DASH_STARTED_AT` (início do dash, para o frame do modelo). Estado no stack é o que permite o HUD ler as cargas no cliente sem pacote próprio.

## Onde está no código

| Arquivo | Papel |
|---|---|
| `src/main/java/net/galak/vohasar/Config.java` | registro das opções (`COMMON` config) |
| `src/main/java/net/galak/vohasar/component/ModDataComponents.java` | `DASH_RECHARGES`, `DASH_STARTED_AT` |
| `src/main/java/net/galak/vohasar/item/custom/VohasariteAnvilHandler.java` | custo de bigorna |
| `src/main/java/net/galak/vohasar/item/custom/BlinkWandHandler.java` | altura da conquista |

## Como verificar

1. Abrir o arquivo de config gerado em `run/config/` e confirmar as quatro chaves com os defaults acima.
2. Alterar `blinkWandRechargeSeconds` para `1` e confirmar que o HUD enche uma pip em ~1 s e que o tooltip acompanha.
3. Alterar `highAltitudeY` para `0` e confirmar que a conquista é concedida no primeiro uso da varinha.

## Pendências

Nenhuma opção é de cliente (`CLIENT`/`SERVER`); todas são `COMMON`.
