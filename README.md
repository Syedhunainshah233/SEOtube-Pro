
## Release signing
GitHub Actions signs `SEOtube-Pro-release.aab` with the upload key when the `KEYSTORE_BASE64`, `KEYSTORE_PASSWORD` and `KEY_ALIAS` secrets are set. All builds use Google test ads until `USE_REAL_ADS=true` in `gradle.properties`.
