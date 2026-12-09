---
tipo: mecanica
status: em-andamento
verificacao: automatizada
atualizado: 2026-12-09
---
# Tupã-Raiv

## Regra

Soldado rápido do ramo hostil, primeiro mob hostil do mod e o que validou a hierarquia hostil e o rig humanoide (fase 2 de [[Mobs/escopo|escopo]]).

| Atributo | Valor |
|---|---|
| Vida | 24 |
| Dano | 5 |
| Armadura / toughness | 4 / 0 |
| Alcance de seguimento | 32 |
| Velocidade | 0,330 (‰) |
| XP | 5 |
| Hitbox | 0,6 × 1,8 |
| Categoria | `MONSTER` |
| Cores do ovo | `0x2F4F6F` / `0xE8B84B` |

Comportamentos:

- **Perseguição:** `PacedMeleeAttackGoal` a velocidade 1,0, com alvo jogador vindo da base `AbstractVohasarMonster`.
- **Cadência:** um golpe a cada **40 ticks**, o dobro do cooldown vanilla. O `MeleeAttackGoal` fixa os 20 ticks em `resetAttackCooldown()`, sem hook para esticá-lo, então a subclasse conta por cima.
- **Descarga elétrica:** em cada acerto, **2 de dano** extra (`SHOCK_DAMAGE`) e **Lentidão I por 40 ticks**, com o trovão `LIGHTNING_BOLT_IMPACT` em volume 0,16 e pitch 1,4. O código zera `invulnerableTime` antes do dano extra porque os dois `hurt` caem no mesmo tick.
- **Loot:** 0–2 `vohasarite`.
- **Spawn:** só ovo de spawn; spawn natural é a fase 9.
- **Cliente:** rig próprio `TupaRaivModel` (cabeça, corpo, braços, pernas, cauda e crista), com os mesmos nomes de parte do rig humanoide, então idle/walk continuam compartilhadas com o Curupira; o ataque é próprio: levanta os dois braços e desce com força. Armadura, chifres, presas e garras em textura própria 128×128 e sombra 0,5.

## Onde está no código

| Arquivo | Papel |
|---|---|
| `src/main/java/net/galak/vohasar/entity/custom/TupaRaivMob.java` | `SPEC`, goals, `nextHitEffect` (dano extra, Lentidão e som) |
| `src/main/java/net/galak/vohasar/entity/custom/AbstractVohasarMonster.java` | hook `nextHitEffect` só em acerto, alvo jogador, XP fixo |
| `src/main/java/net/galak/vohasar/entity/ai/PacedMeleeAttackGoal.java` | cadência de 40 ticks sobre o `MeleeAttackGoal` |
| `src/main/java/net/galak/vohasar/client/model/TupaRaivModel.java` | geometria própria: armadura, chifres, presas, garras e pés |
| `src/main/java/net/galak/vohasar/client/model/HumanoidVohasarModel.java`, `HumanoidAnimations.java` | base humanoide e animações idle/walk reusadas pelo Tupã |
| `src/main/java/net/galak/vohasar/client/model/TupaRaivAnimations.java` | ataque próprio de dois braços |
| `src/main/java/net/galak/vohasar/client/render/HumanoidVohasarRenderer.java`, `TupaRaivRenderer.java` | renderer base e textura/sombra do mob |
| `src/main/resources/assets/vohasarpro/textures/entity/tupa_raiv.png` | textura 128×128 pintada no atlas do rig |

## Como verificar

1. `./gradlew runGameTestServer` — `tupa_raiv_hit_applies_shock` (dano extra e Lentidão), `tupa_raiv_attacks_at_half_cadence` (goal e intervalo 40), `hostile_mobs_attack_and_drop` (ataque, alvo e loot) e `every_mob_spawns_with_declared_attributes` (vida, dano, armadura e hitbox do `SPEC`).
2. `./gradlew test` — `ModelGeometryTest` cobre as costuras do rig novo e exige que `tupa_raiv.png` tenha rig cadastrado.
3. No jogo: `/summon vohasarpro:tupa_raiv`, ficar ao alcance e contar os golpes (um a cada 2 s), ouvindo o trovão e conferindo a Lentidão ao levar o acerto; conferir também armadura, chifres, presas, olhos, caminhada e o ataque — ele deve levantar os dois braços antes de descer.

## Pendências

- `runClient` nunca foi executado: modelo, animações, textura, som e cadência não foram vistos nem ouvidos em jogo. O rig novo e a textura 128×128 (2026-12-09) passam em `ModelGeometryTest`, mas a verificação visual continua pendente.
- Sem spawn natural até a fase 9; hoje só existe pelo ovo de spawn ou `/summon`.
