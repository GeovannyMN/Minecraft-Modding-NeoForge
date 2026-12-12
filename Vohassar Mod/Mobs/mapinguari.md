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
- **Cliente:** rig próprio `MapinguariModel`, com os mesmos nomes de parte do rig humanoide, então idle, walk e ataque vêm de `HumanoidAnimations`. O bicho foi redesenhado em 2026-12-11 como um brute corcunda de knuckle-walker: tronco de 16×11×10, peito de 18×10×11, corcova com juba sobre os ombros, cabeça baixa com testa óssea, focinho longo e mandíbula solta, braços longos com punhos enormes e três garras, pernas curtas com pés largos e cauda com tufo; a boca na barriga é uma caixa própria do tronco. São **39 caixas** (28 contando os pares espelhados uma vez) e **10 208 texels** numa textura 128×128. O rig tem 32 unidades de altura — os 2,0 blocos da hitbox — e o chão do rig fica em y=24 como nos outros mobs de terra, então o renderer não escala nada. De largura, os punhos vão a 29 unidades (1,81 bloco, ~0,2 além dos 1,6 da hitbox) e focinho e cauda passam da profundidade de 1,6, como no rig anterior. Os olhos âmbar têm uma camada emissiva (`MapinguariEyesLayer` com `mapinguari_glow.png`) que brilha no escuro. Sombra 0,9.

## Onde está no código

| Arquivo | Papel |
|---|---|
| `src/main/java/net/galak/vohasar/entity/custom/MapinguariMob.java` | `SPEC`, `ATTACK_INTERVAL_TICKS`, goal de combate e `nextHitEffect` (Lentidão) |
| `src/main/java/net/galak/vohasar/entity/custom/AbstractVohasarMonster.java` | hook `nextHitEffect` só em acerto, alvo jogador, XP fixo |
| `src/main/java/net/galak/vohasar/client/model/MapinguariModel.java` | geometria própria: corcova, juba, testa óssea, focinho, mandíbula, garras, pés largos e boca na barriga |
| `src/main/java/net/galak/vohasar/client/model/HumanoidVohasarModel.java`, `HumanoidAnimations.java` | base do rig e animações idle/walk/ataque compartilhadas |
| `src/main/java/net/galak/vohasar/entity/ai/PacedMeleeAttackGoal.java` | cadência de 60 ticks entre golpes (mesma classe do Tupã-Raiv) |
| `src/main/java/net/galak/vohasar/client/render/MapinguariRenderer.java` | textura, camada dos olhos e sombra 0,9 |
| `src/main/java/net/galak/vohasar/client/render/MapinguariEyesLayer.java` | camada emissiva dos olhos (`RenderType.eyes`) |
| `src/main/resources/assets/vohasarpro/textures/entity/mapinguari.png` | textura 128×128 pintada nos `texOffs` do rig (39 caixas, 10 208 texels) |
| `src/main/resources/assets/vohasarpro/textures/entity/mapinguari_glow.png` | máscara emissiva dos olhos âmbar |
| `tools/gen-mapinguari-texture.mjs` | gera as duas texturas e imprime os `texOffs` do rig |

## Como verificar

1. `./gradlew runGameTestServer` — `mapinguari_hit_causes_lethargy` (resistência a knockback 1, cadência de 60 ticks e o golpe aplicando Lentidão II por 120 ticks), `hostile_mobs_attack_and_drop` (ataque, alvo e loot, iterando os três hostis) e `every_mob_spawns_with_declared_attributes` (vida, dano, armadura e hitbox do `SPEC`).
2. `./gradlew test` — `ModelGeometryTest` cobre o rig `mapinguari` e `mapinguari_glow` (costuras, layout de UV e textura com rig cadastrado); `GeneratedAssetsTest` cobre o ovo de spawn e as traduções.
3. No jogo: `/summon vohasarpro:mapinguari`, levar um golpe e conferir o dano alto, a Lentidão e que ele não é empurrado; contar os golpes (um a cada 3 s) e conferir a corcova, a juba, a testa óssea, a mandíbula solta, as garras, a boca na barriga, os olhos brilhando no escuro, se a altura bate os 2,0 da hitbox e se punhos, focinho e cauda passam dela como esperado.
4. `node tools/gen-mapinguari-texture.mjs` regenera `mapinguari.png` e `mapinguari_glow.png` e imprime os `texOffs`; com `--preview <arquivo.png>` (e `--yaw`/`--pitch`) sai uma prévia isométrica para conferir a silhueta.

## Pendências

- `runClient` nunca foi executado: o rig novo (corcunda, mandíbula e camada dos olhos) e a textura não foram vistos em jogo.
- A letargia é verificada pelo efeito aplicado, não pelo deslocamento do alvo.
- Sem spawn natural até a fase 9; hoje só existe pelo ovo de spawn ou `/summon`.
- Armadura 20 já é o teto vanilla; a regra de tier acima de 20 (`LivingIncomingDamageEvent`) segue adiada para a fase 9.
