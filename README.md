# Vanishing Animals

A color matching game for the Meta (Facebook) Portal. An animal sits in a circle of light. Mix
red, green and blue until the background matches the animal, and it disappears, leaving only its
eyes and toenails.

It is a one-player Android app inspired by a museum exhibit about mixing light. It needs no
account, internet connection or permissions.

**[Play it in your browser](https://al8.github.io/vanishing-animals/mockup.html)**, no Portal needed.

[![A green elephant on a white background, with red, green and blue bars at the right](docs/start.png)](https://al8.github.io/vanishing-animals/mockup.html)

## How to play

1. **Mix the background.** Drag the bars for big changes. Tap **+** or **−** to move one level, or
   hold to go faster. Each color has 256 levels.
2. **Hold to compare** when you think you have a match. Yellow dots show the animal's real color,
   and your score is locked in.
3. **Keep adjusting if you like.** The smaller "Now" score follows your changes, but your locked
   score stays the same. You can hold Compare with one finger and mix with another.
4. **Tap New animal** for the next round. The background keeps its last color.

| Comparing | An exact match |
|---|---|
| ![Yellow dots on each bar mark the elephant's real color, with a score of 65%](docs/compare.png) | ![Only the elephant's eye and toenails remain, with a score of 100%](docs/win.png) |

### Scoring

Press and hold your score to see how it was calculated.

![A card listing your level, the goal, the difference and the points for each color](docs/score.png)

Each color earns `100 − 100 × √(off by ÷ 255)` points, and your score is the average of the three,
rounded down. The square root makes the last few levels count most: being 10 off in every color
scores 80%, and only an exact match scores 100%.

## Install on a Portal

You need:

- A touchscreen Portal running Android 9 or later. Tested only on a first-generation 10-inch Portal
  (model `Portal`, 1280×800). The layout is made for that screen size, and Portal TV is not
  supported because the game needs touch.
- A USB-C cable that carries data.
- A computer with `adb`, from Google's
  [platform-tools](https://developer.android.com/tools/releases/platform-tools). On a Mac with
  [Homebrew](https://brew.sh): `brew install --cask android-platform-tools`

### 1. Turn on ADB on the Portal

1. On the Portal, open **Settings > Debug** and tap **ADB Enabled**. Enter your PIN if asked.
2. Connect the Portal to your computer with the USB-C cable.
3. Tap **Allow** on the Portal when it asks whether to trust the computer.
4. Check the connection. Your Portal should be listed as `device`:

   ```sh
   adb devices
   ```

See [Meta's Portal setup guide](https://developers.meta.com/horizon/documentation/android-apps/portal-setup)
if you don't see these options.

### 2. Download and install

1. Download
   [`vanishing-animals.apk`](https://github.com/al8/vanishing-animals/releases/latest/download/vanishing-animals.apk)
   from the latest release.
2. In a terminal, go to the folder it downloaded to and run:

   ```sh
   adb install -r vanishing-animals.apk
   ```

Repeat both steps to install an update.

### 3. Open the game

Open **Vanishing Animals** from your Portal's app list, or start it from the computer:

```sh
adb shell am start -n com.vanishinganimals/.MainActivity
```

The tested Portal uses the Lawnchair launcher, set up with
[unmetaportal](https://github.com/fcjr/unmetaportal). If your home screen doesn't show the game,
use the command above or install a launcher.

### Uninstall

```sh
adb uninstall com.vanishinganimals
```

## Troubleshooting

- **`unauthorized` in `adb devices`:** unlock the Portal and tap **Allow**, or reconnect the cable.
- **No device listed:** try another cable, since some only charge, and check that ADB is still on.
- **`SDK location not found`:** when building from source, set `ANDROID_HOME` as shown below.
- **`INSTALL_FAILED_UPDATE_INCOMPATIBLE`:** the installed copy was built on a different
  computer from the new one, for example when switching between the download and your own build.
  Uninstall it, then install again.

## Build from source

You need Java 17 and the Android SDK with platform 36 and build-tools 36.0.0. On a Mac with
Homebrew:

```sh
brew install openjdk@17
brew install --cask android-commandlinetools

export JAVA_HOME="$(brew --prefix)/opt/openjdk@17"
export ANDROID_HOME="$(brew --prefix)/share/android-commandlinetools"
"$ANDROID_HOME/cmdline-tools/latest/bin/sdkmanager" "platforms;android-36" "build-tools;36.0.0"
```

On other systems, set `JAVA_HOME` and `ANDROID_HOME` to your own Java 17 and Android SDK folders.

Then, in the same terminal, build the app and install it on the connected Portal:

```sh
./gradlew installDebug
```

## Development

The app is plain Java with no runtime libraries.

- [`Game.java`](app/src/main/java/com/vanishinganimals/Game.java): rules and scoring
- [`StageView.java`](app/src/main/java/com/vanishinganimals/StageView.java): the circle and animal
- [`BarView.java`](app/src/main/java/com/vanishinganimals/BarView.java): the color bars
- [`MainActivity.java`](app/src/main/java/com/vanishinganimals/MainActivity.java): buttons, scores and popup
- [`mockup.html`](mockup.html): the design mockup, playable in a browser (hold **C** to compare)

Run the tests with `./gradlew testDebugUnitTest`.

---

An independent project, not affiliated with or endorsed by Meta. Released under the [MIT License](LICENSE).
