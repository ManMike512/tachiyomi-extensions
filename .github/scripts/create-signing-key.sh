#!/usr/bin/env bash
# Creates the extension signing key and stores it in the repository's Actions secrets.
# Run once, on your own computer. Needs openssl and a logged-in gh.
set -euo pipefail

REPO="ManMike512/tachiyomi-extensions"
KEY_DIR="${1:-$HOME/tachiyomi-signing-key}"
ALIAS="extensions"

if [ -e "$KEY_DIR" ]; then
  echo "$KEY_DIR already exists; not replacing the key." >&2
  exit 1
fi
umask 077
mkdir -p "$KEY_DIR"
cd "$KEY_DIR"

openssl rand -hex 24 | tr -d '\r\n' > password.txt
PASSWORD=$(cat password.txt)
export PASSWORD
MSYS_NO_PATHCONV=1 openssl req -x509 -newkey rsa:4096 -sha256 -days 36500 -subj "/CN=ManMike512" \
  -keyout key.pem -out cert.pem -passout file:password.txt
openssl pkcs12 -export -inkey key.pem -in cert.pem -name "$ALIAS" -out signingkey.jks \
  -passin env:PASSWORD -passout env:PASSWORD
rm key.pem

if [ "${SKIP_SECRETS:-}" != "1" ]; then
  openssl base64 -A -in signingkey.jks | gh secret set SIGNING_KEY --repo "$REPO"
  gh secret set KEY_STORE_PASSWORD --repo "$REPO" < password.txt
  gh secret set KEY_PASSWORD --repo "$REPO" < password.txt
  printf %s "$ALIAS" | gh secret set ALIAS --repo "$REPO"
fi

echo "Key and password saved in $KEY_DIR. Back up this folder somewhere safe and private."
