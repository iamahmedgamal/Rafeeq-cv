# android/ — the native CV app (lane B)

Kotlin core resolver + Compose app, one ABI (arm64-v8a), native Typst engine over JNI.

## Building

```sh
export ANDROID_HOME=$HOME/android-sdk JAVA_HOME=$HOME/jdk17
~/gradle-7.6.4/bin/gradle :app:assembleRelease \
  -PcontractsDir=$HOME/work/contracts \
  -PnativeSoDir=/tmp/nativeso
```

The two properties below are **required** for the unit suite, not optional. Without them three
PDF-import tests fail because they cannot find lane D's test data — that is an invocation fault,
not a regression:

```sh
~/gradle-7.6.4/bin/gradle :app:testDebugUnitTest \
  -PcontractsDir=$HOME/work/contracts \
  -PimporterDir=$HOME/work/laned62g/kotlin/tests \
  -PimportFixturesDir=$HOME/work/laned62g/fixtures-lane-a \
  -PnativeSoDir=/tmp/nativeso
```

## Signing

**No keystore and no signing.properties are in this repository, on purpose.** A release build
therefore needs a keystore supplied from outside: put `local-release.jks` and `signing.properties`
(a `storePassword=` line) in `keystore/` and run `scripts/sign-apk.sh`, or sign with whatever key
the release line uses. The published APK is signed by certificate
`e4282569a15673d62c570b054c43c4a9bfe0ce099bece926f8d5973615d17684`; a different key breaks
updates over an installed copy.

## Template and fonts

`app/src/main/assets/pdf/template.typ` must match the engine's template byte for byte, and its
sha256 must equal `Engine.kt`'s `TEMPLATE_SHA_PREFIX` (first 12 chars). A template change is **two
files**: `template.typ` and the engine's `template.typ.sha256` lock, or every engine render
hard-fails with "refusing to render a stale or edited template".

## What is not proved here

Nothing in this tree has run on a device. The arm64 library has never executed; JNI is proved only
on an x86_64 host build of the same library. PDF import and picker feel are unproven on a phone.
