---
tipo: mecanica
status: em-andamento
verificacao: automatizada
atualizado: 2026-12-07
---
# Palmeira e worldgen

## Regra

A palmeira de vohasar nasce de uma muda, não de geração natural:

- `vohasar_sapling` é um `SaplingBlock` com `TreeGrower("vohasar")` apontando para a configured feature `vohasar_palm`.
- A placed feature `vohasar_palm` não tem modificadores de posicionamento — a posição vem da muda.
- O tronco (`vohasar_log`), a madeira lisa (`stripped_vohasar_log`) e as tábuas (`vohasar_planks`) completam o conjunto.
- `vohasar_leaves` não usa tick aleatório: o `randomTick` herdado do `LeavesBlock` derrubaria a copa inteira, porque o `DISTANCE` vanilla fica travado em 7. A folha só cai quando perde o apoio, no tick agendado por um vizinho.

## Onde está no código

| Arquivo | Papel |
|---|---|
| `src/main/java/net/galak/vohasar/worldgen/feature/VohasarPalmFeature.java` | geração da árvore |
| `src/main/java/net/galak/vohasar/worldgen/ModFeatures.java`, `ModConfiguredFeatures.java`, `ModPlacedFeatures.java` | registro da feature, configured e placed |
| `src/main/java/net/galak/vohasar/block/ModBlocks.java` | muda, tronco, madeira lisa, tábuas, folhas |
| `src/main/java/net/galak/vohasar/block/custom/VohasarLeavesBlock.java`, `VohasarLogBlock.java` | comportamento de folha e tronco |
| `src/main/java/net/galak/vohasar/datagen/ModDatapackProvider.java` | datapack entries geradas |

## Como verificar

1. `./gradlew runGameTestServer` — `VohasarLeavesGameTests` cobre o decaimento das folhas.
2. No jogo: plantar a muda, acelerar com farinha de osso e conferir o formato da palmeira; quebrar o tronco de baixo e ver as folhas caírem.

## Pendências

Sem geração natural e sem biome modifier: a palmeira só existe por muda.
