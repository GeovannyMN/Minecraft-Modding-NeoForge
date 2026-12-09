---
tipo: mecanica
status: em-andamento
verificacao: automatizada
atualizado: 2026-12-09
---
# Capivara

## Regra

Animal passivo, o primeiro mob do mod.

| Atributo | Valor |
|---|---|
| Vida | 16 |
| Dano | 0 |
| Armadura / toughness | 0 / 0 |
| Alcance de seguimento | 16 |
| Velocidade | 0,250 (‰) |
| XP | 2 |
| Hitbox | 0,9 × 0,9 |
| Categoria | `CREATURE` |
| Cores do ovo | `0x6B4F35` / `0x2E2119` |

**Modelo:** rig quadrúpede compartilhado (`QuadrupedVohasarModel`), chão em y=24 (1 unidade = 1/16 de bloco; o renderer sobe -1,501). Corpo de 14×7×16 unidades (0,875 × 0,4375 × 1,0 bloco), cabeça de 10×7×8 com focinho de 6×3×3, orelhas de 2×1×2, pernas de 3×7×3 e cauda de 2×2×3. Contra a hitbox de 0,9 × 0,9: a **largura** (0,875) e a **altura** (topo da cabeça em y=10, 0,875 bloco; topo das orelhas em y=9,5, 0,906) cabem; a **profundidade** não — o corpo sozinho tem 1,0 bloco e o conjunto, do focinho (z=-14,5) à cauda (z=10,5), tem 25 unidades (1,5625 blocos), então o focinho passa 0,456 bloco à frente da caixa e a cauda 0,206 atrás. A vaca vanilla também tem modelo maior que a hitbox, mas aqui a sobra é de 0,66 bloco. A textura 64×64 em `textures/entity/capivara.png` foi repintada nos novos UVs, com focinho, orelhas e olhos próprios; o focinho é uma caixa na frente da cabeça (x -3..3, y 13..16) e os olhos de 2×2 px ficam acima dele, nas linhas v=33..34 da face frontal.

Comportamentos:

- **Rebanho:** com `FollowHerdLeaderGoal`, segue o adulto mais antigo do grupo (o de menor id) e para a 3 blocos dele; o líder não tem ninguém a seguir, então o grupo se junta em volta dele. O goal e o descanso dividem a prioridade 4, com o rebanho adicionado antes: andar vence sentar enquanto o grupo está separado, e a tentação com comida (prioridade 4, adicionada antes dos dois) continua vencendo.
- **Descanso:** com `RestWhenAloneGoal`, senta quando nenhum jogador está a até 8 blocos; levanta ao levar dano.
- **Reprodução:** `sweet_potato` e `cassava` são comida; filhote é sempre capivara.
- **Escambo:** oferecer `raw_vohasarite` consome o item e devolve `vohasarite` em **30%** das vezes, com recarga de 2400 ticks (2 min) e sons de aldeão.
- **Spawn:** ovo de spawn próprio e spawn natural em biomas de rio (`#minecraft:is_river`, weight 10, grupo 3–5) por biome modifier; regras de spawn de animal na superfície (`ON_GROUND`, `checkAnimalSpawnRules`).

## Onde está no código

| Arquivo | Papel |
|---|---|
| `src/main/java/net/galak/vohasar/entity/custom/CapivaraMob.java` | `SPEC`, rebanho, descanso, reprodução, escambo |
| `src/main/java/net/galak/vohasar/entity/ai/FollowHerdLeaderGoal.java` | goal de rebanho |
| `src/main/java/net/galak/vohasar/entity/ai/RestWhenAloneGoal.java` | goal de descanso |
| `src/main/java/net/galak/vohasar/entity/ModEntities.java` | registro, atributos, spawn placement |
| `src/main/java/net/galak/vohasar/datagen/ModDatapackProvider.java` | biome modifier `spawn_capivara` |
| `src/main/java/net/galak/vohasar/client/render/CapivaraRenderer.java`, `client/model/QuadrupedVohasarModel.java` | render e geometria |
| `src/main/resources/assets/vohasarpro/textures/entity/capivara.png` | textura 64×64 do rig |
| `src/main/java/net/galak/vohasar/datagen/ModEntityLootTableProvider.java` | loot table |

## Como verificar

1. `./gradlew runGameTestServer` — `EntityGameTests` cobre registro, atributos, escambo e rebanho: `capybara_follows_the_herd_leader` spawna duas capivaras a 8 blocos e pergunta ao goal — a mais velha não segue ninguém, a mais nova a 8 blocos quer seguir e, colada na líder, larga a ideia. O andar em si ficou fora do teste: caminhar no nível de teste depende de chão e caminho que ele nem sempre dá.
2. No jogo: `/summon vohasarpro:capivara` duas vezes, afastar uma da outra e ver a mais nova andar até a mais velha; afastar-se do grupo e ver sentar; alimentar com raiz para reproduzir; oferecer minério bruto várias vezes para medir os 30%.
3. Visual do modelo (manual, pendente): `./gradlew runClient`, `/summon vohasarpro:capivara` e conferir corpo, focinho, orelhas, olhos, pose `sit` e filhote.
4. `./gradlew test` — `ModelGeometryTest.capybaraEyesClearTheMuzzle` lê os pixels de `textures/entity/capivara.png` e reprova marca de olho dentro da pegada do focinho na face frontal da cabeça. O teste não usa números fixos: tira a pegada da caixa do focinho do rig, então acompanha mudança de geometria. Com a textura antiga (2026-12-09) ele falha apontando `u=10 v=35` e `u=15 v=35`, que é a linha de baixo dos olhos sumindo atrás do focinho.
5. Para conferir à mão: abrir a textura (64×64) e ver os olhos na face frontal da cabeça (u=8..17, v=32..38), nas linhas v=33..34, acima do focinho, que cobre v=35..37 em u=10..15.

## Pendências

- Escambo: `capybara_barter_roll_is_within_range` fixa 1000 rolagens semeadas em 270–330, mas o caminho real (consumo da oferta, cooldown, sons) não tem teste.
- Modelo novo (2026-12-09): `./gradlew test` passa — `ModelGeometryTest` cobre as costuras do rig e a cobertura da textura —, mas rig e textura ainda não foram vistos em jogo; `runClient` pendente.
- Geometria × hitbox (2026-12-09, conferida no código e na textura, não no jogo): largura e altura cabem na caixa de 0,9 × 0,9, mas o modelo tem 1,5625 blocos de comprimento. Decidir entre hitbox 0,9 × 1,4 (a do boi) ou encurtar o rig para 0,9 de profundidade — encurtar muda o atlas do corpo (as faces de cima e de baixo passam de 14×16) e obriga a repintar a textura.
- Olhos (2026-12-09): estavam em v=34..35, com a linha de baixo dentro da caixa do focinho; subiram para v=33..34 e `ModelGeometryTest.capybaraEyesClearTheMuzzle` passou a barrar a volta do defeito. Falta conferir em jogo se o olho ainda lê bem colado no focinho.
- Orelhas (2026-12-09, medida no rig): a caixa tem 1 unidade de altura e o pivô fica no topo da cabeça, então só 0,5 unidade (0,031 bloco) aparece acima dela; o resto fica dentro da cabeça para a face de baixo não brigar com a de cima. Ficam também a 2 unidades da face frontal (z=-10), perto dos olhos. Se em jogo lerem como calombo, subir o pivô 0,5 unidade (orelha inteira fora) ou mudar a caixa para 2 unidades de altura — as duas coisas mexem nos UVs.
