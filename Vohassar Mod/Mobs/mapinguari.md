---
tipo: mecanica
status: em-andamento
verificacao: automatizada
atualizado: 2026-12-11
---
# Mapinguari

## Regra

Tanque lento do ramo hostil: vida e armadura altas atrás da menor velocidade do mod, um golpe de 25 de dano a cada 3 s e o alvo letárgico depois dele (fase 6 de [[Mobs/escopo|escopo]]). O porquê dos números está em [[Mobs/golpe-do-mapinguari|golpe do Mapinguari]].

| Atributo | Valor |
|---|---|
| Vida | 80 |
| Dano | 25 |
| Armadura / toughness | 20 / 8 |
| Resistência a knockback | 1 (não é empurrado) |
| Alcance de seguimento | 24 |
| Velocidade | 0,210 (‰) |
| XP | 12 |
| Hitbox | 1,6 × 2,0 |
| Categoria | `MONSTER` |
| Cores do ovo | `0x4A3B2A` / `0xC9A24B` |

Comportamentos:

- **Aproximação lenta:** a velocidade do spec (210‰) é o que faz a aproximação ser devagar, não um goal mais lento.
- **Golpe lento e pesado:** `PacedMeleeAttackGoal` com **60 ticks** entre golpes (3 s), o triplo da cadência vanilla. O dano do spec é 25, então cada acerto assusta e a janela entre eles é a abertura do jogador.
- **Letargia:** em cada acerto, **Lentidão II por 120 ticks** (6 s), sem dano extra.
- **Sem knockback:** `KNOCKBACK_RESISTANCE = 1`, então empurrar não afasta o bicho.
- **Loot:** 0–2 `vohasarite`, a mesma tabela dos outros hostis.
- **Spawn:** só ovo de spawn; spawn natural dos hostis é a fase 9.
- **Cliente:** rig próprio `MapinguariModel`, com os mesmos nomes de parte do rig humanoide, então idle, walk e ataque vêm de `HumanoidAnimations`. O rig tem 32 unidades — os 2,0 blocos da hitbox — e o chão do rig fica em y=24 como nos outros mobs de terra, então o renderer não escala nada. Textura 128×128 e sombra 0,9.

## Onde está no código

| Arquivo | Papel |
|---|---|
| `src/main/java/net/galak/vohasar/entity/custom/MapinguariMob.java` | `SPEC`, `ATTACK_INTERVAL_TICKS`, goal de combate e `nextHitEffect` (Lentidão) |
| `src/main/java/net/galak/vohasar/entity/custom/AbstractVohasarMonster.java` | hook `nextHitEffect` só em acerto, alvo jogador, XP fixo |
| `src/main/java/net/galak/vohasar/client/model/MapinguariModel.java` | geometria própria: corcova, juba, presas, garras e pés largos |
| `src/main/java/net/galak/vohasar/client/model/HumanoidVohasarModel.java`, `HumanoidAnimations.java` | base do rig e animações idle/walk/ataque compartilhadas |
| `src/main/java/net/galak/vohasar/entity/ai/PacedMeleeAttackGoal.java` | cadência de 60 ticks entre golpes (mesma classe do Tupã-Raiv) |
| `src/main/java/net/galak/vohasar/client/render/MapinguariRenderer.java` | textura e sombra |
| `src/main/resources/assets/vohasarpro/textures/entity/mapinguari.png` | textura 128×128 pintada nos `texOffs` do rig |

## Como verificar

1. `./gradlew runGameTestServer` — `mapinguari_hit_causes_lethargy` (resistência a knockback 1, cadência de 60 ticks e o golpe aplicando Lentidão II por 120 ticks), `hostile_mobs_attack_and_drop` (ataque, alvo e loot, iterando os três hostis) e `every_mob_spawns_with_declared_attributes` (vida, dano, armadura e hitbox do `SPEC`).
2. `./gradlew test` — `ModelGeometryTest` cobre o rig `mapinguari` e exige que a textura tenha rig cadastrado; `GeneratedAssetsTest` cobre o ovo de spawn e as traduções.
3. No jogo: `/summon vohasarpro:mapinguari`, levar um golpe e conferir o dano alto, a Lentidão e que ele não é empurrado; contar os golpes (um a cada 3 s) e conferir a corcova, a juba, as garras e se o desenho preenche a hitbox de 2,0 blocos.

## Pendências

- `runClient` nunca foi executado: rig e textura não foram vistos em jogo.
- A letargia é verificada pelo efeito aplicado, não pelo deslocamento do alvo.
- Sem spawn natural até a fase 9; hoje só existe pelo ovo de spawn ou `/summon`.
- Armadura 20 já é o teto vanilla; a regra de tier acima de 20 (`LivingIncomingDamageEvent`) segue adiada para a fase 9.
