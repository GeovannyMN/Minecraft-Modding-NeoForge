---
tipo: referencia
status: pronto
atualizado: 2026-12-05
---

# Conquistas — como adicionar uma nova

Referência operacional do sistema de conquistas do mod (aba **"Vohasar"**). Descreve **onde** e **como** uma conquista é declarada e o que os testes exigem. Não define quais conquistas existem, nem seus nomes, ícones ou gatilhos: isso é decisão do diretor criativo do projeto.

## 1. Onde o arquivo fica

| Item | Caminho |
|---|---|
| Arquivos de conquista | `src/main/resources/data/vohasarpro/advancement/` |
| Raiz da aba (já existe) | `.../advancement/conquistas/root.json` |
| Traduções | `src/main/resources/assets/vohasarpro/lang/en_us.json` e `pt_br.json` |
| Registro no código | `src/main/java/net/galak/vohasar/advancement/AchievementTab.java` |
| Testes da aba | `gametest/AchievementTabGameTests.java` e `src/test/.../AchievementTabAssetsTest.java` |

**Tipo de arquivo:** JSON, `.json`, em `data/<namespace>/advancement/`.

O **caminho relativo ao diretório `advancement/` é o id** da conquista:

```
data/vohasarpro/advancement/conquistas/primeiro_minerio.json  →  vohasarpro:conquistas/primeiro_minerio
data/vohasarpro/advancement/exemplo.json                      →  vohasarpro:exemplo
```

Subpastas são permitidas e só organizam. Recomendação: manter as conquistas da aba sob `conquistas/`, deixando `recipes/` livre para o datagen.

> [!WARNING]
> Renomear ou mover um arquivo muda o id, e o progresso é guardado por id: os jogadores **perdem** a conquista antiga. `sabor_brasileiro.json` e `voahassando_alto.json` ficam onde estão (raiz de `advancement/`) exatamente por isso.

**Não editar** `src/generated/resources/data/vohasarpro/advancement/recipes/**`: são conquistas de desbloqueio de receita criadas pelo `RecipeProvider` no build, não conquistas da aba, e são sobrescritas pelo datagen.

## 2. Estrutura do arquivo

Campos aceitos pelo jogo (1.21.1):

| Campo | Obrigatório | Observação |
|---|---|---|
| `parent` | sim (fora a raiz) | para a aba, `"vohasarpro:conquistas/root"` |
| `display` | sim | sem `display` a conquista existe mas é invisível |
| `criteria` | sim | mapa `nome → { "trigger", "conditions" }`, no mínimo 1 |
| `requirements` | não | omitido = todos os critérios precisam ser cumpridos |
| `rewards` | não | experiência, receitas, loot etc. |

Dentro de `display`:

| Campo | Obrigatório | Observação |
|---|---|---|
| `icon` | sim | objeto de item: `{ "id": "vohasarpro:..." }` (não é string) |
| `title` | sim | texto ou `{ "translate": "..." }` |
| `description` | sim | idem |
| `frame` | não | `task` (padrão), `goal` ou `challenge` |
| `show_toast` | não | padrão `true` |
| `announce_to_chat` | não | padrão `true` |
| `hidden` | não | padrão `false` |
| `background` | só na raiz | caminho completo, com `textures/...` e `.png` |

> [!IMPORTANT]
> Não existem `x`/`y`. A posição de cada conquista é calculada pelo próprio jogo (`TreeNodePosition`) ao carregar a árvore, a partir dos `parent`. Coordenadas no JSON são ignoradas.

## 3. Modelo (não é uma conquista)

Use como forma, trocando os `<...>`. Não copie para `data/` sem definir o conteúdo.

