---
tipo: mecanica
status: em-andamento
verificacao: automatizada
atualizado: 2026-12-11
---
# Boto

## Regra

Animal aquático passivo, o primeiro mob do ramo `WaterAnimal`.

| Atributo | Valor |
|---|---|
| Vida | 14 |
| Dano | 0 |
| Armadura / toughness | 0 / 0 |
| Alcance de seguimento | 16 |
| Velocidade | 0,250 (‰) |
| XP | 2 |
| Hitbox | 0,8 × 0,5 |
| Categoria | `WATER_CREATURE` |
| Cores do ovo | `0xC98C8C` / `0x7A4A4A` |
| Ar máximo | 1200 ticks (60 s) |

Comportamentos:

- **Ar limitado:** o ar cai enquanto os olhos estão debaixo d'água e enche de novo quando a cabeça sai. Isso não vem de `WaterAnimal`, que fixa o ar em 300 dentro d'água (peixe não afoga): dentro da água o `BotoMob.handleAirSupply` não mexe no ar e deixa o gancho de respiração do NeoForge cuidar do resto. O boto **não** está na tag `#minecraft:can_breathe_under_water`, então afoga de verdade.
- **Ar na terra:** fora da água o `handleAirSupply` devolve a conta à base, que tira 1 tick de ar por tick. O boto encalhado perde ar e morre em 60 s, sem recompensa.
- **Encalhado:** não volta sozinho. `WaterBoundPathNavigation` só monta caminho em água (`allowBreaching` é do tipo golfinho) e o `SmoothSwimmingMoveControl` só move com caminho ativo, então nenhum goal tira o boto da terra. `TryFindWaterGoal` foi removido por isso: só consumia um goal. Quem tira é o jogador, empurrando ou rebocando.
- **Superfície:** `SurfaceForAirGoal` entra quando o ar chega à metade, sobe a coluna d'água até o último bloco de água e empurra o corpo para cima até o olho sair da água.
- **Natação:** `RandomSwimmingGoal` sorteia posições nadáveis; `SmoothSwimmingMoveControl` e `WaterBoundPathNavigation` vêm da base `AbstractVohasarWaterAnimal` (§2.3).
- **Curiosidade:** `CuriousSwimmerGoal` faz o boto nadar atrás do jogador ou do barco mais perto, a até 16 blocos, parando a 3 blocos. Só conta alvo com os pés na água: jogador na margem ou barco na terra não puxam o boto para fora, onde ele encalha e não volta. Passageiro não conta (o barco é o alvo).
- **Salto ocasional:** `LeapOutOfWaterGoal` (cópia do salto do golfinho) tenta saltar 1 vez a cada 200 ticks. Só salta se a frente for água com dois blocos de ar em cima, então a queda volta para a água.
- **Animações:** `swim` com os olhos debaixo d'água, `surface` na respiração e `jump` só no salto. Só os pés fora da água não bastam: a subida para respirar também tira o corpo do último bloco. A pose `jump` vem da flag `BotoMob.isLeaping()`, que abre com o empurrão do salto (velocidade vertical acima de 0,3, que a subida para respirar nunca passa) e fecha ao voltar para a água ou encostar no chão.
- **Spawn:** ovo próprio e spawn natural em rios (`#minecraft:is_river`, weight 8, grupo 1–2) por biome modifier; regra `IN_WATER` com `checkSurfaceWaterAnimalSpawnRules`, que pede água acima e até 13 blocos abaixo do nível do mar.
- **Sem reprodução:** `WaterAnimal` não é `Animal`, então não há `BreedGoal` nem filhote (§2.3).
- **Loot:** nada, só XP (§5); a tabela vazia continua registrada.

## Onde está no código

