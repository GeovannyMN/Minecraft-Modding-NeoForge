---
tipo: mecanica
status: em-andamento
verificacao: automatizada
atualizado: 2026-12-05
---
# Blink Wand

## Regra

Dash na direção da mira, com três cargas independentes.

| Propriedade | Valor |
|---|---|
| Cargas | 3 |
| Durabilidade | 963 (custo 1 por uso, configurável) |
| Distância | 25 blocos na velocidade de movimento de referência (0,1) |
| Duração do dash | 20 ticks, reaplicando velocidade a cada tick |
| Imunidade a queda | 100 ticks contados do último uso |
| Recarga por carga | 10 s (configurável), cada carga com seu próprio tempo |
| Altura da conquista | Y ≥ 100 (configurável) |

O dash é reaplicado a cada tick porque o jogo arrasta a velocidade de forma diferente no chão e no ar; um impulso único não percorreria a mesma distância nos dois casos. Perto do teto do mundo o dash para 3 blocos abaixo dele.

A recarga é guardada como **tempo absoluto** em data component no stack, uma por carga: gastar uma cedo atrasa só aquela. Isso também é o que o HUD lê no cliente.

## Onde está no código

| Arquivo | Papel |
|---|---|
| `src/main/java/net/galak/vohasar/item/custom/BlinkWandItem.java` | cargas, recarga, distância, frames do modelo |
| `src/main/java/net/galak/vohasar/item/custom/BlinkWandHandler.java` | dash por tick, imunidade a queda, teto do mundo, conquista |
| `src/main/java/net/galak/vohasar/client/BlinkWandHud.java` | pips de carga acima da hotbar |
| `src/main/java/net/galak/vohasar/component/ModDataComponents.java` | `DASH_RECHARGES`, `DASH_STARTED_AT` |
| `src/main/java/net/galak/vohasar/Config.java` | recarga, durabilidade por uso, altura |

## Como verificar

1. `./gradlew runGameTestServer` — `ModGameTests` cobre dash, cargas, recarga, imunidade e teto (`blinkWandDashCoversConfiguredDistance`, `blinkWandFallImmunityRunsFromTheLastUse`, `blinkWandDashStopsBelowTheBuildLimit`).
2. No jogo: usar as três cargas em sequência, confirmar que cada pip enche em 10 s, que o dash cobre ~25 blocos no chão e no ar e que cair depois do dash não causa dano.
3. Subir acima de Y=100 e usar a varinha para a conquista [[Conquistas/voahassando-alto|Voahassando Alto]].

## Pendências

Nenhuma.
