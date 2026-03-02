# AGENTS.md

## Code Style
- Write concise, readable, and maintainable code.
- Ensure comprehensive test coverage for all features and bug fixes.
- Follow idiomatic Scala style and best practices.
- Prefer functional programming principles: immutability, pure functions, and type safety.
- Avoid usage of `ǹull` and `try`, use `Option`, `Either`, or `Try` instead for error handling.
- For Scala unit tests, use BDD-style with nested descriptions: `"myMethod" should "do something specific" in { ... }`

## Project Specifics
- When asked for a ticket reference starting with `PJASC`, always use Atlassian tools to find and reference the ticket.
- When creating git branches, use the following naming conventions where xxxx denotes the Jira issue number:
  - `bugfix/PJASC-xxxx-description`
  - `feature/PJASC-xxxx-description`
  - `refactor/PJASC-xxxx-description`
- make sure to run `scalafmtAll` and `scalafixAll` before every commit (unless already configured with pre-commit hooks)
- for Scala unit tests, use the should matcher style
- When asked to implement an issue / ticket, make sure to also create the remote branch, but the commits and open a draft PR to `develop`

## General hints
- Always ask for clarification if the requirements are not clear.
- When implementing a feature, consider edge cases and potential failure points.
- Do not change files outside the current repository unless explicitly instructed to do so.
