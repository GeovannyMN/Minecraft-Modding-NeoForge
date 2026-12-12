---
tipo: plano
status: em-andamento
atualizado: 2026-12-11
etapa-atual: "fases 0 a 6 concluídas; fase 7 (Guardião) é a próxima"
---

> [!INFO] Escopo da área de mobs: 2 dos 8 mobs planejados não existem no código (guardião e mico-leão-dourado); capivara, arara, Tupã-Raiv, Curupira, boto e mapinguari já existem. A capivara está em [[Mobs/capivara]], e Tupã-Raiv e Curupira em `TupaRaivMob`/`CurupiraMob`. Texto migrado do antigo `docs/mobs.md` (removido; histórico no git) em 2026-12-05 sem reescrita; as fases estão na checklist de `## Etapas`.

# Vohasar — Plano Unificado de Mobs (Hostis + Passivos)

Este documento substitui, como **fonte da verdade do design**, os dois planos anteriores do mod **Vohasar** (`mod_id = vohasarpro`, NeoForge 1.21.1): *Vohasar — Plano de Mobs Hostis* e *Vohasar — Plano de Mobs Passivos*. Os dois **continuam existindo** como histórico de decisão; nada foi apagado. O que muda é que stats, atributos, animações, datagen, testes, riscos e fases deixam de ser escritos duas vezes e passam a viver uma vez só, sobre uma **hierarquia de classes única**.

Escopo consolidado: **8 mobs** — 4 hostis (Tupã-Raiv, Curupira, Mapinguari, Guardião) e 4 passivos (capivara, arara, boto, mico-leão-dourado opcional). Fora de escopo, nos dois planos e aqui: GeckoLib, sons e pelagens próprios, chefe de dimensão, dimensão nova, loot exclusivo de progressão.

## 1. O que foi unificado e o que foi corrigido

| Item | Plano hostil | Plano passivo | Neste plano |
|---|---|---|---|
| Convenção de atributos inteiros | presente, detalhada | ausente (só velocidade em ‰) | §2.2, vale para os 8 mobs |
| Tabela de stats | 4 mobs | 4 mobs | §3, tabela única de 8 |
| Mecânicas de comportamento | por mob | por mob | §4, por **ramo** |
| Drops | proposta de vohassaryte | tabela própria | §5, tabela única |
| Orçamento de animações | 150 keyframes | 150 keyframes | §6, um único orçamento por rig |
| Datagen e testes | quase idêntico nos dois | quase idêntico nos dois | §7, escrito uma vez |
| Registro / spawn egg / listener | igual nos dois | igual nos dois | §7.1, um único caminho |
| **Pacotes e arquivos** | espalhado na prosa | espalhado na prosa | **§8, mapa único de classes e providers** |
| Fases | 5 ondas hostis | 5 ondas passivas | `## Etapas`, uma sequência de **10 etapas** (fase 0 a 9) |
| Riscos | 5 itens | 7 itens | §10, 12 itens sem repetição |
| "a suíte atual tem 41 testes" | afirmado | afirmado | **corrigido**: são **82 gametests** em 7 classes (`ModGameTests` com 1820 linhas) |
| Total de animações do plano hostil | linha "17 usos" | — | **corrigido**: a soma real é 23 usos / 14 definições / ~150 keyframes |

Divergência real entre os dois planos, agora resolvida explicitamente: o hostil deixava **spawn natural fora do escopo** e o passivo já o definia por *biome modifier*. Decisão única em §7.2: ovos de spawn para os 8 desde a fase 0; spawn natural por biome modifier para os passivos no seu próprio ciclo; hostis só na fase 9.

## 2. Uma hierarquia, não oito mobs soltos

O ganho de unificar os dois planos é justamente este: **mob passivo e mob hostil são classes diferentes, não uma flag**. Nada de `if (isHostile)` espalhado; o ramo da árvore é o comportamento.

```
PathfinderMob
└── AbstractVohasarMonster            (implements Enemy)
    ├── TupaRaivMob
    ├── CurupiraMob
    ├── MapinguariMob
    └── GuardiaoMob

Animal                                 (vanilla, já traz AgeableMob)
└── AbstractVohasarAnimal
    ├── CapivaraMob
    ├── AraraMob
    └── MicoLeaoDouradoMob

WaterAnimal                            (vanilla)
└── AbstractVohasarWaterAnimal
    └── BotoMob
```

**Por que três raízes e não uma:** Java tem herança simples, e `Animal`/`WaterAnimal` são raízes vanilla distintas (reprodução, `getBreedOffspring`, navegação aquática). Forçar os passivos a herdar de um `AbstractVohasarMob extends PathfinderMob` custaria reimplementar `AgeableMob` à mão. Então o contrato comum **não** é uma superclasse: é a interface abaixo, com os dados vindo de um record e o comportamento compartilhado por composição. É o mesmo motivo pelo qual `MobSpec` existe separado das classes.

### 2.1 Contrato comum — `VohasarMob` (interface)

```java
public interface VohasarMob {
    MobSpec spec(); // dados de registro: atributos, XP, hitbox, categoria, ovo
}
```

As três bases abstratas implementam a interface e entregam o que for realmente comum. Tudo que depende do ramo vira **hook** (§2.4). Nenhuma dessas três bases é instanciável, e nenhuma tem campo `boolean hostile`/`boolean passive`. A interface carrega **só** dado de registro: animação fica de fora porque `AnimationDefinition` é `@OnlyIn(Dist.CLIENT)` — o `AnimationSet` vive em `client.model` (§8.5).

### 2.2 Dados de registro — `MobSpec` e `AttributeProfile`

`AttributeProfile` é um `record` com os atributos em **inteiros** e uma única função de conversão:

| Atributo vanilla | Tipo | Como o plano escreve | Onde converte |
|---|---|---|---|
| `MAX_HEALTH` | double | `24` | `AttributeProfile.toSupplier()` |
| `ATTACK_DAMAGE` | double | `5` | idem |
| `ARMOR` | double | `4` | idem |
| `ARMOR_TOUGHNESS` | double | `0` / `8` | idem |
| `FOLLOW_RANGE` | double | `32` | idem |
| `MOVEMENT_SPEED` | double | `330 / 1000.0` | idem, com comentário "‰" |
| `ATTACK_KNOCKBACK` | double | `0` ou `1` | idem |
| `KNOCKBACK_RESISTANCE` | double | `0` ou `1` | idem |
| `SCALE` | double | omitido (padrão) | — |

Duas exceções inevitáveis, documentadas **aqui uma vez** em vez de por mob: `MOVEMENT_SPEED` é fração de blocos por tick (logo ‰ na origem e divisão explícita na conversão) e `KNOCKBACK_RESISTANCE` só tem `0`/`1` como valores úteis (logo é booleano de fato). `ATTACK_KNOCKBACK` também fica em 0/1.

`MobSpec(AttributeProfile attributes, int xp, float width, float height, MobCategory category, int eggPrimary, int eggSecondary)`:

- a **hitbox** é do registro (`EntityType.Builder.sized(width, height)`); o **XP** é **valor fixo por mob** (`MobSpec.xp`, `int`) e não tem setter no builder na 1.21.1. Não basta escrever em `Mob.xpReward` (campo `protected int`): `Animal` e `WaterAnimal` sobrescrevem `getBaseExperienceReward()` com `1 + this.level().random.nextInt(3)` e **ignoram** o campo. Por isso as **três** bases sobrescrevem `getBaseExperienceReward()` devolvendo `spec().xp()` — um único mecanismo para os três ramos, imune ao sorteio vanilla, sem escrever no campo e sem faixa escondida;
- `AttributeProfile.toSupplier()` é o **único** lugar do mod que converte inteiro em `double` de atributo. Era exatamente a prosa repetida nos dois planos;
- cada classe declara `public static final MobSpec SPEC` e devolve `SPEC` em `spec()`; `ModEntities` só itera a lista de specs.

### 2.3 O que cada base entrega (e o que o filho só declara)

