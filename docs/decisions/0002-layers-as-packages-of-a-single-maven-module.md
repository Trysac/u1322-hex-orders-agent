# Layers as packages of a single Maven module

Status: accepted (generated, pending human review)

## Context

The build file is fixed to one Maven module, but the service must follow a hexagonal architecture with four layers (domain, application, adapters, bootstrap) whose dependencies point inward, and the boundaries must be enforced automatically in make ci.

## Decision

The four layers are top-level packages under io.github.trysac.hex_orders_agent (domain, application, adapters, bootstrap). ArchUnit tests in src/test enforce the rules in every gate: the domain imports no framework and nothing from the outer layers, the application depends only on the domain and the JDK, adapters and bootstrap are never imported by the domain or the application, port packages contain interfaces, and classes with @Tool methods never import the persistence adapter or a repository.

## Consequences

No multi-module build is needed; package-private visibility alone would not keep the boundaries, so the ArchUnit rules are the contract. Adding a new adapter only requires implementing the existing ports; breaking a layer rule fails the build.
