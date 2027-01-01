# Spirit Level

A minimal bubble spirit level for Android.

A circle fills the screen and a bubble floats toward whichever side of the
phone is raised. Lay the phone flat and the bubble sits in the centre ring;
stand it on its edge and the bubble rests against the rim. The total
inclination is shown in whole degrees.

- Rings mark 30° and 60° of tilt; the rim is 90°.
- The bubble and readout turn green within 1° of level.

## Building

```sh
./gradlew assembleDebug
```

The APK lands in `app/build/outputs/apk/debug/`. Requires JDK 17+ and the
Android SDK.

Every push to `main` builds an APK in GitHub Actions (download it from the
workflow run's artifacts). Pushing a `v*` tag attaches the APK to a GitHub
release.

## License

[MIT](LICENSE)
