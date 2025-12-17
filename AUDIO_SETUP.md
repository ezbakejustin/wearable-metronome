# Audio Setup Guide

The metronome app requires a beep sound file to function. Follow these instructions to add the audio resource.

## Required File

- **Location**: `app/src/main/res/raw/beep.wav`
- **Format**: WAV or MP3
- **Duration**: 50-100ms recommended
- **Size**: Keep under 50KB for quick loading

## Option 1: Generate with Audacity (Free)

1. Download and install [Audacity](https://www.audacityteam.org/)
2. Generate a tone:
   - Go to `Generate > Tone...`
   - Frequency: 1000 Hz (or your preference)
   - Amplitude: 0.8
   - Duration: 0.05 seconds (50ms)
3. Optional: Add fade out for smoother sound
   - Select the audio
   - Go to `Effect > Fade Out`
4. Export the file:
   - `File > Export > Export as WAV`
   - Save as `beep.wav`
5. Copy to `app/src/main/res/raw/beep.wav`

## Option 2: Online Tone Generator

1. Visit an online tone generator (e.g., [onlinetonegenerator.com](https://onlinetonegenerator.com/))
2. Settings:
   - Frequency: 1000 Hz (adjustable to preference)
   - Waveform: Sine or Square
   - Duration: Very short click/beep
3. Download the generated audio file
4. If needed, trim to 50-100ms using any audio editor
5. Convert to WAV format if necessary
6. Copy to `app/src/main/res/raw/beep.wav`

## Option 3: Download Free Sound

1. Visit [freesound.org](https://freesound.org/)
2. Search for "beep" or "metronome click"
3. Filter by:
   - License: Creative Commons 0 (or appropriate license)
   - Duration: < 1 second
4. Download your preferred sound
5. Trim and optimize if necessary
6. Rename to `beep.wav`
7. Copy to `app/src/main/res/raw/beep.wav`

## Option 4: Record Your Own

1. Use any audio recording software
2. Record a short percussive sound (click, snap, woodblock, etc.)
3. Trim to 50-100ms
4. Export as WAV
5. Copy to `app/src/main/res/raw/beep.wav`

## Creating the Directory

If the `raw` directory doesn't exist:

```bash
mkdir -p app/src/main/res/raw
```

Then copy your `beep.wav` file into this directory.

## Verification

After adding the file:

1. The file should appear in Android Studio's Project view under:
   `app > res > raw > beep.wav`
2. Rebuild the project to generate the R.raw.beep resource reference
3. The app should now play the beep sound when the metronome runs

## Troubleshooting

### File not found error
- Ensure the file is named exactly `beep.wav` (lowercase)
- Verify it's in the correct directory: `app/src/main/res/raw/`
- Clean and rebuild the project

### No sound plays
- Check device volume
- Verify the audio file is valid (play it on your computer)
- Check Android Studio's Build output for any resource errors
- Try using a different audio file

### Alternative file formats
If you prefer to use MP3:
1. Name the file `beep.mp3`
2. Update `MetronomeViewModel.kt` line where sound is loaded:
   ```kotlin
   beepSoundId = soundPool?.load(getApplication(), R.raw.beep, 1) ?: -1
   ```
   The code will automatically reference the correct resource.

## Sound Recommendations

### For Traditional Metronome Sound
- Frequency: 800-1200 Hz
- Waveform: Sine or triangle wave
- Duration: 40-60ms
- Add slight fade-out

### For Electronic/Modern Sound
- Use a short synthesized blip
- Consider different pitch for downbeat (future enhancement)
- Keep very short (30-50ms)

### For Acoustic Sound
- Record or use a woodblock sample
- Ensure consistent volume
- Trim silence from beginning and end

