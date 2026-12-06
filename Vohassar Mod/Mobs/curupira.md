---
tipo: mecanica
status: em-andamento
verificacao: automatizada
atualizado: 2026-12-06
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
- **Cliente:** rig humanoide compartilhado com o Tupã-Raiv, animações idle/walk/attack comuns, textura própria 64×64 e sombra 0,5.

## Onde está no código

| Arquivo | Papel |
|---|---|
| `src/main/java/net/galak/vohasar/entity/custom/CurupiraMob.java` | `SPEC`, goals e `nextHitEffect` (Cegueira) |
| `src/main/java/net/galak/vohasar/entity/custom/AbstractVohasarMonster.java` | hook `nextHitEffect` só em acerto, alvo jogador, XP fixo |
| `src/main/java/net/galak/vohasar/entity/ai/HitAndRunMeleeGoal.java` | recuo de 20 ticks depois do golpe |
| `src/main/java/net/galak/vohasar/client/model/HumanoidVohasarModel.java`, `HumanoidAnimations.java` | rig e animações compartilhados |
| `src/main/java/net/galak/vohasar/client/render/HumanoidVohasarRenderer.java`, `CurupiraRenderer.java` | renderer base e textura/sombra do mob |

## Como verificar

1. `./gradlew runGameTestServer` — `curupira_blinds_on_hit` (goal e Cegueira ao acertar), `hostile_mobs_attack_and_drop` (ataque, alvo e loot, iterando os dois hostis) e `every_mob_spawns_with_declared_attributes` (vida 90, dano, armadura e hitbox do `SPEC`).
2. No jogo: `/summon vohasarpro:curupira`, deixar levar um golpe e conferir a Cegueira, observando o recuo de ~4 blocos antes de voltar.

## Pendências

- O recuo não tem teste de movimento: os gametests cobrem o efeito do acerto, não o deslocamento.
- `runClient` nunca foi executado: recuo, rig, animações e textura não foram vistos em jogo.
- Sem spawn natural até a fase 9; hoje só existe pelo ovo de spawn ou `/summon`.
