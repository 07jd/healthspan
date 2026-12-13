## Build

```bash
./gradlew assembleDebug
```

or (needs a jks key)

```bash
./gradlew assembleRelease \
  -Pandroid.injected.signing.store.file=/path/to/key.jks \
  -Pandroid.injected.signing.store.password=<store_password> \
  -Pandroid.injected.signing.key.alias=<key_alias> \
  -Pandroid.injected.signing.key.password=<key_password>
```
