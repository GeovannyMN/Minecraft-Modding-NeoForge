---
tipo: mecanica
status: em-andamento
verificacao: automatizada
atualizado: 2026-12-05
---
# Blocos de vohasarite

## Regra

Conjunto completo de construção, no mesmo padrão de pedra vanilla:

| Bloco | Dureza | Observação |
|---|---|---|
| `vohasarite_block` | 2,0 | som de ametista |
| `raw_vohasarite_block` | 2,0 | som de cluster de ametista |
| `vohasarite_stair`, `_slab`, `_pressure_plate`, `_button`, `_fence`, `_fence_gate`, `_wall`, `_door`, `_trapdoor` | 1,0 | placa, botão, porta e alçapão usam `BlockSetType.GOLD`; o portão usa `WoodType.MANGROVE` |

Todos exigem ferramenta correta para dropar. Os minérios (com XP) estão em [[Itens/vohasarite-e-derivados|vohasarite-e-derivados]].

## Onde está no código

| Arquivo | Papel |
|---|---|
| `src/main/java/net/galak/vohasar/block/ModBlocks.java` | registro e propriedades |
| `src/main/java/net/galak/vohasar/datagen/ModBlockStateProvider.java` | blockstates e modelos |
| `src/main/java/net/galak/vohasar/datagen/MobBlockLootTableProvider.java`, `ModBlockTagProvider.java` | loot e tags |

## Como verificar

1. `./gradlew runGameTestServer` — `BlockMiningGameTests` cobre dureza, ferramenta correta e drops.
2. No jogo: colocar cada peça, testar porta, alçapão, botão e placa de pressão.

## Pendências

Nenhuma.
