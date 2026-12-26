# Changelog

All notable changes to this project are documented in this file.

The format is based on [Keep a Changelog](https://keepachangelog.com/en/1.1.0/), and this project
adheres to [Semantic Versioning](https://semver.org/spec/v2.0.0.html).

## [Unreleased]

### Fixed

- The model now sees the parameters of the tools by their names. They were `arg0`, `arg1` and `arg2`, so a call with the right names failed.

### Security

- Spring AI 2.0.4 and Spring Framework 7.0.12, without the advisories of Reactor 3.7 and spring-beans 6.2
  (GHSA-5jp2-w3vg-5w3x, GHSA-p9xf-3946-vr35, GHSA-96vf-qc2m-7q49).

### Added

- A test that runs the tools through the callbacks of Spring AI, and how to connect a model in the README.
- Added a hexagonal orders agent: DDD domain model with invariants and sealed domain events, the `PlaceOrder`, `CancelOrder`, `GetOrder` and `ListOrders` use cases, an `OrderAgent` with 4 tools gated by `ConfirmationPort`, in-memory persistence, ArchUnit layer rules and 12 recorded tool-choice evals.
- Initial project structure from the factory utility template.
