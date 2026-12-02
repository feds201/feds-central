export interface Sender {
  nickname?: string | null; // server nickname, when they have one
  globalName?: string | null; // Discord display name
  username: string;
  id: string;
}

/**
 * First line of every message sent to the agent, so session transcripts record who said what
 * (a thread can have several people in one session).
 */
export function formatSender(s: Sender): string {
  const name = s.nickname || s.globalName || s.username;
  return `[From: ${name} (@${s.username}, Discord ID ${s.id})]`;
}
