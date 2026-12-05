---
tipo: mecanica
status: em-andamento
verificacao: automatizada
atualizado: 2026-12-05
---
# Capivara

## Regra

Animal de rebanho, o primeiro mob do mod.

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
- **Spawn:** ovo de spawn próprio; regras de spawn de animal na superfície (`ON_GROUND`, `checkAnimalSpawnRules`).

## Onde está no código

| Arquivo | Papel |
|---|---|
| `src/main/java/net/galak/vohasar/entity/custom/CapivaraMob.java` | `SPEC`, descanso, reprodução, escambo |
| `src/main/java/net/galak/vohasar/entity/ai/RestWhenAloneGoal.java` | goal de descanso |
| `src/main/java/net/galak/vohasar/entity/ModEntities.java` | registro, atributos, spawn placement |
| `src/main/java/net/galak/vohasar/client/render/CapivaraRenderer.java`, `client/model/QuadrupedVohasarModel.java` | render e modelo |
| `src/main/java/net/galak/vohasar/datagen/ModEntityLootTableProvider.java` | loot table |

## Como verificar

1. `./gradlew runGameTestServer` — `EntityGameTests` cobre registro, atributos e escambo.
2. No jogo: `/summon vohasarpro:capivara`, afastar-se e ver sentar, alimentar com raiz para reproduzir, oferecer minério bruto várias vezes para medir os 30%.

## Pendências

- Sem spawn natural por biome modifier registrado neste código; só ovo de spawn.
- Taxa de escambo (30%) não tem teste estatístico, só o caminho feliz.