| Arquivo | Papel |
|---|---|
| `src/main/java/net/galak/vohasar/entity/custom/BotoMob.java` | `SPEC`, ar máximo, goals |
| `src/main/java/net/galak/vohasar/entity/custom/AbstractVohasarWaterAnimal.java` | base do ramo aquático |
| `src/main/java/net/galak/vohasar/entity/ai/SurfaceForAirGoal.java` | subir para respirar |
| `src/main/java/net/galak/vohasar/entity/ai/CuriousSwimmerGoal.java` | seguir jogador/barco que flutua |
| `src/main/java/net/galak/vohasar/entity/ai/LeapOutOfWaterGoal.java` | salto ocasional |
| `src/main/java/net/galak/vohasar/entity/ModEntities.java` | registro, atributos, spawn placement |
| `src/main/java/net/galak/vohasar/datagen/ModDatapackProvider.java` | biome modifier `spawn_boto` |
| `src/main/java/net/galak/vohasar/datagen/ModEntityLootTableProvider.java` | loot table vazia |
| `src/main/java/net/galak/vohasar/client/render/BotoRenderer.java`, `client/model/BotoModel.java`, `client/model/BotoAnimations.java` | render, rig de golfinho (corpo afunilando, melon, rostro, dorsal, peitorais e cauda) e animações `swim`/`surface`/`jump` |
| `tools/gen-boto-texture.mjs` | gerador da textura 64×64 de 5 cores chapadas (layout de UV a partir do rig) |
| `src/main/resources/assets/vohasarpro/textures/entity/boto.png` | textura 64×64 de boto-rosa em **5 cores chapadas** (`#E8A1AD`, `#D07E8E`, `#B05E70`, `#F7DDE0`, `#3A202A`): dorso e nadadeiras escuros, flanco em bandas duras, barriga creme, olho 2×2 e espiráculo |

## Como verificar

1. `./gradlew runGameTestServer` — `EntityGameTests`: `boto_air_drains_under_water` (o ar cai debaixo d'água), `boto_breathes_at_surface` (goal ligado, ar baixo sobe, chega ao último bloco de água), `boto_stranded_on_land_loses_air` (numa laje ao lado da piscina, `moveTo` não acha caminho e o ar cai), `boto_is_curious_about_players_and_boats` (barco a 4 blocos puxa, barco colado não, barco na terra não, jogador a pé conta e vaca não) `boto_leaps_out_of_water` (teto barra o salto; água limpa na frente deixa e o empurrão vertical acontece) e `boto_jump_pose_needs_the_leap_impulse` (a subida de 0,12 para respirar não abre a pose `jump`, o empurrão de 0,7 abre, a água e o chão fecham e a queda mantém).
2. `./gradlew test` — `ModelGeometryTest` cobre o rig `boto`, o layout de UV e as 5 cores chapadas (`botoTextureUsesFiveFlatColours`); `GeneratedAssetsTest` cobre o ovo de spawn. `node tools/gen-boto-texture.mjs` regenera a textura e imprime os `texOffs` do rig.
3. No jogo: `/summon vohasarpro:boto` num rio, afastar-se e ver o boto subir para respirar; conferir vida, hitbox e categoria. Na arte, silhueta de golfinho com melon, rostro longo, dorsal e peitorais em degrau e cauda horizontal; dorso e nadadeiras em rosa escuro, flanco com faixas duras e barriga creme.

## Pendências

- **Nadar atrás do alvo:** o teste confere a decisão do goal (alvo, água, 3 blocos de folga), não o caminho de natação até um alvo que se move. Ver em jogo.
- **Salto em jogo:** o teste separa a checagem do salto do sorteio (intervalo 1) e confere o empurrão, mas o salto real, a queda e a animação `jump` só se veem em jogo.
- **Encalhado no jogo:** a limitação (não volta sozinho) está fixada em teste, mas nenhum goal de resgate foi escrito; decidir se o boto deve morrer na terra ou receber ajuda.
- **Encher o ar:** a volta do ar na superfície não é encenada em gametest — o nível de teste não atualiza as flags de água da entidade movida à mão —, só foi verificada pela regra (`handleAirSupply` fica quieto com o corpo na água, quem decide é o gancho do NeoForge).
- **Verificação visual:** `runClient` não rodado — rig, textura e as animações `swim`/`surface`/`jump` não foram vistos em jogo.
- **Sons** próprios ficam para a fase 9.
