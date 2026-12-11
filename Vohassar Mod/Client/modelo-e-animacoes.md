---
tipo: mecanica
status: em-andamento
verificacao: manual
atualizado: 2026-12-10
---
# Modelo e animações

## Regra

A capivara usa `QuadrupedVohasarModel` (rig quadrúpede compartilhado, que o mico reusa) e `CapivaraRenderer`. O rig foi refeito em 2026-12-09: corpo de 14×7×16 unidades, chão em y=24, topo da cabeça em y=10 (0,875 bloco) e topo das orelhas em y=9,5 (0,906), então largura e altura cabem na hitbox de 0,9 × 0,9. A profundidade não cabe: o modelo vai do focinho em z=-14,5 à cauda em z=10,5, 1,5625 blocos contra 0,9 da caixa (a decisão está em [[Mobs/capivara]]). A textura 64×64 foi repintada nos novos UVs, com focinho, orelhas e olhos; os olhos de 2×2 px ficam em v=33..34 da face frontal da cabeça, acima do focinho, que cobre v=35..37 em u=10..15.

Os dois hostis usam a base humanoide: desde 2026-12-09 cada um tem geometria própria — o Tupã-Raiv em `TupaRaivModel` (armadura, chifres, presas, garras, pés e cauda) e o Curupira em `CurupiraModel` (pés virados para trás, tronco musculoso e cabelo de chamas). Os nomes de parte continuam os da base, então `HumanoidAnimations` fornece idle/walk aos dois. O ataque do Tupã é próprio (`TupaRaivAnimations`): levanta os dois braços e desce; o Curupira mantém o ataque de um braço da base. As texturas dos dois são 128×128. O Curupira ainda tem uma camada emissiva: `CurupiraFlameLayer` redesenha o rig com `curupira_glow.png` (só chamas e olhos opacos) em `RenderType.eyes`, então o fogo brilha no escuro sem clarear o corpo.

A arara tem rig próprio (`AraraModel`, 128×128) repintado em 2026-12-10 como arara-azul: corpo azul-cobalto com peito e barriga amarelos, coroa, face branca com o olho na lateral, bico escuro em gancho, cauda longa de três penas e asas em três camadas. A cabeça é filha do `body` e o bico filho da cabeça; as pernas têm dois dedos à frente e dois atrás. O rig mede 21,5 unidades (pés em y=24, coroa em y=2,5) e `AraraRenderer` escala por `0,7 × 16 / 21,5` para a ave desenhada caber na hitbox de 0,7 bloco; `AraraAnimations` fornece idle/fly/glide/perch.

As animações vivem em `AnimationSet`, em `client.model`, porque `AnimationDefinition` é `@OnlyIn(Dist.CLIENT)` — por isso animação **não** faz parte da interface `VohasarMob`, que carrega só dado de registro.

O ovo de spawn usa o modelo `template_spawn_egg`, então não tem modelo próprio.

## Onde está no código

| Arquivo | Papel |
|---|---|
| `src/main/java/net/galak/vohasar/client/model/QuadrupedVohasarModel.java` | geometria do quadrúpede (capivara; o mico reusa) |
| `src/main/java/net/galak/vohasar/client/model/HumanoidVohasarModel.java` | classe base dos rigs humanoides (o Guardião futuro reusa) |
| `src/main/java/net/galak/vohasar/client/model/CurupiraModel.java` | geometria própria do Curupira: pés para trás, músculos e `crest` de chamas |
| `src/main/java/net/galak/vohasar/client/model/TupaRaivModel.java` | geometria própria do Tupã-Raiv |
| `src/main/java/net/galak/vohasar/client/model/HumanoidAnimations.java` | idle/walk dos dois hostis e ataque de um braço do Curupira |
| `src/main/java/net/galak/vohasar/client/model/TupaRaivAnimations.java` | ataque de dois braços do Tupã; idle/walk vêm de `HumanoidAnimations` |
| `src/main/java/net/galak/vohasar/client/model/AnimationSet.java` | definições de animação |
| `src/main/java/net/galak/vohasar/client/model/AraraModel.java` | geometria da arara-azul (bico em gancho, asas e cauda em camadas) |
| `src/main/java/net/galak/vohasar/client/model/AraraAnimations.java` | idle/fly/glide/perch da arara |
| `src/main/java/net/galak/vohasar/client/render/CapivaraRenderer.java` | renderer e animações `idle`/`walk`/`sit` |
| `src/main/java/net/galak/vohasar/client/render/AraraRenderer.java` | renderer e escala da arara para a hitbox de 0,7 bloco |
| `src/main/java/net/galak/vohasar/client/render/HumanoidVohasarRenderer.java` | base dos renderers humanoides |
| `src/main/java/net/galak/vohasar/client/render/CurupiraFlameLayer.java` | camada emissiva do fogo do Curupira (`RenderType.eyes`) |
| `src/main/java/net/galak/vohasar/VohasarClient.java` | registro das camadas e dos renderers |
| `src/main/resources/assets/vohasarpro/textures/entity/capivara.png` | textura 64×64 da capivara |
| `src/main/resources/assets/vohasarpro/textures/entity/arara.png` | textura 128×128 da arara-azul |
| `src/main/resources/assets/vohasarpro/textures/entity/tupa_raiv.png` | textura 128×128 do rig do Tupã |
| `src/main/resources/assets/vohasarpro/textures/entity/curupira.png` | textura 128×128 do rig do Curupira |
| `src/main/resources/assets/vohasarpro/textures/entity/curupira_glow.png` | máscara emissiva das chamas e dos olhos do Curupira |

## Como verificar

1. `./gradlew test` — `ModelGeometryTest` reprova faces coplanares nos rigs e textura sem rig cadastrado, incluindo `arara`, `capivara`, `tupa_raiv`, `curupira` e `curupira_glow`; e, para a capivara, reprova pixel de olho dentro da pegada do focinho na face frontal da cabeça (`capybaraEyesClearTheMuzzle`).
2. No jogo: `/summon vohasarpro:capivara` e conferir escala (0,9 × 0,9), textura, focinho/orelhas e pose de descanso (`Pose.SITTING`).
3. No jogo: `/summon vohasarpro:arara` e conferir a arte da arara-azul (bico em gancho, face branca com olho lateral, barriga amarela, asas e cauda em camadas), o voo e o pouso em tronco.
4. No jogo: `/summon vohasarpro:tupa_raiv` e conferir armadura, chifres, presas, olhos, cauda, idle/walk e o ataque de dois braços.
5. No jogo: `/summon vohasarpro:curupira` e conferir pés com dedos para trás, músculos e chamas brilhando no escuro; caminhar e atacar para ver idle/walk e o golpe de um braço.
6. Verificar que o ovo de spawn usa o modelo vanilla.

## Pendências

Os rigs da capivara, do Tupã, do Curupira e da arara passaram no `ModelGeometryTest`, mas ainda não foram vistos em jogo (`runClient` pendente). Faltam `eat` e a reação à troca na capivara; o Tupã reusa idle/walk e tem ataque próprio em `TupaRaivAnimations`; o Curupira reusa idle/walk e o ataque da base, com a camada emissiva das chamas; a arara usa idle/fly/glide/perch.