| Base abstrata | Entrega por herança | O filho só declara |
|---|---|---|
| `AbstractVohasarMonster` | `registerGoals()` chamando `addCombatGoals(...)` + `addMovementGoals(...)`; alvo `NearestAttackableTargetGoal<Player>` (pacote `ai.goal.target`) com o *follow range* do spec; `onSuccessfulHit(...)` chamando `nextHitEffect(...)`; `getBaseExperienceReward()` → `spec().xp()` | `SPEC`, a lista de goals de combate, o efeito de acerto, as animações |
| `AbstractVohasarAnimal` | reprodução completa: `getBreedOffspring(ServerLevel, AgeableMob)` (abstrato em `AgeableMob`, retorna `AgeableMob`), `isFood(ItemStack)` (abstrato em `Animal`), `BreedGoal`, `FollowParentGoal`, `TemptGoal`, `PanicGoal`, `WaterAvoidingRandomStrollGoal`, escala de filhote, `getBaseExperienceReward()` → `spec().xp()` (cancela o `1 + random.nextInt(3)` de `Animal`) | `SPEC`, o item de comida/reprodução, a fábrica do filhote, animações extras |
| `AbstractVohasarWaterAnimal` | `WaterAnimal` é `PathfinderMob`, **não** `Animal`: sem `getBreedOffspring`/`isFood`/`BreedGoal`; herda `handleAirSupply(int)` (afogamento fora d'água) e sobrescreve o `1 + random.nextInt(3)` de `WaterAnimal` com `getBaseExperienceReward()` → `spec().xp()`; usa `SmoothSwimmingMoveControl(this, 85, 10, 0.02F, 0.1F, true)` + `WaterBoundPathNavigation` (par do golfinho) e `PanicGoal` | `SPEC`, o alcance de superfície (`getMaxAirSupply()`), a animação de superfície |

### 2.4 Polimorfismo: hooks e uma interface

| Hook / interface | Default | Quem sobrescreve | Efeito herdado por quem não sobrescreve |
|---|---|---|---|
| `addCombatGoals(GoalSelector, double speed)` | vazio | os 4 hostis | passivo **não ataca por herança**, sem flag |
| `nextHitEffect(LivingEntity target)` | `null` | Tupã-Raiv (descarga), Curupira (fogo/cegueira), Mapinguari (letargia), Guardião (ciclo) | acerto sem efeito, sem código condicional |
| `createBaby(ServerLevel)` (via `getBreedOffspring`) | abstrato | capivara, arara, mico | — |
| `BarteringMob.barter(Player, InteractionHand)` | — | só `CapivaraMob` | demais mobs nem implementam a interface |
| `BarteringMob.rollBarter(RandomSource)` | `nextInt(100) < 30`, comentário "30%" | — (default único) | a regra dos 30% existe **uma vez** |

Dois usos de polimorfismo que valem destacar porque removem duplicata de código, não só de documento:

1. **`HitAndRunMeleeGoal extends MeleeAttackGoal`** — Curupira não reimplementa perseguição: ele estende o goal vanilla e sobrescreve `stop()`/`canContinueToUse()` para inserir o recuo de N ticks. Perseguição, alcance e cooldown continuam vindo do vanilla.
2. **`Guardião`** não tem IA própria de "alternar efeitos": ele devolve `hitEffects.get(cycle++ % hitEffects.size())` no mesmo hook `nextHitEffect`, e o ciclo de pausas é só o `attackCooldown` maior no `SPEC`. Mini-boss vira **configuração**, não uma quarta implementação de combate.

## 3. Tabela única de stats (8 mobs)

| Mob | Onda | Ramo | Papel | Vida | Dano | Armadura | Dureza | Vel. (‰) | Follow | XP | Categoria |
|---|---|---|---|---|---|---|---|---|---|---|---|
| Capivara | 1 | passivo | herbívoro de rebanho | 16 | 0 | 0 | 0 | 250 | 16 | 2 | `CREATURE` |
| Tupã-Raiv | 2 | hostil | soldado rápido | 24 | 5 | 4 | 0 | 330 | 32 | 5 | `MONSTER` |
| Curupira | 3 | hostil | soldado ágil (hit-and-run) | 90 | 4 | 2 | 0 | 350 | 24 | 8 | `MONSTER` |
| Arara | 4 | passivo | ave que voa e empoleira | 8 | 0 | 0 | 0 | 300 | 24 | 2 | `CREATURE` |
| Boto | 5 | passivo | aquático curioso | 14 | 0 | 0 | 0 | 250 | 16 | 2 | `WATER_CREATURE` |
| Mapinguari | 6 | hostil | tanque lento | 80 | 25 | 20 | 8 | 210 | 24 | 12 | `MONSTER` |
| Guardião | 7 | hostil | mini-boss | 140 | 20 | 20 | 8 | 270 | 40 | 50 | `MONSTER` |
| Mico-leão-dourado | 9 (opcional) | passivo | arborícola | 10 | 0 | 0 | 0 | 300 | 16 | 1 | `CREATURE` |

Leitura: os passivos são todos dano 0 / armadura 0 — isso não é omissão de tabela, é o contrato do ramo (§2.4). No lado hostil, Tupã-Raiv é o mais rápido e alcança de longe (follow 32); Curupira bate e recua com a maior velocidade e 90 de vida (ajuste da fase 3), mas sem armadura; Mapinguari é vida + armadura com velocidade baixa e o maior dano do ramo, 25 por golpe a cada 3 s (ajuste da fase 6, ver [[Mobs/golpe-do-mapinguari|golpe do Mapinguari]]); Guardião fecha a onda com vida e XP altos. Dano e armadura conversam com a linha vohassaryte sem estourar a escala: nenhum mob comum passa de 4 de armadura, e só o tanque e o mini-boss chegam a 20 (ver regra de tier, §10). A coluna XP é **valor fixo por mob**: as três bases sobrescrevem `getBaseExperienceReward()` devolvendo `spec().xp()` (§2.2), o que anula o `1 + random.nextInt(3)` de `Animal`/`WaterAnimal`.

## 4. Mecânicas por mob (comportamento, não stats)

### 4.1 Ramo hostil

- **Tupã-Raiv** — perseguição direta com `MeleeAttackGoal`; follow range 32 para puxar o jogador de longe e 330‰ para fechar a distância. `nextHitEffect`: descarga elétrica curta (dano extra + Lentidão I por ~2 s), a validar na fase 2.
- **Curupira** — `HitAndRunMeleeGoal`: aproxima, acerta e recua por alguns ticks, usando 350‰ e o dano menor. `nextHitEffect`: fogo breve ou cegueira curta, a validar na fase 3.
- **Mapinguari** — aproximação lenta, dano alto (25), `KNOCKBACK_RESISTANCE = 1` e `PacedMeleeAttackGoal` com 60 ticks entre golpes. `nextHitEffect`: Lentidão II por 120 ticks — validado na fase 6.
- **Guardião** — `PacedMeleeAttackGoal` de 40 ticks (pausas entre golpes) e `nextHitEffect` ciclando os efeitos dos soldados; chefe da onda final. Sem invocação de adds no escopo inicial. Números em [[Mobs/plano-guardiao|plano do Guardião]].

### 4.2 Ramo passivo

- **Capivara** — *rebanho, descanso e troca*: nasce em grupo de 3–5, segue o líder a curta distância e **senta** (`Pose.SITTING`, de `net.minecraft.world.entity.Pose`) quando não há jogador por perto; levanta ao se aproximarem ou ao levar dano. Reproduz com `SWEET_POTATO`/`CASSAVA`. A troca está em §4.3.
- **Arara** — *voo e poleiro*: voa, pousa em `vohasar_log`/`vohasar_leaves` e decola quando o jogador corre por perto. Domesticável com `GUARANA`; domesticada segue o dono e pode ir ao ombro — mas `ShoulderRidingEntity` é **classe abstrata** (`net.minecraft.world.entity.animal.ShoulderRidingEntity extends TamableAnimal`), não interface, então a arara não pode herdá-la junto de `AbstractVohasarAnimal`: ela copia `setEntityOnShoulder(ServerPlayer)` e `canSitOnShoulder()` (cooldown de 100 ticks) numa sub-base própria, `AbstractVohasarShoulderAnimal extends AbstractVohasarAnimal` (§8.2).
- **Boto** — *curiosidade aquática*: nada, sobe para respirar (ar limitado, como golfinho) e acompanha jogador/barco a curta distância, com salto ocasional. Ambient, sem interação de item e **sem reprodução**: `WaterAnimal` não é `Animal` (§2.3).
- **Mico-leão-dourado** (opcional) — *saltos entre copas*: família de 2–3, pula entre folhas de vohasar e sobe em tronco; sem drop, só XP.

### 4.3 Troca da capivara (`BarteringMob`)

A capivara **não dropa nada ao ser abatida**; o loot dela é uma interação:

1. O jogador entrega **um item de oferta**: `RAW_VOHASARITE`, lido em `CapivaraMob.offerItem()`.
2. O item é consumido e há **30% de chance** de ela devolver **um item mais poderoso**: `VOHASARITE`, em `CapivaraMob.rewardItem()`.
3. Em caso de falha, nada volta: a capivara toca `VILLAGER_NO` (e `VILLAGER_YES` no sucesso, sem partícula) e a próxima troca espera 2400 ticks.

A chance mora em `rollBarter(RandomSource)` — método puro no default da interface, onde a rolagem é `random.nextInt(100) < BARTER_CHANCE_PERCENT` com o comentário "30%", nunca `0.3f`. Um `RandomSource` semeado testa 1000 rolagens contra a faixa 270–330 sem flakiness (§7.4). A interação entra por `mobInteract(Player, InteractionHand)` sobrescrito **apenas** na capivara.

Decisões ainda abertas:

| Decisão | Opções | Sugestão inicial |
|---|---|---|
| Oferta consumida na falha? | sempre / só no sucesso | sempre (dá peso aos 30%) |
| Cooldown por capivara | nenhum / por entidade / por jogador | por capivara, 2400 ticks |
| Feedback de falha | nada / som+partícula | som+partícula vanilla |
| Oferta e retorno | — | escolher na fase 1, antes do loot |

## 5. Drops (tabela única)

| Mob | Drop | Item novo? |
|---|---|---|
| Capivara | **nenhum** — loot table vazia, só XP | Não |
| Arara | 1–3 `FEATHER` | Não |
| Boto | nada, só XP | Não |
| Mico | nada, só XP | Não |
| Tupã-Raiv / Curupira / Mapinguari | 0–2 vohassaryte (proposta a fechar com o loot) | Não |
| Guardião | vohassaryte garantido (proposta) | Não |

Regras que valem para todos e por isso ficam aqui, não por mob: tudo é declarado em `ModEntityLootTableProvider`; a loot table vazia da capivara **continua registrada** (`LootTable.lootTable()` sem pools), senão o `runData` acusa entidade sem tabela. O par `capybara_meat` de um plano anterior **sai de cena**: a capivara não fornece comida; o item da troca ocupa esse papel.

## 6. Orçamento de animações (unificado por rig)

Sem GeckoLib: no vanilla as animações são `AnimationDefinition` + `AnimationChannel`/`Keyframe`, aplicados por `KeyframeAnimations.animate(HierarchicalModel, AnimationDefinition, long, float, Vector3f)` — **não existe** classe `KeyframeAnimation` na 1.21.1. Regra única: **mínimo 3** por mob (idle + locomoção + uma específica), **recomendado 4**, mini-boss 6. Rigs compartilhados entre ramos — base humanoide (Tupã-Raiv + Curupira, com geometria própria de cada um desde 2026-12-09, mas mesmos nomes de parte) e quadrúpede (capivara + mico) — que é a outra duplicata removida: o plano hostil e o passivo descreviam o mesmo rig base duas vezes.

| Rig / grupo | Usos | Definições | Keyframes aprox. |
|---|---|---|---|
| Base humanoide (Tupã-Raiv, Curupira): idle, walk | 4 | 2 | ~30 |
| Curupira: attack da base | 1 | 1 | ~10 |
| Tupã-Raiv exclusiva: ataque de dois braços | 1 | 1 | ~8 |
| Curupira exclusiva (recuo) | 4 | 1 | ~15 |
| Mapinguari (rig próprio): reusa idle, walk e attack da base humanoide | 3 | 0 | — |
| Guardião: idle, walk, attack + 3 variantes | 6 | 6 | ~55 |
| Quadrúpede compartilhado (capivara, mico): idle, walk | 4 | 2 | ~30 |
| Capivara: sit, eat | 2 | 2 | ~25 |
| Capivara: reação à troca (opcional) | 1 | 1 | ~10 |
| Mico: jump | 1 | 1 | ~10 |
| Arara: idle, fly, perch, eat | 4 | 4 | ~45 |
| Boto: swim, surface, jump | 3 | 3 | ~30 |
| **Total** | **34** | **27** | **~293** |

A arara ganhou uma quinta definição, `glide`, para a descida sem batida de asa: o orçamento dela vira 5 em vez das 4 da tabela, e o `eat` continua fora.

Versão econômica (~200 keyframes): cortar a exclusiva de Tupã-Raiv e de Curupira, duas variantes do Guardião, `eat` de capivara e arara, `jump` do boto e a reação à troca. Mico reaproveita idle/walk da capivara.

## 7. Registro, spawn, datagen e testes (escrito uma vez)

### 7.1 Registro

- `ModEntities`: uma constante por mob, montada a partir do `SPEC` — `EntityType.Builder.of(TupaRaivMob::new, spec.category()).sized(spec.width(), spec.height())`. O builder na 21.1.211 **não tem** `xpReward`, e `Mob.xpReward` não resolve nos passivos: o XP vem de `spec().xp()` no `getBaseExperienceReward()` das três bases (§2.2). A **lista de specs é a única fonte** para registro, ovos de spawn, XP e `getKnownEntityTypes()`.
- `EntityAttributeCreationEvent` em `Vohasar.java` percorre a mesma lista e registra `spec.attributes().toSupplier()`. `EntityType` sem atributos no listener dá NPE ao spawnar — o motivo de o mapa ser derivado, e não escrito à mão.
- Ovos de spawn em `ModItems` por laço sobre as specs (nada de um registro manual por mob), na aba criativa.

### 7.2 Spawn

| Grupo | Ovo de spawn | Spawn natural |
|---|---|---|
| Todos os 8 | desde a fase 0 (testes) | — |
| Capivara, boto | — | biome modifier, tag `#minecraft:is_river` (1.21.1 **não tem** `#is_swamp`) |
| Arara, mico | — | biome modifier, tag `#minecraft:is_jungle` |
| Hostis | — | fora do escopo inicial (fase 9) |

Spawn natural no NeoForge é **biome modifier JSON no datagen** — `BiomeModifiers.AddSpawnsBiomeModifier` (record com `HolderSet<Biome>` + `List<SpawnerData>`, factory `singleSpawn(...)`), não `SpawnBiomeData`. O registro é um datapack registry (`DataPackRegistryEvent`, codec `BiomeModifier.DIRECT_CODEC`), por isso entra no `RegistrySetBuilder`. `SpawnPlacements` vão em `RegisterSpawnPlacementsEvent#register(EntityType, SpawnPlacementType, Heightmap.Types, SpawnPredicate, Operation)` para todos.

### 7.3 Datagen

- `ModEntityLootTableProvider extends EntityLootSubProvider` — construtor `super(FeatureFlags.REGISTRY.allFlags(), registries)` e `generate()` obrigatório. Com `FeatureFlagSet.of()` o provider pula a entidade e depois rejeita a tabela que ele mesmo gerou (`Created loot tables for entities not supported by datapack`); foi o erro real do primeiro `runData` da fase 1. `getKnownEntityTypes()` **não é abstrato**: o default devolve `BuiltInRegistries.ENTITY_TYPE.stream()` inteiro e o provider lança `IllegalStateException` para cada entidade dessa lista sem loot table. Por isso a classe **sobrescreve** `getKnownEntityTypes()` com a lista de specs — sem o override, o `runData` passa a exigir loot table para todo mob do jogo.
- `ModEntityTagProvider extends EntityTypeTagsProvider`, no construtor NeoForge `(PackOutput, CompletableFuture<HolderLookup.Provider>, String modId, ExistingFileHelper)`, com a tag de entidade por ramo (`vohasarpro:hostile_mobs`, `vohasarpro:passive_mobs`).
- Datagen **não apaga** JSON obsoleto: tag ou loot que sair, deletar o arquivo em `src/generated/resources` à mão.

### 7.4 Testes

Nova classe `EntityGameTests` — `ModGameTests` já tem 1820 linhas e não deve inchar. O ponto de OO aqui é que os testes de base são **parametrizados pela lista de specs**, então um mob novo nasce coberto:

| Teste | Alcance | O que garante |
|---|---|---|
| `everyMobSpawnsWithDeclaredAttributes` | todos (por spec) | vida cheia e atributos inteiros convertidos |
| `attributeProfileConvertsIntegers` | `AttributeProfile` | a conversão inteiro→`double` (‰ ÷ 1000) |
| `everyPassiveMobHasNoCombatGoals` | ramo passivo | dano 0 e nenhum goal de ataque — o contrato do ramo |
| `hostileMobAttacksAndDrops` | ramo hostil | acerto aplica dano, morte resolve a loot table |
| `onlyDeclaredMobsApplyHitEffects` | ramo hostil | efeito só onde `nextHitEffect` foi sobrescrito |
| `passiveBreedingUsesModFood` | capivara, arara | reprodução com `SWEET_POTATO`/`CASSAVA`/`GUARANA` |
| `capybaraDropsNothing` | capivara | loot vazio continua registrado |
| `capybaraBarterRollIsWithinRange` | capivara | 1000 rolagens com `RandomSource` semeado em 270–330 |
| `capybaraSitsWithoutPlayer` | capivara | `Pose.SITTING` e levantar ao levar dano |
| `parrotPerchesOnModWood` | arara | poleiro em `vohasar_log`/`vohasar_leaves` |
| `araraFliesToAirTarget` | arara | navegação aérea e subida até um alvo no ar |
| `dolphinBreathesAtSurface` | boto | ar limitado e superfície |
| `mapinguari_hit_causes_lethargy` | mapinguari | sem knockback e Lentidão II ao acertar |

Consequência prática: ao adicionar um mob concreto, os testes marcados "todos (por spec)" já o cobrem, porque iteram a lista de specs. Cobertura de loot **não** vira teste: o override de `getKnownEntityTypes()` faz o `runData` falhar para mob conhecido sem tabela (§7.3). Só um hook novo sobrescrito (um efeito de acerto inédito, uma mecânica exclusiva) pede teste próprio.

**Geometria não pode ser gametest.** `LayerDefinition` e os builders de modelo são `@OnlyIn(Dist.CLIENT)`, e o servidor de gametest recusa carregá-los — `Attempted to load class net/minecraft/client/model/HierarchicalModel for invalid dist DEDICATED_SERVER`. Por isso z-fighting vive em `src/test/java/net/galak/vohasar/regression/ModelGeometryTest.java`, que é JUnit como o `GeneratedAssetsTest`: ele lê a geometria pura de cada rig (pivôs dos pais acumulados, origem e tamanho de cada caixa) e reprova **duas faces coplanares viradas para o mesmo lado**, que é exatamente o que pisca em jogo. Plano compartilhado com normais opostas (uma caixa terminando onde a outra começa, encostadas de costas) passa; caixa meio pixel **dentro** da vizinha passa e é a correção padrão. O mesmo arquivo lista `textures/entity/*.png` e falha se uma textura não tiver rig cadastrado, então um mob novo não pode ser declarado pronto com costura não verificada. Desde 2026-12-11 ele também reprova região de UV fora do sheet e regiões diferentes sobrepostas (`uvRegionsFitTheSheet`): reduzir `texOffs` sem redesenhar a textura não passa mais.

### 7.5 Comandos

```
./gradlew test
./gradlew runData
./gradlew runGameTestServer
```

`./gradlew test` roda `GeneratedAssetsTest` (gerados) e `ModelGeometryTest` (rigs e cobertura de textura) e é o portão antes de declarar um mob ou textura pronta. Nunca na mesma invocação: `runData` antes, `runGameTestServer` depois, senão o teste lê recursos antigos. Não rodar `runData` quando a mudança é só de documentação. A suíte atual tem **95 gametests em 7 classes** e todos devem seguir passando. Logs em `run/logs/latest.log`.

## 8. Pacotes e caminhos de arquivo

Base Java do mod: `net.galak.vohasar`, arquivos em `src/main/java/net/galak/vohasar/`. O mod ainda **não tem** pacote de entidades: este mapa é o que a fase 0 cria. A convenção é a que o projeto já usa (`block/custom`, `item/custom`), então os mobs concretos ficam em `entity/custom` e os goals em `entity/ai` — nada de entidade em `block/` ou `item/`.

Regras de nome válidas para todo o mapa: classe em `PascalCase` sem acento (`TupaRaivMob`), id de registro em `snake_case` sem acento (`tupa_raiv`), e **o id é a chave** de loot table, tag, lang e modelo. Caminhos relativos à raiz do repositório.

### 8.1 Núcleo — `net.galak.vohasar.entity`

| Classe / tipo | Caminho | Papel |
|---|---|---|
| `VohasarMob` (interface) | `src/main/java/net/galak/vohasar/entity/VohasarMob.java` | contrato `spec()` (§2.1); sem tipos de cliente |
| `BarteringMob` (interface) | `src/main/java/net/galak/vohasar/entity/BarteringMob.java` | `barter(...)` e o default `rollBarter(RandomSource)` com os 30% (§2.4) |
| `MobSpec` (record) | `src/main/java/net/galak/vohasar/entity/MobSpec.java` | atributos, XP fixo, hitbox, categoria e cores do ovo (§2.2) |
| `AttributeProfile` (record) | `src/main/java/net/galak/vohasar/entity/AttributeProfile.java` | inteiros da tabela de atributos + `toSupplier()` |
| `ModEntities` | `src/main/java/net/galak/vohasar/entity/ModEntities.java` | `DeferredRegister<EntityType<?>>`, lista `ALL` de specs e mapa de atributos usado pelo listener |

### 8.2 Bases abstratas — `net.galak.vohasar.entity.custom`

| Classe | Caminho | Herda de |
|---|---|---|
| `AbstractVohasarMonster` | `src/main/java/net/galak/vohasar/entity/custom/AbstractVohasarMonster.java` | `PathfinderMob implements Enemy, VohasarMob` |
| `AbstractVohasarAnimal` | `src/main/java/net/galak/vohasar/entity/custom/AbstractVohasarAnimal.java` | `Animal implements VohasarMob` |
| `AbstractVohasarWaterAnimal` | `src/main/java/net/galak/vohasar/entity/custom/AbstractVohasarWaterAnimal.java` | `WaterAnimal implements VohasarMob` |
| `AbstractVohasarShoulderAnimal` | `src/main/java/net/galak/vohasar/entity/custom/AbstractVohasarShoulderAnimal.java` | `AbstractVohasarAnimal` — copia `setEntityOnShoulder`/`canSitOnShoulder` (§4.2) |

### 8.3 Mobs concretos — `net.galak.vohasar.entity.custom`

| Mob | Classe | Caminho | id |
|---|---|---|---|
| Tupã-Raiv | `TupaRaivMob` | `src/main/java/net/galak/vohasar/entity/custom/TupaRaivMob.java` | `tupa_raiv` |
| Curupira | `CurupiraMob` | `.../entity/custom/CurupiraMob.java` | `curupira` |
| Mapinguari | `MapinguariMob` | `.../entity/custom/MapinguariMob.java` | `mapinguari` |
| Guardião | `GuardiaoMob` | `.../entity/custom/GuardiaoMob.java` | `guardiao` |
| Capivara | `CapivaraMob` | `.../entity/custom/CapivaraMob.java` | `capivara` |
| Arara | `AraraMob` | `.../entity/custom/AraraMob.java` | `arara` |
| Boto | `BotoMob` | `.../entity/custom/BotoMob.java` | `boto` |
| Mico-leão-dourado | `MicoLeaoDouradoMob` | `.../entity/custom/MicoLeaoDouradoMob.java` | `mico_leao_dourado` |

Os caminhos abreviados com `.../` continuam sob `src/main/java/net/galak/vohasar/`, ao lado do primeiro; só o primeiro de cada tabela aparece por extenso.

### 8.4 IA — `net.galak.vohasar.entity.ai`

| Classe | Caminho | Usada por |
|---|---|---|
| `HitAndRunMeleeGoal` (`extends MeleeAttackGoal`) | `.../entity/ai/HitAndRunMeleeGoal.java` | Curupira: recuo de 20 ticks depois do golpe (§2.4) |
| `PacedMeleeAttackGoal` (`extends MeleeAttackGoal`) | `.../entity/ai/PacedMeleeAttackGoal.java` | Tupã-Raiv: intervalo de 40 ticks em vez dos 20 do vanilla |
| `RestWhenAloneGoal` | `.../entity/ai/RestWhenAloneGoal.java` | capivara: sentar sem jogador por perto (§4.2) |
| `PerchOnLogGoal` | `.../entity/ai/PerchOnLogGoal.java` | arara: pousar em `vohasar_log`/`vohasar_leaves` |
| `SurfaceForAirGoal` | `.../entity/ai/SurfaceForAirGoal.java` | boto: subir para respirar |

Goals que o vanilla já resolve (seguir pai, reproduzir, panic, atacar corpo a corpo) **não** ganham classe própria: entram na lista da base (§2.3).

### 8.5 Cliente — `net.galak.vohasar.client.model` e `.client.render`

| Peça | Caminho | Reaproveitamento |
|---|---|---|
| `AnimationSet` (record, `@OnlyIn(Dist.CLIENT)`) | `.../client/model/AnimationSet.java` | `AnimationDefinition` por estado (idle/walk/attack + extras), resolvido pelo renderer |
| `HumanoidVohasarModel` | `.../client/model/HumanoidVohasarModel.java` | classe base dos rigs humanoides (o Guardião futuro reusa) |
| `CurupiraModel` | `.../client/model/CurupiraModel.java` | geometria própria do Curupira, mesmos nomes de parte |
| `TupaRaivModel` | `.../client/model/TupaRaivModel.java` | geometria própria do Tupã-Raiv, mesmos nomes de parte |
| `HumanoidAnimations` | `.../client/model/HumanoidAnimations.java` | idle/walk da base humanaide, escritos uma vez e usados pelo Tupã e pelo Curupira; o attack da base fica com o Curupira |
| `TupaRaivAnimations` | `.../client/model/TupaRaivAnimations.java` | ataque de dois braços do Tupã-Raiv |
| `HumanoidVohasarRenderer` | `.../client/render/HumanoidVohasarRenderer.java` | base abstrata dos renderers humanoides: rig e animações no construtor, textura e sombra no mob |
| `QuadrupedVohasarModel` | `.../client/model/QuadrupedVohasarModel.java` | rig de capivara e mico |
| `MapinguariModel`, `AraraModel`, `BotoModel` | `.../client/model/{MapinguariModel,AraraModel,BotoModel}.java` | rigs próprios |
| `TupaRaivRenderer`, `CurupiraRenderer`, `MapinguariRenderer`, `GuardiaoRenderer`, `CapivaraRenderer`, `AraraRenderer`, `BotoRenderer`, `MicoLeaoDouradoRenderer` | `.../client/render/<Mob>Renderer.java` | um por mob, registrados em `VohasarClient` |

O registro dos renderers entra em `Vohasar.ClientModEvents` (`src/main/java/net/galak/vohasar/VohasarClient.java`), que já tem `registerParticleFactories` e `registerGuiLayers`: acrescentar um `@SubscribeEvent registerEntityRenderers(EntityRenderersEvent.RegisterRenderers)`. Nenhum renderer é registrado pelo `EntityRenderersEvent` de outro mod.

### 8.6 Providers e datagen — `net.galak.vohasar.datagen`

| Provider | Caminho | Status | Papel |
|---|---|---|---|
| `ModEntityLootTableProvider` | `.../datagen/ModEntityLootTableProvider.java` | **novo** | `extends EntityLootSubProvider`; `super(FeatureFlagSet.of(), registries)`, `generate()` e o override de `getKnownEntityTypes()` com `ModEntities.ALL` (§7.3) |
| `ModEntityTagProvider` | `.../datagen/ModEntityTagProvider.java` | **novo** | `extends EntityTypeTagsProvider`, construtor NeoForge `(PackOutput, CompletableFuture<HolderLookup.Provider>, String modId, ExistingFileHelper)`; tags `hostile_mobs` e `passive_mobs` |
| `DataGenerators` | `.../datagen/DataGenerators.java` | **existente, muda** | registrar o sub-provider de loot com `LootContextParamSets.ENTITY` (hoje só há `LootContextParamSets.BLOCK`) e o provider de tags |
| `ModItemModelProvider` | `.../datagen/ModItemModelProvider.java` | **existente, muda** | `spawnEggItem(item)` para cada ovo — helper do NeoForge que aponta para o parent `item/template_spawn_egg` |
| `ModDatapackProvider` | `.../datagen/ModDatapackProvider.java` | **existente, muda** | `BUILDER.add(NeoForgeRegistries.Keys.BIOME_MODIFIERS, ...)` com `BiomeModifiers.AddSpawnsBiomeModifier` (§7.2) |

### 8.7 Pontos de registro existentes que mudam

| Arquivo | Caminho | Mudança |
|---|---|---|
| `Vohasar` | `src/main/java/net/galak/vohasar/Vohasar.java` | `ModEntities.register(modEventBus)` no construtor (junto de `ModBlocks`/`ModItems`) e os listeners `EntityAttributeCreationEvent` (`put(EntityType<? extends LivingEntity>, AttributeSupplier)`) e `RegisterSpawnPlacementsEvent` |
| `ModItems` | `.../item/ModItems.java` | ovos de spawn por laço sobre as specs, com `DeferredSpawnEggItem(Supplier<? extends EntityType<? extends Mob>>, cor de fundo, cor de destaque, Properties)`; ids `<mob>_spawn_egg` |
| `ModCreativeModeTabs` | `.../item/ModCreativeModeTabs.java` | aceitar os ovos na aba `vohasar_items_tab` |
| `VohasarClient` | `.../VohasarClient.java` | registro dos 8 renderers (§8.5) |

### 8.8 Testes — `net.galak.vohasar.gametest`

| Classe | Caminho | Papel |
|---|---|---|
| `EntityGameTests` | `src/main/java/net/galak/vohasar/gametest/EntityGameTests.java` | os gametests da §7.4, fora de `ModGameTests` (1820 linhas) |
| `ModelGeometryTest` | `src/test/java/net/galak/vohasar/regression/ModelGeometryTest.java` | z-fighting por rig e cobertura de cada textura de entidade (§7.4) |

### 8.9 Recursos e saída gerada

| O que | Caminho | Observação |
|---|---|---|
| Textura da entidade | `src/main/resources/assets/vohasarpro/textures/entity/<id>.png` | manual |
| Textura do ovo | `src/main/resources/assets/vohasarpro/textures/item/<id>_spawn_egg.png` | manual |
| Traduções | `assets/vohasarpro/lang/en_us.json` e `pt_br.json` | manual, nos dois idiomas: `entity.vohasarpro.<id>` e `item.vohasarpro.<id>_spawn_egg` |
| Loot table | `src/generated/resources/data/vohasarpro/loot_table/entities/<id>.json` | gerado, **não editar** |
| Tags de entidade | `src/generated/resources/data/vohasarpro/tags/entity_type/{hostile_mobs,passive_mobs}.json` | gerado |
| Biome modifiers | `src/generated/resources/data/vohasarpro/neoforge/biome_modifier/<nome>.json` | gerado |
| Modelo do ovo | `src/generated/resources/assets/vohasarpro/models/item/<id>_spawn_egg.json` | gerado |

Não existe provider de lang no mod (as traduções são escritas à mão), então o passo de lang da §7.1 permanece manual — um mob registrado sem as duas chaves aparece como `entity.vohasarpro.<id>` no jogo.

### 8.10 Conferência de API (NeoForge 21.1.211)

Nomes conferidos nos sources do projeto (`build/moddev/artifacts/neoforge-21.1.211-sources.jar` e `~/.gradle/caches/modules-2/.../neoforge-21.1.211-sources.jar`), não de memória:

| API citada | Assinatura real | Situação |
|---|---|---|
| `NeoForgeRegistries.Keys.BIOME_MODIFIERS` | `ResourceKey<Registry<BiomeModifier>>` = `neoforge:biome_modifier`, registrado por `DataPackRegistryEvent.newRegistry().dataPackRegistry(..., BiomeModifier.DIRECT_CODEC)`; o `RegistrySetBuilder` do `ModDatapackProvider` aceita | **correto** |
| `AddSpawnsBiomeModifier` | `BiomeModifiers.AddSpawnsBiomeModifier(HolderSet<Biome>, List<SpawnerData>)`, factory `singleSpawn(biomes, spawner)` | **ajustado**: nome qualificado |
| Caminho do JSON do biome modifier | `data/<ns>/neoforge/biome_modifier/<id>.json` — `PackOutput.createRegistryElementsPathProvider` usa `CommonHooks.prefixNamespace` (namespace `minecraft` cai, os outros viram pasta) | **correto** |
| `spawnEggItem` / `template_spawn_egg` | `ItemModelProvider.spawnEggItem(Item)` e `spawnEggItem(ResourceLocation)`, parent `item/template_spawn_egg`; o vanilla gera só os ovos dele, em `BlockModelGenerators` via `SpawnEggItem.eggs()` | **ajustado**: citar o helper, não só o parent |
| `EntityLootSubProvider` | `protected EntityLootSubProvider(FeatureFlagSet, HolderLookup.Provider)`; `generate()` abstrato; `getKnownEntityTypes()` protegido e **não abstrato**, default = todos os `EntityType` registrados | **ajustado**: o default é o jogo inteiro |
| `LootContextParamSets.ENTITY` | existe (`LootContextParamSets.ENTITY`) | **correto** |
| `EntityTypeTagsProvider` | `(PackOutput, CompletableFuture<HolderLookup.Provider>)` + overload NeoForge com `modId` e `ExistingFileHelper` | **correto** |
| `EntityAttributeCreationEvent` | `put(EntityType<? extends LivingEntity>, AttributeSupplier)` | **correto** |
| `EntityType.Builder#of` / `#sized` | `of(EntityType.EntityFactory<T>, MobCategory)` e `sized(float width, float height)` existem | **correto** |
| `EntityType.Builder#xpReward` | **não existe** na 21.1.211; `Mob.getBaseExperienceReward()` (`protected`) devolve `xpReward` quando `> 0`, mas `Animal` (linha 126) e `WaterAnimal` (linha 32) **sobrescrevem** com `1 + this.level().random.nextInt(3)` e ignoram o campo | **ajustado**: `getBaseExperienceReward()` → `spec().xp()` nas três bases (XP fixo, §2.2) |
| `Animal#isFood` / `#getBreedOffspring` | `isFood(ItemStack)` abstrato em `Animal`; `getBreedOffspring(ServerLevel, AgeableMob)` abstrato em `AgeableMob`, retorna `AgeableMob` | **correto** |
| `WaterAnimal` | `abstract class WaterAnimal extends PathfinderMob` — **não** é `Animal`; já traz `handleAirSupply(int)` e sobrescreve `getBaseExperienceReward()` com 1–3 | **ajustado**: boto não reproduz e o XP 1–3 é cancelado pelo override da base |
| `EntityPose.SITTING` | **não existe `EntityPose`**; a pose é `net.minecraft.world.entity.Pose.SITTING` | **ajustado**: `Pose.SITTING` |
| `AmphibiousMoveControl` | **não existe**; o par do golfinho é `SmoothSwimmingMoveControl(Mob, maxTurnX, maxTurnY, inWater, outsideWater, applyGravity)` + `WaterBoundPathNavigation`; `AmphibiousPathNavigation`/`AmphibiousNodeEvaluator` só para quem anda em terra | **ajustado**: nome real |
| `ShoulderRidingEntity` | `abstract class ShoulderRidingEntity extends TamableAnimal`, em `...entity.animal` — **não é interface** | **ajustado**: herança simples impede usar junto de `AbstractVohasarAnimal` |
| `FeatureFlagSet.of()` no loot provider | compila, mas o provider ignora entidades fora do flag set e depois **rejeita** as tabelas geradas: `Created loot tables for entities not supported by datapack` | **ajustado**: `FeatureFlags.REGISTRY.allFlags()` (§7.3) |
| `#minecraft:is_swamp` | **não existe** em `BiomeTags` na 21.1.211 (há `IS_RIVER`, `IS_JUNGLE`, `IS_FOREST`, ...) | **ajustado**: capivara só em `#minecraft:is_river` (§7.2) |
| `KeyframeAnimation` / `AnimationDefinition` | `KeyframeAnimation` **não existe**; são `AnimationDefinition` + `AnimationChannel`/`Keyframe`, animados por `KeyframeAnimations.animate(...)` — e `AnimationDefinition`/`AnimationChannel` são `@OnlyIn(Dist.CLIENT)` | **ajustado**: `AnimationSet` em `client.model`; a interface carrega só `spec()` |
| `getMaxAirSupply`, `getBaseExperienceReward`, `mobInteract(Player, InteractionHand)` | existem em `LivingEntity`/`Mob`; `getBaseExperienceReward()` é `protected`, lê `xpReward` em `Mob` e é sobrescrito por `Animal`/`WaterAnimal` | **ajustado**: override nas bases define o XP fixo |

Consequência prática para a fase 0: nada do plano precisa mudar de arquitetura — só a implementação do provider de loot (override de `getKnownEntityTypes()`) e o nome do helper de modelo. As demais APIs citadas batem com a 21.1.211.

## Etapas

A ordem antiga era "todos os hostis, depois todos os passivos". A nova é **base primeiro, depois um de cada ramo**, para a abstração provar os dois lados antes de virar 8 classes:

- [x] **0. Base** — `VohasarMob`, `MobSpec`/`AttributeProfile`, as três bases abstratas, `ModEntities` derivado da lista, `ModEntityLootTableProvider`/`ModEntityTagProvider`, `EntityGameTests` parametrizado. Nenhum mob concreto ainda. — **feito (§13)**
- [x] **1. Capivara completa** — valida o ramo passivo: rebanho/senta, reprodução, **oferta e retorno da troca escolhidos**, loot vazio, spawn, testes. — **feito (§13)**
- [x] **2. Tupã-Raiv completo** — valida o ramo hostil e o rig humanoide: registro, atributos, IA, efeito elétrico, loot, datagen, testes. — **feito (§13.5)**
- [x] **3. Curupira** — reuso do rig humanoide + `HitAndRunMeleeGoal`. — **feito (§13.6)**
- [x] **4. Arara** — voo, poleiro, ombro, domesticar com guaraná. — **feito (§13.7)**
- [x] **5. Boto** — valida o ramo aquático (`AbstractVohasarWaterAnimal`) e a respiração. — **feito (§13.8)**
- [x] **6. Mapinguari** — tanque, rig próprio, letargia. — **feito (§13.9)**
- [ ] **7. Guardião** — mini-boss: ciclo de efeitos e pausas via `SPEC`, sem adds. Números fechados em [[Mobs/plano-guardiao|plano do Guardião]].
- [ ] **8. Mico-leão-dourado** — opcional, reaproveitando o rig da capivara.
- [ ] **9. Opcionais de fechamento** — sons/pelagens próprios; spawn natural dos hostis; regra de tier de armadura (>20).

## 10. Regra de tier (armadura) e riscos

Armadura vanilla trava em 20 (redução máxima de 80%). Progressão acima disso **não** se faz aumentando `ARMOR`: exige tag de tier + `LivingIncomingDamageEvent` reduzindo o dano. Até a fase 9, Mapinguari e Guardião usam 20 de armadura + 8 de dureza — e a dureza só suaviza penetração de armadura, não aumenta a redução.

| Risco | Onde aparece | Mitigação |
|---|---|---|
| Esquecer `EntityAttributeCreationEvent` | NPE ao spawnar | mapa derivado da lista de specs (§7.1) |
| `getKnownEntityTypes()` não sobrescrito | `runData` exige loot table para **todo** mob do jogo | override com `ModEntities.ALL` (§7.3) |
| `EntityType.Builder#xpReward` não existe e `Animal`/`WaterAnimal` sorteiam 1–3 | não compila; ou XP fora do plano e divergente entre ramos | `getBaseExperienceReward()` → `spec().xp()` nas três bases (§2.2) |
| `Animal`/`WaterAnimal` são abstratos, e `WaterAnimal` não é `Animal` | não compila; ou boto com `BreedGoal` que não existe | `getBreedOffspring`/`isFood` na base animal; boto sem reprodução (§2.3) |
| `ShoulderRidingEntity` é classe, não interface | arara não pode herdar junto de `AbstractVohasarAnimal` | cópia em `AbstractVohasarShoulderAnimal` (§4.2) |
| Loot table vazia some | datagen reclama | registrada e testada (`capybaraDropsNothing`) |
| Datagen não apaga JSON obsoleto | lixo em `src/generated` | deletar à mão (§7.3) |
| Spawn natural sem biome modifier | mob que nunca aparece | §7.2 |
| Boto sem ar limitado / sem checagem de água | morre em terra | `handleAirSupply` + `getMaxAirSupply` na base aquática (§2.3) |
| Troca sem cooldown | farm de item poderoso | cooldown 2400 t + feedback |
| Nomes de bones do rig antes das animações | chaves de animação quebradas | fechar rig na fase 0/2 |
| Herança simples tentada como dupla | "flag de hostil" volta | o ramo é a classe (§2) |

## 11. Decisões abertas (consolidadas)

| Decisão | Fase | Opções | Sugestão |
|---|---|---|---|
| Oferta da capivara | 1 | — | `RAW_VOHASARITE` — **fechada** |
| Retorno da capivara | 1 | — | `VOHASARITE`, 30% — **fechada** |
| Oferta consumida na falha | 1 | sempre / só no sucesso | sempre |
| Cooldown da troca | 1 | nenhum / por entidade / por jogador | por capivara, 2400 t |
| Feedback de falha | 1 | nada / som+partícula | `VILLAGER_NO`/`VILLAGER_YES`, sem partícula |
| Drops de vohassaryte dos hostis | 2 | 0–2 / fixo | fechar junto do loot |
| Inclusão do mico | 8 | opcional | cortar se o orçamento apertar |
| Regra de tier >20 | 9 | só se a progressão exigir | adiar |
| Spawn natural dos hostis | 9 | bioma/tag | adiar |

## 12. O que este plano não decide

Conteúdo criativo (nomes finais, pelagens, sons, qual item é a oferta e qual é o retorno da capivara), valores de balanceamento além dos já fechados em §3, e implementação de telas ou conquistas ligadas aos mobs. Essas decisões continuam do diretor criativo do projeto.

Documentos irmãos na vault: [[Comidas/00-comidas|Comidas]] — as comidas que alimentam capivara, arara e mico — e [[Conquistas/como-adicionar-conquista|como adicionar conquista]].

## 13. Progresso de implementação — fases 0 a 3

Registro do que foi realmente construído, conferido contra este plano. Estado em 4/12/2026: fases 0 e 1 concluídas e verificadas; **nada commitado** (as mudanças estão no working tree).

Verificação executada nesta ordem: `./gradlew compileJava` (OK), `./gradlew runData` (OK — gerou `loot_table/entities/capivara.json`, `neoforge/biome_modifier/spawn_capivara.json`, `tags/entity_type/passive_mobs.json` e `models/item/capivara_spawn_egg.json`) e `./gradlew runGameTestServer` (**74 testes, todos passaram**, em 7 classes). `runClient` **não** foi executado em nenhuma etapa, então nada visual foi visto em jogo.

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
| — (depois da fase 1) | `idle`, `walk` e `sit` passaram a keyframes: `AnimationSet` em `CapivaraRenderer` (6 + 17 + 16 keyframes), `AnimationState` no rig, e o `setupAnim` só escolhe o estado | o §6 prevê keyframes por rig, o rig é compartilhado com o mico e o `AnimationSet` da fase 0 estava sem uso; a cabeça continua procedural porque segue o olhar a cada tick |

### 13.3 O que ainda não está feito (capivara)

- **`eat` e reação à troca** (§6): ainda faltam — `eat` precisa de um goal de pastar que o dispare, e a reação à troca de um gancho em `barter(...)`; `idle`, `walk` e `sit` já estão keyframed.
- **Verificação visual**: `runClient` nunca rodado — capivara adulta, filhote encolhido, sentar e troca não foram vistos em jogo.
- **Sons e pelagens próprios** (fase 9): fora do escopo das fases 0–1.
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

### 13.5 Fase 2 — Tupã-Raiv (hostil)

Nota da mecânica: [[Mobs/tupa-raiv|tupa-raiv]].

| Item do plano | Onde está | Conferência |
|---|---|---|
| Registro, ovo de spawn e aba | `ModEntities.TUPA_RAIV`, `ModItems.TUPA_RAIV_SPAWN_EGG`, `ModCreativeModeTabs` | `registryIdsAreStable` passou a listar `tupa_raiv_spawn_egg` |
| Stats da §3: 24 vida / 5 dano / 4 armadura / 0 dureza / 330‰ / follow 32 / XP 5 / `MONSTER` | `TupaRaivMob.SPEC` | `every_mob_spawns_with_declared_attributes` |
| IA do ramo hostil: `PacedMeleeAttackGoal` (40 ticks, sobre o `MeleeAttackGoal`) + alvo jogador | `TupaRaivMob.addCombatGoals`, `AbstractVohasarMonster.registerGoals` | `hostile_mobs_attack_and_drop` |
| Descarga elétrica: dano extra + Lentidão I por 2 s (§4.1) | `AbstractVohasarMonster.nextHitEffect` + `TupaRaivMob.nextHitEffect` | `tupa_raiv_hit_applies_shock` |
| Loot 0–2 vohasarite (decisão da §11 fechada em 0–2) | `ModEntityLootTableProvider` | `hostile_mobs_attack_and_drop`; `runData` gerou `loot_table/entities/tupa_raiv.json` |
| Tag por ramo | `ModEntityTagProvider` | `tags/entity_type/hostile_mobs.json` |
| Spawn placement do ramo hostil | `ModEntities.registerSpawnPlacements` | spawn natural por biome modifier segue fora de escopo (fase 9) |
| Rig próprio, estados idle/walk/attack e textura | `client/model/TupaRaivModel`, `client/render/TupaRaivRenderer`, `textures/entity/tupa_raiv.png` (128×128) | `ModelGeometryTest` cobre as costuras e a textura; **não visto em jogo** |

Mudança de implementação: a descarga cai no mesmo tick do golpe e o alvo descartaria o segundo dano pela janela de invulnerabilidade; `nextHitEffect` zera `invulnerableTime` antes do dano extra, com o motivo comentado no código.

Verificação: `./gradlew compileJava` OK, `./gradlew runData` OK (loot table, tag hostil e modelo do ovo) e `./gradlew runGameTestServer` com **76 testes, todos passaram** — os 74 anteriores mais `hostile_mobs_attack_and_drop` e `tupa_raiv_hit_applies_shock`. `runClient` não foi executado, então modelo, animações e textura do Tupã-Raiv não foram vistos em jogo.

Ajustes de balanceamento e de rig depois da fase: o ataque do Tupã-Raiv passou a **40 ticks** (metade da cadência vanilla de 20) via `PacedMeleeAttackGoal`, porque cercado por vários ele quase não dava brecha; o som da descarga caiu de 0,4 para **0,16** de volume (40% do anterior), porque o trovão abafava o resto; e o rig humanoide foi levantado 6 px — as pernas terminam em y=24, o chão em unidades de modelo —, porque o modelo andava enterrado no bloco. A causa não era o centro de spawn: o renderer já levanta o modelo em 1,501 bloco.

Em 2026-12-09 o Tupã-Raiv ganhou um visual próprio mais pesado: `TupaRaivModel` (30 unidades de altura, armadura, chifres, presas, garras, pés e cauda) substitui a geometria da base humanoide, mantendo os nomes de parte para reusar idle/walk de `HumanoidAnimations`; o ataque de dois braços vive em `TupaRaivAnimations`, e a textura passou a 128×128. No mesmo dia o Curupira também ganhou geometria própria (`CurupiraModel`); a base `HumanoidVohasarModel` fica como classe base dos rigs humanoides e geometria do futuro Guardião. `ModelGeometryTest` cobre os dois rigs novos; a verificação em jogo segue pendente.

### 13.6 Fase 3 — Curupira (hit-and-run)

Nota da mecânica: [[Mobs/curupira|curupira]].

| Item do plano | Onde está | Conferência |
|---|---|---|
| Stats da §3: 90 vida / 4 dano / 2 armadura / 0 dureza / 350‰ / follow 24 / XP 8 / `MONSTER` | `CurupiraMob.SPEC` | `every_mob_spawns_with_declared_attributes` |
| `HitAndRunMeleeGoal extends MeleeAttackGoal` (§2.4) | `entity/ai/HitAndRunMeleeGoal` | `curupira_blinds_on_hit` |
| Recuo de 20 ticks depois do golpe, destino calculado uma vez | `HitAndRunMeleeGoal.resetAttackCooldown`/`retreat` | sem teste de movimento; verificação em jogo pendente |
| Efeito de acerto da §4.1 | `CurupiraMob.nextHitEffect` | `curupira_blinds_on_hit` |
| Registro, ovo de spawn e aba | `ModEntities.CURUPIRA`, `ModItems.CURUPIRA_SPAWN_EGG` | `registryIdsAreStable` com `curupira_spawn_egg` |
| Loot 0–2 vohasarite | `ModEntityLootTableProvider.hostileDrop()`, agora comum aos dois hostis | `hostile_mobs_attack_and_drop` |
| Tag por ramo | `ModEntityTagProvider` | `hostile_mobs.json` lista Tupã-Raiv e Curupira |
| Rig, animações e renderer compartilhados | `CurupiraModel`, `HumanoidAnimations`, `CurupiraRenderer`, `CurupiraFlameLayer` | `ModelGeometryTest`; `runClient` não rodado |
| Textura | `textures/entity/curupira.png` 128×128 + `curupira_glow.png` | geradas nos mesmos `texOffs` do rig |

Ajustes pedidos depois da fase: a vida do Curupira subiu de 30 para **90** (três vezes o valor anterior), porque num combate de hit-and-run ele morria antes de o recuo render.

Renovação visual de 2026-12-09: o Curupira deixou a geometria da base e ganhou `CurupiraModel` — pés atrás do tornozelo com dedos para +Z, tronco com peitoral/dorsais/abdômen, orelhas pontudas e `crest` com sete caixas de chama. Idle/walk continuam em `HumanoidAnimations` e o ataque de um braço é o da base; as chamas oscilam por cima do idle em `setupAnim`. A textura passou a 128×128 e `curupira_glow.png` guarda só chamas e olhos, desenhada por `CurupiraFlameLayer` em `RenderType.eyes` para o fogo brilhar no escuro. `ModelGeometryTest` cobre `curupira` e `curupira_glow`; a verificação em jogo segue pendente.

Decisão tomada na fase: a §4.1 deixava “fogo breve ou cegueira curta”; ficou **cegueira de 60 ticks**, sem dano extra, porque o Curupira vence recuando e o fogo somaria dano a um soldado que já é mais rápido que o Tupã-Raiv.

Verificação: `./gradlew runData` OK (loot table, tag e modelo do ovo) e `./gradlew runGameTestServer` com **77 testes, todos passaram** — o teste do ramo hostil passou a iterar os dois mobs. `runClient` não foi executado: recuo, rig, animações e textura do Curupira não foram vistos em jogo.

### 13.7 Fase 4 — Arara (voo, poleiro, ombro)

Nota da mecânica: [[Mobs/arara|arara]].

| Item do plano | Onde está | Conferência |
|---|---|---|
| Stats da §3: 8 vida / 0 dano / 0 armadura / 0 dureza / 300‰ / follow 24 / XP 2 / `CREATURE` | `AraraMob.SPEC` | `every_mob_spawns_with_declared_attributes` |
| Voo | `AraraMob` (`FlyingMoveControl`), `WaterAvoidingRandomFlyingGoal` | sem teste de movimento; verificação em jogo pendente |
| Poleiro em tronco/folhas e decolagem com jogador correndo | `entity/ai/PerchOnLogGoal` | `arara_perches_on_mod_wood` põe um `vohasar_log` ao lado e confirma que a busca acha o poleiro |
| Domesticar com guaraná e ir ao ombro | `AraraMob.mobInteract`, `AbstractVohasarShoulderAnimal` | `arara_is_tamed_with_guarana` |
| Seguir o dono | `entity/ai/FollowTamedOwnerGoal` | sem teste de movimento |
| Loot 1–3 penas | `ModEntityLootTableProvider.featherDrop()` | `arara_drops_feathers` |
| Registro, ovo de spawn e aba | `ModEntities.ARARA`, `ModItems.ARARA_SPAWN_EGG` | `registryIdsAreStable` com `arara_spawn_egg` |
| Tag por ramo | `ModEntityTagProvider` | `passive_mobs.json` lista capivara e arara |
| Spawn natural na selva | `ModDatapackProvider` (`spawn_arara`), `ModEntities.registerSpawnPlacements` | `runData` gerou o biome modifier |
| Rig, animações e textura | `AraraModel`, `AraraAnimations`, `AraraRenderer`, `textures/entity/arara.png` (128×128) | `runClient` não rodado |

Decisões tomadas na fase: a arara **não** estende `ShoulderRidingEntity` (é classe), então o ombro virou `AbstractVohasarShoulderAnimal`; o follow do dono ganhou goal próprio pelo mesmo motivo (`FollowOwnerGoal` exige `TamableAnimal`); e a animação `eat` do orçamento da §6 ficou de fora porque a ave ainda não tem estado de alimentação.

Verificação: `./gradlew runData` OK (loot table, tag de passivos, modelo do ovo e o biome modifier `spawn_arara`) e `./gradlew runGameTestServer` com **82 testes, todos passaram** — os 78 anteriores mais `arara_is_tamed_with_guarana`, `arara_perches_on_mod_wood`, `arara_drops_feathers` e `every_mob_declares_flying_speed`. `runClient` não foi executado: voo, poleiro, rig, animações e textura da arara não foram vistos em jogo.

Ajuste depois da fase: o poleiro quase nunca começava — exigia `onGround()` de uma ave que passa o tempo no ar, e o sorteio de 24 posições num volume de ~4000 blocos praticamente nunca achava o tronco. O goal passou a poder começar voando e a busca virou varredura determinística do bloco de vohasar mais próximo; `arara_perches_on_mod_wood` agora coloca o bloco e falha se a busca não o encontrar.

Correção depois da fase: a arara **não voava** — só andava, e por isso nunca chegava ao topo de um tronco. O `FlyingMoveControl` estava lá, mas `createNavigation()` continuava devolvendo o `GroundPathNavigation` de `PathfinderMob`: caminho de solo não sobe nem aceita o alvo aéreo de `WaterAvoidingRandomFlyingGoal`, então `moveTo` voltava vazio e `PerchOnLogGoal` terminava no primeiro tick. A navegação passou a ser `FlyingPathNavigation` (a configuração do `Parrot` vanilla), o `WaterAvoidingRandomStrollGoal` da base é removido para a ave não preferir andar, e `arara_flies_to_an_air_target` confere a subida até um alvo 15 blocos acima. A ave também estava grande: a hitbox caiu de 0,5 × 0,9 para **0,4 × 0,7** e o `AraraRenderer` escala o rig de 17 unidades por `0,7 × 16 / 17`, para o desenho medir os mesmos 0,7 blocos.

Correção depois da fase: colocar o ovo da arara derrubava o jogo com `IllegalArgumentException: Can't find attribute minecraft:generic.flying_speed`. A causa era o `AttributeProfile.toSupplier()`, que monta uma lista fechada de atributos e não incluía `FLYING_SPEED` — `Mob.createMobAttributes()` não o traz (o vanilla o adiciona por mob voador) e o `FlyingMoveControl` o lê no ar. O atributo passou a ser registrado com a mesma velocidade do `SPEC`, e `every_mob_declares_flying_speed` passou a cobrir a classe inteira do erro para qualquer mob novo.

Renovação de arte (2026-12-10): o rig da arara saiu do `AraraModel` de 64×64 e ganhou um de 29 caixas em 128×128, com a cabeça filha do `body`, o bico filho da cabeça, a cauda longa em três penas, asas em três camadas (coberturas, médias e primárias) e pés de papagaio com dois dedos à frente e dois atrás. A altura subiu para 21,5 unidades (pés em y=24, coroa em y=2,5), então o `AraraRenderer` passou a escalar por `0,7 × 16 / 21,5 ≈ 0,521` para manter o desenho em 0,7 bloco; stats, IA e hitbox não mudaram. A textura foi repintada em seguida: olho 2×2 no extremo frontal da bochecha branca (íris amarela do lado do bico), asas com só dois azuis constantes (coberturas/médias claras, primárias profundas) e a troca num degrau rígido e espelhado, e peito/barriga num amarelo único e chapado. `ModelGeometryTest` passou a mapear `arara` (128×128) e `./gradlew test` está verde; `runClient` continua pendente.

### 13.8 Fase 5 — Boto (aquático)

Nota da mecânica: [[Mobs/boto|boto]].

| Item do plano | Onde está | Conferência |
|---|---|---|
| Ramo aquático com `AbstractVohasarWaterAnimal` (§2.3) | `BotoMob extends AbstractVohasarWaterAnimal` | `every_mob_spawns_with_declared_attributes` e `every_passive_mob_has_no_combat_goals` (o teste já aceita o ramo aquático) |
| Stats da §3: 14 vida / 0 dano / 0 armadura / 0 dureza / 250‰ / follow 16 / XP 2 / `WATER_CREATURE` | `BotoMob.SPEC`, hitbox 0,8 × 0,5 | `every_mob_spawns_with_declared_attributes` |
| Ar limitado e superfície (§4.2, §8.4) | `BotoMob.getMaxAirSupply` (1200 t) + `SurfaceForAirGoal` | `boto_air_drains_under_water` e `boto_breathes_at_surface`; `boto_stranded_on_land_loses_air` fixa o encalhe |
| Natação | `RandomSwimmingGoal` + `SmoothSwimmingMoveControl`/`WaterBoundPathNavigation` da base | sem teste de movimento; verificação em jogo pendente |
| Loot vazio, porém registrado (§5) | `ModEntityLootTableProvider` | `runData` gerou `loot_table/entities/boto.json` |
| Registro, ovo de spawn e aba | `ModEntities.BOTO`, `ModItems.BOTO_SPAWN_EGG`, `ModCreativeModeTabs` | `registryIdsAreStable` com `boto_spawn_egg` |
| Tag por ramo | `ModEntityTagProvider` | `passive_mobs.json` lista o boto |
| Spawn natural em rio | `ModDatapackProvider` (`spawn_boto`, weight 8, 1–2) e `ModEntities.registerSpawnPlacements` | `runData` gerou o biome modifier; regra `IN_WATER` |
| Curiosidade (§4.2): acompanhar jogador e barco a curta distância | `entity/ai/CuriousSwimmerGoal` (16 blocos de busca, para a 3, só alvo com os pés na água) | `boto_is_curious_about_players_and_boats` |
| Salto ocasional (§4.2, §6) | `entity/ai/LeapOutOfWaterGoal` (salto do golfinho, 1 em 200 ticks, céu limpo na frente) + animação `jump`, aberta pela flag `BotoMob.isLeaping()` só com o empurrão do salto | `boto_leaps_out_of_water` e `boto_jump_pose_needs_the_leap_impulse` |
| Rig, animações e textura | `BotoModel`, `BotoAnimations` (`swim`, `surface`, `jump`), `BotoRenderer`, `textures/entity/boto.png` 64×64 de 5 cores chapadas | `ModelGeometryTest` cobre o rig, o layout de UV e as 5 cores; `runClient` não rodado |

Mudança de implementação: o ar do boto não podia vir de `WaterAnimal` — a base fixa o ar em 300 dentro da água (peixe não afoga) e o gasta em terra. O `BotoMob` usa `getMaxAirSupply` próprio e deixa o gancho de respiração do NeoForge cuidar do ar dentro da água; fora dela o `handleAirSupply` devolve a conta à base, então o ar cai 1/tick. O goal e a conta do ar consultam o fluido pela posição do mundo, e não por `isEyeInFluid`/`isInWaterOrBubble`: esses leem o cache que a entidade só preenche no próprio tick.

Revisão depois da fase: o `TryFindWaterGoal` saiu — `WaterBoundPathNavigation` só monta caminho em água (`allowBreaching` é do tipo golfinho) e o `SmoothSwimmingMoveControl` só move com caminho ativo, então o goal nunca tirava o boto da terra e só ocupava a lista. **O boto encalhado não volta sozinho**: perde 1 tick de ar por tick e depende do jogador. `SurfaceForAirGoal` também perdeu o repath por contador (repete quando `navigation.isDone()`) e a checagem `isInWater()` duplicada. `capybara_follows_the_herd_leader` passou a perguntar ao goal em vez de exigir caminhada: o nível de teste nem sempre dá caminho de solo, o que deixava o teste instável.

Verificação: `./gradlew compileJava` OK, `./gradlew runData` OK (loot table do boto, tag de passivos, modelo do ovo e `spawn_boto`), `./gradlew test` OK (`ModelGeometryTest` e `GeneratedAssetsTest`) e `./gradlew runGameTestServer` com **94 testes, todos passaram**. `runClient` não foi executado: rig, textura, `swim`/`surface` e a natação do boto não foram vistos em jogo.

Renovação de arte (2026-12-10): a textura 64×64 do boto foi repintada nos mesmos `texOffs`, sem tocar no rig nem no Java — rosa de boto-de-rio com dorso cinza-rosa salpicado e cicatrizes claras, barriga clara com dobras, olho 2×2 com brilho nas laterais da cabeça, linha da boca no bico alongado e nadadeiras/cauda em rosa mais escuro. `ModelGeometryTest` continua verde; a verificação em jogo segue pendente.

Renovação de arte (2026-12-11): o rig inteiro foi refeito inspirado no golfinho vanilla — três caixas de corpo afunilando, melon com testa em degrau, rostro longo, dorsal e peitorais em dois degraus e cauda horizontal; cabeça, nadadeiras, dorsal e cauda penduram no `body`, então o pitch carrega o bicho inteiro. A textura 64×64 passou a ser gerada por `tools/gen-boto-texture.mjs` com **5 cores chapadas** (`#E8A1AD`, `#D07E8E`, `#B05E70`, `#F7DDE0`, `#3A202A`): dorso e nadadeiras escuros, flanco em bandas duras, barriga creme, olho 2×2 e espiráculo. `ModelGeometryTest` ganhou `botoTextureUsesFiveFlatColours` e o layout de UV é validado por `uvRegionsFitTheSheet`; verificação em jogo pendente.

### 13.9 Fase 6 — Mapinguari (tanque)

Nota da mecânica: [[Mobs/mapinguari|mapinguari]].

| Item do plano | Onde está | Conferência |
|---|---|---|
| Stats da §3: 80 vida / 25 dano / 20 armadura / 8 dureza / 210‰ / follow 24 / XP 12 / `MONSTER` | `MapinguariMob.SPEC`, hitbox 1,6 × 2,0 | `every_mob_spawns_with_declared_attributes` |
| `KNOCKBACK_RESISTANCE = 1` (§4.1) | `AttributeProfile` do spec | `mapinguari_hit_causes_lethargy` |
| Aproximação lenta com dano alto | `MapinguariMob.addCombatGoals` com `PacedMeleeAttackGoal` a 1,0 e 60 ticks entre golpes; a lentidão vem do 210‰ | `mapinguari_hit_causes_lethargy` e `hostile_mobs_attack_and_drop` |
| Letargia ao acertar (§4.1) | `MapinguariMob.nextHitEffect`: Lentidão II por 120 ticks | `mapinguari_hit_causes_lethargy` |
| Loot 0–2 vohasarite | `ModEntityLootTableProvider.hostileDrop()`, comum aos três hostis | `hostile_mobs_attack_and_drop`; `runData` gerou `loot_table/entities/mapinguari.json` |
| Registro, ovo de spawn e aba | `ModEntities.MAPINGUARI`, `ModItems.MAPINGUARI_SPAWN_EGG`, `ModCreativeModeTabs` | `registryIdsAreStable` com `mapinguari_spawn_egg`; `GeneratedAssetsTest` cobre o modelo do ovo e as traduções |
| Tag por ramo | `ModEntityTagProvider` | `hostile_mobs.json` lista os três hostis |
| Rig próprio, idle/walk/attack e textura | `MapinguariModel` (39 caixas, 10 208 texels), `HumanoidAnimations`, `MapinguariRenderer`, `MapinguariEyesLayer`, `mapinguari.png` + `mapinguari_glow.png` 128×128 | `ModelGeometryTest` cobre as costuras, o layout de UV e as duas texturas; **não visto em jogo** |

Decisões tomadas na fase: o golpe é um `PacedMeleeAttackGoal` de 60 ticks (3 s), três vezes a cadência vanilla, para o dano de 25 caber num bicho lento; o rig tem 32 unidades e o chão em y=24, então ele mede exatamente os 2,0 blocos da hitbox e o renderer não escala nada; idle, walk e ataque são as definições compartilhadas do rig humanoide, como no Curupira. A revisão da fase tirou o conjunto de animações próprio (o golpe de dois braços era cópia lenta do Tupã-Raiv), o override de escala do renderer, a constante do amplificador e a checagem de goal do gametest, que o teste de ramo hostil já cobre.

Redesenho visual (2026-12-11): o rig passou de 10 para 39 caixas (28 contando os pares espelhados uma vez) e virou um brute corcunda de knuckle-walker — tronco de 16×11×10, peito de 18×10×11, corcova de juba, cabeça baixa com testa óssea e focinho longo, mandíbula solta, boca na barriga, braços que chegam perto do chão e pernas curtas com pés largos. Ganhou também a camada emissiva dos olhos (`MapinguariEyesLayer` + `mapinguari_glow.png`); nomes de parte, animações, hitbox e stats não mudaram.

Ajuste de balanceamento (2026-12-11): o dano subiu de 10 para 25 e o `MeleeAttackGoal` virou `PacedMeleeAttackGoal` de 60 ticks, para o tanque doer de verdade sem virar uma metralhadora — detalhes e alternativas em [[Mobs/golpe-do-mapinguari|golpe do Mapinguari]].

Armadura 20 já é o teto vanilla (§10); a regra de tier acima de 20 continua adiada para a fase 9.

Verificação: `./gradlew compileJava compileTestJava` OK, `./gradlew runData` OK (loot table do mapinguari, tag de hostis e modelo do ovo), `./gradlew test` OK (`ModelGeometryTest`, agora com `mapinguari` e `mapinguari_glow`, e `GeneratedAssetsTest`) e `./gradlew runGameTestServer` com **95 testes, todos passaram**. `runClient` não foi executado: o rig novo e as duas texturas do Mapinguari não foram vistos em jogo.
