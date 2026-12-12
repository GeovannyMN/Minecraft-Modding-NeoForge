---
tipo: decisao
status: em-andamento
atualizado: 2026-12-11
---

# Textura 64×64 ou 128×128 nos rigs

## Decisão

Texturas 64×64 ficam reservadas a rigs cujas caixas cabem no sheet. Capivara, mico-leão-dourado e boto continuam 64×64; arara, curupira, mapinguari e Tupã-Raiv ficam 128×128. Uma entidade nova só nasce 64×64 se o layout inteiro couber em 4096 texels **sem sobrepor regiões**; caso contrário nasce 128×128.

## Por quê

No `LayerDefinition`, `texOffs` só posiciona a caixa. O tamanho da região que a caixa amostra vem das dimensões dela: uma caixa `w × h × d` ocupa `2(w+d)` por `h+d` texels, com 1 texel por unidade de modelo. Dividir `texOffs` por 2 move o início para o mesmo pixel de antes quando o `LayerDefinition` também cai para 64, mas **não encolhe a região** — cada face passa a amostrar o dobro da área, invadindo a arte vizinha.

Medição dos rigs atuais (11 de dezembro de 2026, caixas únicas, regiões espelhadas contadas uma vez):

| Rig | Caixas únicas | Área UV exigida | Cabe em 4096? |
|---|---|---|---|
| arara | 29 | 3826 | sim |
| tupa_raiv | 17 | 3224 | sim |
| boto | 13 | 2274 | sim |
| mapinguari | 28 | 7878 | **não** |
| curupira | 54 | 5138 | **não** |

Além da área, o `mapinguari_glow.png` também usa o layout de 128×128. O `curupira` tem 54 caixas e metade delas não teria lugar.

## Alternativas rejeitadas

- **Dividir todo `texOffs` por 2 e declarar 64×64.** Foi tentado na arara em 2026-12-11 e revertido no mesmo dia: com a textura mantida em 128, cada box amostra `2(w+d) × (h+d)` multiplicado por `W/64`, o dobro do original. Resultado: faces esticadas e UV sobreposta. `ModelGeometryTest` passou porque não olhava UV.
- **Repack 1:1 em 64×64 onde couber.** Funciona para arara e Tupã-Raiv, mas não resolve curupira e mapinguari, e troca todos os `texOffs` por posições de bin packing — mais risco de arte para ganhar pouco espaço.
- **PNG 64×64 com `LayerDefinition` em 128×128 e `texOffs` intactos.** Preserva o layout e funciona em todos, mas entrega metade da densidade de texel: a arte fica borrada. Preferimos manter a resolução nos rigs detalhados.

## Consequências

- As texturas detalhadas (`arara.png`, `curupira.png`, `curupira_glow.png`, `mapinguari.png`, `mapinguari_glow.png`, `tupa_raiv.png`) ficam 128×128, com `LayerDefinition.create(mesh, 128, 128)` e `texOffs` na faixa `0..127`.
- `ModelGeometryTest.uvRegionsFitTheSheet` passa a reprovar região que sai do sheet ou que sobrepõe outra região diferente, então uma divisão de `texOffs` sem redesenho não passa mais despercebida. A partir de hoje esse teste é o portão da regra.
- Rig novo com muitas caixas deve ser desenhado em 128×128 desde o começo; 64×64 continua sendo o padrão dos rigs simples.
