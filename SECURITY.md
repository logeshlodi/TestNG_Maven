# Security policy

This repository is a learning project. It holds no production code or services, but it must never
hold secrets.

## Reporting a problem

If you find a credential, token or personal data in the repository or its history, please report it
privately with GitHub's **Report a vulnerability** form on the Security tab. If that form isn't
available, open an issue that says only that you found a security problem, without the details, and
ask for a private way to share them.

## For contributors

- Read credentials with `config.Settings` from environment variables or CI secrets.
- If a secret is committed by mistake, rotate it at its source first. Deleting it from the code does
  not remove it from git history.
