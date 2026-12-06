---
tipo: sistema
status: em-andamento
verificacao: automatizada
atualizado: 2026-12-05
---
# Equipamento

## O que é

O que o jogador **veste** (armadura) ou o que se coloca **no mob** (sela, armadura de cavalo, armadura de lobo). Item que se usa na mão fica em [[Itens/00-itens|Itens]].

## Mecânicas

| Nota | Status | Resumo |
|---|---|---|
| [[Equipamento/armadura-de-vohassaryte\|armadura-de-vohassaryte]] | em-andamento | 25 de defesa no conjunto, tier acima de netherite |
| [[Equipamento/escopo\|escopo]] | escopo | equipamento de mob ainda não existe no código |

## Estado

Só a armadura de vohassaryte existe. Nenhum equipamento de mob foi implementado — nem sela, nem armadura de cavalo/lobo.

## Decisões

- [[Tecnico/decisoes-da-vault|Decisões da vault]] — por que item e equipamento são áreas separadas.

## Onde está no código

| Caminho | Papel |
|---|---|
| `src/main/java/net/galak/vohasar/armor/ModArmorMaterials.java` | material, defesa, durabilidade e resistência |
| `src/main/java/net/galak/vohasar/item/ModItems.java` | as quatro peças |
| `src/main/resources/assets/vohasarpro/textures/models/armor/` | texturas `vohassaryte_layer_1.png` e `_layer_2.png` |
