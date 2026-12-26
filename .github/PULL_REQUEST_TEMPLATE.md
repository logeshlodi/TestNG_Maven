## What changes

Before:

After:

## Why

## Checks

- [ ] `./mvnw verify` passes (offline suite)
- [ ] `./mvnw test -Dsuite="TestNG XML Folder/browser.xml"` passes, if browser code changed
- [ ] No credentials, tokens or personal data added
- [ ] New browser examples open a live practice page with a local copy (`support.Site`), assert their result, and are in a suite
- [ ] Docs updated (roadmap, interview prep) if a topic was added
