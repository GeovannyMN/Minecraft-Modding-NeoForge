---
tipo: mecanica
status: em-andamento
verificacao: automatizada
atualizado: 2026-12-05
---
# Culturas

## Regra

Batata-doce e mandioca são **comida e semente ao mesmo tempo** (`ItemNameBlockItem`), como a cenoura: usar a raiz crua na terra arada coloca a cultura na idade 0.

- Crescimento: `CropBlock` com idades 0–7, mesmas propriedades das batatas e cenouras vanilla.
- Colheita madura (idade 7): **3–6 raízes**, média 4,71 (1 fixa + 2 fixas + bônus binomial de 3 rolagens com p=0,5714286; Fortune entra no bônus).
- Aldeões: as raízes estão em `#minecraft:villager_plantable_seeds`, então o fazendeiro replanta.
- Composteira: 65% crua e 85% assada, as mesmas chances da batata e da cenoura.
- Animais: as raízes estão em `#minecraft:pig_food`, `#minecraft:chicken_food`, `#minecraft:rabbit_food` e `#minecraft:cow_food` (criação, não fonte de item).
- Mandioca crua envenena: Veneno I por 3 s (60 ticks), 60% por mordida; assar remove o efeito.

## Onde está no código

| Arquivo | Papel |
|---|---|
| `src/main/java/net/galak/vohasar/block/custom/SweetPotatoCropBlock.java`, `CassavaCropBlock.java` | blocos da cultura |
| `src/main/java/net/galak/vohasar/item/ModItems.java` | raiz como `ItemNameBlockItem` |
| `src/main/java/net/galak/vohasar/datagen/MobBlockLootTableProvider.java` (`createRootCropDrops`) | loot da colheita |
| `src/main/java/net/galak/vohasar/datagen/ModItemTagProvider.java` | tag de semente plantável e de comida animal |
| `src/main/java/net/galak/vohasar/datagen/ModDataMapProvider.java` | chances de compostagem |
| `src/generated/resources/data/vohasarpro/loot_table/blocks/{sweet_potatoes,cassavas}.json` | saída do datagen |

## Como verificar

1. `./gradlew runGameTestServer` — `rawCropsPlantThemselvesOnFarmland` e os testes de colheita em `ModGameTests`.
2. No jogo: plantar cada raiz, acelerar com `/tick rate` ou farinha de osso, colher na idade 7 e contar as raízes em várias colheitas.
3. Comer mandioca crua repetidamente e confirmar o Veneno I intermitente; assar e confirmar que o efeito some.

## Pendências

O bônus de Fortune não tem teste dedicado — só a fórmula.
