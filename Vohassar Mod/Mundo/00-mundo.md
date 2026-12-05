---
tipo: sistema
status: em-andamento
verificacao: automatizada
atualizado: 2026-12-05
---
# Mundo

## O que é

Blocos e geração de mundo: o conjunto de vohasarite (minério de pedra, ardósia, Nether e End), o conjunto decorativo completo, a lâmpada, o bloco mágico e a palmeira de vohasar.

## Mecânicas

| Nota | Status | Resumo |
|---|---|---|
| [[Mundo/blocos-de-vohasarite\|blocos-de-vohasarite]] | em-andamento | minérios, bloco, bloco bruto e conjunto decorativo |
| [[Mundo/palmeira-e-worldgen\|palmeira-e-worldgen]] | em-andamento | muda → palmeira; log, madeira lisa, tábuas, folhas |
| [[Mundo/lampada-e-bloco-magico\|lampada-e-bloco-magico]] | em-andamento | lâmpada com estado de luz e bloco mágico |

## Estado

Todos os blocos estão registrados, com blockstate, modelo, loot e tags gerados. A palmeira cresce a partir da muda (`TreeGrower`) e **não** tem geração natural no mundo.

## Onde está no código

| Caminho | Papel |
|---|---|
| `src/main/java/net/galak/vohasar/block/ModBlocks.java` | registro de todos os blocos |
| `src/main/java/net/galak/vohasar/block/custom/` | lâmpada, folhas, tronco, bloco mágico, culturas |
| `src/main/java/net/galak/vohasar/worldgen/` | feature da palmeira, configured e placed |
| `src/main/java/net/galak/vohasar/datagen/ModBlockStateProvider.java`, `MobBlockLootTableProvider.java` | assets e loot gerados |
