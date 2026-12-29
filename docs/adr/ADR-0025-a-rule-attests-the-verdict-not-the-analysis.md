# ADR-0025 — A business rule attests the verdict, not the analysis behind it

> Status: Accepted
> Date: 2026-12-29
> Amends: ADR-0018, ADR-0024 (provenance of rule-forced escalations)

## Context

ADR-0018 announced that an escalation forced by the amount threshold or the deadline comes out
`ATTESTED`. The code never did that: these rules let the model speak first (ADR-0012), so
`agentVersion` still names the model and every field was labelled `MODEL`. A reader was told that a
verdict set by an `if` was a model opinion. ADR-0024 recorded the same approximation.

## Decision

The orchestrator appends `+rule-escalated` to `agentVersion` when one of these two rules fires.
`DecisionView` then labels `decision` as `ATTESTED`, while `confidence`, `rationale` and
`citedReasonCode` stay `MODEL`.

## Alternatives considered

- **Label the four fields `ATTESTED`**, as ADR-0018 was worded. Rejected: the rationale is the
  model's prose behind a prefix written by code. Attesting it would vouch for text nobody checked.
- **Rewrite `agentVersion` to `orchestrator@…`.** Rejected: it would erase which prompt produced the
  analysis kept on file.

## Consequences

- Escalations caused by the reviewer stay `MODEL`: a model's disagreement triggers them.
- Decisions persisted before this change carry no suffix and keep reading `MODEL`. The error is on
  the cautious side, and the append-only table is not rewritten.
- The evaluation harness strips suffixes before comparing prompt versions, so the gate is unaffected.
