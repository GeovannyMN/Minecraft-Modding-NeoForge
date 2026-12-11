---
tipo: mecanica
status: em-andamento
verificacao: automatizada
atualizado: 2026-12-10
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
| Hitbox | 0,4 × 0,7 |
| Categoria | `CREATURE` |
| Cores do ovo | `0x2E6BB8` / `0xF0C419` |

Comportamentos:

- **Voo:** `FlyingMoveControl` **e** `createNavigation()` devolvendo `FlyingPathNavigation` — só o controle não basta: a navegação herdada de `PathfinderMob` é de solo e recusa qualquer alvo no ar, então todo `moveTo` voltava vazio, a arara só andava e o goal de poleiro terminava no primeiro tick. `WaterAvoidingRandomFlyingGoal` vagueia no ar no lugar do `WaterAvoidingRandomStrollGoal` da base, que `addExtraGoals` remove. O `FlyingMoveControl` fica com `hoversInPlace` **desligado**: sem caminho, ele devolve a gravidade, e a ave desce em vez de pairar para sempre quando nenhum goal a quer (pairar foi tentado e revertido justamente porque o controle nunca devolve a gravidade). A descida é amortecida em `travel()` — o `deltaMovement` vertical é multiplicado por 0,6 a cada tick, o mesmo truque do `calculateFlapping` do papagaio —, então ela plana até o chão em vez de despencar; a subida não passa por esse amortecimento porque o `yya` sobe. O controle lê `FLYING_SPEED` no ar, um atributo que o vanilla só acrescenta por mob voador — `AttributeProfile.toSupplier()` registra esse atributo com a mesma velocidade do `SPEC`, senão o primeiro voo derruba o jogo.
- **Poleiro:** `PerchOnLogGoal` varre o bloco de `vohasar_log`/`vohasar_leaves` **mais próximo** num raio de 10 e até 4 blocos acima/abaixo, exige dois blocos de ar acima, navega até o topo e fica parada de 100 a 400 ticks. Não exige estar no chão — a ave passa a maior parte do tempo no ar e o `FlyingMoveControl` a leva até o poleiro. Só conta como pousada quando a **posição real** fica a menos de meio bloco do topo do tronco; a checagem por posição de bloco aceitava a ave pairando ao lado e a deixava "empoleirada" no ar, caindo em seguida. O caminho aéreo aponta para um bloco **acima** do poleiro (`APPROACH_HEIGHT` 2, um bloco sobre o ponto de pouso). A `FlyingPathNavigation` termina o caminho um pouco antes do nó final, então mirar no próprio topo deixava a ave a meio bloco da face lateral do tronco, empurrando contra ela sem subir; mirando mais alto o caminho acaba **sobre** o tronco e o último bloco é descida — gravidade, com o amortecimento de `travel()` transformando a queda em planador. Pousada é quando ela está `onGround` com o bloco de baixo igual ao poleiro; se aterrissar no chão sem pousar, o goal reemite o `moveTo` e tenta de novo enquanto durar o orçamento de **200 ticks**. Nada de `noGravity` manual nem velocidade escrita à mão: navegação e gravidade. O goal tem prioridade **2** contra **5** do vagueio aéreo, então começa mesmo com o vagueio ativo. Sai quando um jogador a até **4 blocos** está correndo, quando pousa e o tempo acaba, ou quando os 200 ticks de aproximação estouram.
- **Domesticação:** guaraná na mão de um jogador não domesticado consome o item, salva o dono por UUID e solta corações, com o som `PARROT_EAT`. O dono sobrevive a recarregar o mundo (`Owner` no NBT).
- **Ombro:** mão vazia do dono depois de **100 ticks** de vida. `ShoulderRidingEntity` é classe, não interface, então `AbstractVohasarShoulderAnimal` copia `setEntityOnShoulder` (grava o NBT do mob e usa `Player#setEntityOnShoulder`) e `canSitOnShoulder`. O `Player` recusa ombro com o jogador fora do chão ou com as duas costas cheias, e ao soltá-lo recria o mob pelos pés do jogador; como o NBT guarda `Owner`, a arara volta domesticada.
- **Seguir o dono:** `FollowTamedOwnerGoal` persegue a partir de 10 blocos e para a 3, com repath a cada 10 ticks; o goal vanilla só aceita `TamableAnimal`.
- **Queda:** `checkFallDamage` é um override vazio, como o do `Parrot`: qualquer queda — nascer no ar, ser arremessada ou o controle de voo devolver a gravidade — não custa vida. Sem isso, a queda de um tronco de selva matava a ave de 8 de vida. A galinha não serve de modelo — ela só multiplica a descida por 0,6 no `aiStep` e continua levando dano normal, porque o `fallDistance` soma distância percorrida, não velocidade.
- **Reprodução:** guaraná alimenta e reproduz; filhote é sempre arara. O filhote encolhe pela metade: `getAgeScale()` 0,5 entra tanto na hitbox (o `LivingEntity` escala as dimensões do tipo) quanto na escala do renderer, então ele mede **0,35** bloco, coerente com o adulto de 0,7.
- **Loot:** 1–3 `FEATHER`.
- **Spawn:** ovo de spawn e spawn natural na selva (`#minecraft:is_jungle`, weight 8, grupo 1–3), com `Animal::checkAnimalSpawnRules` em `ON_GROUND`.
- **Cliente:** rig de ave próprio (`AraraModel`, 128×128) repintado em 2026-12-10 como arara-azul: corpo azul-cobalto com peito e barriga num amarelo único e chapado, cabeça com coroa, face branca e olho 2×2 no extremo frontal da bochecha (íris amarela do lado do bico), bico escuro em gancho, cauda longa de três penas e asas em três camadas (coberturas, médias e primárias) pintadas com só dois azuis constantes — coberturas/médias em azul claro e primárias em azul profundo, com a troca num degrau rígido e espelhado entre as duas asas. A cabeça é filha do `body` (o balanço e a inclinação do corpo levam a cabeça junto) e o bico é filho da cabeça, então o olhar o gira também. As pernas têm quatro dedos, dois à frente e dois atrás, como um papagaio. Sombra 0,3. Quatro animações: `idle` no chão, `perch` empoleirada, `fly` (asa batendo) enquanto sobe ou se desloca no ar e `glide` (asas paradas, corpo inclinado) enquanto perde altitude — a batida não segue mais só o flag de "no ar", então descer não bate asa e subir bate sem parar. O rig tem **21,5 unidades** de altura (pés em y=24, topo da coroa em y=2,5) e o `AraraRenderer` escala por `0,7 × 16 / 21,5 ≈ 0,521`, então a ave desenhada mede os mesmos 0,7 blocos da hitbox.

