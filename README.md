# ManMike512's extensions

A supplementary extension repository for [Komikku](https://github.com/komikku-app/komikku),
[Mihon](https://github.com/mihonapp/mihon) and compatible forks. It only contains my own extensions, so add
it next to your main extension repository.

## How to add the repo

Copy and paste this URL into the app's extension repository settings:

```
https://github.com/ManMike512/tachiyomi-extensions/raw/repo/index.pb
```

## Adding an extension

Each extension lives in `src/<lang>/<name>/`. See
[Using ext-bootstrap.py](docs/extension-module.md#using-ext-bootstrappy) to create one. Pushing it to `main`
builds, signs and publishes it.

Don't reuse a `<lang>/<name>` pair that another repository you use already has: both would get the same package
name but different signatures, and Android can't install one over the other.

## Signing key

Builds are signed with a key stored in the repository's Actions secrets. `.github/scripts/create-signing-key.sh`
creates the key and sets the secrets. Back up the generated files: without them, installed extensions can't be
updated.

## Credits

Based on [yuzono/tachiyomi-extensions](https://github.com/yuzono/tachiyomi-extensions) and
[keiyoushi/extensions-source](https://github.com/keiyoushi/extensions-source).

## License

    Copyright 2015 Javier Tomás

    Licensed under the Apache License, Version 2.0 (the "License");
    you may not use this file except in compliance with the License.
    You may obtain a copy of the License at

    http://www.apache.org/licenses/LICENSE-2.0

    Unless required by applicable law or agreed to in writing, software
    distributed under the License is distributed on an "AS IS" BASIS,
    WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
    See the License for the specific language governing permissions and
    limitations under the License.

## Disclaimer

This project does not have any affiliation with the content providers available.

This project is not affiliated with Komikku/Mihon/Tachiyomi. Don't ask for help about these extensions at the
official support means of Komikku/Mihon/Tachiyomi. All credits to the codebase goes to the original contributors.

The developer of this application does not have any affiliation with the content providers available.
