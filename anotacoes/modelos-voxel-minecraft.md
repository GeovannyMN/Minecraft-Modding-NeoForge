# Plano — Gerador de modelos voxel para entidades Minecraft Java 1.21.1 (foco Blockbench)

Documento portátil: copie este arquivo para o outro dispositivo e abra com o OpenCode lá para continuar a implementação.

## 1. Contexto e decisões fixadas pelo usuário

- **Edição/versão:** Minecraft **Java Edition 1.21.1** → `pack_format: 48` (confirmado na wiki de Pack format: "48 — 1.21 – 1.21.1").
- **Destino:** **entidades** (mobs passivos ou agressivos).
- **Saída primária:** `.bbmodel` — projeto editável no **Blockbench**.
- **Saída secundária:** `.json` puro (modelo Java, legível e reimportável pelo Blockbench).
- **Não gerar** OBJ/FBX; não usar Blender.
- **Primeiro caso de teste:** um **celular** — laterais e fundo em preto fosco, tela na parte de cima em azul acinzelado, cores chapadas (uma cor só para toda a parte preta, uma cor só para toda a parte azul), **mínimo possível de polígonos**.
- **Ambiente atual:** Windows, Node.js v26.13.0 disponível. Este plano **não foi implementado nesta máquina**; a implementação deve continuar no outro dispositivo.

## 2. Descobertas técnicas importantes (já verificadas)

1. **Entidades em Java não trocam de modelo apenas com resource pack.** Confirmado na wiki (`Model` → "no entities ... can have their model changed in Java Edition with resource packs alone"). É necessário um **mod (Forge/Fabric)** para registrar o modelo da entidade. Resource pack serve para texturas/inspeção/ferramentas; a integração real ao jogo via mod é etapa separada, fora deste plano.
2. **Formato Blockbench para entidades Java:** o código do Blockbench (`js/formats/java/modded_entity.ts`, repositório `JannisX11/blockbench`) define o formato **`modded_entity`** ("Modded Entity", Java). Ele exporta **código Java** (não JSON puro) para colar no mod. por isso a saída primária é o projeto `.bbmodel` editável, e o `.json` é saída legível/Secundária.
3. **Estrutura do `.bbmodel`** (de `js/formats/bbmodel.js`):
   - `meta.format_version: "5.0"` (constante `FORMATV = '5.0'`)
   - `meta.model_format: "modded_entity"` (ou `java_block`)
   - `meta.box_uv: false`
   - `name`, `textures` (array com `name`/`path`), `outliner` (árvore de grupos/cubos), `elements`, `groups`.
4. **Campos reconhecidos pelo Blockbench em modelos Java** (wiki `Model`): `name` (em elementos) e `texture_size` (array [w,h] na raiz).
5. **Modelos Java ficam em** `assets/<namespace>/models/...` e texturas em `assets/<namespace>/textures/...`, com `pack.mcmeta` obrigatório na raiz (wiki `Resource pack`).
6. Já existe neste projeto um **codificador/decodificador PNG em Node puro (sem dependências)** em `cobra/png.js` — reutilizável para gerar a textura. (No outro dispositivo, recrie esse módulo se não o tiver; ele contém `decodePng(buf)` e `encodePng(w, h, getPixel)` com CRC32 via `zlib`.)

## 3. Estrutura de pastas planejada

```
minecraft-models/
├── spec/
│   └── celular.json                 # descrição declarativa do modelo
├── src/
│   ├── bbmodel.js                   # gerador do .bbmodel
│   ├── java-model.js                # gerador do .json (formato Java)
│   ├── texture.js                   # gerador da textura PNG 16x16
│   ├── optimize.js                  # fusão gulosa / remoção de faces internas
│   └── png.js                       # reaproveitado de cobra/png.js
├── out/
│   ├── celular.bbmodel
│   ├── celular.json
│   ├── celular.png                  # textura 16x16
│   └── resourcepack/
│       ├── pack.mcmeta              # pack_format 48
│       └── assets/<namespace>/models/entity/celular.json
└── validar.js                       # checagem de integridade
```

## 4. Formato da especificação (`spec/celular.json`)

```jsonc
{
  "nome": "celular",
  "texture_size": [16, 16],
  "cores": {
    "preto": "#15161A",
    "azul":  "#6E8CA8"
  },
  "caixas": [
    { "nome": "carcassa", "from": [4,0,6],  "to": [12,12,10], "cor": "preto" },
    { "nome": "tela",     "from": [5,3,10], "to": [11,11,10], "cor": "azul" }
  ]
}
```

- Coordenadas em pixels de textura (0–16). Celular = caixa fina 8×12×4; a tela cobre a face frontal.
- `cores`: mapa nome→hex; cada caixa referencia uma cor. Sem gradientes e sem variação por face.
- `nome`: vira nome do grupo/elemento no Blockbench.

## 5. Otimização (mínimo de polígonos) — `src/optimize.js`

