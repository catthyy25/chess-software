export const port = (name, operations) => adapter => {
    const missing = operations.filter(operation => typeof adapter[operation] !== "function");
    if (missing.length) throw new Error(`${name} needs: ${missing.join(", ")}`);
    return adapter;
};
