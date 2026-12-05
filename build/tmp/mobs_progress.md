## 13. Progresso de implementação — fases 0 e 1 (capivara)

Registro do que foi realmente construído, conferido contra este plano. Estado em 4/12/2026: fases 0 e 1 concluídas e verificadas; **nada commitado** (as mudanças estão no working tree).

Verificação executada nesta ordem: `./gradlew compileJava` (OK), `./gradlew runData` (OK — gerou `loot_table/entities/capivara.json`, `neoforge/biome_modifier/spawn_capivara.json`, `tags/entity_type/passive_mobs.json` e `models/item/capivara_spawn_egg.json`) e `./gradlew runGameTestServer` (**73 testes, todos passaram**, em 7 classes). `runClient` **não** foi executado em nenhuma etapa, então nada visual foi visto em jogo.

### 13.1 O que saiu exatamente como o plano

| Item do plano | Onde está | Conferência |
|---|---|---|
| Hierarquia `Animal → AbstractVohasarAnimal → CapivaraMob`, sem flag de hostil (§2) | `entity/custom/` | capivara sem nenhum goal de ataque; `every_passive_mob_has_no_combat_goals` |
| `VohasarMob.spec()` + `MobSpec`/`AttributeProfile` (§2.1, §2.2) | `entity/` | atributos inteiros, conversão única em `toSupplier()` |
| XP fixo por mob (§2.2) | `getBaseExperienceReward()` nas três bases | capivara com **XP 2**, conferido em `every_mob_spawns_with_declared_attributes` |
| Stats da tabela §3 | `CapivaraMob.SPEC` | 16 vida / 0 dano / 0 armadura / 0 dureza / 250‰ / follow 16 / XP 2 / `CREATURE`; hitbox 0.9×0.9 |
| Reprodução com `SWEET_POTATO`/`CASSAVA` (§4.2) | `CapivaraMob.isFood` + `getBreedOffspring` | `passive_breeding_uses_mod_food` (trigo não serve; filhote é capivara) |
| Sentar sem jogador por perto, levantar ao levar dano (§4.2) | `entity/ai/RestWhenAloneGoal` + `CapivaraMob.isResting` | `capybara_sits_without_player` |
| Troca: `RAW_VOHASARITE` → `VOHASARITE` 30%, cooldown 2400 t, `VILLAGER_YES`/`VILLAGER_NO` (§4.3, §11) | `BarteringMob` + `CapivaraMob.mobInteract` | `capybara_barter_roll_is_within_range` (1000 rolagens semeadas em 270–330) |
| Loot vazio, porém registrado (§5) | `ModEntityLootTableProvider` | `capybara_drops_nothing`; `runData` não acusa entidade sem tabela |
| Ovo de spawn com as cores do `SPEC`, aceito na aba (§7.1) | `ModItems`/`ModCreativeModeTabs` | `capybara_spawn_egg` + `spawnEggItem` no datagen |
| Spawn natural por biome modifier, grupo de 3–5 (§7.2) | `ModDatapackProvider` | `spawn_capivara.json`: `#minecraft:is_river`, weight 10, min 3, max 5 |
| `SpawnPlacements` para todos (§7.2) | `ModEntities.registerSpawnPlacements` | `ON_GROUND` + `Animal::checkAnimalSpawnRules`, `REPLACE` |
| Tag por ramo (§7.3) | `ModEntityTagProvider` | `tags/entity_type/passive_mobs.json` |
| Testes da §7.4 que a capivara já permite | `gametest/EntityGameTests` | 5 testes novos, incluindo o parametrizado pela lista de specs |

### 13.2 O que mudou durante a criação

