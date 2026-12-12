---
tipo: mecanica
status: em-andamento
verificacao: manual
atualizado: 2026-12-11
---
# Modelo e animações

## Regra

A capivara usa `QuadrupedVohasarModel` (rig quadrúpede compartilhado, que o mico reusa) e `CapivaraRenderer`. O rig foi refeito em 2026-12-09: corpo de 14×7×16 unidades, chão em y=24, topo da cabeça em y=10 (0,875 bloco) e topo das orelhas em y=9,5 (0,906), então largura e altura cabem na hitbox de 0,9 × 0,9. A profundidade não cabe: o modelo vai do focinho em z=-14,5 à cauda em z=10,5, 1,5625 blocos contra 0,9 da caixa (a decisão está em [[Mobs/capivara]]). A textura 64×64 foi repintada nos novos UVs, com focinho, orelhas e olhos; os olhos de 2×2 px ficam em v=33..34 da face frontal da cabeça, acima do focinho, que cobre v=35..37 em u=10..15.

Os dois hostis usam a base humanoide: desde 2026-12-09 cada um tem geometria própria — o Tupã-Raiv em `TupaRaivModel` (armadura, chifres, presas, garras, pés e cauda) e o Curupira em `CurupiraModel` (pés virados para trás, tronco musculoso e cabelo de chamas). Os nomes de parte continuam os da base, então `HumanoidAnimations` fornece idle/walk aos dois. O ataque do Tupã é próprio (`TupaRaivAnimations`): levanta os dois braços e desce; o Curupira mantém o ataque de um braço da base. As texturas dos dois são 128×128. O Curupira ainda tem uma camada emissiva: `CurupiraFlameLayer` redesenha o rig com `curupira_glow.png` (só chamas e olhos opacos) em `RenderType.eyes`, então o fogo brilha no escuro sem clarear o corpo.

A arara tem rig próprio (`AraraModel`, 128×128) repintado em 2026-12-10 como arara-azul: corpo azul-cobalto com peito e barriga num amarelo único e chapado, coroa, face branca com o olho 2×2 no extremo frontal da bochecha (íris amarela do lado do bico), bico escuro em gancho, cauda longa de três penas e asas em três camadas, pintadas com só dois azuis constantes — coberturas/médias em azul claro e primárias em azul profundo, com a troca num degrau rígido e espelhado entre as duas asas. A cabeça é filha do `body` e o bico filho da cabeça; as pernas têm dois dedos à frente e dois atrás. O rig mede 21,5 unidades (pés em y=24, coroa em y=2,5) e `AraraRenderer` escala por `0,7 × 16 / 21,5` para a ave desenhada caber na hitbox de 0,7 bloco; `AraraAnimations` fornece idle/fly/glide/perch.

O boto foi refeito em 2026-12-11 e agora segue a silhueta do golfinho vanilla: `BotoModel` (64×64) com três caixas de corpo que afunilam do peito ao pedúnculo, melon com testa em degrau, rostro longo, dorsal e peitorais montadas em dois degraus (part rotacionado reprova no `ModelGeometryTest`) e cauda horizontal de 12 unidades. Cabeça, nadadeiras, dorsal e cauda penduram no `body`, então o pitch do corpo carrega o animal inteiro; o corpo ocupa y = 17..24 no espaço do modelo (os 0,5 bloco da hitbox) e a dorsal chega a y = 12,5, sem escala no renderer. `BotoAnimations` fornece `swim`/`surface`/`jump`. A textura 64×64 é gerada por `tools/gen-boto-texture.mjs` com **5 cores chapadas** (`#E8A1AD`, `#D07E8E`, `#B05E70`, `#F7DDE0`, `#3A202A`): dorso e nadadeiras escuros, flanco em bandas duras, barriga creme, olho 2×2 e espiráculo. O `ModelGeometryTest` fixa as 5 cores e valida o layout de UV.

