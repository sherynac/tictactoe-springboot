import assert from 'node:assert/strict';

const [gameId, hostId, guestId] = process.argv.slice(2);
if (![gameId, hostId, guestId].every(Boolean)) {
    console.error('Usage: node postman/test-save-moves.mjs <gameId> <hostId> <guestId>');
    process.exit(1);
}

const baseUrl = (process.env.BASE_URL || 'http://localhost:8081').replace(/\/$/, '');
async function move(playerId, symbol, location, expected) {
    const response = await fetch(baseUrl + '/api/v1/games/' + gameId + '/moves', {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify({ playerId, symbol, location })
    });
    const body = await response.json();
    assert.equal(response.status, expected, JSON.stringify(body));
    return body;
}

await move(guestId, 'O', 0, 422);
await move(hostId, 'X', 0, 200);
await move(guestId, 'O', 0, 422);
await move(guestId, 'O', 3, 200);
await move(hostId, 'X', 1, 200);
await move(guestId, 'O', 4, 200);
const result = await move(hostId, 'X', 2, 200);
assert.equal(result.data.status, 'COMPLETED');
assert.equal(result.data.winnerId, hostId);
await move(guestId, 'O', 5, 409);
console.log('Winning sequence and rejected moves verified.');
