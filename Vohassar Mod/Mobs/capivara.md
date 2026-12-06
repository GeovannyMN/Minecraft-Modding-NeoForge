---
tipo: mecanica
status: em-andamento
verificacao: automatizada
atualizado: 2026-12-05
---
# Capivara

## Regra

Animal passivo, o primeiro mob do mod.

| Atributo | Valor |
|---|---|
| Vida | 16 |
| Dano | 0 |
| Armadura / toughness | 0 / 0 |
| Alcance de seguimento | 16 |
| Velocidade | 0,250 (‰) |
| XP | 2 |
| Hitbox | 0,9 × 0,9 |
| Categoria | `CREATURE` |
| Cores do ovo | `0x6B4F35` / `0x2E2119` |

Comportamentos:

- **Descanso:** com `RestWhenAloneGoal`, senta quando nenhum jogador está a até 8 blocos; levanta ao levar dano.
- **Reprodução:** `sweet_potato` e `cassava` são comida; filhote é sempre capivara.
- **Escambo:** oferecer `raw_vohasarite` consome o item e devolve `vohasarite` em **30%** das vezes, com recarga de 2400 ticks (2 min) e sons de aldeão.
- **Spawn:** ovo de spawn próprio e spawn natural em biomas de rio (`#minecraft:is_river`, weight 10, grupo 3–5) por biome modifier; regras de spawn de animal na superfície (`ON_GROUND`, `checkAnimalSpawnRules`).

## Onde está no código

| Arquivo | Papel |
|---|---|
| `src/main/java/net/galak/vohasar/entity/custom/CapivaraMob.java` | `SPEC`, descanso, reprodução, escambo |
| `src/main/java/net/galak/vohasar/entity/ai/RestWhenAloneGoal.java` | goal de descanso |
| `src/main/java/net/galak/vohasar/entity/ModEntities.java` | registro, atributos, spawn placement |
| `src/main/java/net/galak/vohasar/datagen/ModDatapackProvider.java` | biome modifier `spawn_capivara` |
| `src/main/java/net/galak/vohasar/client/render/CapivaraRenderer.java`, `client/model/QuadrupedVohasarModel.java` | render e modelo |
| `src/main/java/net/galak/vohasar/datagen/ModEntityLootTableProvider.java` | loot table |

## Como verificar

1. `./gradlew runGameTestServer` — `EntityGameTests` cobre registro, atributos e escambo.
2. No jogo: `/summon vohasarpro:capivara`, afastar-se e ver sentar, alimentar com raiz para reproduzir, oferecer minério bruto várias vezes para medir os 30%.

## Pendências

- Comportamento de rebanho: o plano pede seguir o líder, mas só existem `FollowParentGoal` e `TemptGoal`; o grupo de 3–5 hoje é só o tamanho do spawn.
- Escambo: `capybara_barter_roll_is_within_range` fixa 1000 rolagens semeadas em 270–330, mas o caminho real (consumo da oferta, cooldown, sons) não tem teste.
