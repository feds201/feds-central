import { describe, expect, it } from 'vitest';
import { formatSender } from './sender.js';

describe('formatSender', () => {
  it('uses the server nickname when there is one', () => {
    expect(formatSender({ nickname: 'Kun', globalName: 'Kun H', username: 'gm.5.h', id: '42' }))
      .toBe('[From: Kun (@gm.5.h, Discord ID 42)]');
  });

  it('falls back to the display name, then the username', () => {
    expect(formatSender({ nickname: null, globalName: 'Kun H', username: 'gm.5.h', id: '42' }))
      .toBe('[From: Kun H (@gm.5.h, Discord ID 42)]');
    expect(formatSender({ username: 'gm.5.h', id: '42' }))
      .toBe('[From: gm.5.h (@gm.5.h, Discord ID 42)]');
  });

  it('treats an empty nickname as missing', () => {
    expect(formatSender({ nickname: '', globalName: '', username: 'gm.5.h', id: '42' }))
      .toBe('[From: gm.5.h (@gm.5.h, Discord ID 42)]');
  });
});
