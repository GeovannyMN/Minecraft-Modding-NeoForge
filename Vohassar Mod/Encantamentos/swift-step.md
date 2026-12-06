---
tipo: mecanica
status: em-andamento
verificacao: automatizada
atualizado: 2026-12-05
---
# Swift Step

## Regra

Encantamento de armadura com **nível máximo 1 por peça**: a força vem de quantas peças estão vestidas, não do nível.

| Peças com o encantamento | Efeito |
|---|---|
| 1 | Speed I |
| 2 ou 3 | Speed II |
| 4 | Speed III |

| Parâmetro | Valor |
|---|---|
| Peso | 5 |
| Nível máximo | 1 |
| Custo mínimo | dinâmico (5, +10 por nível) |
| Custo máximo | dinâmico (25, +10 por nível) |
| Custo de bigorna | 1 |
| Slots | `ARMOR` |

A aplicação é feita por `SwiftStepHandler`, que conta as peças e aplica/remove o efeito — o encantamento em si não carrega efeito de componente.

## Onde está no código

| Arquivo | Papel |
|---|---|
| `src/main/java/net/galak/vohasar/enchantment/ModEnchantments.java` | definição |
| `src/main/java/net/galak/vohasar/enchantment/SwiftStepHandler.java` | contagem de peças e aplicação do Speed |
| `src/generated/resources/data/vohasarpro/enchantment/swift_step.json` | JSON gerado |

## Como verificar

1. `./gradlew test` — `EnchantmentDatapackTest` valida o JSON.
2. No jogo: encantar 1, 2 e 4 peças, vestir e conferir o nível de Speed no inventário; tirar uma peça e ver o nível cair.

## Pendências

O efeito não é reaplicado em troca de dimensão/morte até o próximo tick do handler; verificar se há caso de efeito preso.
