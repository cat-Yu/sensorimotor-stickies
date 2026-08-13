# Running the docs site locally

The `website/` directory is a Docusaurus 3 site. It is deployed to
**https://stickies.catherineyu.com/** via GitHub Pages, built and published
automatically by `.github/workflows/deploy-docs.yml` on every push to `main`
that touches `website/`.

## Prerequisites

- Node.js >= 20 (`node -v` to check)
- npm (comes with Node)

## Run it

```bash
cd website
npm install
npm start
```

This starts a hot-reloading dev server at `http://localhost:3000/`.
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

Serves the built site at `http://localhost:3000/` (add `-- --port <N>` to
either command to use a different port).

## Notes

- `npm run typecheck` runs the TypeScript checker across the site source.
- `website/static/CNAME` pins the custom domain for GitHub Pages — don't
  remove it, or Pages will fall back to `cat-yu.github.io/sensorimotor-stickies/`
  and break the configured `baseUrl: '/'`.
- If a build ever needs to happen in CI or on someone else's machine and
  something doesn't match this file, prefer fixing the discrepancy over
  reinterpreting these steps — `website/package.json` is the source of truth
  for available scripts.
