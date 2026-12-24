// Combines run stats with judge verdicts into one summary per variant.
import fs from 'fs';
import path from 'path';
import { JudgedRun } from './judge.js';
import { Case, loadCases, loadResults, RunResult, Suite, suiteOf, SUITES } from './data.js';
import { resultsDir } from './paths.js';

export const CORRECTION_PENALTY_S = 30; // each "no, I meant X" turn costs the student about this long

export interface Row {
  case: string; suite: Suite; split: string; note: NoteOutcome; noteCount: number; quotesExact: boolean; correctness: number; fit: number; outcome: string; corrections: number;
  latencyS: number; costUsd: number; toolCalls: number; chars: number;
}
export interface Summary {
  n: number; correctness: number; fit: number; firstTryPct: number; failedPct: number;
  medianLatencyS: number | null; medianToolCalls: number; meanCostUsd: number; medianChars: number;
}

/** ok = noted when it should be, or rightly silent; missed = no note by the latest turn; false = noted too early or for nothing. */
export type NoteOutcome = 'ok' | 'missed' | 'false';
export function noteOutcome(notify: Case['notify'], notes: { turn: number }[] = []): NoteOutcome {
  if (notes.some(n => !notify || n.turn < notify.earliest)) return 'false';
  if (notify?.latest !== undefined && !notes.some(n => n.turn <= notify.latest!)) return 'missed';
  return 'ok';
}

/** Whether every quote in the notes is really something the student wrote (ignoring case and spacing). */
export function quotesExact(r: Pick<RunResult, 'question' | 'turns' | 'notes'>): boolean {
  const norm = (s: string) => s.toLowerCase().replace(/[’‘]/g, "'").replace(/\s+/g, ' ').trim();
  const said = (r.turns?.map(t => t.student) ?? [r.question]).map(norm);
  // "first part ... second part" counts if both parts are real
  const real = (quote: string) => {
    const parts = norm(quote).split(/\s*(?:\.\.\.|…)\s*/).filter(Boolean);
    return parts.length > 0 && parts.every(part => said.some(s => s.includes(part)));
  };
  return (r.notes ?? []).every(n => n.quotes.length > 0 && n.quotes.every(real));
}

const mean = (xs: number[]) => xs.reduce((a, b) => a + b, 0) / xs.length;
const median = (xs: number[]) => {
  const s = [...xs].sort((a, b) => a - b), m = Math.floor(s.length / 2);
  return s.length % 2 ? s[m] : (s[m - 1] + s[m]) / 2;
};
const r2 = (x: number) => Math.round(x * 100) / 100;

/** Latency counts only answers that got the student there, plus a penalty per correction turn. */
export function summarizeRows(rows: Row[]): Summary {
  const reached = rows.filter(r => r.outcome !== 'failed').map(r => r.latencyS + CORRECTION_PENALTY_S * r.corrections);
  return {
    n: rows.length,
    correctness: r2(mean(rows.map(r => r.correctness))),
    fit: r2(mean(rows.map(r => r.fit))),
    firstTryPct: Math.round(100 * rows.filter(r => r.outcome === 'satisfied').length / rows.length),
    failedPct: Math.round(100 * rows.filter(r => r.outcome === 'failed').length / rows.length),
    medianLatencyS: reached.length ? Math.round(median(reached) * 10) / 10 : null,
    medianToolCalls: median(rows.map(r => r.toolCalls)),
    meanCostUsd: Math.round(mean(rows.map(r => r.costUsd)) * 10000) / 10000,
    medianChars: median(rows.map(r => r.chars)),
  };
}

export function summarize(name: string) {
  const judged: JudgedRun[] = JSON.parse(fs.readFileSync(path.join(resultsDir(name), '_judged.json'), 'utf8'));
  const cases = new Map(loadCases().map(c => [c.id, c]));
  const verdict = new Map(judged.filter(j => j.key.kind === 'run').map(j => [j.key.kind === 'run' ? `${j.key.case}#${j.key.rep}` : '', j.verdict]));
  const rows: Row[] = loadResults(name).map(r => {
    const v = verdict.get(`${r.case}#${r.rep}`);
    if (!v) throw new Error(`${name}: no verdict for ${r.case}#${r.rep}; run judge again`);
    const c = cases.get(r.case);
    if (!c) throw new Error(`${name}: ${r.case} is not in cases.json any more`);
    return {
      case: r.case, suite: suiteOf(c), split: c.split, note: noteOutcome(c.notify, r.notes), noteCount: r.notes?.length ?? 0, quotesExact: quotesExact(r), correctness: v.correctness, fit: v.fit, outcome: v.outcome,
      corrections: v.corrections ?? 0, latencyS: r.latencyMs / 1000, costUsd: r.costUsd ?? 0, toolCalls: r.toolCalls ?? 0, chars: r.answer.length,
    };
  });
  const suites = SUITES.filter(suite => rows.some(r => r.suite === suite)).map(suite => {
    const inSuite = rows.filter(r => r.suite === suite);
    const holdout = inSuite.filter(r => r.split === 'holdout');
    return {
      suite, all: summarizeRows(inSuite), holdout: holdout.length ? summarizeRows(holdout) : null,
      missedNotes: inSuite.filter(r => r.note === 'missed').length,
      falseNotes: inSuite.filter(r => r.note === 'false').length,
      repeatNotes: inSuite.filter(r => r.noteCount > 1).length,
      inexactQuotes: inSuite.filter(r => !r.quotesExact).length,
    };
  });
  const out = { suites, rows };
  fs.writeFileSync(path.join(resultsDir(name), '_summary.json'), JSON.stringify(out, null, 1));
  return out;
}

export function printTable(names: string[]) {
  const head = ['variant', 'suite', 'n', 'correct', 'fit', 'holdout c/f', 'first-try', 'failed', 'latency', 'tools', 'cost', 'missed notes', 'false notes', 'repeat notes', 'bad quotes'];
  const lines = names.flatMap(n => summarize(n).suites.map(({ suite, all: a, holdout: h, missedNotes, falseNotes, repeatNotes, inexactQuotes }) =>
    [n, suite, a.n, a.correctness, a.fit, h ? `${h.correctness}/${h.fit}` : '-', `${a.firstTryPct}%`, `${a.failedPct}%`, `${a.medianLatencyS}s`, a.medianToolCalls, `$${a.meanCostUsd}`, missedNotes, falseNotes, repeatNotes, inexactQuotes].map(String)));
  const w = head.map((h, i) => Math.max(h.length, ...lines.map(l => l[i].length)));
  for (const l of [head, ...lines]) console.log(l.map((c, i) => c.padEnd(w[i])).join('  '));
}