```json
{
  "parent": "vohasarpro:conquistas/root",
  "display": {
    "icon": { "id": "vohasarpro:<item>" },
    "title": { "translate": "advancements.vohasarpro.<id-com-pontos>.title" },
    "description": { "translate": "advancements.vohasarpro.<id-com-pontos>.description" },
    "frame": "task",
    "show_toast": true,
    "announce_to_chat": true,
    "hidden": false
  },
  "criteria": {
    "<nome-do-criterio>": {
      "trigger": "minecraft:inventory_changed",
      "conditions": {
        "items": [ { "items": [ "vohasarpro:<item>" ] } ]
      }
    }
  }
}
```

Gatilhos comuns (`trigger`): `minecraft:inventory_changed`, `minecraft:item_used_on_block`, `minecraft:placed_block`, `minecraft:player_interacted_with_entity`, `minecraft:location`, `minecraft:recipe_unlocked`, `minecraft:enchanted_item`. O `conditions` segue o formato vanilla de cada gatilho.

## 4. Registro no código

`AchievementTab` é a única lista do sistema:

| Campo | Papel |
|---|---|
| `ROOT` | id da raiz da aba (`vohasarpro:conquistas/root`) |
| `CAPACITY = 10` | vagas reservadas para a aba |
| `DECLARED` | conquistas que ocupam as vagas (ordem de registros) |
| `CODE_GRANTED` | conquistas cujo critério é `minecraft:impossible`, concedidas por código |

Adicionar a conquista em `DECLARED`:

```java
public static final List<ResourceLocation> DECLARED = List.of(
        id("sabor_brasileiro"),
        id("voahassando_alto"),
        id("conquistas/<novo_id>"));   // o caminho do arquivo, sem .json
```

**Fonte da verdade.** O **JSON** é o que faz a conquista existir: id, ícone, textos e gatilho vêm do arquivo, e sem ele o jogo não carrega nada. `DECLARED` é a **declaração de pertencimento à aba**: define a ordem e ocupa uma das `CAPACITY` vagas. Nenhum dos dois substitui o outro — o teste estático exige que o conjunto de linhas e o conjunto de arquivos em `src/main/resources/data/vohasarpro/advancement` sejam iguais, então arquivo sem linha e linha sem arquivo falham (os nós de receita gerados pelo datagen ficam fora dessa comparação).

Regras do contrato:

- `DECLARED` e as conquistas com `display` na aba precisam ser **exatamente iguais** (nos dois sentidos).
- A raiz não entra em `DECLARED`.
- Passar de `CAPACITY` exige subir a constante junto com o plano.
- Critério só `minecraft:impossible` exige entrada em `CODE_GRANTED`.

## 5. Traduções

Duas chaves, nos **dois** idiomas (`en_us.json` e `pt_br.json`), com o prefixo `advancements.vohasarpro.` seguido do caminho da conquista com pontos:

```
advancements.vohasarpro.conquistas.<novo_id>.title
advancements.vohasarpro.conquistas.<novo_id>.description
```

As chaves vêm do `translate` do JSON: o teste lê o arquivo, não deduz pelo nome do caminho.

## 6. Conquista concedida por código

Quando o gatilho vanilla não existe, o padrão é critério `minecraft:impossible` no JSON + concessão no servidor. A concessão passa sempre por `net.galak.vohasar.advancement.AdvancementAwards`, a única porta para conquistas concedidas por código:

```java
AdvancementAwards.award(player, ResourceLocation.fromNamespaceAndPath(Vohasar.MOD_ID, "conquistas/<novo_id>"),
        "<nome-do-criterio>");
```

O helper busca o advancement no servidor e **não faz nada** se o id não estiver carregado (id errado ou datapack desativado não derruba o tick). O id precisa estar em `AchievementTab.CODE_GRANTED`, e essa lista é validada nos dois sentidos: todo critério só-`impossible` precisa estar nela, e todo id dela precisa existir e estar na aba.

## 7. Passo a passo

1. Definir a conquista (id, ícone, título, descrição, gatilho) — **decisão de conteúdo**.
2. Criar `src/main/resources/data/vohasarpro/advancement/conquistas/<id>.json` com `parent` na raiz da aba.
3. Adicionar `id("conquistas/<id>")` em `AchievementTab.DECLARED`.
4. Adicionar as duas chaves de tradução em `en_us.json` **e** `pt_br.json`.
5. Se for por código: conceder no servidor e registrar em `CODE_GRANTED`.
6. Rodar as verificações da seção 8.

