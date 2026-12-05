"""Appends section 13 to docs/mobs.md and marks phases 0 and 1 as done in its §9."""

from pathlib import Path

doc = Path("docs/mobs.md")
section = Path("build/tmp/mobs_progress.md").read_text(encoding="utf-8")

text = doc.read_text(encoding="utf-8")

marks = [
    (
        "0. **Base** — `VohasarMob`, `MobSpec`/`AttributeProfile`, as três bases abstratas, "
        "`ModEntities` derivado da lista, `ModEntityLootTableProvider`/`ModEntityTagProvider`, "
        "`EntityGameTests` parametrizado. Nenhum mob concreto ainda.",
        " — **feito (§13)**",
    ),
    (
        "1. **Capivara completa** — valida o ramo passivo: rebanho/senta, reprodução, "
        "**oferta e retorno da troca escolhidos**, loot vazio, spawn, testes.",
        " — **feito (§13)**",
    ),
]

for old, suffix in marks:
    assert text.count(old) == 1, f"âncora não encontrada uma vez: {old[:40]!r}"
    text = text.replace(old, old + suffix)

assert "## 13. Progresso de implementação" not in text, "§13 já existe"
if not text.endswith("\n"):
    text += "\n"
text += "\n" + section

doc.write_text(text, encoding="utf-8")
print("docs/mobs.md atualizado:", len(text.splitlines()), "linhas")