O Mapinguari foi redesenhado em 2026-12-11 como o tanque do ramo hostil: `MapinguariModel` (128×128) com tronco largo de 16×11×10, peito de 18×10×11, corcova de juba até y=-8, ombreiras de juba, cabeça baixa com testa óssea e olhos âmbar, focinho longo, mandíbula solta com presas, boca na barriga, braços de knuckle-walker que chegam perto do chão (punho de 8×4×9 e três garras), pernas curtas com pés largos e cauda com tufo. São **39 caixas** (28 contando os pares espelhados uma vez) e **10 208 texels**. O chão fica em y=24 e o topo da corcova em y=-8, então o rig mede os 2,0 blocos da hitbox e `MapinguariRenderer` não escala nada; sombra 0,9. Os nomes de parte são os do rig humanoide, então idle, walk e o ataque de um braço vêm de `HumanoidAnimations` — a fase começou com um golpe de dois braços próprio e ele saiu na revisão, por ser cópia lenta do Tupã-Raiv. Os olhos têm camada emissiva própria (`MapinguariEyesLayer` com `mapinguari_glow.png`, `RenderType.eyes`), como o fogo do Curupira, e a textura é gerada por `tools/gen-mapinguari-texture.mjs`, que imprime os `texOffs` e desenha a prévia isométrica opcional.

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
| `src/main/java/net/galak/vohasar/client/model/BotoModel.java` | geometria do boto no formato golfinho (corpo afunilando, melon, rostro, dorsal, peitorais e cauda) |
| `src/main/java/net/galak/vohasar/client/model/BotoAnimations.java` | `swim`/`surface`/`jump` do boto |
| `src/main/java/net/galak/vohasar/client/model/MapinguariModel.java` | geometria do Mapinguari: corcova, juba, testa óssea, mandíbula, garras, pés largos e boca na barriga |
| `src/main/java/net/galak/vohasar/client/render/CapivaraRenderer.java` | renderer e animações `idle`/`walk`/`sit` |
| `src/main/java/net/galak/vohasar/client/render/AraraRenderer.java` | renderer e escala da arara para a hitbox de 0,7 bloco |
| `src/main/java/net/galak/vohasar/client/render/BotoRenderer.java` | renderer do boto (sombra 0,4, sem escala) |
| `src/main/java/net/galak/vohasar/client/render/MapinguariRenderer.java` | renderer do Mapinguari (sombra 0,9, sem escala) |
| `src/main/java/net/galak/vohasar/client/render/HumanoidVohasarRenderer.java` | base dos renderers humanoides |
| `src/main/java/net/galak/vohasar/client/render/CurupiraFlameLayer.java` | camada emissiva do fogo do Curupira (`RenderType.eyes`) |
| `src/main/java/net/galak/vohasar/client/render/MapinguariEyesLayer.java` | camada emissiva dos olhos do Mapinguari (`RenderType.eyes`) |
| `src/main/java/net/galak/vohasar/VohasarClient.java` | registro das camadas e dos renderers |
| `src/main/resources/assets/vohasarpro/textures/entity/capivara.png` | textura 64×64 da capivara |
| `src/main/resources/assets/vohasarpro/textures/entity/arara.png` | textura 128×128 da arara-azul (amarelo chapado e asas de dois azuis) |
| `src/main/resources/assets/vohasarpro/textures/entity/tupa_raiv.png` | textura 128×128 do rig do Tupã |
| `src/main/resources/assets/vohasarpro/textures/entity/curupira.png` | textura 128×128 do rig do Curupira |
| `src/main/resources/assets/vohasarpro/textures/entity/curupira_glow.png` | máscara emissiva das chamas e dos olhos do Curupira |
| `src/main/resources/assets/vohasarpro/textures/entity/boto.png` | textura 64×64 do boto rosa, 5 cores chapadas (dorso/nadadeiras escuros, barriga creme, bandas duras) |
| `src/main/resources/assets/vohasarpro/textures/entity/mapinguari.png` | textura 128×128 do Mapinguari (39 caixas, 10 208 texels) |
| `src/main/resources/assets/vohasarpro/textures/entity/mapinguari_glow.png` | máscara emissiva dos olhos do Mapinguari |

## Como verificar

1. `./gradlew test` — `ModelGeometryTest` reprova faces coplanares nos rigs, textura sem rig cadastrado e layout de UV inválido (região fora do sheet ou sobreposta), incluindo `arara`, `boto`, `capivara`, `curupira`, `curupira_glow`, `mapinguari`, `mapinguari_glow` e `tupa_raiv`; e, para a capivara, reprova pixel de olho dentro da pegada do focinho na face frontal da cabeça (`capybaraEyesClearTheMuzzle`). Para o boto, `botoTextureUsesFiveFlatColours` reprova textura que saia das 5 cores chapadas.
2. No jogo: `/summon vohasarpro:capivara` e conferir escala (0,9 × 0,9), textura, focinho/orelhas e pose de descanso (`Pose.SITTING`).
3. No jogo: `/summon vohasarpro:arara` e conferir a arte da arara-azul (bico em gancho, face branca com o olho no extremo frontal da bochecha, peito/barriga num amarelo só, asas de dois azuis chapados com o degrau rígido e espelhado, cauda em camadas), o voo e o pouso em tronco.
4. No jogo: `/summon vohasarpro:tupa_raiv` e conferir armadura, chifres, presas, olhos, cauda, idle/walk e o ataque de dois braços.
5. No jogo: `/summon vohasarpro:curupira` e conferir pés com dedos para trás, músculos e chamas brilhando no escuro; caminhar e atacar para ver idle/walk e o golpe de um braço.
6. No jogo: `/summon vohasarpro:boto` num rio e conferir a silhueta de golfinho (melon, rostro longo, dorsal e peitorais em degrau, cauda horizontal), as 5 cores chapadas (dorso e nadadeiras escuros, barriga creme) e `swim`/`surface`/`jump`; `node tools/gen-boto-texture.mjs` regenera a textura e imprime os `texOffs` do rig.
7. No jogo: `/summon vohasarpro:mapinguari` e conferir a corcova, a juba, a testa óssea, a mandíbula solta, as presas, as garras, os pés largos, a boca na barriga, a cauda, os olhos brilhando no escuro e se a altura do rig bate os 2,0 blocos da hitbox; os punhos passam ~0,2 bloco além da largura de 1,6 e focinho/cauda passam da profundidade, como no rig anterior. `node tools/gen-mapinguari-texture.mjs` regenera as duas texturas e imprime os `texOffs` do rig.
8. Verificar que o ovo de spawn usa o modelo vanilla.

## Pendências

Os rigs da capivara, do Tupã, do Curupira, da arara, do boto e do Mapinguari passaram no `ModelGeometryTest`, mas ainda não foram vistos em jogo (`runClient` pendente). Faltam `eat` e a reação à troca na capivara; o Tupã reusa idle/walk e tem ataque próprio em `TupaRaivAnimations`; o Curupira reusa idle/walk e o ataque da base, com a camada emissiva das chamas; a arara usa idle/fly/glide/perch e o boto `swim`/`surface`/`jump`.
