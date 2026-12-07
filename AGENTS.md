# Vardef guidance

Vardef is a stable Kotlin service for variable definitions. Read
[CONTRIBUTING.md](CONTRIBUTING.md) for local setup, commands, releases, and test
resources. Local architecture, domain, security, and organizational rules remain
authoritative.

## Shared Metadata guidance

Resolve Home from `METADATA_SYSTEM_HOME` when explicitly set; otherwise use the
existing harness-selected Home. If neither is available, report the missing Home
selection and require an explicit selection before dependent work; never infer
Home from a parent directory. Read Home's `AGENTS.md`, then the task-specific
document: `docs/standards/kotlin.md` for Kotlin, `docs/adr-format.md` for ADR work,
`docs/standards/gaps.md` for standards planning, or `docs/repositories.md` for
lifecycle. These paths are Home-relative.

If Home is absent, clone `https://github.com/statisticsnorway/metadata-system.git`
to the explicitly selected location, or explicitly select an existing Home
clone/worktree. If a required document is absent, report the missing guidance and
activate the Home revision containing it before proceeding with work that
depends on it. A fresh clone cannot supply an unpushed revision. Resolve
conflicts with local rules explicitly.

For Kotlin implementation and testing choices, consult `docs/standards/kotlin.md`
for Kotlin-native code/packages, Micronaut configuration first, interface/
annotation implementations next, and handwritten boilerplate last. Its guidance
strongly discourages mocks in favor of real integrations, interface test doubles,
static fixtures, and simulated API servers such as Microcks.

## Local decisions and current tests

For datastore work, read the canonical local
[MongoDB Atlas decision](docs/adr/0001-mongodb-atlas-as-datastore.md) (accepted) and
[PostgreSQL migration proposal](docs/adr/0002-migrate-to-postgresql.md) (proposed).
For ADR writing, also use the canonical shared
[ADR format guide](https://github.com/statisticsnorway/metadata-system/blob/main/docs/adr-format.md).

The existing suite uses JUnit and Java-style Rest Assured APIs. Shared Kotest and
Kotlin HTTP DSL recommendations describe a standards gap, not current adoption
or authorization to migrate the suite. Preserve existing test configuration,
fixtures, and resource lifecycle; adoption is separate work.
