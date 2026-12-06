---
tipo: sistema
status: em-andamento
verificacao: automatizada
atualizado: 2026-12-05
---
# Comidas e culturas

## O que é

As 7 comidas do mod, todas com fonte no survival, e as duas culturas que sustentam a parte agrícola (batata-doce e mandioca). Nenhuma comida depende do criativo.

## Mecânicas

| Nota | Status | Resumo |
|---|---|---|
| [[Comidas/loot-em-baus-de-vila\|loot-em-baus-de-vila]] | em-andamento | 4 loot modifiers, 25% por baú, 1–2 unidades |
| [[Comidas/culturas\|culturas]] | em-andamento | raiz = semente, idades 0–7, colheita 3–6, aldeão replanta |
| [[Comidas/cozimento\|cozimento]] | em-andamento | forno/fumigador/fogueira, mesmos tempos da batata assada |
| [[Comidas/receita-chocolated-milk\|receita-chocolated-milk]] | em-andamento | açúcar + cacau + balde de leite, balde volta vazio |

## Estado

Valores de fome e saturação (saturação em pontos = fome × modificador × 2):

| Comida | Fome | Saturação | Efeito |
|---|---|---|---|
| `guarana` | 3 | 3.0 | Speed 800 t, 75% |
| `acai` | 2 | 4.0 | — |
| `sweet_potato` | 3 | 3.6 | — |
| `cassava` | 2 | 1.2 | Veneno I 60 t, 60% |
| `baked_sweet_potato` | 5 | 8.0 | — |
| `baked_cassava` | 7 | 7.0 | — |
| `chocolated_milk` | 5 | 9.0 | Health Boost 200 t, 50% |

A `sweet_potato` também rende **2 açúcares** (`sugar_from_sweet_potato`). As duas raízes e as duas assadas são compostáveis: 65% cru e 85% assado, as mesmas chances da batata e da cenoura.

## Decisões

- [[Tecnico/decisoes-da-vault|Decisões da vault]] — por que item e equipamento são áreas separadas.

## Onde está no código

| Arquivo | Papel |
|---|---|
| `src/main/java/net/galak/vohasar/item/ModFoodProperties.java` | valores de fome, saturação e efeito |
| `src/main/java/net/galak/vohasar/item/ModItems.java` | registro dos itens |
| `src/main/java/net/galak/vohasar/block/ModBlocks.java` | blocos das culturas |
| `src/main/java/net/galak/vohasar/datagen/ModRecipeProvider.java` | receitas e cozimento |
| `src/main/java/net/galak/vohasar/datagen/ModGlobalLootModifierProvider.java` | loot de vila |
| `src/main/java/net/galak/vohasar/item/custom/ChocolatedMilk.java` | comportamento do chocolate |