| O plano dizia | Ficou | Por quê |
|---|---|---|
| Spawn em `#minecraft:is_swamp` e `is_river` (§7.2) | só `#minecraft:is_river` | `BiomeTags.IS_SWAMP` **não existe** na 21.1.211 (§8.10) |
| `super(FeatureFlagSet.of(), registries)` (§7.3, §8.6) | `FeatureFlags.REGISTRY.allFlags()` | com `of()` o `runData` falhou de verdade: o provider pulava a capivara e depois rejeitava a tabela que ele mesmo gerou (`Created loot tables for entities not supported by datapack`) |
| Nada previsto | `registryIdsAreStable` (em `ModGameTests`) passou a listar `capivara_spawn_egg` | teste fora deste plano que fixa os ids de registro; falhou no primeiro `runGameTestServer` |
| `everyMobSpawnsWithDeclaredAttributes` cobre "todos (por spec)" (§7.4) | era um stub vazio da fase 0; agora confere vida 16, follow 16 e XP 2 da capivara | só tem o que conferir depois do primeiro mob concreto |
| Animações em `AnimationSet` + keyframes (§6) | capivara animada **processualmente** em `setupAnim` (passo, olhar, sentar) | fechar o rig primeiro; **nenhum** `AnimationSet` foi criado para a capivara, o orçamento de keyframes da §6 segue zerado |
| `QuadrupedVohasarModel` como rig de capivara e mico (§8.5) | criado já compartilhável, camada `vohasarpro:quadruped` | o mico ainda não existe; nada nele é específico de capivara além da textura |
| Textura da entidade "manual" (§8.9) | `textures/entity/capivara.png` 64×64 gerada por script a partir dos mesmos `texOffs` do modelo | garante UV casando; cores chapadas, sem pelagem desenhada |
| — (não previsto) | patas passaram a pivotar no quadril e as orelhas viraram filhas da cabeça | sem isso a pata girava em torno do pé e a orelha não acompanhava o olhar |
| — (não previsto) | `Pose.SITTING` animada no modelo (corpo baixa e inclina, traseiras dobradas, cauda no chão) | o plano pedia a pose no comportamento, não no rig |
| — (não previsto) | filhote encolhido em `CapivaraRenderer.scale` via `getAgeScale()` | `MobRenderer` não encolhe filhote sozinho; só a sombra já usava `getAgeScale()` |
| Registro dos renderers em `Vohasar.ClientModEvents` (§8.5) | `RegisterLayerDefinitions`/`RegisterRenderers` em `VohasarClient` | o `ClientModEvents` aninhado em `Vohasar` continua só com partículas e HUD; o atributo `bus` do `@EventBusSubscriber` está deprecado no FML 4.0.42 e é inferido pelo tipo do evento |

### 13.3 O que ainda não está feito (capivara)

- **Seguir o líder do rebanho**: a §4.2 pede "segue o líder a curta distância", mas a base só traz `FollowParentGoal` (filhote → adulto) e `TemptGoal` (jogador). Falta um goal de rebanho; o grupo de 3–5 hoje é só o spawn.
- **Animações keyframed** (§6: idle, walk, sit, eat, reação à troca): o rig e a pose sentada existem, mas nenhum `AnimationDefinition` foi escrito.
- **Verificação visual**: `runClient` nunca rodado — capivara adulta, filhote encolhido, sentar e troca não foram vistos em jogo.
- **Sons e pelagens próprios** (§9, item 9): fora do escopo das fases 0–1.
- **Commit**: nada commitado; `docs/`, `src/generated/`, `client/` e os arquivos novos de entidade estão no working tree.

### 13.4 Arquivos da fase 1

| Camada | Arquivos |
|---|---|
| Núcleo | `entity/{VohasarMob,MobSpec,AttributeProfile,BarteringMob,ModEntities}.java` |
| Base e concreto | `entity/custom/{AbstractVohasarMonster,AbstractVohasarAnimal,AbstractVohasarWaterAnimal,CapivaraMob}.java` |
| IA | `entity/ai/{RestWhenAloneGoal,package-info}.java` |
| Cliente | `client/model/{AnimationSet,QuadrupedVohasarModel}.java`, `client/render/CapivaraRenderer.java` |
| Datagen | `datagen/{ModEntityLootTableProvider,ModEntityTagProvider,DataGenerators,ModDatapackProvider,ModItemModelProvider}.java` |
| Testes | `gametest/{EntityGameTests,ModGameTests}.java` |
| Registro | `Vohasar.java`, `VohasarClient.java`, `item/{ModItems,ModCreativeModeTabs}.java` |
| Recursos | `assets/vohasarpro/textures/entity/capivara.png`, `lang/{en_us,pt_br}.json` e a saída em `src/generated/` |

Consequência para a fase 2: o ramo passivo provou a hierarquia, o XP fixo e o datagen de entidade; as pendências acima são de IA de rebanho e de cliente e **não bloqueiam** o Tupã-Raiv.
