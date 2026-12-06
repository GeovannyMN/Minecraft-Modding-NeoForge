---
tipo: sistema
status: em-andamento
verificacao: automatizada
atualizado: 2026-12-05
---
# Encantamentos

## O que é

Os dois encantamentos do mod, ambos definidos por datapack (bootstrap em código, JSON gerado): Tupã's Wrath, ofensivo, e Swift Step, de armadura.

## Mecânicas

| Nota | Status | Resumo |
|---|---|---|
| [[Encantamentos/tupas-wrath\|tupas-wrath]] | em-andamento | raio no alvo a cada ataque, um por nível |
| [[Encantamentos/swift-step\|swift-step]] | em-andamento | Speed I–III conforme o número de peças com o encantamento |

## Estado

Os dois existem, com JSON gerado, traduções `en_us`/`pt_br` e teste de regressão sobre o datapack. Nenhum tem livro próprio nem receita de mesa de encantamento além do comportamento vanilla de encantabilidade.

## Onde está no código

| Caminho | Papel |
|---|---|
| `src/main/java/net/galak/vohasar/enchantment/ModEnchantments.java` | definição dos dois encantamentos |
| `src/main/java/net/galak/vohasar/enchantment/ModEnchantmentEffects.java` | registro do efeito custom |
| `src/main/java/net/galak/vohasar/enchantment/custom/TupasWrathEffect.java` | efeito do raio |
| `src/main/java/net/galak/vohasar/enchantment/SwiftStepHandler.java` | aplicação do Speed por peça |
| `src/test/java/net/galak/vohasar/regression/EnchantmentDatapackTest.java` | teste do JSON gerado |
