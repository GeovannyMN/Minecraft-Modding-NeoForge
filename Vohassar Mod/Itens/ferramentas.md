---
tipo: mecanica
status: em-andamento
verificacao: automatizada
atualizado: 2026-12-05
---
# Ferramentas

## Regra

Tier `vohassaryte`, um passo acima de netherite, com os números em inteiros:

| Atributo | Valor | Netherite |
|---|---|---|
| Durabilidade | 2643 | 2031 |
| Velocidade de mineração | 11 | 9 |
| Dano bônus | 6 | 4 |
| Encantabilidade | 23 | 15 |
| Reparo | `vohasarite` | lingote de netherite |

Cinco ferramentas: picareta (dano base 1,0), machado (5,0), pá (2,0), espada (3, ataque −2,0) e enxada (−4,0). O tier não recusa nenhum bloco; blocos que exigem vohassaryte entram em `ModTags.Blocks.NEEDS_VOHASSARYTE_TOOL`, recusada por **todos** os tiers abaixo (madeira, pedra, ferro, ouro, diamante e netherite).

## Onde está no código

| Arquivo | Papel |
|---|---|
| `src/main/java/net/galak/vohasar/tool/ModToolTiers.java` | constante do tier (não é registro) |
| `src/main/java/net/galak/vohasar/item/ModItems.java` | as cinco ferramentas |
| `src/main/java/net/galak/vohasar/util/ModTags.java` | `NEEDS_VOHASSARYTE_TOOL` e tags de incorreto |
| `src/main/java/net/galak/vohasar/datagen/ModBlockTagProvider.java` | tags geradas |

## Como verificar

1. `./gradlew runGameTestServer` — `ToolGameTests` cobre tier e tags.
2. No jogo: comparar durabilidade e velocidade com netherite e confirmar que a picareta mina o minério de vohasarite.

## Pendências

Nenhuma.
