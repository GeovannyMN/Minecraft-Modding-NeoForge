---
tipo: mecanica
status: em-andamento
verificacao: automatizada
atualizado: 2026-12-09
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

**Modelo:** rig quadrúpede compartilhado (`QuadrupedVohasarModel`), corpo de 14×7×16 unidades, topo da cabeça em y=10 (~0,91 bloco) e chão em y=24. A textura 64×64 em `textures/entity/capivara.png` foi repintada nos novos UVs, com focinho, orelhas e olhos próprios.

Comportamentos:

- **Rebanho:** com `FollowHerdLeaderGoal`, segue o adulto mais antigo do grupo (o de menor id) e para a 3 blocos dele; o líder não tem ninguém a seguir, então o grupo se junta em volta dele. O goal e o descanso dividem a prioridade 4, com o rebanho adicionado antes: andar vence sentar enquanto o grupo está separado, e a tentação com comida (prioridade 4, adicionada antes dos dois) continua vencendo.
- **Descanso:** com `RestWhenAloneGoal`, senta quando nenhum jogador está a até 8 blocos; levanta ao levar dano.
- **Reprodução:** `sweet_potato` e `cassava` são comida; filhote é sempre capivara.
- **Escambo:** oferecer `raw_vohasarite` consome o item e devolve `vohasarite` em **30%** das vezes, com recarga de 2400 ticks (2 min) e sons de aldeão.
- **Spawn:** ovo de spawn próprio e spawn natural em biomas de rio (`#minecraft:is_river`, weight 10, grupo 3–5) por biome modifier; regras de spawn de animal na superfície (`ON_GROUND`, `checkAnimalSpawnRules`).

## Onde está no código

| Arquivo | Papel |
|---|---|
| `src/main/java/net/galak/vohasar/entity/custom/CapivaraMob.java` | `SPEC`, rebanho, descanso, reprodução, escambo |
| `src/main/java/net/galak/vohasar/entity/ai/FollowHerdLeaderGoal.java` | goal de rebanho |
| `src/main/java/net/galak/vohasar/entity/ai/RestWhenAloneGoal.java` | goal de descanso |
| `src/main/java/net/galak/vohasar/entity/ModEntities.java` | registro, atributos, spawn placement |
| `src/main/java/net/galak/vohasar/datagen/ModDatapackProvider.java` | biome modifier `spawn_capivara` |
| `src/main/java/net/galak/vohasar/client/render/CapivaraRenderer.java`, `client/model/QuadrupedVohasarModel.java` | render e geometria |
| `src/main/resources/assets/vohasarpro/textures/entity/capivara.png` | textura 64×64 do rig |
| `src/main/java/net/galak/vohasar/datagen/ModEntityLootTableProvider.java` | loot table |

## Como verificar

1. `./gradlew runGameTestServer` — `EntityGameTests` cobre registro, atributos, escambo e rebanho: `capybara_follows_the_herd_leader` spawna duas capivaras a 8 blocos e pergunta ao goal — a mais velha não segue ninguém, a mais nova a 8 blocos quer seguir e, colada na líder, larga a ideia. O andar em si ficou fora do teste: caminhar no nível de teste depende de chão e caminho que ele nem sempre dá.
2. No jogo: `/summon vohasarpro:capivara` duas vezes, afastar uma da outra e ver a mais nova andar até a mais velha; afastar-se do grupo e ver sentar; alimentar com raiz para reproduzir; oferecer minério bruto várias vezes para medir os 30%.
3. Visual do modelo (manual, pendente): `./gradlew runClient`, `/summon vohasarpro:capivara` e conferir corpo, focinho, orelhas, olhos, pose `sit` e filhote.

## Pendências

- Escambo: `capybara_barter_roll_is_within_range` fixa 1000 rolagens semeadas em 270–330, mas o caminho real (consumo da oferta, cooldown, sons) não tem teste.
- Modelo novo (2026-12-09): `./gradlew test` passa — `ModelGeometryTest` cobre as costuras do rig e a cobertura da textura —, mas rig e textura ainda não foram vistos em jogo; `runClient` pendente.
