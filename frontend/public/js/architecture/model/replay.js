export const replayOf = (positions, index = positions.length - 1) => ({
    symbols: positions[index].symbols,
    index,
    total: positions.length - 1,
    first: () => replayOf(positions, 0),
    previous: () => replayOf(positions, Math.max(index - 1, 0)),
    next: () => replayOf(positions, Math.min(index + 1, positions.length - 1)),
    last: () => replayOf(positions)
});
