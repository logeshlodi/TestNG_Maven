# Contributing

This is a personal learning repository, but fixes and new examples are welcome.

## Before you start

- Java 21+, and Chrome or Firefox for browser examples. See [docs/SETUP-AND-TROUBLESHOOTING.md](docs/SETUP-AND-TROUBLESHOOTING.md).
- Open an issue first for larger changes, so we can agree on where the example fits in the
  [learning roadmap](docs/LEARNING-ROADMAP.md).

## Adding an example

1. Put the test in `src/test/java` in the package that matches the topic.
2. Use a well-known public practice page, and open it with `page(liveUrl, localCopy)`
   (`support.Site`). Add a small copy of the parts you use under `src/test/resources/site/<site>/`,
   with the same ids and texts, so the test also passes with `PRACTICE_SITE=local`. List it in
   `docs/LIVE-SITES.md`.
3. Extend `support.BaseTest` for browser tests, use explicit waits, and assert the outcome with AssertJ.
4. Add a Javadoc comment that explains the concept and why it matters.
5. Add the class to the right suite in `TestNG XML Folder/` (usually `offline.xml` or `browser.xml`).
6. Add interview questions to `docs/INTERVIEW-PREP.md` if the topic is new.

## Rules

- No credentials, tokens, personal data or real accounts anywhere in the repo. Read them with
  `config.Settings` from environment variables.
- No copyrighted images, text or code you don't have the right to share.
- Keep examples simple enough for a beginner; show the enterprise way next to it where it helps.

## Checks

```bash
./mvnw verify                                         # offline suite
./mvnw test -Dsuite="TestNG XML Folder/browser.xml"  # browser suite
```

CI runs both, plus the Grid suite, on every pull request.
