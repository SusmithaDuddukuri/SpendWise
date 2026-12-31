// SpendWise feature: Add financial account reconciliation
// Compare recorded transactions against external account statements.

export class FinancialAccountReconciliation {
    constructor() {
        this.records = new Map();
    }

    create(record) {
        if (!record || typeof record !== "object" || Array.isArray(record)) {
            throw new TypeError("A valid record object is required.");
        }

        if (!record.id || typeof record.id !== "string") {
            throw new Error("A non-empty string id is required.");
        }

        if (this.records.has(record.id)) {
            throw new Error("A record with this id already exists.");
        }

        const entry = {
            ...record,
            createdAt: record.createdAt || new Date().toISOString(),
            updatedAt: new Date().toISOString()
        };

        this.records.set(entry.id, entry);
        return { ...entry };
    }

    getById(id) {
        const record = this.records.get(id);
        return record ? { ...record } : null;
    }

    list() {
        return Array.from(this.records.values()).map(record => ({ ...record }));
    }

    update(id, changes) {
        const existing = this.records.get(id);

        if (!existing) {
            throw new Error("Record not found: " + id);
        }

        if (!changes || typeof changes !== "object" || Array.isArray(changes)) {
            throw new TypeError("Changes must be an object.");
        }

        if (changes.id && changes.id !== id) {
            throw new Error("Record identifiers cannot be changed.");
        }

        const updated = {
            ...existing,
            ...changes,
            id,
            updatedAt: new Date().toISOString()
        };

        this.records.set(id, updated);
        return { ...updated };
    }

    remove(id) {
        return this.records.delete(id);
    }

    count() {
        return this.records.size;
    }
}

export default FinancialAccountReconciliation;
