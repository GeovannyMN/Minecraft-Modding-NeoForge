---
tipo: mecanica
status: em-andamento
verificacao: automatizada
atualizado: 2026-12-06
---
# Arara

## Regra

Ave passiva da selva, o primeiro mob do mod que voa, empoleira e vai ao ombro (fase 4 de [[Mobs/escopo|escopo]]).

| Atributo | Valor |
|---|---|
| Vida | 8 |
| Dano | 0 |
| Armadura / toughness | 0 / 0 |
| Alcance de seguimento | 24 |
| Velocidade | 0,300 (‰) |
| Velocidade de voo | 0,300 (‰) — o `SPEC` tem uma coluna só |
| XP | 2 |
| Hitbox | 0,5 × 0,9 |
| Categoria | `CREATURE` |
| Cores do ovo | `0x2E6BB8` / `0xF0C419` |

Comportamentos:

- **Voo:** `FlyingMoveControl` no lugar do controle de solo e `WaterAvoidingRandomFlyingGoal` para vaguear; a animação `fly` toca enquanto o mob não está no chão. O controle lê `FLYING_SPEED` no ar, um atributo que o vanilla só acrescenta por mob voador — `AttributeProfile.toSupplier()` registra esse atributo com a mesma velocidade do `SPEC`, senão o primeiro voo derruba o jogo.
- **Poleiro:** `PerchOnLogGoal` varre o bloco de `vohasar_log`/`vohasar_leaves` **mais próximo** num raio de 10 e até 4 blocos acima/abaixo, exige dois blocos de ar acima, navega até o topo e fica parada de 100 a 400 ticks. Não exige estar no chão — a ave passa a maior parte do tempo no ar e o `FlyingMoveControl` a leva até o poleiro. Sai quando um jogador a até **4 blocos** está correndo, ou quando o tempo acaba.
- **Domesticação:** guaraná na mão de um jogador não domesticado consome o item, salva o dono por UUID e solta corações, com o som `PARROT_EAT`. O dono sobrevive a recarregar o mundo (`Owner` no NBT).
- **Ombro:** mão vazia do dono depois de **100 ticks** de vida. `ShoulderRidingEntity` é classe, não interface, então `AbstractVohasarShoulderAnimal` copia `setEntityOnShoulder` (grava o NBT do mob e usa `Player#setEntityOnShoulder`) e `canSitOnShoulder`. O `Player` recusa ombro com o jogador fora do chão ou com as duas costas cheias, e ao soltá-lo recria o mob pelos pés do jogador; como o NBT guarda `Owner`, a arara volta domesticada.
- **Seguir o dono:** `FollowTamedOwnerGoal` persegue a partir de 10 blocos e para a 3, com repath a cada 10 ticks; o goal vanilla só aceita `TamableAnimal`.
- **Reprodução:** guaraná alimenta e reproduz; filhote é sempre arara.
- **Loot:** 1–3 `FEATHER`.
- **Spawn:** ovo de spawn e spawn natural na selva (`#minecraft:is_jungle`, weight 8, grupo 1–3), com `Animal::checkAnimalSpawnRules` em `ON_GROUND`.
- **Cliente:** rig de ave próprio (`AraraModel`, 64×64) com body, head, beak, tail, duas asas e duas pernas; animações idle/fly/perch e sombra 0,3.

## Onde está no código

| Arquivo | Papel |
|---|---|
| `src/main/java/net/galak/vohasar/entity/custom/AraraMob.java` | `SPEC`, voo, domesticação, ombro, reprodução |
| `src/main/java/net/galak/vohasar/entity/custom/AbstractVohasarShoulderAnimal.java` | dono por UUID, `setEntityOnShoulder`, cooldown de 100 ticks |
| `src/main/java/net/galak/vohasar/entity/ai/PerchOnLogGoal.java` | poleiro em tronco/folhas e decolagem com jogador correndo |
| `src/main/java/net/galak/vohasar/entity/ai/FollowTamedOwnerGoal.java` | seguir o dono sem `TamableAnimal` |
| `src/main/java/net/galak/vohasar/client/model/AraraModel.java`, `AraraAnimations.java` | rig de ave e animações idle/fly/perch |
| `src/main/java/net/galak/vohasar/client/render/AraraRenderer.java` | textura, sombra e escala de filhote |
| `src/main/java/net/galak/vohasar/datagen/ModDatapackProvider.java` | biome modifier `spawn_arara` |

## Como verificar

1. `./gradlew runGameTestServer` — `arara_is_tamed_with_guarana` (comida, domesticação e cooldown do ombro), `arara_perches_on_mod_wood` (coloca um `vohasar_log` ao lado, confirma que a busca acha o poleiro e que a flag de decolagem limpa o estado), `arara_drops_feathers` (1–3 penas) e `every_passive_mob_has_no_combat_goals` (dano 0 e nenhum goal de ataque).
2. No jogo: `/summon vohasarpro:arara`, ver o voo e o pouso em tronco, correr perto para ela decolar, domesticar com guaraná e clicar com a mão vazia para ir ao ombro.

## Pendências

- O voo até o poleiro e o ombro não têm teste de movimento: os gametests cobrem a busca do bloco, a flag de estado, a domesticação e o loot.
- A animação `eat` do orçamento da §6 não existe: nada a tocaria, já que a ave não tem estado de alimentação.
- `runClient` nunca foi executado: voo, poleiro, rig, animações e textura não foram vistos em jogo.
