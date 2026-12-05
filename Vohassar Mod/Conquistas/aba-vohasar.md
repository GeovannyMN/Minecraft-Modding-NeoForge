---
tipo: mecanica
status: em-andamento
verificacao: automatizada
atualizado: 2026-12-05
---
# Aba Vohasar

## Regra

A aba é **um dado**, não código de tela: `conquistas/root` tem `display` e nenhum `parent`, então o jogo a desenha como aba, e toda conquista do mod pendura nela. Posição é calculada pelo jogo (`TreeNodePosition`); não existem `x`/`y` no JSON.

- Capacidade planejada: **10** (`AchievementTab.CAPACITY`). Chegar no limite exige aumentar o plano e a constante juntos.
- `AchievementTab.DECLARED` lista as conquistas da aba; o JSON faz a conquista existir, a lista a declara. Arquivo sem linha falha, linha sem arquivo falha.
- `AchievementTab.CODE_GRANTED` lista as concedidas por código (critério `minecraft:impossible`).
- Fundo da aba: `vohasarpro:textures/gui/advancements/backgrounds/vohasar.png`, ícone da raiz `vohasarpro:vohasarite`.

## Onde está no código

| Arquivo | Papel |
|---|---|
| `src/main/resources/data/vohasarpro/advancement/conquistas/root.json` | raiz da aba |
| `src/main/java/net/galak/vohasar/advancement/AchievementTab.java` | `ROOT`, `CAPACITY`, `DECLARED`, `CODE_GRANTED` |
| `src/main/java/net/galak/vohasar/gametest/AchievementTabGameTests.java` | recusa arquivo não declarado, declarado ausente e estouro de capacidade |

## Como verificar

1. `./gradlew runGameTestServer` — os três testes da aba em `AchievementTabGameTests`.
2. `./gradlew test` — `AchievementTabAssetsTest` valida ícone, fundo e traduções.
3. No jogo: abrir a tela de conquistas e conferir a aba com as duas conquistas penduradas na raiz.

## Pendências

8 espaços livres de capacidade ainda sem plano de quais conquistas ocuparão.
