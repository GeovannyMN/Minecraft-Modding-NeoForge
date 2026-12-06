---
tipo: mecanica
status: em-andamento
verificacao: automatizada
atualizado: 2026-12-05
---
# Chisel

## Regra

Clique direito em um bloco suportado troca o bloco e gasta **1 de durabilidade** (durabilidade total 64). O item mostra uma variante "gasta" quando resta um quarto ou menos da durabilidade.

| De | Para |
|---|---|
| Pedra | Tijolos de pedra |
| Pedregulho musgoso | Tijolos de pedra musgosa |
| Ardósia | Tijolos de ardósia |
| Netherrack | Tijolos do Nether |
| Bloco de ferro | Bloco de vohasarite |

Cada uso toca som de mesa de ferraria e solta partículas de vohasar.

## Onde está no código

| Arquivo | Papel |
|---|---|
| `src/main/java/net/galak/vohasar/item/custom/ChiselItem.java` | mapa de blocos, desgaste, som, partículas |
| `src/main/java/net/galak/vohasar/item/ModItems.java` | registro com durabilidade 64 |
| `src/main/java/net/galak/vohasar/particle/ModParticles.java` | partícula usada no efeito |
| `src/main/java/net/galak/vohasar/datagen/ModItemModelProvider.java` | predicado `worn` do modelo |

## Como verificar

1. `./gradlew runGameTestServer` — `ModGameTests` cobre as conversões.
2. No jogo: converter os cinco blocos, conferir o custo de 1 de durabilidade e a troca de sprite perto de quebrar.

## Pendências

Nenhuma.
