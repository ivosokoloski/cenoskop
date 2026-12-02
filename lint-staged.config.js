// Runs only on staged files (docs/plan.md, step 8).
import path from 'node:path'
const mvnw = process.platform === 'win32' ? 'backend/mvnw.cmd' : './backend/mvnw'

// Spotless takes one regex (-DspotlessFiles) that selects which files to format.
const escapeRegex = (s) => s.replace(/\W/g, '\\$&')

export default {
  'backend/**/*.java': (files) => {
    const regex = files.map((f) => escapeRegex(path.normalize(f))).join('|')
    return `${mvnw} -q -f backend/pom.xml spotless:apply -DspotlessFiles=${regex}`
  },
  'frontend/**/*.{ts,tsx}': ['pnpm --dir frontend exec eslint --fix', 'prettier --write'],
  'frontend/**/*.{css,json}': ['prettier --write'],
}
