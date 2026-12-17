# Changelog

All notable changes to this project are documented in this file.

The format is based on [Keep a Changelog](https://keepachangelog.com/en/1.1.0/), and this project
adheres to [Semantic Versioning](https://semver.org/spec/v2.0.0.html).

## [Unreleased]

### Added

- Added a hexagonal orders agent: DDD domain model with invariants and sealed domain events, the `PlaceOrder`, `CancelOrder`, `GetOrder` and `ListOrders` use cases, an `OrderAgent` with 4 tools gated by `ConfirmationPort`, in-memory persistence, ArchUnit layer rules and 12 recorded tool-choice evals.
- Initial project structure from the factory utility template.
