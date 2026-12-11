---
tipo: referencia
status: pronto
atualizado: 2026-12-11
---
# Testes

## Para que serve

Catálogo do que verifica o mod e como rodar. Nenhum teste aqui substitui a verificação manual no jogo; ele evita regressão silenciosa.

## Passo a passo

```
./gradlew test              # JUnit: assets gerados e datapack
./gradlew runGameTestServer # gametests: comportamento no jogo
./gradlew runData           # nunca junto com runGameTestServer
```

## Arquivos e testes

**Gametests — 95 testes em 7 classes (`src/main/java/net/galak/vohasar/gametest/`):**

| Classe | Cobre |
|---|---|
| `ModGameTests.java` | receitas, loot, comida, plantio, Blink Wand, Chisel, bloco mágico, lâmpada, bigorna e config (46 testes, ~1820 linhas, a maior) |
| `AchievementTabGameTests.java` | aba de conquistas: arquivo declarado, arquivo existente, capacidade |
| `ArmorTagGameTests.java` | tags de armadura |
| `BlockMiningGameTests.java` | mineração e drops de bloco |
| `EntityGameTests.java` | entidade e atributos: rebanho, hit-and-run, voo, respiração, knockback, cadência e efeitos de acerto de cada mob |
| `ToolGameTests.java` | ferramentas e tier |
| `VohasarLeavesGameTests.java` | folhas, decaimento e imunidade ao tick aleatório |

Testes de comida citados na documentação: `everyModFoodCanBeEaten`, `everyModFoodCountsTowardsBrazilianTaste`, `everyModFoodHasASource`, `chocolatedMilkCraftsFromSugarCocoaAndMilk`, `sweetPotatoMakesTwoSugar`, `bakedCropsHaveTheVanillaCookingRecipes`, `rawCropsPlantThemselvesOnFarmland`.

**Regressão JUnit — `src/test/java/net/galak/vohasar/regression/`:**

| Classe | Cobre |
|---|---|
| `GeneratedAssetsTest.java` | listas fixas de receitas e loot modifiers gerados |
| `AchievementTabAssetsTest.java` | assets da aba de conquistas |
| `EnchantmentDatapackTest.java` | JSON de encantamentos gerados |

CI (`.github/workflows/build.yml`) roda apenas `./gradlew build`, portanto gametest **não** roda em PR.
