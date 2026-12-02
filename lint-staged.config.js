// Runs only on staged files (docs/plan.md, step 8). Java formatting (Spotless) is added in A3.
export default {
  'frontend/**/*.{ts,tsx}': [
    'pnpm --dir frontend exec eslint --fix',
    'prettier --write',
  ],
  'frontend/**/*.{css,json}': ['prettier --write'],
}
