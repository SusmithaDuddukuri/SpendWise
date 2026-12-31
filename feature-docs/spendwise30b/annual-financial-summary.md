# Add annual financial summary

## Purpose

Compile yearly income, expense, savings, and liability summaries.

## Capabilities

- Create and register records.
- Retrieve an individual record by identifier.
- List all registered records.
- Update existing records.
- Remove records when no longer required.
- Track creation and update timestamps.

## Module usage

```javascript
import { AnnualFinancialSummary } from "./annual-financial-summary.js";

const manager = new AnnualFinancialSummary();
```

## Record structure

Each record requires a unique string id. Additional properties can be supplied according to the financial workflow.

## Current scope

This module provides an independent in-memory feature implementation. Persistent storage, authentication, API integration, business-specific financial validation, and application UI integration should be connected by the consuming application.
