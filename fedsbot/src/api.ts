import express, { Request, Response } from 'express';
import crypto from 'crypto';
import { execSync, spawn } from 'child_process';

export function createServer(port: number, webhookSecret: string) {
  const app = express();

  // GitHub webhook — raw body for HMAC verification
  app.post(
    '/webhook/github',
    express.raw({ type: 'application/json' }),
    (req: Request, res: Response) => {
      const signature = req.headers['x-hub-signature-256'] as string;
      if (!signature) {
        res.status(401).json({ error: 'Missing signature' });
        return;
      }

      const body = req.body as Buffer;
      const expected =
        'sha256=' +
        crypto.createHmac('sha256', webhookSecret).update(body).digest('hex');

      if (
        signature.length !== expected.length ||
        !crypto.timingSafeEqual(Buffer.from(signature), Buffer.from(expected))
      ) {
        res.status(401).json({ error: 'Invalid signature' });
        return;
      }

      const payload = JSON.parse(body.toString());

      if (payload.ref !== 'refs/heads/main') {
        res.json({ status: 'ignored', reason: 'not main branch' });
        return;
      }

      console.log('Received push to main, updating...');

      try {
        const oldHead = execSync('git rev-parse HEAD').toString().trim();
        execSync('git fetch origin main');
        execSync('git reset --hard');
        execSync('git clean -fd');
        execSync('git checkout main');
        execSync('git reset --hard origin/main');
        const newHead = execSync('git rev-parse HEAD').toString().trim();

        if (oldHead !== newHead) {
          const changedFiles = execSync(
            `git diff --name-only ${oldHead} ${newHead} -- fedsbot/`
          ).toString().trim();

          if (changedFiles) {
            console.log('fedsbot files changed, reinstalling and restarting...');
            execSync('npm install', { cwd: 'fedsbot' });
            // Restart in background — this process will be killed by the restart
            spawn('sh', ['-c', 'sleep 1 && rc-service fedsbot restart'], {
              detached: true,
              stdio: 'ignore',
            }).unref();
          }
        }

        res.json({ status: 'updated', oldHead, newHead });
      } catch (err) {
        console.error('Webhook update failed:', err);
        res.status(500).json({ error: 'Update failed' });
      }
    }
  );

  const server = app.listen(port, () => {
    console.log(`Express server listening on port ${port}`);
  });

  return server;
}
