// Add order notification event records
// Record order placement, seller assignment, dispatch, and delivery notification events.
// Standalone feature module for future application integration.

const REQUIRED_FIELDS = ["orderId","eventType","recipientId","channel","sentAt","deliveryStatus"];

export function createRecord(data = {}) {
    const record = {
        id: data.id ?? globalThis.crypto?.randomUUID?.() ?? ecord-,
        createdAt: data.createdAt ?? new Date().toISOString(),
        updatedAt: new Date().toISOString(),
        ...data
    };

    const validation = validateRecord(record);

    if (!validation.valid) {
        throw new Error(validation.errors.join("; "));
    }

    return record;
}

export function validateRecord(record) {
    const errors = [];

    if (!record || typeof record !== "object" || Array.isArray(record)) {
        return {
            valid: false,
            errors: ["A valid record object is required."]
        };
    }

    for (const field of REQUIRED_FIELDS) {
        if (
            record[field] === undefined ||
            record[field] === null ||
            record[field] === ""
        ) {
            errors.push(${field} is required.);
        }
    }

    return {
        valid: errors.length === 0,
        errors
    };
}

export function calculatePercentage(part, total) {
    const numerator = Number(part);
    const denominator = Number(total);

    if (
        !Number.isFinite(numerator) ||
        !Number.isFinite(denominator) ||
        denominator <= 0
    ) {
        return 0;
    }

    return Math.round((numerator / denominator) * 10000) / 100;
}

export const FEATURE_INFO = Object.freeze({
    title: "Add order notification event records",
    description: "Record order placement, seller assignment, dispatch, and delivery notification events.",
    requiredFields: REQUIRED_FIELDS
});
