# Commit guidelines

Follow the Conventional Commits specification when writing commit messages.

## Format

`<type>(<optional-scope>): <description>`

## Rules

- Write commit descriptions in Portuguese.
- Use ASCII characters only. Do not use accents, cedillas, or emojis.
- Use verbs in the third-person singular of the present indicative
  (e.g., adiciona, corrige, implementa, remove, atualiza).
- Use lowercase characters in commit descriptions, except when referencing class names or filenames that contain
uppercase letters.- Keep descriptions concise, clear, and meaningful.
-  Only use a scope when it provides meaningful context that cannot be inferred from the commit description. Otherwise, omit it.
- Keep commit types and scopes in English.
- Avoid combining unrelated changes into the same commit.

## Commit types

- `feat`: introduces a new feature.
- `fix`: fixes a bug.
- `refactor`: restructures code without changing its behavior.
- `docs`: changes documentation only.
- `test`: adds or updates tests.
- `style`: changes formatting without affecting code behavior.
- `perf`: improves performance.
- `build`: changes the build system or dependencies.
- `ci`: changes CI/CD configuration.
- `chore`: performs miscellaneous maintenance tasks.
- `revert`: reverts a previous commit.