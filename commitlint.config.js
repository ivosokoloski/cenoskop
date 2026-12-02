// Conventional Commits with the types agreed in docs/plan.md (step 8).
export default {
  extends: ['@commitlint/config-conventional'],
  rules: {
    'type-enum': [
      2,
      'always',
      ['feat', 'fix', 'refactor', 'test', 'docs', 'chore', 'ci', 'perf', 'db'],
    ],
  },
}
