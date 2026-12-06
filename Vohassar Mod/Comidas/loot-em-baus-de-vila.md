---
tipo: mecanica
status: em-andamento
verificacao: automatizada
atualizado: 2026-12-05
---
# Loot em baús de vila

## Regra

Guaraná, açaí, batata-doce crua e mandioca crua só entram no jogo por baús de casa de vila. São **quatro modificadores independentes**, cada um com 25% de chance e 1–2 unidades, então um mesmo baú pode trazer mais de uma comida. Os itens são **adicionados** ao loot vanilla, nunca substituem.

Tabelas afetadas (só as cinco casas que já guardam comida): `minecraft:chests/village/village_plains_house`, `desert_house`, `savanna_house`, `snowy_house`, `taiga_house`.

## Onde está no código

| Arquivo | Papel |
|---|---|
| `src/main/java/net/galak/vohasar/datagen/ModGlobalLootModifierProvider.java` | declara os quatro modificadores (`villageHouseFind()`, 25%, `UniformGenerator.between(1, 2)`) |
| `src/main/java/net/galak/vohasar/loot/AddLootModifier.java`, `ModLootModifiers.java` | tipo de modificador e registro |
| `src/generated/resources/data/vohasarpro/loot_modifiers/*_from_village_houses.json` | saída do datagen (não editar) |
| `src/generated/resources/data/neoforge/loot_modifiers/global_loot_modifiers.json` | registro global |

## Como verificar

1. `./gradlew runGameTestServer` — os testes de loot de vila em `ModGameTests` cobrem os quatro modificadores.
2. `./gradlew test` — `GeneratedAssetsTest` fixa a lista `*_from_village_houses`; adicionar comida sem atualizar a lista quebra de propósito.
3. No jogo: `/setblock` de um baú e `/loot insert` numa tabela de vila, repetindo até ver as quatro comidas.

## Pendências

A chance é por baú, não por item; se o design pedir uma comida por baú, é preciso um modificador conjunto em vez de quatro independentes.