## 8. Verificação

```
./gradlew checkAchievements
```

Um alvo só: ele roda o teste estático da aba (`achievementAssetsTest`, filtrado em `AchievementTabAssetsTest`) e, em seguida, o `runGameTestServer`. Para rodar apenas uma das partes: `./gradlew achievementAssetsTest` ou `./gradlew runGameTestServer`.

O estático é rápido (JSON, raiz única, cadeia de `parent`, `DECLARED` == arquivos, `DECLARED` sem duplicatas/namespace errado/raiz, `display`, fundo, traduções). O fundo é checado de verdade: assinatura PNG, chunk `IHDR` e largura/altura múltiplas de 16. O servidor de teste roda os gametests, incluindo:

| Teste | O que garante |
|---|---|
| `everyModAdvancementIsInTheDedicatedTab` | toda conquista do mod alcança a raiz; existe uma única raiz, visível e com fundo |
| `declaredAchievementsMatchTheTab` | `DECLARED` == conquistas carregadas |
| `tabReservesSpaceForAtLeastTenAchievements` | capacidade ≥ 10 e aba dentro do limite |
| `tabAchievementsAreEarnable` | toda conquista tem critério; `impossible` só com `CODE_GRANTED` |
| `recipeUnlockNodesStayOutOfTheTab` | nós de receita do datagen (sem `display` **e** com `rewards.recipes`) não penduram na raiz da aba nem são declarados |
| `referencedIdsResolve` | ícone, itens (`items`), blocos (`blocks`), tipos de entidade (`type`) e receitas (`recipe`/`recipes`) citados resolvem; tags `#` aceitas para item/bloco/entidade; cada chave `translate` existe em `en_us` **e** `pt_br`; todo arquivo da pasta carrega |
| `codeGrantedEntriesExistInTheTab` | todo id de `CODE_GRANTED` está carregado e é uma conquista da aba (direção inversa da 6.4) |

`./gradlew test` completo também roda `GeneratedAssetsTest`, que hoje **passa**: as listas de ids, modelos, receitas e loot modifiers gerados estão sincronizadas com o código (quando uma delas defasa, é ele que acusa). Ele continua sendo uma trava do datagen, não da aba — por isso `checkAchievements` isola as checagens de conquista e é o alvo mais rápido quando a mudança é só de conquista.

## 9. Erros comuns

| Sintoma | Causa |
|---|---|
| Conquista não aparece | sem `display`, `hidden: true`, `parent` errado ou chave de tradução ausente |
| Teste estático falha em `declaredAchievementsMatchTheFiles` | esqueceu a linha em `DECLARED`, ou declarou um id sem JSON |
| Falha em `translations` | chave presente só em um dos dois idiomas, ou caminho com pontos errado |
| Falha em `displays` | `background` em conquista que não é a raiz, ou falta de `icon`/`title`/`description` |
| Gametest `tabAchievementsAreEarnable` | critério `minecraft:impossible` sem entrada em `CODE_GRANTED` |
| Conquista nunca é obtida | id inexistente no ícone, em item (`items`), bloco (`blocks`), tipo de entidade (`type`) ou receita (`recipe`/`recipes`) do critério — `referencedIdsResolve` cobre todos esses e as traduções |
| Ícone quebrado no menu | `icon` como string em vez de `{ "id": "..." }` |

## 10. O que este documento não decide

- **Conteúdo**: quais conquistas existem, nomes, ícones, descrições e gatilhos.
- **Mecânica**: qualquer alteração em como uma conquista é obtida ou no comportamento da raiz.
- **Visual**: uma tela própria de conquistas (a aba usa a interface vanilla, tecla `L`).

Essas decisões são do diretor criativo do projeto.
