import assert from "node:assert/strict";
import { test } from "node:test";
import { handleTutorChat } from "./gateway.ts";

const userId = "00000000-0000-4000-8000-000000000001";
const requestId = "00000000-0000-4000-8000-000000000002";

function request(body = { requestId, language: "taglish", prompt: "What is formative assessment?" }) {
  return new Request("https://example.test/functions/v1/ai-chat", {
    method: "POST",
    headers: { Authorization: "Bearer test.token", "Content-Type": "application/json" },
    body: JSON.stringify(body),
  });
}

const services = {
  identify: async () => userId,
  claim: async () => "accepted",
  complete: async () => "Check understanding while instruction is in progress.",
};

test("requires verified identity before the quota or provider", async () => {
  const response = await handleTutorChat(request(), { ...services, identify: async () => null });
  assert.equal(response.status, 401);
});

test("does not allow the request to select an account", async () => {
  const response = await handleTutorChat(
    request({ requestId, language: "fil", prompt: "Ano ang formative assessment?", userId: requestId }),
    {
      ...services,
      claim: async (account, id) => {
        assert.equal(account, userId);
        assert.equal(id, requestId);
        return "accepted";
      },
      complete: async (system) => {
        assert.match(system, /Filipino/);
        return "Alamin ang pagkaunawa habang nagtuturo.";
      },
    },
  );
  assert.equal(response.status, 200);
  assert.deepEqual(await response.json(), { reply: "Alamin ang pagkaunawa habang nagtuturo.", citations: [] });
});

test("rejects oversized, malformed, and unsupported-language requests before quota", async () => {
  const stub = { ...services, claim: async () => assert.fail("invalid requests must not consume quota") };
  for (const body of [
    { requestId, language: "en", prompt: "x".repeat(20_000) },
    { requestId, language: "en", prompt: "😀".repeat(2_000) },
    { requestId: "invalid", language: "en", prompt: "A question" },
    { requestId, language: "constructor", prompt: "A question" },
  ]) {
    assert.equal((await handleTutorChat(request(body), stub)).status, 400);
  }
});

test("never calls the provider for duplicate or over-quota requests", async () => {
  const complete = async () => assert.fail("request was not authorized for inference");
  for (const [quota, status] of [["duplicate", 409], ["limited", 429]]) {
    const response = await handleTutorChat(request(), { ...services, claim: async () => quota, complete });
    assert.equal(response.status, status);
  }
});

test("handles missing configuration and invalid provider output", async () => {
  assert.equal((await handleTutorChat(request(), null)).status, 503);
  const response = await handleTutorChat(request(), { ...services, complete: async () => ({ reply: 42 }) });
  assert.equal(response.status, 503);
  assert.deepEqual(await response.json(), { error: "invalid_tutor_response" });
});
