# TestNG_Maven
## Running the Sauce Labs example

`gridScript.JqueryUi` runs on Sauce Labs and reads its credentials from the
environment, so no key lives in the code. Set them before running:

```bash
export SAUCE_USERNAME=your-sauce-username
export SAUCE_ACCESS_KEY=your-sauce-access-key
mvn test -Dtest=JqueryUi
```

You can also pass them as `-DSAUCE_USERNAME=... -DSAUCE_ACCESS_KEY=...`. In CI,
store both as secrets. Without them the test is skipped.
