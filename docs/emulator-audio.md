# Testing detection on an emulator

An emulator's microphone often delivers silence (on a Mac it needs microphone access for the app that launched it). Debug builds can hear a WAV file instead: while `files/microphone-stand-in.wav` exists in the app's data, every night plays it, looped in real time, in place of the microphone. Everything after the source is the real thing: levels, YAMNet, detection, clips, checkpoints. Release builds don't have the switch.

## Make the file

16 kHz, mono, 16-bit PCM. With the Mac's own tools:

```bash
# Speech, for sleep-talking events
say -o speech.wav --data-format=LEI16@16000 "I was talking in my sleep about the meeting tomorrow"

# Any recording (a snore, for snoring events), converted
afconvert -f WAVE -d LEI16@16000 -c 1 snore.m4a snore.wav
```

End the file with at least 12 s of silence: an event ends 10 s after its last snoring or speech sample, and the file loops, so without a pause one event never closes. Add the silence with `sox in.wav out.wav pad 0 15`, or any audio editor.

YAMNet needs real sound: a synthesized "snore" (noise bursts) is heard as noise, not snoring. Use a real snore recording (your own, or a freely licensed one).

## Or use the Mac's microphone

The emulator hears the Mac's microphone only if the app that launched it has microphone access (System Settings → Privacy & Security → Microphone: the terminal you start the emulator from, or Android Studio), and only when started with host audio (`emulator -avd <name> -allow-host-audio`, or Extended controls → Microphone → "Virtual microphone uses host audio input"). Then sound played near the Mac reaches the app.

## Use the file

```bash
APP=com.dardan.sleepguard           # Lite: com.dardan.sleepguard.lite
adb push snore.wav /data/local/tmp/stand-in.wav
adb shell run-as $APP cp /data/local/tmp/stand-in.wav files/microphone-stand-in.wav
# Start a night in the app. To hear the microphone again:
adb shell run-as $APP rm files/microphone-stand-in.wav
```

The file is read when a night starts; changing it mid-night has no effect until the next one.