## Onde está no código

| Arquivo | Papel |
|---|---|
| `src/main/java/net/galak/vohasar/entity/custom/AraraMob.java` | `SPEC`, voo, domesticação, ombro, reprodução |
| `src/main/java/net/galak/vohasar/entity/custom/AbstractVohasarShoulderAnimal.java` | dono por UUID, `setEntityOnShoulder`, cooldown de 100 ticks |
| `src/main/java/net/galak/vohasar/entity/ai/PerchOnLogGoal.java` | poleiro em tronco/folhas e decolagem com jogador correndo |
| `src/main/java/net/galak/vohasar/entity/ai/FollowTamedOwnerGoal.java` | seguir o dono sem `TamableAnimal` |
| `src/main/java/net/galak/vohasar/client/model/AraraModel.java`, `AraraAnimations.java` | rig de ave e animações idle/fly/glide/perch |
| `src/main/java/net/galak/vohasar/client/render/AraraRenderer.java` | textura, sombra e escala de filhote |
| `src/main/resources/assets/vohasarpro/textures/entity/arara.png` | textura 128×128 do rig (azul/amarelo chapado, face branca e olho no extremo frontal da bochecha) |
| `src/main/java/net/galak/vohasar/datagen/ModDatapackProvider.java` | biome modifier `spawn_arara` |

## Como verificar

1. `./gradlew runGameTestServer` — `arara_is_tamed_with_guarana` (comida, domesticação e cooldown do ombro), `arara_perches_on_mod_wood` (coloca um `vohasar_log` ao lado, confirma que a busca acha o poleiro e que a flag de decolagem limpa o estado), `arara_flies_to_an_air_target` (limpa os goals, manda a navegação a um alvo 15 blocos acima e exige que y suba em 20 ticks — com navegação de solo o `moveTo` falhava), `arara_reaches_a_tall_perch` (levanta um tronco de quatro blocos ao lado, tira os outros goals do caminho e confere as decisões do goal: encontra o topo do tronco, pede um caminho sobre ele e trata como pousada a ave que está em cima do tronco — antes ele esperava o voo terminar em 500 ticks e falhava de vez em quando, porque o goal desiste depois de 200 ticks de aproximação), `arara_ignores_fall_damage` (derruba a ave de 15 blocos e exige vida cheia), `arara_lands_when_the_flight_ends` (corta o caminho com a ave ainda no ar, sem goals, e exige que ela chegue ao chão — um controle que paira não passa), `arara_drops_feathers` (1–3 penas) e `every_passive_mob_has_no_combat_goals` (dano 0 e nenhum goal de ataque).
2. `./gradlew test` — `ModelGeometryTest` confere o rig da ave: nenhuma caixa pode dividir um plano de face com outra virada para o mesmo lado (o que pisca). O bico entra meio pixel na cabeça, as coberturas das asas meio pixel no peito, a cauda começa sobre o uropígio, a coroa sobrepõe o topo da cabeça e o pescoço cobre a junta corpo/cabeça. O teste também falha se `textures/entity/` ganhar um `.png` sem rig cadastrado.
3. No jogo: `/summon vohasarpro:arara`, ver o voo e o pouso em tronco, correr perto para ela decolar, domesticar com guaraná e clicar com a mão vazia para ir ao ombro. Na arte, conferir o bico em gancho, a face branca com o olho no extremo frontal da bochecha, o peito/barriga num amarelo só, as asas com dois azuis chapados (degrau rígido e espelhado entre claro e profundo), a cauda em camadas e os dedos dois à frente/dois atrás.

## Pendências

- O ombro não é testado em movimento: só a domesticação e a flag. O voo tem teste (`arara_flies_to_an_air_target`); o pouso em tronco é testado pelas decisões do goal (`arara_reaches_a_tall_perch`), e o voo até o topo do tronco só se confere em jogo.
- A animação `eat` do orçamento da §6 não existe: nada a tocaria, já que a ave não tem estado de alimentação.
- `runClient` nunca foi executado: voo, poleiro, rig novo, animações e textura não foram vistos em jogo.
