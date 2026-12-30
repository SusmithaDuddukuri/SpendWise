# Add net worth calculator

## Purpose

Summarize recorded assets and liabilities into net worth snapshots.

## Capabilities

- Create and register records.
- Retrieve an individual record by identifier.
- List all registered records.
- Update existing records.
- Remove records when they are no longer required.
- Track creation and update timestamps.

## Module usage

```javascript
import { NetWorthCalculator } from "./net-worth-calculator.js";

const manager = new NetWorthCalculator();
```

## Record structure

Each record requires a unique string id. Additional properties can be supplied according to the financial workflow.

## Current scope

This module provides an independent in-memory feature implementation. Persistent storage, authentication, API integration, validation rules specific to the business workflow, and application UI integration should be connected by the consuming application.
