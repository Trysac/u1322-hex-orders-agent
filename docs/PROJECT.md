# Project record

## Objective

Orders with DDD where a Spring AI agent acts only through application use cases (tools are inbound ports) and needs human confirmation

## Scope

- In scope: the public API documented in [README.md](../README.md), documented and tested.
- Out of scope: anything that needs dependencies or I/O without an accepted ADR.

## Timeline

| Date | Event |
|---|---|
| 2026 | Repository created from the factory utility template. |

## Effort metrics

Measured values only; a value that has not been measured stays "pending measurement".

| Metric | Value |
|---|---|
| Tokens (input / output) | 2453246 / 290932 |
| Hours (human) | pending measurement |
| Cost (USD) | 2.0942 |

## Factory run u1322 (measured from API usage)

| Date (UTC) | Phase | Model | Batch | Input | Output | Cache write | Cache read | Cost (USD) |
|---|---|---|---|---|---|---|---|---|
| 2026-12-17 | generation | glm-5.3 | yes | 1113 | 128000 | 0 | 5120 | 0.5661 |
| 2026-12-17 | generation | glm-5.3 | yes | 6233 | 42470 | 0 | 0 | 0.1956 |
| 2026-12-17 | generation | glm-5.3 | yes | 1121 | 60784 | 0 | 5120 | 0.2703 |
| 2026-12-17 | fix-1 | glm-5.3 | no | 113351 | 4986 | 0 | 218304 | 0.2374 |
| 2026-12-17 | fix-2 | glm-5.3 | no | 69851 | 2501 | 0 | 177728 | 0.1550 |
| 2026-12-17 | fix-3 | glm-5.3 | no | 118992 | 8708 | 0 | 154048 | 0.2450 |
| 2026-12-17 | fix-4 | glm-5.3 | no | 118463 | 4377 | 0 | 249408 | 0.2500 |
| 2026-12-17 | fix-1 | glm-5.3 | no | 36017 | 533 | 0 | 21312 | 0.0583 |
| 2026-12-17 | audit | deepseek-v4.1-flash-1017 | no | 192513 | 22573 | 0 | 941568 | 0.0905 |
| 2026-12-17 | docs | deepseek-v4.1-flash-1017 | no | 22984 | 16000 | 0 | 0 | 0.0261 |

Total: $2.0942. Prices: huawei line, as measured by its adapter. Providers serve the current version of each model id, so the date tells which version answered; versions, launch stages and price sources per line are in the factory's model register (docs/MODELS.md).

### Run summary

| Field | Value |
|---|---|
| Configuration | config-1 |
| Generation model | glm-5.3 |
| Generation effort | low |
| Fix rounds | 1 |
| Elapsed (queue to ready) | 885.5 min |

| Round | Gate results |
|---|---|
| 0 | format ok, lint failed, format ok, lint ok, semgrep ok, tests ok, docs ok, secrets ok, audit ok, osv ok |
| 1 | format ok, lint failed, format ok, lint ok, semgrep ok, tests ok, docs ok, secrets ok, audit ok, osv ok |
| 2 | format ok, lint ok, semgrep ok, tests ok, docs ok, secrets ok, audit failed |
| 3 | format ok, lint ok, semgrep ok, tests ok, docs ok, secrets ok, audit failed |
| 4 | format ok, lint ok, semgrep ok, tests ok, docs ok, secrets ok, audit failed |
| 5 | run by hand on 2026-12-26, on Linux: every gate ok |
