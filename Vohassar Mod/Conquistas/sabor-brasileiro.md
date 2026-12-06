---
tipo: mecanica
status: em-andamento
verificacao: automatizada
atualizado: 2026-12-05
---
# Sabor brasileiro

## Regra

Conquista do tipo **challenge**, ícone `baked_cassava`, pendurada em `vohasarpro:conquistas/root`. Exige comer **todas as 7 comidas** do mod — cada uma é um critério `minecraft:consume_item`, e todos são obrigatórios:

`guarana`, `chocolated_milk`, `acai`, `sweet_potato`, `cassava`, `baked_sweet_potato`, `baked_cassava`.

O gametest `everyModFoodCountsTowardsBrazilianTaste` falha se uma comida registrada não tiver critério aqui, então adicionar comida exige adicionar critério.

## Onde está no código

| Arquivo | Papel |
|---|---|
| `src/main/resources/data/vohasarpro/advancement/sabor_brasileiro.json` | os 7 critérios |
| `src/main/resources/assets/vohasarpro/lang/en_us.json`, `pt_br.json` | título e descrição |
| `src/main/java/net/galak/vohasar/gametest/ModGameTests.java` | teste de cobertura das comidas |

## Como verificar

1. `./gradlew runGameTestServer` — `everyModFoodCountsTowardsBrazilianTaste`.
2. No jogo: comer as 7 comidas em um mundo novo e conferir a conquista e o toast.

## Pendências

Nenhuma.
