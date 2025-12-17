# Quick Start Guide

Get your Wearable Metronome app running in 5 minutes!

## Prerequisites

- Android Studio (latest version recommended)
- Wear OS emulator or physical Wear OS device
- Basic familiarity with Android development

## Step-by-Step Setup

### 1. Open the Project

```bash
cd /Users/justin/Development/buzztranome
```

Open this directory in Android Studio.

### 2. Add Required Audio File

The app needs a beep sound. Quick option:

**Using Audacity (Free)**:
1. Install Audacity
2. Generate > Tone (1000 Hz, 0.05 seconds)
3. Export as WAV
4. Save to `app/src/main/res/raw/beep.wav`

See `AUDIO_SETUP.md` for detailed instructions and alternatives.

### 3. Add App Icons

Use Android Studio's Image Asset Studio:

1. Right-click `app/src/main/res`
2. New > Image Asset
3. Configure your icon
4. Click Finish

Or manually add icons to these directories:
- `mipmap-hdpi/ic_launcher.png` (72x72)
- `mipmap-mdpi/ic_launcher.png` (48x48)
- `mipmap-xhdpi/ic_launcher.png` (96x96)
- `mipmap-xxhdpi/ic_launcher.png` (144x144)
- `mipmap-xxxhdpi/ic_launcher.png` (192x192)

### 4. Sync Gradle

In Android Studio:
- Click "Sync Project with Gradle Files" (elephant icon in toolbar)
- Wait for sync to complete

### 5. Set Up Wear OS Device

**For Emulator**:
1. Tools > Device Manager
2. Create Device
3. Select a Wear OS device (e.g., Wear OS Small Round)
4. Download system image if prompted
5. Finish and launch emulator

**For Physical Device**:
1. Enable Developer Options on your watch
2. Enable ADB debugging
3. Connect via USB or Wi-Fi
4. Accept debugging prompt on watch

### 6. Run the App

1. Select your Wear OS device from the device dropdown
2. Click Run (green play button) or press Shift+F10
3. Wait for app to build and install

### 7. Test the App

On your Wear OS device:

1. **Set BPM**: Use +/- buttons (default is 120 BPM)
2. **Choose Output Mode**: 
   - Sound Only (default)
   - Vibration Only
   - Sound + Vibration
3. **Press Start**: The metronome begins ticking
4. **Adjust Vibration** (if supported): Use the strength slider

## Troubleshooting

### App Won't Build

**Issue**: Gradle sync fails
- **Fix**: Ensure you have internet connection for dependency downloads
- **Fix**: Update Android Studio to latest version
- **Fix**: Check `local.properties` has correct SDK path

### No Sound

**Issue**: Metronome ticks but no sound plays
- **Fix**: Ensure `beep.wav` exists in `app/src/main/res/raw/`
- **Fix**: Rebuild project: Build > Clean Project, then Build > Rebuild Project
- **Fix**: Check device volume is not muted

### No Vibration

**Issue**: Vibration mode doesn't work
- **Fix**: Verify device has vibration hardware
- **Fix**: Check battery saver mode isn't blocking vibration
- **Fix**: Try increasing vibration strength slider (if available)

### Build Errors

**Common errors**:

1. **"Cannot resolve symbol 'R'"**
   - Clean and rebuild project
   - Sync Gradle files
   - Check all XML files for errors

2. **"Unresolved reference: beep"**
   - Add `beep.wav` to `app/src/main/res/raw/`
   - Rebuild project

3. **SDK version issues**
   - Install SDK 34 via SDK Manager
   - Update build tools if needed

## Verify Installation

Your project structure should look like:

```
buzztranome/
├── app/
│   ├── src/main/
│   │   ├── java/com/example/wearablemetronome/
│   │   │   ├── MainActivity.kt
│   │   │   ├── MetronomeViewModel.kt
│   │   │   └── ui/theme/
│   │   ├── res/
│   │   │   ├── raw/
│   │   │   │   └── beep.wav (YOU NEED TO ADD THIS)
│   │   │   ├── mipmap-*/
│   │   │   │   └── ic_launcher.png (YOU NEED TO ADD THESE)
│   │   │   └── values/
│   │   └── AndroidManifest.xml
│   └── build.gradle.kts
├── build.gradle.kts
├── settings.gradle.kts
└── README.md
```

## Next Steps

- Customize the beep sound to your preference
- Adjust BPM range in `MetronomeViewModel.kt`
- Modify UI colors in `ui/theme/Theme.kt`
- Add your own features (see README.md for ideas)

## Getting Help

- Check `README.md` for detailed documentation
- See `AUDIO_SETUP.md` for audio file help
- Review Android Studio's Build output for specific errors
- Check logcat for runtime errors

## Testing Checklist

- [ ] App installs on Wear OS device
- [ ] BPM adjusts with +/- buttons
- [ ] Start/Stop button toggles metronome
- [ ] Sound plays when in Sound Only mode
- [ ] Vibration works when in Vibration Only mode
- [ ] Both work in Sound + Vibration mode
- [ ] Vibration slider appears (if device supports it)
- [ ] Metronome timing is consistent

Enjoy your new Wearable Metronome! 🎵⌚

