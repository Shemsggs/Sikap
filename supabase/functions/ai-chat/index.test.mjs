import assert from "node:assert/strict";
import { test } from "node:test";

for (const modern of [true, false]) {
  test(`routes identity, quota and inference separately with ${modern ? "modern" : "legacy"} keys`, async (t) => {
    const url = "https://project.example.test";
    const values = {
      SUPABASE_URL: url,
      SUPABASE_ANON_KEY: "legacy-public",
      SUPABASE_SERVICE_ROLE_KEY: "legacy-private",
      NVIDIA_API_KEY: "test-provider",
      NVIDIA_MODEL: "nvidia/nemotron-3.5-lightning-30b-a3b",
      AI_TUTOR_DAILY_LIMIT: "30",
      AI_TUTOR_MONTHLY_LIMIT: "500",
    };
    if (modern) {
      values.SUPABASE_PUBLISHABLE_KEYS = JSON.stringify({ default: "sb_publishable_test" });
      values.SUPABASE_SECRET_KEYS = JSON.stringify({ default: "sb_secret_test" });
    }
    let handler;
    globalThis.Deno = { env: { get: key => values[key] }, serve: fn => { handler = fn; } };
    t.after(() => { delete globalThis.Deno; });
    const calls = [];
    let finish = "stop";
    t.mock.method(globalThis, "fetch", async (target, init) => {
      calls.push({ target, headers: new Headers(init.headers), body: init.body && JSON.parse(init.body) });
      if (target === url + "/auth/v1/user") return Response.json({ id: "00000000-0000-4000-8000-000000000001" });
      if (target === url + "/rest/v1/rpc/claim_ai_chat") return Response.json("accepted");
      return Response.json({ choices: [{ finish_reason: finish, message: { content: "Example" } }] });
    });
    await import(`./index.ts?modern=${modern}`);
    const send = () => handler(new Request(url + "/functions/v1/ai-chat", {
      method: "POST",
      headers: { Authorization: "Bearer learner", "Content-Type": "application/json" },
      body: JSON.stringify({ requestId: crypto.randomUUID(), language: "fil", prompt: "Ano ang rubrik?" }),
    }));
    assert.deepEqual(await (await send()).json(), { reply: "Example", citations: [] });
    const [auth, quota, inference] = calls;
    assert.equal(auth.headers.get("apikey"), modern ? "sb_publishable_test" : "legacy-public");
    assert.equal(auth.headers.get("Authorization"), "Bearer learner");
    assert.equal(quota.headers.get("apikey"), modern ? "sb_secret_test" : "legacy-private");
    assert.equal(quota.headers.get("Authorization"), modern ? null : "Bearer legacy-private");
    assert.equal(quota.body.p_daily_limit, 30);
    assert.equal(inference.target, "https://integrate.api.nvidia.com/v1/chat/completions");
    assert.equal(inference.headers.get("Authorization"), "Bearer test-provider");
    assert.equal(inference.headers.has("apikey"), false);
    assert.equal(inference.body.chat_template_kwargs.enable_thinking, false);
    finish = "length";
    assert.equal((await send()).status, 503);
  });
}
