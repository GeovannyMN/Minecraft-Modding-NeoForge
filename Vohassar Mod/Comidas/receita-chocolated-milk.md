---
tipo: mecanica
status: em-andamento
verificacao: automatizada
atualizado: 2026-12-05
---
# Receita do chocolated milk

## Regra

```
 A
CLC
```

`A` = açúcar, `C` = cacau (`minecraft:cocoa_beans`), `L` = balde de leite (`minecraft:milk_bucket`); as casas sem letra ficam vazias. Rende **1** `vohasarpro:chocolated_milk`, categoria `food`, destrava com `has_cocoa_beans`.

O balde **não** é consumido: leite é ingrediente-container no vanilla, então a mesa devolve um balde vazio (mesmo comportamento do bolo). Mudar isso exigiria uma receita própria sobrescrevendo `getRemainingItems`, porque mexer no item afetaria a receita de bolo.

É a única comida fabricada e é o que fecha a conquista [[Conquistas/sabor-brasileiro|Sabor brasileiro]].

## Onde está no código

| Arquivo | Papel |
|---|---|
| `src/main/java/net/galak/vohasar/datagen/ModRecipeProvider.java` | declaração da receita |
| `src/generated/resources/data/vohasarpro/recipe/chocolated_milk.json` | saída do datagen |
| `src/main/java/net/galak/vohasar/item/custom/ChocolatedMilk.java` | comportamento do item |

## Como verificar

1. `./gradlew runGameTestServer` — `chocolatedMilkCraftsFromSugarCocoaAndMilk` confere padrão, resultado 1 e balde devolvido.
2. No jogo: montar o padrão na mesa e conferir que o balde volta vazio e que a receita aparece no livro.

## Pendências

Nenhuma.
