---
tipo: mecanica
status: em-andamento
verificacao: automatizada
atualizado: 2026-12-05
---
# Voahassando Alto

## Regra

Conquista do tipo **task**, ícone `blink_wand`, pendurada na raiz da aba. O critério é `minecraft:impossible`, ou seja, o jogo nunca concede sozinho: quem concede é `BlinkWandHandler` quando o jogador usa a varinha a partir de **Y ≥ 100** (configurável em `highAltitudeY`).

A concessão passa sempre por `AdvancementAwards.award(...)`, a porta única das conquistas concedidas por código; se o advancement não estiver carregado, ela não faz nada em vez de lançar exceção no meio de um tick.

## Onde está no código

| Arquivo | Papel |
|---|---|
| `src/main/resources/data/vohasarpro/advancement/voahassando_alto.json` | critério `impossible` |
| `src/main/java/net/galak/vohasar/item/custom/BlinkWandHandler.java` | checagem de altura no uso da varinha |
| `src/main/java/net/galak/vohasar/advancement/AdvancementAwards.java` | concessão |
| `src/main/java/net/galak/vohasar/Config.java` | `highAltitudeY` |

## Como verificar

1. `./gradlew runGameTestServer` — teste da aba cobre a declaração da conquista.
2. No jogo: subir acima de 100 (torre ou `/tp`) e usar a Blink Wand; conferir toast e conquista.
3. Com `highAltitudeY = 0`, o primeiro uso deve conceder.

## Pendências

Nenhuma.
