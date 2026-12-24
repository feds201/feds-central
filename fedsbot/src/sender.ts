export interface Sender {
  nickname?: string | null; // server nickname, when they have one
  globalName?: string | null; // Discord display name
  username: string;
  id: string;
}

export const senderName = (s: Sender): string => s.nickname || s.globalName || s.username;

/**
 * First line of every message sent to the agent, so session transcripts record who said what
 * (a thread can have several people in one session).
 */
export function formatSender(s: Sender): string {
  return `[From: ${senderName(s)} (@${s.username}, Discord ID ${s.id})]`;
}
