---
tipo: mecanica
status: em-andamento
verificacao: automatizada
atualizado: 2026-12-05
---
# Lâmpada e bloco mágico

## Regra

- `vohasarite_lamp` tem uma propriedade `CHANGED`: com `CHANGED = true` emite luz 13, com `false` emite 0. Dureza 1,0, exige ferramenta correta.
- `magical_block` tem dureza 0 (quebra instantânea) e um tooltip próprio ("A really MAGICAL block"); som de tijolo do Nether.

## Onde está no código

| Arquivo | Papel |
|---|---|
| `src/main/java/net/galak/vohasar/block/custom/VohasarLampBlock.java` | propriedade `CHANGED` e nível de luz |
| `src/main/java/net/galak/vohasar/block/custom/MagicalBlock.java` | comportamento e tooltip |
| `src/main/java/net/galak/vohasar/block/ModBlocks.java` | registro dos dois |
| `src/main/resources/assets/vohasarpro/lang/en_us.json`, `pt_br.json` | textos |

## Como verificar

1. `./gradlew runGameTestServer` — `BlockMiningGameTests` cobre os dois blocos.
2. No jogo: alternar o estado da lâmpada e medir a luz (F3); quebrar o bloco mágico com a mão.

## Pendências

Nenhuma.
