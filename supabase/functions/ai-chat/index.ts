import { handleTutorChat } from "./gateway.ts";

const endpoint = "https://integrate.api.nvidia.com/v1/chat/completions";

function projectKey(dictionary: string, prefix: string, legacy: string): string | undefined {
  const raw = Deno.env.get(dictionary);
  if (raw) {
    try {
      const keys = JSON.parse(raw);
      const key = keys.default ?? Object.values(keys)[0];
      if (typeof key === "string" && key.startsWith(prefix)) return key;
    } catch {
      // Fall back to the hosted legacy key during key rotation.
    }
  }
  return Deno.env.get(legacy);
}

function configure() {
  const supabaseUrl = Deno.env.get("SUPABASE_URL");
  const anonKey = projectKey("SUPABASE_PUBLISHABLE_KEYS", "sb_publishable_", "SUPABASE_ANON_KEY");
  const serviceKey = projectKey("SUPABASE_SECRET_KEYS", "sb_secret_", "SUPABASE_SERVICE_ROLE_KEY");
  const nvidiaKey = Deno.env.get("NVIDIA_API_KEY");
  const model = Deno.env.get("NVIDIA_MODEL");
  const dailyLimit = Number(Deno.env.get("AI_TUTOR_DAILY_LIMIT"));
  const monthlyLimit = Number(Deno.env.get("AI_TUTOR_MONTHLY_LIMIT"));
  if (
    !supabaseUrl || !anonKey || !serviceKey || !nvidiaKey || !model ||
    !Number.isInteger(dailyLimit) || dailyLimit < 1 ||
    !Number.isInteger(monthlyLimit) || monthlyLimit < dailyLimit ||
    monthlyLimit > 2_147_483_647
  ) return null;

  return {
    async identify(authorization: string): Promise<string | null> {
      const response = await fetch(`${supabaseUrl}/auth/v1/user`, {
        headers: { apikey: anonKey, Authorization: authorization },
        signal: AbortSignal.timeout(5_000),
      });
      if ([400, 401, 403].includes(response.status)) return null;
      if (!response.ok) throw new Error("Auth unavailable");
      const user = await response.json();
      return typeof user?.id === "string" ? user.id : null;
    },
    async claim(userId: string, requestId: string) {
      const response = await fetch(`${supabaseUrl}/rest/v1/rpc/claim_ai_chat`, {
        method: "POST",
        headers: {
          apikey: serviceKey,
          ...(serviceKey.startsWith("sb_secret_") ? {} : { Authorization: `Bearer ${serviceKey}` }),
          "Content-Type": "application/json",
        },
        body: JSON.stringify({
          p_user_id: userId, p_request_id: requestId,
          p_daily_limit: dailyLimit, p_monthly_limit: monthlyLimit,
        }),
        signal: AbortSignal.timeout(5_000),
      });
      if (!response.ok) throw new Error("Quota unavailable");
      const result = await response.json();
      if (result === "accepted" || result === "duplicate" || result === "limited") return result;
      throw new Error("Invalid quota response");
    },
    async complete(system: string, prompt: string): Promise<unknown> {
      const response = await fetch(endpoint, {
        method: "POST",
        headers: { Authorization: `Bearer ${nvidiaKey}`, "Content-Type": "application/json" },
        body: JSON.stringify({
          model,
          messages: [{ role: "system", content: system }, { role: "user", content: prompt }],
          temperature: 0.25,
          max_tokens: 1200,
          ...(model === "nvidia/nemotron-3.5-lightning-30b-a3b"
            ? { chat_template_kwargs: { enable_thinking: false } }
            : {}),
          stream: false,
        }),
        signal: AbortSignal.timeout(45_000),
      });
      if (!response.ok) throw new Error("Tutor provider unavailable");
      const completion = await response.json();
      const choice = completion?.choices?.[0];
      if (choice?.finish_reason !== "stop") return null;
      return choice.message?.content;
    },
  };
}

const services = configure();
Deno.serve((request) => handleTutorChat(request, services));
