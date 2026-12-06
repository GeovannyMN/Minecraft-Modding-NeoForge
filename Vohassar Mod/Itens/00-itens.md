---
tipo: sistema
status: em-andamento
verificacao: automatizada
atualizado: 2026-12-05
---
# Itens

## O que é

Tudo que o jogador usa **na mão**: o metal vohasarite e seus derivados, as ferramentas do tier, a Blink Wand e o Chisel. Equipamento que se veste fica em [[Equipamento/00-equipamento|Equipamento]].

## Mecânicas

| Nota | Status | Resumo |
|---|---|---|
| [[Itens/vohasarite-e-derivados\|vohasarite-e-derivados]] | em-andamento | lingote, bruto, carvão e cinzas; minério nas três dimensões |
| [[Itens/ferramentas\|ferramentas]] | em-andamento | picareta, machado, pá, espada e enxada do tier vohassaryte |
| [[Itens/blink-wand\|blink-wand]] | em-andamento | dash de 25 blocos, 3 cargas, imunidade a queda |
| [[Itens/chisel\|chisel]] | em-andamento | converte 5 blocos, custa 1 de durabilidade por uso |

## Estado

Duas abas criativas próprias ("Vohasar Items" e "Vohasar Blocks", em `ModCreativeModeTabs`). Nenhum item de progressão fica preso ao criativo: o metal vem de minério e a varinha é craftável (receitas em `ModRecipeProvider`). O Chisel, hoje, só existe na aba criativa — não tem receita.

## Decisões

- [[Tecnico/decisoes-da-vault|Decisões da vault]] — item ≠ equipamento.

## Onde está no código

| Caminho | Papel |
|---|---|
| `src/main/java/net/galak/vohasar/item/ModItems.java` | registro de todos os itens |
| `src/main/java/net/galak/vohasar/item/custom/` | Blink Wand, Chisel, chocolate, bigorna |
| `src/main/java/net/galak/vohasar/tool/ModToolTiers.java` | tier vohassaryte |
| `src/main/java/net/galak/vohasar/item/ModCreativeModeTabs.java` | abas criativas |
