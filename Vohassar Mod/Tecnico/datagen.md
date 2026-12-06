---
tipo: mecanica
status: em-andamento
verificacao: automatizada
atualizado: 2026-12-05
---
# Datagen

## Regra

Todo recurso declarativo do mod (models, blockstates, tags, loot tables, receitas, loot modifiers, enchantments e features) é gerado por providers e escrito em `src/generated/resources/`. Rodar `./gradlew runData` reescreve essa árvore; ela é versionada e **nunca** editada à mão.

Exceção: tags escritas à mão em `src/main/resources/data/` não passam por provider — `vohasarpro:transformable_items`, `vohasarpro:incorrect_for_vohassaryte_tool` e `minecraft:enchantment/in_enchanting_table`.

`runData` nunca roda na mesma invocação do `runGameTestServer`: o teste leria recursos antigos.

## Onde está no código

| Arquivo | Gera |
|---|---|
| `datagen/DataGenerators.java` | registro do `DataGenerator` e do `GatherDataEvent` |
| `datagen/ModBlockStateProvider.java` | blockstates e modelos de bloco |
| `datagen/ModItemModelProvider.java` | modelos de item |
| `datagen/ModBlockTagProvider.java`, `ModItemTagProvider.java`, `ModEntityTagProvider.java` | tags |
| `datagen/MobBlockLootTableProvider.java`, `ModEntityLootTableProvider.java` | loot tables |
| `datagen/ModRecipeProvider.java` | receitas (inclui cozimento e chocolate) |
| `datagen/ModGlobalLootModifierProvider.java` | loot modifiers de vila |
| `datagen/ModDatapackProvider.java` | datapack entries (enchantments, features) |
| `datagen/ModDataMapProvider.java` | data maps |

Saída: `src/generated/resources/data/vohasarpro/…` e `…/assets/vohasarpro/…`.

## Como verificar

1. `./gradlew runData` e conferir que `git status` não mostra diferença inesperada (rodar duas vezes deve ser idempotente).
2. `./gradlew test` — `GeneratedAssetsTest` fixa listas de receitas e loot modifiers gerados; mudar uma fonte sem atualizar a lista quebra de propósito.

## Pendências

Nenhum provider cobre ainda avanços de receita além dos gerados pelo `RecipeProvider`; expansão só quando houver receita nova.
