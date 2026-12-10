# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

## What this is

Beanmaker V2: a Java web application framework (JavaEE 8 Web Profile, MySQL only) for multilingual data
management applications. It has two halves: a **code generator** that turns a database table into a set of
Java classes (a "bean"), and a **runtime** that those generated classes extend and that renders HTML forms and
tables at runtime. This repo contains the libraries only; generated applications live elsewhere.

## Build & test

Maven multi-module build (parent `pom.xml`, `org.beanmaker:beanmaker2`, Java release 21; enforcer requires
Maven ≥ 3.9). All modules share one version (currently `2.4-SNAPSHOT`), declared both in the parent
`<version>` and in `dependencyManagement` for the inter-module deps. Bump them together
(`versions-maven-plugin` is configured).

```bash
mvn install                                              # build + test everything, install to ~/.m2
mvn -pl beanmaker2-util test                             # one module
mvn -pl beanmaker2-util test -Dtest=TokenTest            # one test class
mvn -pl beanmaker2-util test -Dtest=TokenTest#testName   # one test method
mvn -pl beanmaker2-runtime -am install -DskipTests       # a module plus the modules it depends on
```

Tests use JUnit Jupiter and are sparse (mostly in `beanmaker2-util`, a few in `beanmaker2-runtime`).
`local-scripts/` (gitignored) copies installed jars from `~/.m2` into a local test application.

## Modules and dependencies

Every module is a JPMS module (`src/main/java/module-info.java`); adding a package means exporting it there.

| Module | Depends on | Role |
|---|---|---|
| `util` | — | Shared utilities (also `util.testing`) |
| `database-sql` | — | All JDBC code: connections, queries, updates, transactions (`DbAccess`, `DbTransaction`, `DbExecutor`) |
| `codegen-java` | — | Generic Java source code generator |
| `codegen-html` | — | XML/HTML generator, used by the runtime to build forms/tables |
| `codegen` | util, database-sql, codegen-java, codegen-html | Reads table metadata and generates the bean classes |
| `runtime` | util, database-sql, codegen-html | The application runtime (servlets, forms, tables, labels, files, CSV import) |
| `console` | — | picocli helpers for console apps |
| `email` | util | Abstract email-sending API |
| `email-smtp` | email | SMTP implementation of `email` |

`database-sql`, `codegen-java` and `codegen-html` were formerly separate libraries (`org.dbbeans.sql`,
`org.jcodegen.html`); `CHANGES.txt` has the migration greps for user code.

## Code generation model (codegen ↔ runtime contract)

- For each table, `codegen` emits pairs of source files: a **`<Bean>XxxBase`** class that is always
  regenerated and must never be hand-edited, and a **`<Bean>Xxx`** customization subclass that is generated
  once and then owned by the application developer. In `beanmaker2-codegen` each generated file has its own
  generator class, named `<Bean>XxxBaseSourceFile` / `<Bean>XxxSourceFile`, all built on `BeanMakerSourceFile`
  and coordinated by `SourceFiles`.
- Generated file groups: read-only data (`Bean`, `DataModel`, `Parameters`, `FormattedBeanData`), editing
  (`Editor`), HTML dialogs (`HTMLView`, `Servlet`), HTML tables (`MasterTableView`), CSV import (`CsvImport`),
  JSP wrappers (`HTMLWrapper`), plus per-package files (`DbBeans`, `LabelManager`, `LocalFileManager`, …).
- Generated code extends or implements classes in `beanmaker2-runtime`. **Changing a runtime base class or
  interface signature can break all existing generated code**, so codegen and runtime changes usually go
  together. Note such changes in `CHANGES.txt` using its markers: `/!\` = incompatible, user code must change;
  `(^)` = requires code regeneration.
- Table schema rules (mandatory `ID` field, reserved fields such as `item_order`, SID and versioning fields,
  the three mandatory label tables, the files table) are what codegen validates against. See
  `ReservedDatabaseField*` and `docs/architecture/database.tex`.

## Documentation

- `docs/architecture/` is the authoritative architecture document (LaTeX, built with LuaLaTeX, uses `minted`).
  `architecture.tex` is the root and `\input`s one file per section; UML class diagrams are in `uml/`.
  Build: `cd docs/architecture && lualatex architecture.tex` (run twice for TOC/refs). It is written to be
  readable by AI agents: read the relevant section before making non-trivial changes to codegen or runtime.
- `RELEASE_NOTES.md` holds published release notes; `CHANGES.txt` is a scratch list of changes pending the
  next release notes plus TODOs.
- `beanmaker2-runtime/src/main/diagrams/*.d2` are D2 diagrams (`compose.sh` renders them; the outputs are
  gitignored).

## Gotchas

- The `email` and `email-smtp` module names have no `org.` prefix (`beanmaker.v2.email`), unlike the others.
- Commit messages follow Conventional Commits with a module scope, e.g. `feat(runtime): …`, `feat(docs): …`.
