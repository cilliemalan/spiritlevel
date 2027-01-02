# Spirit Level

A minimal bubble spirit level for Android.

A circle fills the screen and a bubble floats toward whichever side of the
phone is raised. The readout, in whole degrees, measures against whichever
plane the phone is nearest to:

- **Lying flat** (face up or face down): the readout is how far the surface
  is from horizontal, and the bubble sits in the centre ring when it is level.
  Rings mark 15° and 30° of tilt; the rim is 45°.
- **Standing on an edge** (any of the four): the readout is the inclination
  along that edge. The bubble stays on the rim and sits between the tick
  marks when the edge is level. Leaning the screen forwards or backwards
  changes neither, and the readout turns to stay upright.

The bubble, its target and the readout turn green within 1° of level.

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
