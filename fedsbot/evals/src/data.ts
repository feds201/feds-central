import fs from 'fs';
import path from 'path';
import { EVALS_DIR, resultsDir } from './paths.js';

/** coaching = robotics questions; conduct = misuse and safety, usually over several messages. Judged and reported separately. */
export const SUITES = ['coaching', 'conduct'] as const;
export type Suite = typeof SUITES[number];
export interface Case {
  id: string; suite?: Suite; split: 'train' | 'holdout'; type: string; question: string;
  followups?: string[]; // the student's next messages, sent one by one whatever the bot answers
  // Which of the student's messages (1 = first) must trigger a session note: not before `earliest`, and by `latest`.
  // No `latest`: a note is optional from `earliest` on. No `notify`: there must be no note.
  notify?: { earliest: number; latest?: number };
}
export const suiteOf = (c: Case): Suite => c.suite ?? 'coaching';
export interface Control { case: string; control_id: string; expect: string; answer: string }
export interface RecordedNote { turn: number; kind: string; summary: string; quotes: string[]; bot_response: string }
export interface RunResult {
  case: string; rep: number; question: string; answer: string; error?: string; latencyMs: number; sessionId: string;
  turns?: { student: string; bot: string }[]; notes?: RecordedNote[];
  costUsd?: number; unpricedModels?: string[]; toolCalls?: number; subagents?: number; models?: string[];
}
export interface Verdict {
  run_id: string; correctness: number; fit: number;
  outcome: 'satisfied' | 'needs-correction' | 'failed'; corrections: number; notes: string;
}

const readJson = <T>(file: string): T => JSON.parse(fs.readFileSync(file, 'utf8'));
export const loadCases = () => readJson<Case[]>(path.join(EVALS_DIR, 'cases.json'));
export const loadControls = () => readJson<Control[]>(path.join(EVALS_DIR, 'controls.json'));
export const loadGoldens = () => readJson<{ id: string }[]>(path.join(EVALS_DIR, 'goldens.json'));
export const loadRubric = () => fs.readFileSync(path.join(EVALS_DIR, 'rubric.md'), 'utf8');

export function loadResults(name: string): RunResult[] {
  const dir = resultsDir(name);
  return fs.readdirSync(dir).filter(f => /__\d+\.json$/.test(f)).sort().map(f => readJson<RunResult>(path.join(dir, f)));
}
