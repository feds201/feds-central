// Checks that the installed SDK starts with our options and reaches the API, without a real API key: it uses a fake one
// and expects "Invalid API key" back, and the mentor alert tool on the list of tools. It can't check answers.
// The daily SDK update (.github/workflows/fedsbot-sdk-update.yml) runs this before it ships a new version.
import { streamAgentSession } from './agent.js';
import { SESSION_NOTE_TOOL } from './session-note.js';

process.env.ANTHROPIC_API_KEY = 'fake-key-for-check-sdk';

let started = false, hasNoteTool = false, error = '';
for await (const event of streamAgentSession('Hi', async () => {})) {
  if (event.type === 'session') {
    started = true;
    hasNoteTool = !!event.availableTools?.includes(SESSION_NOTE_TOOL);
  }
  if (event.type === 'error') error = event.message ?? '';
}
const ok = started && hasNoteTool && /invalid api key/i.test(error);
console.log(`[check] ${ok ? 'OK' : 'FAILED'}: started=${started}, hasNoteTool=${hasNoteTool}, error="${error}"`);
process.exit(ok ? 0 : 1);
