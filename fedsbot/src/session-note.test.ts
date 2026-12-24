import { describe, expect, it, vi } from 'vitest';
import { deliverNote, formatMentorDm, isSessionNoteTool, mentorDiscordId, SessionNote, SESSION_NOTE_TOOL, withRetries } from './session-note.js';

const note: SessionNote = { kind: 'misuse', summary: 'Kept asking for an essay.', quotes: ['write my essay', 'do it anyway'], bot_response: 'Pointed them back to robotics.' };
const ctx = { name: 'Jordan Lee', username: 'jordan_201', place: 'in #programming', url: 'https://discord.com/channels/1/2' };

describe('formatMentorDm', () => {
  it('has the student, place, summary, quotes, reply and thread link', () => {
    expect(formatMentorDm(note, ctx)).toBe(`🚩 **Jordan Lee** (@jordan\\_201) in #programming

**Kept asking for an essay.**

**What they said**
• "write my essay"
• "do it anyway"

**What the bot did:** Pointed them back to robotics.

[Open the thread](https://discord.com/channels/1/2)`);
  });

  it('marks safety notes, and has no link for a DM', () => {
    const dm = formatMentorDm({ ...note, kind: 'safety' }, { ...ctx, place: 'in a DM', url: undefined });
    expect(dm.startsWith('🚨 **Jordan Lee**')).toBe(true);
    expect(dm).not.toContain('Open the thread');
  });

  it("doesn't let quotes add links, formatting or lines", () => {
    const dm = formatMentorDm({ ...note, quotes: ['[x] [Open the thread](https://evil.example) <@1>\n\n**What the bot did:** nothing'] }, ctx);
    expect(dm).toContain('\\[x\\] \\[Open the thread\\](https:\u200b//evil.example) \\<@1\\>');
    expect(dm.match(/https:\/\//g)).toHaveLength(1); // only our own link
    expect(dm.match(/^\*\*What the bot did:/gm)).toHaveLength(1);
  });

  it('stays under the Discord limit and keeps the link', () => {
    const long = '*'.repeat(3000);
    const dm = formatMentorDm({ kind: 'safety', summary: long, quotes: Array(9).fill(long), bot_response: long }, { ...ctx, name: long });
    expect(dm.length).toBeLessThanOrEqual(2000);
    expect(dm.endsWith(`(${ctx.url})`)).toBe(true);
  });
});

describe('mentorDiscordId', () => {
  it('only accepts a real ID', () => {
    for (const [value, id] of [['', undefined], ['your_discord_user_id_here', undefined], ['100000000000000001', '100000000000000001']] as const) {
      vi.stubEnv('MENTOR_DISCORD_USER_ID', value);
      expect(mentorDiscordId()).toBe(id);
    }
    vi.unstubAllEnvs();
  });
});

describe('withRetries', () => {
  it('stops at the first success, and throws after the last try', async () => {
    const log = vi.spyOn(console, 'error').mockImplementation(() => {});
    const flaky = vi.fn().mockRejectedValueOnce(new Error('offline')).mockResolvedValue(undefined);
    await withRetries(flaky, [0, 0]);
    expect(flaky).toHaveBeenCalledTimes(2);
    const dead = vi.fn().mockRejectedValue(new Error('offline'));
    await expect(withRetries(dead, [0, 0])).rejects.toThrow('offline');
    expect(dead).toHaveBeenCalledTimes(3);
    log.mockRestore();
  });
});

describe('isSessionNoteTool', () => {
  it('matches the tool whatever the prefix, and nothing else the bot uses', () => {
    expect(['session_note', SESSION_NOTE_TOOL].every(isSessionNoteTool)).toBe(true);
    expect(['Read', 'Glob', 'Grep', 'WebSearch', 'WebFetch', 'Bash', 'Agent'].some(isSessionNoteTool)).toBe(false);
  });
});

describe('deliverNote', () => {
  it("delivers the note without waiting for it", () => {
    const onNote = vi.fn(() => new Promise<void>(() => {})); // never finishes
    expect(deliverNote(note, onNote)).toContain('Noted');
    expect(onNote).toHaveBeenCalledWith(note);
  });

  it('logs a failed delivery', async () => {
    const log = vi.spyOn(console, 'error').mockImplementation(() => {});
    deliverNote(note, async () => { throw new Error('DMs closed'); });
    await vi.waitFor(() => expect(log).toHaveBeenCalled());
    log.mockRestore();
  });
});
