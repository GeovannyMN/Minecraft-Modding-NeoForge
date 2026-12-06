# Vohasar

Mod NeoForge 1.21.1 de temática brasileira: comidas e culturas nativas, o metal vohasarite (tier acima de netherite), a Blink Wand, encantamentos inspirados em Tupã, uma aba de conquistas própria e a capivara como primeiro mob.

| | |
|---|---|
| Id | `vohasarpro` |
| Versão | 0.0.1 |
| Minecraft / NeoForge | 1.21.1 / 21.1.211 |
| Autor | Galak |
| Licença | MIT |

## Documentação

Design, planos, escopo e o mapa de implementação (onde cada mecânica está no código e como verificá-la) vivem na vault Obsidian em [`Vohassar Mod/`](Vohassar%20Mod/00-inicio.md), que é a **fonte da verdade** do projeto. Comece por [`00-inicio.md`](Vohassar%20Mod/00-inicio.md).

- [`Comidas`](Vohassar%20Mod/Comidas/00-comidas.md) · [`Mobs`](Vohassar%20Mod/Mobs/00-mobs.md) · [`Itens`](Vohassar%20Mod/Itens/00-itens.md) · [`Equipamento`](Vohassar%20Mod/Equipamento/00-equipamento.md) · [`Mundo`](Vohassar%20Mod/Mundo/00-mundo.md) · [`Encantamentos`](Vohassar%20Mod/Encantamentos/00-encantamentos.md) · [`Conquistas`](Vohassar%20Mod/Conquistas/00-conquistas.md) · [`Client`](Vohassar%20Mod/Client/00-client.md) · [`Técnico`](Vohassar%20Mod/Tecnico/00-tecnico.md)

## Desenvolvimento

```
./gradlew build              # compila, roda os testes e gera o jar
./gradlew runClient          # cliente de desenvolvimento
./gradlew runData            # datagen (nunca junto com runGameTestServer)
./gradlew runGameTestServer  # gametests
```

`src/generated/resources/` é saída de datagen e não deve ser editado à mão. Regras para agentes e para escrever notas estão em [`AGENTS.md`](AGENTS.md); a validação da vault roda com `node tools/vault-check.mjs`.