1. Remover faces internas: para caixas que se tocam, marcar faces coincidentes como ocultas (`faces` vazias no JSON / face omitida no `.bbmodel`).
2. Fusão gulosa: agrupar caixas da mesma cor que formam um retângulo contínuo em um único cuboide. No celular, o resultado é **2 caixas** (carcassa + tela) — já é o mínimo prático para um aparelho com tela planar.
3. Imprimir relatório: `caixas antes: N, depois: M, triângulos economizados: K`.

Resultado esperado para o celular: 12 faces = 24 triângulos; removendo a face oculta da tela → 11 faces = 22 triângulos.

## 6. Textura — `src/texture.js`

- Reusa `src/png.js` (codificador PNG RGBA puro).
- Atlas 16×16 com um **retângulo de cor sólida por cor** (`preto`, `azul`), em faixas horizontais, sem anti-aliasing.
- Faces apontam para o retângulo da sua cor via UV.
- Fundo do atlas: transparente (alpha 0).
- Saída: `out/celular.png`.

## 7. `.bbmodel` (saída primária) — `src/bbmodel.js`

```jsonc
{
  "meta": {
    "format_version": "5.0",
    "model_format": "modded_entity",
    "box_uv": false
  },
  "name": "celular",
  "textures": [ { "name": "celular.png", "path": "celular.png" } ],
  "outliner": [
    { "name": "carcassa", "uuid": "...", "type": "group",
      "children": [ { "name": "carcassa", "uuid": "...", "type": "cube",
        "from": [4,0,6], "to": [12,12,10], "uv": [0,0], "color": [21,22,26,255] } ] },
    { "name": "tela", "uuid": "...", "type": "group",
      "children": [ { "name": "tela", "uuid": "...", "type": "cube",
        "from": [5,3,10], "to": [11,11,10], "uv": [8,0], "color": [110,140,168,255],
        "faces": { "north": { "...": "..." } } } ] }
  ],
  "elements": [ /* cópia dos cubos */ ],
  "groups":   [ /* cópia dos grupos */ ]
}
```

- Usar UUIDs reais (`crypto.randomUUID()` do Node).
- Abrir no Blockbench: **File → Open → celular.bbmodel**. Editar livremente e salvar/exportar.
- Se o Blockbench reclamar do formato, alternar `model_format` para `java_block` como fallback (mais simples, mas é formato de bloco/item, não de entidade).

## 8. `.json` (saída secundária) — `src/java-model.js`

```jsonc
{
  "texture_size": [16,16],
  "textures": { "0": "minecraft:entity/celular" },
  "elements": [
    { "name": "carcassa", "from": [4,0,6], "to": [12,12,10],
      "faces": { "north": {"uv":[0,0,4,12],"texture":"#0"}, "...": "..." } }
  ]
}
```

- Caminho no resource pack: `assets/<namespace>/models/entity/celular.json`.

## 9. Resource pack mínimo — `out/resourcepack/`

- `pack.mcmeta` com `"pack_format": 48`.
- `assets/<namespace>/models/entity/celular.json`
- `assets/<namespace>/textures/entity/celular.png`
- Aviso no README: para entidades reais no jogo, o pack sozinho **não** troca o modelo — precisa de mod; o pack serve para inspeção/ferramentas e fluxo de edição.

## 10. Validação — `validar.js`

- Lê `out/celular.bbmodel` e `out/celular.json`.
- Verifica: `from/to` dentro de 0–16; UVs dentro da textura; número de caixas = relatório de otimização; cores chapadas (sem alpha parcial); `pack.mcmeta` = 48; textura com 2 cores + transparência.
- Saída esperada: `OK: 2 caixas, 0 transparências parciais, pack_format 48`.

## 11. Etapas de implementação (no outro dispositivo)

1. Recriar/copiar o módulo PNG (`decodePng` + `encodePng`) em `src/png.js`.
2. Escrever `optimize.js` + `spec/celular.json`.
3. Escrever `texture.js`, gerar `celular.png`.
4. Escrever `java-model.js`, gerar `celular.json`.
5. Escrever `bbmodel.js`, gerar `celular.bbmodel`.
6. Escrever `validar.js` e rodar.
7. Abrir `celular.bbmodel` no Blockbench, confirmar edição; ajustar o que estiver estranho.

## 12. Perguntas em aberto

1. **Namespace** do resource pack (sugestão: `meus_mobs`).
2. Confirmar `model_format: "modded_entity"` no `.bbmodel` (tecnicamente correto para entidades Java) vs `java_block` (fallback mais simples).
3. Confirmar o hex do azul acinzelado (`#6E8CA8` sugerido) e do preto (`#15161A` sugerido).

## 13. Como continuar no outro dispositivo

Abra o OpenCode no outro aparelho, nesta pasta de projeto, e diga algo como:

> "Continue o plano em `.opencode/plan/modelos-voxel-minecraft.md`. Implemente o gerador de modelos voxel começando pelo celular, conforme as decisões lá registradas."

O OpenCode vai ler este arquivo e seguir as etapas da seção 11. Se o outro dispositivo estiver em Plan mode, peça para trocar de agente/sair do Plan mode antes de implementar.
