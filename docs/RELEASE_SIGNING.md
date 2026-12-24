# Apex release signing

Official Apex APKs must be signed with the project's permanent Apex release key. Development CI APKs are not the release signing identity.

## Create the release keystore

Create the keystore on a trusted computer and store a secure offline backup. Do not commit the keystore or its passwords.

```bash
keytool -genkeypair -v \
  -keystore apex-release.jks \
  -alias apex-release \
  -keyalg RSA \
  -keysize 4096 \
  -validity 10000
```

Keep the keystore password, key password, and alias. Losing the keystore means future APKs cannot update installations signed with that key.

## Add GitHub Actions secrets

Open the Apex repository's **Settings → Secrets and variables → Actions** and create these repository secrets:

| Secret | Value |
| --- | --- |
| `APEX_KEYSTORE_BASE64` | Base64-encoded contents of `apex-release.jks` |
| `APEX_KEYSTORE_PASSWORD` | Keystore password |
| `APEX_KEY_ALIAS` | `apex-release` (or the alias chosen during key creation) |
| `APEX_KEY_PASSWORD` | Key password |

On Linux or Termux, print the Base64 keystore value with:

```bash
base64 < apex-release.jks | tr -d '\n'
```

Paste that output directly into the `APEX_KEYSTORE_BASE64` GitHub secret. Do not paste the keystore or any passwords into issues, pull requests, source files, or chat messages.

## Publish a release

After the release workflow is on `main`, the release commit is merged, and all four secrets are configured, create and push a version tag from the approved `main` commit:

```bash
git checkout main
git pull --ff-only
git tag -a v1.0.0 -m "Apex 1.0.0"
git push origin v1.0.0
```

The Apex Release workflow verifies that the tag points to a commit already on `main`, builds the GitHub Release flavor, verifies each APK signature, and publishes the APKs to the GitHub Release.

## Installing the first signed release

Development APKs may use a different signing key from the permanent release key. Android will reject an in-place update when the signatures differ. Back up Apex data inside the app, uninstall the development build, install the signed release, and restore the backup. Files already saved in public download folders are not removed by uninstalling the app.
