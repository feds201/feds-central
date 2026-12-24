// Checks that the installed SDK starts with our options and reaches the API, without a real API key: it uses a fake one
// and expects "Invalid API key" back. It can't check answers.
// The daily SDK update (.github/workflows/fedsbot-sdk-update.yml) runs this before it ships a new version.
import { streamAgentSession } from './agent.js';

process.env.ANTHROPIC_API_KEY = 'fake-key-for-check-sdk';

let started = false, error = '';
for await (const event of streamAgentSession('Hi')) {
  if (event.type === 'session') started = true;
  if (event.type === 'error') error = event.message ?? '';
}
const ok = started && /invalid api key/i.test(error);
console.log(`[check] ${ok ? 'OK' : 'FAILED'}: started=${started}, error="${error}"`);
process.exit(ok ? 0 : 1);
