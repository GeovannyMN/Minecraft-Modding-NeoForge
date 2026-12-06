---
tipo: mecanica
status: em-andamento
verificacao: automatizada
atualizado: 2026-12-05
---
# Lâmpada e bloco mágico

## Regra

- `vohasarite_lamp` tem uma propriedade `CHANGED`, alternada com clique direito: `true` emite luz 13, `false` emite 0. Dureza 1,0, exige ferramenta correta.
- `magical_block` tem dureza 0 (quebra num golpe), mas **só dropa com picareta** de qualquer tier. Tooltip "Um bloco realmente MÁGICO"; som de tijolo do Nether.
  - Ao pisar: o jogador recupera **5 de vida**.
  - Item no chão que esteja em `#vohasarpro:transformable_items` vira **sucata de netherite**, mantendo a quantidade; os demais itens não mudam.
  - Clique direito toca som de mesa de encantamento e solta uma partícula de vohasar.

A tag `transformable_items` é escrita à mão e hoje contém `vohasarite`, `raw_vohasarite` e `dandelion`.

## Onde está no código

| Arquivo | Papel |
|---|---|
| `src/main/java/net/galak/vohasar/block/custom/VohasarLampBlock.java` | propriedade `CHANGED` e nível de luz |
| `src/main/java/net/galak/vohasar/block/custom/MagicalBlock.java` | cura, transformação, som, partícula e tooltip |
| `src/main/java/net/galak/vohasar/block/ModBlocks.java` | registro dos dois |
| `src/main/java/net/galak/vohasar/util/ModTags.java` | `TRANSFORMABLE_ITEMS` |
| `src/main/resources/data/vohasarpro/tags/item/transformable_items.json` | entradas da tag |
| `src/main/resources/assets/vohasarpro/lang/en_us.json`, `pt_br.json` | textos |

## Como verificar

1. `./gradlew runGameTestServer` — `ModGameTests`: `lampTogglesAndEmitsLight`, `magicalBlockConvertsTransformableItems`, `magicalBlockHealsPlayers`, `magicalBlockLeavesOtherItemsAlone`.
2. No jogo: alternar a lâmpada e medir a luz (F3); pisar no bloco mágico machucado; jogar vohasarite nele e ver virar sucata.

## Pendências

Nenhuma.
