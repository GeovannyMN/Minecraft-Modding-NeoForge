#!/usr/bin/env node
// Valida a vault Obsidian do Vohasar: frontmatter, valores de status e links internos.
// Uso: bun tools/vault-check.mjs   (ou node tools/vault-check.mjs)
import { readdirSync, readFileSync, statSync, existsSync } from "node:fs";
import { join, relative, dirname, basename, sep } from "node:path";
import { fileURLToPath } from "node:url";

const repoRoot = join(dirname(fileURLToPath(import.meta.url)), "..");
const vaultRoot = join(repoRoot, "Vohassar Mod");
const dashboard = "00-inicio.md";

const TIPOS = new Set(["sistema", "mecanica", "plano", "referencia", "decisao"]);
const STATUS = new Set(["escopo", "plano", "em-andamento", "pronto", "descartado"]);
const VERIFICACOES = new Set(["automatizada", "manual", "nenhuma"]);

const problems = [];
const fail = (file, message) => problems.push(`${file}: ${message}`);

function walk(dir) {
  const out = [];
  for (const entry of readdirSync(dir)) {
    if (entry.startsWith(".")) continue;
    const full = join(dir, entry);
    if (statSync(full).isDirectory()) out.push(...walk(full));
    else if (entry.endsWith(".md")) out.push(full);
  }
  return out;
}

if (!existsSync(vaultRoot)) {
  console.error(`Vault não encontrada em ${vaultRoot}`);
  process.exit(2);
}

const files = walk(vaultRoot);
const byName = new Map();
const byPath = new Set();
for (const file of files) {
  byName.set(basename(file).toLowerCase(), file);
  byPath.add(relative(vaultRoot, file).toLowerCase());
}
// arquivos .base também são links válidos
for (const entry of readdirSync(vaultRoot)) {
  if (entry.endsWith(".base")) byPath.add(entry.toLowerCase());
}

function frontmatter(text, file) {
  if (!text.startsWith("---\n")) {
    fail(file, "sem frontmatter (arquivo precisa começar com ---)");
    return null;
  }
  const end = text.indexOf("\n---", 4);
  if (end === -1) {
    fail(file, "frontmatter sem fechamento ---");
    return null;
  }
  const raw = text.slice(4, end);
  const data = {};
  for (const line of raw.split("\n")) {
    const match = /^([a-z-]+):\s*(.*)$/.exec(line.trim());
    if (match) data[match[1]] = match[2].replace(/^["']|["']$/g, "").trim();
  }
  return { data, body: text.slice(end + 4) };
}

function section(body, heading) {
  const index = body.indexOf(heading);
  if (index === -1) return null;
  const after = body.slice(index + heading.length);
  const next = after.search(/\n##\s/);
  const content = (next === -1 ? after : after.slice(0, next)).trim();
  return content;
}

let checked = 0;
for (const file of files) {
  const rel = relative(repoRoot, file).split(sep).join("/");
  const name = basename(file);
  // Normaliza CRLF/CR (core.autocrlf=true converte os .md no checkout do Windows).
  const text = readFileSync(file, "utf8").replace(/\r\n?/g, "\n");

  if (name === dashboard) {
    checked++;
    continue;
  }

  const parsed = frontmatter(text, rel);
  if (!parsed) continue;
  const { data, body } = parsed;
  checked++;

  for (const field of ["tipo", "status", "atualizado"]) {
    if (!data[field]) fail(rel, `falta o campo ${field}`);
  }
  if (data.tipo && !TIPOS.has(data.tipo)) fail(rel, `tipo inválido: ${data.tipo}`);
  if (data.status && !STATUS.has(data.status)) fail(rel, `status inválido: ${data.status}`);
  if (data.verificacao && !VERIFICACOES.has(data.verificacao)) {
    fail(rel, `verificacao inválida: ${data.verificacao}`);
  }
  if ((data.tipo === "sistema" || data.tipo === "mecanica") && !data.verificacao) {
    fail(rel, `tipo ${data.tipo} exige verificacao`);
  }
  if (data.atualizado && !/^\d{4}-\d{2}-\d{2}$/.test(data.atualizado)) {
    fail(rel, `atualizado precisa ser AAAA-MM-DD, veio "${data.atualizado}"`);
  } else if (data.atualizado && Number.isNaN(Date.parse(data.atualizado))) {
    fail(rel, `atualizado não é uma data válida: ${data.atualizado}`);
  }

  if (data.tipo === "mecanica") {
    const verify = section(body, "## Como verificar");
    if (verify === null) fail(rel, "mecanica sem seção ## Como verificar");
    else if (!verify) fail(rel, "## Como verificar está vazio");
  }

  if (data.status === "pronto" && (data.tipo === "sistema" || data.tipo === "mecanica")) {
    if (!data.verificacao || data.verificacao === "nenhuma") {
      fail(rel, "status pronto com verificacao ausente ou nenhuma");
    }
    const verify = section(body, "## Como verificar");
    if (!verify) fail(rel, "status pronto exige ## Como verificar preenchido");
  }

  const links = [...text.matchAll(/!?\[\[([^\]|#]+)(?:#[^\]|]+)?(?:\|[^\]]+)?\]\]/g)];
  for (const [, target] of links) {
    // dentro de tabela o pipe do alias é escapado: [[Nota\|alias]]
    const clean = target.trim().replace(/\\+$/, "").replace(/\\/g, "/").toLowerCase();
    const asPath = clean.endsWith(".md") || clean.endsWith(".base") ? clean : `${clean}.md`;
    const fromNote = relative(vaultRoot, join(dirname(file), asPath)).toLowerCase();
    if (byPath.has(asPath) || byPath.has(fromNote) || byName.has(basename(asPath))) continue;
    fail(rel, `link quebrado: [[${target.trim()}]]`);
  }
}

if (problems.length > 0) {
  console.error(`vault-check: ${problems.length} problema(s) em ${checked} nota(s)\n`);
  for (const problem of problems) console.error(`  - ${problem}`);
  process.exit(1);
}

console.log(`vault-check: ${checked} nota(s) ok`);
