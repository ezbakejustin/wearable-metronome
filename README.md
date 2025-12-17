# Wearable Metronome

A standalone Wear OS metronome application built with Kotlin and Jetpack Compose.

## Features

- **Adjustable BPM**: Control tempo from 40 to 240 BPM
- **Multiple Output Modes**:
  - Sound Only
  - Vibration Only
  - Sound + Vibration
- **Configurable Vibration Strength**: Adjust vibration intensity on supported devices
- **Clean Wear OS UI**: Built with Jetpack Compose for Wear OS
- **Low-latency Audio**: Uses SoundPool for precise timing

## Project Structure

```
app/
├── src/main/
│   ├── java/com/example/wearablemetronome/
│   │   ├── MainActivity.kt           # Main activity with Compose UI
│   │   ├── MetronomeViewModel.kt     # State management and logic
│   │   └── ui/theme/                 # Theme configuration
│   ├── res/
│   │   ├── raw/                      # Audio resources (beep.wav)
│   │   ├── values/                   # Strings and resources
│   │   └── mipmap-*/                 # App icons
│   └── AndroidManifest.xml
└── build.gradle.kts
```

## Setup Instructions

### 1. Add a Beep Sound

The app requires a beep sound file for the metronome tick. You need to add this manually:

1. Create the directory: `app/src/main/res/raw/`
2. Add a short beep sound file named `beep.wav` (or `beep.mp3`)
   - Recommended: 50-100ms duration
   - Format: WAV or MP3
   - Keep file size small for fast loading

You can:
- Record your own beep sound
- Generate one using audio software (e.g., Audacity)
- Download a free beep sound from resources like freesound.org
- Use an online tone generator to create a simple beep

### 2. Add App Icons

Add launcher icons to the following directories:
- `app/src/main/res/mipmap-hdpi/ic_launcher.png`
- `app/src/main/res/mipmap-mdpi/ic_launcher.png`
- `app/src/main/res/mipmap-xhdpi/ic_launcher.png`
- `app/src/main/res/mipmap-xxhdpi/ic_launcher.png`
- `app/src/main/res/mipmap-xxxhdpi/ic_launcher.png`

You can use Android Studio's Image Asset Studio to generate these:
1. Right-click on `res` folder
2. Select `New > Image Asset`
3. Configure your launcher icon

### 3. Build and Run

1. Open the project in Android Studio
2. Connect a Wear OS device or start an emulator
3. Click Run or build from command line:

**Command Line Build** (requires setting JAVA_HOME):
```bash
# Set JAVA_HOME to Android Studio's JDK
export JAVA_HOME="/Applications/Android Studio.app/Contents/jbr/Contents/Home"

# Build debug APK
./gradlew assembleDebug

# Install to connected device
./gradlew installDebug
```

The APK will be created at: `app/build/outputs/apk/debug/app-debug.apk`

## Requirements

- **Minimum SDK**: 30 (Android 11 / Wear OS 3.0)
- **Target SDK**: 34
- **Kotlin**: 1.9.20
- **Gradle**: 8.2.0

## Architecture

### MetronomeViewModel

The `MetronomeViewModel` manages all the metronome logic:

- **State Management**: Uses Kotlin StateFlow for reactive UI updates
- **Timer Logic**: Coroutine-based ticker that calculates intervals from BPM
- **Audio Playback**: SoundPool for low-latency beep sounds
- **Haptic Feedback**: Vibrator service with amplitude control (when supported)

Key methods:
- `start()` / `stop()`: Control metronome execution
- `setBpm(Int)`: Adjust tempo
- `setOutputMode(OutputMode)`: Switch between sound/vibration modes
- `setVibrationStrength(Int)`: Adjust vibration amplitude (1-255)

### MainActivity

The `MainActivity` uses Jetpack Compose for Wear OS to create the UI:

- **BPM Display**: Large text showing current tempo
- **BPM Controls**: +/- buttons to adjust tempo
- **Start/Stop Button**: Toggle metronome on/off
- **Output Mode Selection**: Three ToggleChips for mode selection
- **Vibration Strength Slider**: Appears only on devices with amplitude control

The UI automatically adapts based on device capabilities (e.g., hides vibration slider if not supported).

## Permissions

The app requires the following permissions (declared in `AndroidManifest.xml`):

- `VIBRATE`: For haptic feedback
- `WAKE_LOCK`: To keep the device awake while metronome is running

## Development Notes

### Timing Accuracy

The metronome uses coroutine `delay()` for timing, which is generally accurate enough for a metronome app. For even higher precision, you could consider:
- Using `Handler` with `postDelayed()`
- Implementing a native timing solution
- Using Android's `ScheduledThreadPoolExecutor`

### Audio Latency

SoundPool provides low-latency audio playback suitable for a metronome. If you experience latency issues:
- Ensure your beep sound is short and simple
- Consider using AudioTrack for even lower latency
- Test on actual Wear OS hardware (emulator may have higher latency)

### Battery Optimization

The app keeps the metronome running in the foreground activity. For longer sessions, consider:
- Implementing a foreground service
- Adding wake lock management
- Optimizing the tick interval calculations

## Future Enhancements

Possible features to add:
- Time signature support (4/4, 3/4, 6/8, etc.)
- Accent patterns (emphasize first beat)
- Tap tempo functionality
- BPM presets (Largo, Andante, Allegro, etc.)
- Visual flash indicator
- Subdivisions (eighth notes, triplets)
- Save favorite tempos

## License

This project is provided as-is for educational purposes.

## Troubleshooting

### No Sound
- Ensure `beep.wav` exists in `app/src/main/res/raw/`
- Check device volume settings
- Verify SoundPool initialization in logs

### No Vibration
- Confirm device has vibration hardware
- Check that VIBRATE permission is granted
- Test with different output modes

### Build Errors
- Sync Gradle files
- Clean and rebuild project
- Ensure Android Studio is updated
- Check that all dependencies are downloaded

