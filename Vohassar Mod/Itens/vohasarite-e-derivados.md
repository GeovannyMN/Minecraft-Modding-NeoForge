---
tipo: mecanica
status: em-andamento
verificacao: automatizada
atualizado: 2026-12-05
---
# Vohasarite e derivados

## Regra

`vohasarite` é o metal do mod; `raw_vohasarite` é a forma bruta que sai do minério. Quatro minérios em três dimensões, cada um com sua picareta mínima, sua quantidade de bruto e seu XP:

| Bloco | Picareta mínima | Drops | Experiência | Dureza |
|---|---|---|---|---|
| `vohasarite_ore` | diamante | 1 `raw_vohasarite` | 3–5 | 1,0 |
| `vohasarite_deepslate_ore` | vohassaryte | 3–6 `raw_vohasarite` | 3–5 | 2,0 |
| `vohasarite_nether_ore` | vohassaryte | 5–9 `raw_vohasarite` | 4–6 | 1,0 |
| `vohasarite_end_ore` | vohassaryte | 8–12 `raw_vohasarite` | 5–7 | 1,0 |

O minério de pedra é o ponto de entrada da progressão (diamante). Os outros três ficam em `#vohasarpro:needs_vohassaryte_tool`, recusada por **todas** as tags `incorrect_for_*_tool` de madeira a netherite.

Fundição e forja: `raw_vohasarite` e os quatro minérios fundem em `vohasarite` no forno (250 t, 0,25 XP) ou no alto-forno (125 t, 0,5 XP). Um bloco de vohasarite volta como 5 lingotes, e um bloco bruto como 5 brutos.

Outros itens e fontes:

- `vohasar_charcoal`: 25% ao minerar `coal_ore`; queima 3600 t no forno.
- `vohasar_ashes`: 75% ao quebrar `coal_block`; 1 cinza vira 9 carvões e queima 1200 t no forno.
- `vohasarite`: garantido no baú de templo da selva (`chests/jungle_temple`).
- A capivara troca `raw_vohasarite` por `vohasarite` (30%), o que dá uma segunda via ao metal sem mineração.

## Onde está no código

| Arquivo | Papel |
|---|---|
| `src/main/java/net/galak/vohasar/item/ModItems.java` | `VOHASARITE`, `RAW_VOHASARITE`, `VOHASAR_CHARCOAL`, `VOHASAR_ASHES` |
| `src/main/java/net/galak/vohasar/block/ModBlocks.java` | os quatro minérios |
| `src/main/java/net/galak/vohasar/datagen/MobBlockLootTableProvider.java` | loot dos minérios |
| `src/main/java/net/galak/vohasar/datagen/ModBlockTagProvider.java` | tier mínimo de cada minério e a tag `needs_vohassaryte_tool` |
| `src/main/java/net/galak/vohasar/datagen/ModGlobalLootModifierProvider.java` | carvão, cinzas e templo da selva |
| `src/main/java/net/galak/vohasar/datagen/ModRecipeProvider.java` | fundição, alto-forno e compressão dos blocos |
| `src/main/java/net/galak/vohasar/datagen/ModDataMapProvider.java` | tempo de queima de carvão e cinzas |
| `src/main/java/net/galak/vohasar/entity/custom/CapivaraMob.java` | escambo bruto → lingote |

## Como verificar

1. `./gradlew runGameTestServer` — `oreProgressionIsPinned` em `BlockMiningGameTests` fixa a picareta de cada minério.
2. No jogo: o minério de pedra dropa com diamante (e não com ferro); os outros três só com picareta de vohassaryte. Conferir XP e quantidade de bruto.
3. Minerar `coal_ore` e `coal_block` para ver carvão e cinzas; fundir bruto no forno e no alto-forno; abrir um baú de templo da selva.

## Pendências

Nenhuma.
