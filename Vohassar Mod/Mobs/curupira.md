---
tipo: mecanica
status: em-andamento
verificacao: automatizada
atualizado: 2026-12-09
---
# Curupira

## Regra

Soldado ágil do ramo hostil: bate e recua, e vence desorientando em vez de trocar dano (fase 3 de [[Mobs/escopo|escopo]]).

| Atributo | Valor |
|---|---|
| Vida | 90 |
| Dano | 4 |
| Armadura / toughness | 2 / 0 |
| Alcance de seguimento | 24 |
| Velocidade | 0,350 (‰) |
| XP | 8 |
| Hitbox | 0,6 × 1,8 |
| Categoria | `MONSTER` |
| Cores do ovo | `0x4E6B3A` / `0xC8552F` |

Comportamentos:

- **Hit-and-run:** `HitAndRunMeleeGoal(this, 1.0, 1.2)`. O `MeleeAttackGoal` vanilla continua dono de perseguição, alcance e cooldown de 20 ticks; a subclasse só insere o recuo.
- **Recuo:** 20 ticks a 1,2 de velocidade para 4 blocos de distância, com destino calculado uma vez no acerto. `canContinueToUse()` mantém o goal vivo se o alvo sair do alcance durante o recuo, e `stop()` zera os ticks pendentes.
- **Efeito de acerto:** **Cegueira por 60 ticks** (3 s), sem dano extra. A §4.1 deixava “fogo breve ou cegueira curta”; ficou a cegueira porque o Curupira já vence recuando.
- **Loot:** 0–2 `vohasarite`.
- **Spawn:** só ovo de spawn; spawn natural é a fase 9.
- **Cliente:** rig próprio `CurupiraModel` sobre a base `HumanoidVohasarModel`, textura 128×128 e sombra 0,5. Os pés ficam atrás do tornozelo, com os dedos apontando para +Z; o tronco tem peitoral, dorsais e abdômen em blocos extras; o `crest` é um conjunto de sete caixas de chama acima da cabeça. Idle/walk continuam vindo de `HumanoidAnimations` e o ataque é o de um braço da base; as chamas tremulam por cima do idle em `setupAnim`.
- **Fogo emissivo:** uma segunda textura, `curupira_glow.png`, repete os UVs do rig com apenas as chamas e os olhos opacos. `CurupiraFlameLayer` desenha essa camada com `RenderType.eyes`, então o cabelo brilha no escuro sem clarear o corpo.

## Onde está no código

| Arquivo | Papel |
|---|---|
| `src/main/java/net/galak/vohasar/entity/custom/CurupiraMob.java` | `SPEC`, goals e `nextHitEffect` (Cegueira) |
| `src/main/java/net/galak/vohasar/entity/custom/AbstractVohasarMonster.java` | hook `nextHitEffect` só em acerto, alvo jogador, XP fixo |
| `src/main/java/net/galak/vohasar/entity/ai/HitAndRunMeleeGoal.java` | recuo de 20 ticks depois do golpe |
| `src/main/java/net/galak/vohasar/client/model/CurupiraModel.java` | geometria própria (pés ao contrário, músculos, chamas) e oscilação do `crest` |
| `src/main/java/net/galak/vohasar/client/model/HumanoidVohasarModel.java`, `HumanoidAnimations.java` | classe base do rig e animações compartilhadas (idle, walk, ataque de um braço) |
| `src/main/java/net/galak/vohasar/client/render/CurupiraRenderer.java`, `CurupiraFlameLayer.java` | renderer do mob e camada emissiva das chamas/olhos |
| `src/main/java/net/galak/vohasar/client/render/HumanoidVohasarRenderer.java` | base dos renderers humanoides |
| `src/main/resources/assets/vohasarpro/textures/entity/curupira.png` | textura 128×128 do rig |
| `src/main/resources/assets/vohasarpro/textures/entity/curupira_glow.png` | máscara emissiva (só chamas e olhos opacos) |

## Como verificar

1. `./gradlew test` — `ModelGeometryTest` cobre os rigs `curupira` e `curupira_glow` (mesma geometria) e a textura `curupira_glow.png`; falha se duas caixas dividirem o mesmo plano de face ou se uma textura de entidade não tiver rig cadastrado.
2. `./gradlew runGameTestServer` — `curupira_blinds_on_hit` (goal e Cegueira ao acertar), `hostile_mobs_attack_and_drop` (ataque, alvo e loot, iterando os dois hostis) e `every_mob_spawns_with_declared_attributes` (vida 90, dano, armadura e hitbox do `SPEC`).
3. No jogo: `/summon vohasarpro:curupira` e conferir pés com dedos para trás, peitoral/abdômen, chamas brilhando no escuro (camada emissiva) e idle/walk.
4. No jogo: deixar o Curupira acertar um golpe e conferir a Cegueira, observando o recuo de ~4 blocos antes de voltar.

## Pendências

- O recuo não tem teste de movimento: os gametests cobrem o efeito do acerto, não o deslocamento.
- `runClient` nunca foi executado: recuo, rig novo, chamas emissivas e animações não foram vistos em jogo.
- Sem spawn natural até a fase 9; hoje só existe pelo ovo de spawn ou `/summon`.
