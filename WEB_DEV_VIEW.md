# Running the docs site locally

The `website/` directory is a Docusaurus 3 site. It is not deployed anywhere
(no GitHub Pages, no hosting) — this repo stays private until the paper
decision, and the only way to view the site is to run it locally.

## Prerequisites

- Node.js >= 20 (`node -v` to check)
- npm (comes with Node)
- Access to this repo (it's private — you must be a collaborator to `git
  clone` it, or be handed a copy of the `website/` folder directly)

## Run it

```bash
cd website
npm install
npm start
```

This starts a hot-reloading dev server at `http://localhost:3000/sensorimotor-stickies/`.
Edits to files under `website/docs/`, `website/src/`, etc. show up
immediately without a restart.

## Production-like preview

To check exactly what a real deployment would look like (fully built static
files, not the dev server):

```bash
cd website
npm run build
npm run serve
```

Serves the built site at `http://localhost:3000/sensorimotor-stickies/` (add
`-- --port <N>` to either command to use a different port).

## Notes

- `npm run typecheck` runs the TypeScript checker across the site source.
- The site has `noIndex: true` set in `docusaurus.config.ts` and a
  disallow-all `website/static/robots.txt` — leftover from an earlier plan to
  host on GitHub Pages. Harmless for local use; safe to ignore.
- If a build ever needs to happen in CI or on someone else's machine and
  something doesn't match this file, prefer fixing the discrepancy over
  reinterpreting these steps — `website/package.json` is the source of truth
  for available scripts.
