---
tipo: mecanica
status: em-andamento
verificacao: automatizada
atualizado: 2026-12-05
---
# Tupã's Wrath

## Regra

Encantamento de arma (tags `WEAPON_ENCHANTABLE` e `SWORD_ENCHANTABLE`), até nível 5, aplicado só na mão principal. Cada ataque chama um raio sobre a vítima — **um por nível**. É exclusivo com os encantamentos de dano (`DAMAGE_EXCLUSIVE`).

| Parâmetro | Valor |
|---|---|
| Peso | 5 |
| Nível máximo | 5 |
| Custo mínimo | dinâmico (3, +5 por nível) |
| Custo máximo | dinâmico (23, +5 por nível) |
| Custo de bigorna | 2 |
| Slots | `MAINHAND` |

O efeito é um `EnchantmentEntityEffect` próprio, disparado no `POST_ATTACK` do atacante para a vítima.

## Onde está no código

| Arquivo | Papel |
|---|---|
| `src/main/java/net/galak/vohasar/enchantment/ModEnchantments.java` | definição e exclusividade |
| `src/main/java/net/galak/vohasar/enchantment/custom/TupasWrathEffect.java` | código do efeito (`CODEC`) |
| `src/main/java/net/galak/vohasar/enchantment/ModEnchantmentEffects.java` | registro do codec |
| `src/generated/resources/data/vohasarpro/enchantment/tupas_wrath.json` | JSON gerado |

## Como verificar

1. `./gradlew test` — `EnchantmentDatapackTest` valida o JSON gerado.
2. No jogo: encantar uma espada com `/enchant`, atacar um mob e contar os raios por nível; tentar combinar com Sharpness e confirmar a exclusão.

## Pendências

Raio em mob sob chuva/teto tem comportamento vanilla; não há tratamento próprio.
