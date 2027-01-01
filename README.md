# acme-schema-catalogue

Reusable Avro and JSON schema definitions for the "Acme" organization, published as libraries.

## Requirements

1. The JDK version in `gradle/gradle-daemon-jvm.properties` (neither below nor above): Gradle runs on it, and the build compiles and tests on it. The workspace installs it (`just ensure-workspace-requirements`).

## How to

### Build the project (incrementally)

```bash
just build

```

### Rebuild the project (without caches)

```bash
just rebuild

```

### Upgrade the Gradle wrapper to the newest release (held back for the minimum release age a workspace update sets, if any)

```bash
just update-gradle

```

### Update all dependencies if more recent versions exist, and remove unused ones (it will update `gradle/libs.versions.toml`)

```bash
just update-dependencies

```

### Publish the libraries to the local Maven repository (only when their artifacts changed)

```bash
just publish

```