---
tipo: mecanica
status: em-andamento
verificacao: automatizada
atualizado: 2026-12-05
---
# Armadura de vohassaryte

## Regra

Tier acima de netherite, repetindo o salto diamante → netherite em porcentagem:

| Atributo | Vohassaryte | Netherite |
|---|---|---|
| Defesa total | 25 (4 / 10 / 7 / 4) | 20 (3 / 8 / 6 / 3) |
| Multiplicador de durabilidade | 41 (533 / 615 / 656 / 451) | 37 |
| Encantabilidade | 23 | 15 |
| Toughness | 4,5 | 3,0 |
| Resistência a knockback | 0,175 por peça (0,7 no conjunto) | 0,1 por peça |
| Reparo | `vohasarite` | lingote de netherite |
| Som de equipar | netherite | netherite |

## Onde está no código

| Arquivo | Papel |
|---|---|
| `src/main/java/net/galak/vohasar/armor/ModArmorMaterials.java` | material, defesa por peça, durabilidade, camadas de textura |
| `src/main/java/net/galak/vohasar/item/ModItems.java` | `vohassaryte_helmet/chestplate/leggings/boots` |
| `src/main/java/net/galak/vohasar/datagen/ModItemTagProvider.java` | tags de armadura |
| `src/main/resources/assets/vohasarpro/textures/models/armor/vohassaryte_layer_{1,2}.png` | textura vestida |

## Como verificar

1. `./gradlew runGameTestServer` — `ArmorTagGameTests` cobre as tags das quatro peças.
2. No jogo: vestir o conjunto e conferir 25 de armadura na tela de inventário, a resistência a knockback e o reparo com vohasarite.

## Pendências

Nenhuma.
