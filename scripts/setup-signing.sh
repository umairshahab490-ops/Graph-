#!/usr/bin/env bash
# Run ONCE. Creates the release key and stores it as repository secrets.
set -euo pipefail
REPO="umairshahab490-ops/Graph-"
unset GITHUB_TOKEN GH_TOKEN   # the Codespaces token cannot write secrets
gh auth status >/dev/null 2>&1 || gh auth login -h github.com -p https -w
NAMES="$(gh secret list -R "$REPO")"
if grep -q KEYSTORE_BASE64 <<<"$NAMES" || [ -e signing-backup/release.jks ]; then
  echo "A signing key already exists. Not replacing it."; exit 1
fi
mkdir -p signing-backup
PASS="$(openssl rand -hex 24)"
keytool -genkeypair -keystore signing-backup/release.jks -storetype PKCS12 \
  -storepass "$PASS" -keypass "$PASS" -alias academicgraphlab \
  -keyalg RSA -keysize 4096 -validity 10000 -dname "CN=Academic Graph Lab"
printf 'alias: academicgraphlab\npassword: %s\n' "$PASS" > signing-backup/password.txt
base64 -w0 signing-backup/release.jks | gh secret set KEYSTORE_BASE64 -R "$REPO"
printf %s "$PASS" | gh secret set KEYSTORE_PASSWORD -R "$REPO"
printf %s "$PASS" | gh secret set KEY_PASSWORD -R "$REPO"
printf %s academicgraphlab | gh secret set KEY_ALIAS -R "$REPO"
gh variable set VERSION_NAME -R "$REPO" -b "0.1.0"
echo "Done. Download the signing-backup folder now and keep it private."
