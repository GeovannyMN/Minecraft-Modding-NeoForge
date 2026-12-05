# AGENTS.md — Vohasar

Mod NeoForge 1.21.1 (`mod_id = vohasarpro`), código em `src/main/java/net/galak/vohasar/`.

## Onde está a verdade

- **Conhecimento do projeto:** a vault Obsidian em `Vohassar Mod/`. É a fonte da verdade de design, planos, escopo, estado e mapa de implementação.
- **Código:** `src/main/java/` e `src/main/resources/`. `src/generated/resources/` é saída de datagen — nunca editar à mão.
- `docs/` contém apenas um README apontando para a vault. Não criar documentação nova ali.

## Ordem de leitura

1. `Vohassar Mod/00-inicio.md` — painel derivado (o que está em execução, o que está aberto).
2. `Vohassar Mod/<Area>/00-<area>.md` — nota central da área.
3. A mecânica ou o plano que a central linka.

O painel não tem prosa de estado. O **próximo passo** é o primeiro item não marcado da etapa atual do plano com `status: em-andamento`.

## Frontmatter obrigatório

Toda nota da vault, exceto `00-inicio.md`, começa com:

```yaml
---
tipo: sistema | mecanica | plano | referencia | decisao
status: escopo | plano | em-andamento | pronto | descartado
verificacao: automatizada | manual | nenhuma   # obrigatório em sistema e mecanica
atualizado: AAAA-MM-DD
etapa-atual: "..."                              # só em plano
pendencias: []                                  # opcional, só quando há bloqueio
---
```

- `sistema` = nota central `00-<area>.md`; `mecanica` = uma afirmação verificável no jogo; `plano` = design de algo não implementado ou em execução; `referencia` = procedimento operacional; `decisao` = escolha com justificativa.
- **Sem** `area` (a pasta já diz) e **sem** tags. Navegação é pasta + `[[links]]`.
- Pastas e arquivos em kebab-case ASCII (`plano-unificado.md`); o H1 dentro do arquivo usa acentuação normal.
- Estado é propriedade, nunca pasta: uma nota não muda de lugar, para não quebrar links.
- `atualizado` muda em toda edição de conteúdo.

## Quem muda o status

- Agente pode: criar nota `escopo`, promover `escopo → plano → em-andamento`, marcar checkboxes, atualizar `etapa-atual` e `pendencias`.
- **Só o dono do projeto** promove para `pronto` ou `descartado`. Se os 6 itens abaixo estiverem cumpridos, o agente pede a promoção em vez de fazê-la.

## Definição de pronto (6 itens)

1. Registrado no código e aparecendo no jogo.
2. Datagen rodado (`./gradlew runData`), `src/generated` coerente, sem edição manual de gerado.
3. Verificação registrada: gametest/teste de regressão **ou** teste manual descrito na nota com data.
4. Traduções `en_us` e `pt_br` quando houver texto visível.
5. Nota da vault com `## Onde está no código` e `## Como verificar` atualizados.
6. Se for conteúdo de survival: fonte, receita ou tag definida (nada preso ao criativo).

Faltando qualquer item, o status continua `em-andamento`.

## Templates

| Tipo | Seções |
|---|---|
| `mecanica` | `## Regra`, `## Onde está no código`, `## Como verificar`, `## Pendências` (só quando existir) |
| `sistema` | `## O que é`, `## Mecânicas` (tabela link/status/resumo), `## Estado`, `## Decisões` (links), `## Onde está no código` |
| `plano` | `## Objetivo`, `## Fora de escopo`, `## Etapas` (checklist), `## Riscos`, `## Mecânicas envolvidas` |
| `referencia` | `## Para que serve`, `## Passo a passo`, `## Arquivos e testes` |
| `decisao` | `## Decisão`, `## Por quê`, `## Alternativas rejeitadas`, `## Consequências` |

`## Como verificar` nunca fica vazio: sem verificação não existe `pronto`.

## Regras de escrita

- Caminhos de código em `crase` (ex.: `src/main/java/net/galak/vohasar/item/ModItems.java`), nunca copiados como bloco de código.
- Números de balanceamento vêm do código; se divergirem, o código vence e a nota é corrigida.
- Não editar `src/generated/resources/**` nem as conquistas de receita geradas pelo `RecipeProvider`.
- Não renomear arquivo de conquista: o caminho é o id e o progresso do jogador é guardado por id.
- Antes de declarar uma tarefa concluída, rodar `bun tools/vault-check.mjs` (ou `node tools/vault-check.mjs`).
