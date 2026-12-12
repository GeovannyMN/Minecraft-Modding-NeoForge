# Otimização de modelos — resultado (11/12/2026)

Tentativa de padronizar todas as entidades em textura 64×64: **descartada** depois de medir a área de UV de cada rig.

## Por que não

Uma caixa `w × h × d` ocupa `2(w+d) × (h+d)` texels no sheet. Dividir `texOffs` por 2 só move a caixa; não encolhe a região que ela amostra. Com `LayerDefinition` em 64 e a textura mantida em 128, cada face passa a amostrar o dobro da área (começo no mesmo pixel, tamanho dobrado), invadindo arte vizinha. Se a textura também cai para 64, a arte fica com metade da resolução necessária.

Área exigida (caixas únicas):

| Rig | Área | Cabe em 4096? |
|---|---|---|
| arara | 3826 | sim |
| tupa_raiv | 3224 | sim |
| mapinguari | 4672 | não |
| curupira | 5138 | não |

O `mapinguari.png` ainda pinta os olhos em `u=64..71`, fora de um sheet 64.

## O que ficou

- `AraraModel` voltou a `LayerDefinition.create(mesh, 128, 128)` e aos `texOffs` originais; a arara tinha sido convertida e revertida no mesmo dia.
- Curupira, Mapinguari e Tupã-Raiv continuam 128×128, como já estavam.
- Capivara, mico (reusa o quadrúpede) e boto continuam 64×64.
- A regra e a justificativa vivem na vault: `Vohassar Mod/Client/texturas-dos-rigs.md`.
- O `ModelGeometryTest` ganhou `uvRegionsFitTheSheet`, que reprova UV fora do sheet e regiões sobrepostas — o teste que faltava para pegar a conversão quebrada.

## Regra para rig novo

Desenhe em 64×64 **somente** se a soma de `2(w+d) × (h+d)` de todas as caixas únicas couber em 4096 e nenhuma região se sobrepuser. Caso contrário, 128×128 desde o início. Rodar `./gradlew test` antes de declarar pronto.
