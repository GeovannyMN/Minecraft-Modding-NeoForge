---
tipo: mecanica
status: em-andamento
verificacao: automatizada
atualizado: 2026-12-05
---
# Vohasarite e derivados

## Regra

`vohasarite` é o metal do mod; `raw_vohasarite` é a forma bruta que sai do minério. Minério em três dimensões, todos exigindo ferramenta correta e dropando experiência:

| Bloco | Experiência | Dureza |
|---|---|---|
| `vohasarite_ore` | 3–5 | 1,0 |
| `vohasarite_deepslate_ore` | 3–5 | 2,0 |
| `vohasarite_nether_ore` | 4–6 | 1,0 |
| `vohasarite_end_ore` | 5–7 | 1,0 |

`vohasar_charcoal` e `vohasar_ashes` também estão registrados como itens. A capivara troca `raw_vohasarite` por `vohasarite` (30%), o que dá uma segunda via ao metal sem mineração.

## Onde está no código

| Arquivo | Papel |
|---|---|
| `src/main/java/net/galak/vohasar/item/ModItems.java` | `VOHASARITE`, `RAW_VOHASARITE`, `VOHASAR_CHARCOAL`, `VOHASAR_ASHES` |
| `src/main/java/net/galak/vohasar/block/ModBlocks.java` | os quatro minérios |
| `src/main/java/net/galak/vohasar/datagen/MobBlockLootTableProvider.java` | loot dos minérios |
| `src/main/java/net/galak/vohasar/entity/custom/CapivaraMob.java` | escambo bruto → lingote |

## Como verificar

1. `./gradlew runGameTestServer` — testes de mineração em `BlockMiningGameTests`.
2. No jogo: minerar cada minério com picareta de ferro (deve falhar) e de diamante (deve dropar), conferindo XP.

## Pendências

- Fonte e uso de `vohasar_charcoal` e `vohasar_ashes` não estão documentados nesta rodada; o registro existe, o loop de survival desses dois não.
- Receita de fundição de `raw_vohasarite` → `vohasarite` não está descrita aqui.
