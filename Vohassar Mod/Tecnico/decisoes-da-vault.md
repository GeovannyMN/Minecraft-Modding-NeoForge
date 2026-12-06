---
tipo: decisao
status: pronto
atualizado: 2026-12-05
---
# Decisões da vault

## Decisão

1. **A vault é a fonte da verdade.** Design, planos, escopo e mapa de implementação vivem em `Vohassar Mod/`; `docs/` só aponta para ela.
2. **Estado é propriedade, não pasta.** Área define a pasta; `status` no frontmatter define o estado. Nenhuma nota muda de lugar.
3. **Item ≠ equipamento.** Item se usa na mão (Blink Wand, Chisel, comidas); equipamento se veste no player (armadura) ou no mob (sela, armadura de cavalo/lobo). Por isso `Itens/` e `Equipamento/` são áreas separadas.
4. **Nota central + notas curtas.** Uma nota por sistema (`00-<area>.md`) e uma nota por afirmação verificável no jogo.
5. **Plano em execução guarda progresso em checklist** na própria nota; o painel não repete estado.
6. **`pronto` e `descartado` só o dono do projeto define.** Agente vai até `em-andamento`.

## Por quê

Links estáveis (nota não se move), leitura barata para agentes (cada nota responde uma pergunta), zero sincronização manual de painel e nenhuma duplicação entre `AGENTS.md` (regras) e `00-inicio` (estado derivado).

## Alternativas rejeitadas

- Pastas por estado (tipo Kanban): mover nota quebra links e mistura assuntos.
- Um `docs/` paralelo à vault: duas fontes de verdade divergem.
- Painel com prosa de estado escrita à mão: vira tarefa obrigatória e desatualiza.
- Pasta `Arquivo/`: git já guarda o histórico; o que não se faz vira nota com `status: descartado`.
- Tags: pasta + links bastam neste tamanho de projeto.

## Consequências

- O painel mostra tudo que está em `em-andamento` até o dono revisar e promover para `pronto`.
- Nota substituída é reescrita no lugar; o texto anterior fica só no git.
