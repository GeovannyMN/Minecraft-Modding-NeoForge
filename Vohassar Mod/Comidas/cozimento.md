---
tipo: mecanica
status: em-andamento
verificacao: automatizada
atualizado: 2026-12-05
---
# Cozimento

## Regra

`baked_sweet_potato` e `baked_cassava` só existem cozidos, pelos três métodos vanilla e com os mesmos tempos da batata assada:

| Método | Tempo | Experiência |
|---|---|---|
| Forno | 200 t | 0,35 |
| Fumigador | 100 t | 0,35 |
| Fogueira | 600 t | 0,35 |

Ids das receitas: `baked_sweet_potato`, `baked_sweet_potato_from_smoking`, `baked_sweet_potato_from_campfire_cooking` (e os três equivalentes de `baked_cassava`).

Cozinhar a mandioca é o que remove o Veneno — a receita não carrega efeito, o item assado simplesmente não tem o componente de veneno.

## Onde está no código

| Arquivo | Papel |
|---|---|
| `src/main/java/net/galak/vohasar/datagen/ModRecipeProvider.java` (`bakedFood(...)`) | declara as seis receitas |
| `src/main/java/net/galak/vohasar/item/ModFoodProperties.java` | valores do assado |
| `src/generated/resources/data/vohasarpro/recipe/` | saída do datagen |

## Como verificar

1. `./gradlew runGameTestServer` — `bakedCropsHaveTheVanillaCookingRecipes` compara tempos e resultados.
2. No jogo: assar as duas raízes nos três métodos e conferir tempo, XP e ausência de Veneno.

## Pendências

Nenhuma.
