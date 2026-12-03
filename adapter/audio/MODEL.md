# The sound classifier's model

`src/main/assets/yamnet.tflite` is YAMNet, Google's AudioSet sound classifier
(521 classes, among them *Snoring* and *Speech*), in the float32 classification
build MediaPipe publishes for its audio classifier.

| | |
|---|---|
| Source | `https://storage.googleapis.com/mediapipe-models/audio_classifier/yamnet/float32/1/yamnet.tflite` |
| Downloaded | 2026-12-03 |
| SHA-256 | `4d8b4a53282dc83ef04e3e7dbc4fbc98082e34e44ed798e16c3a0cdd4c584faf` |
| Size | 4,126,810 bytes |
| Licence | Apache License 2.0 (YAMNet, TensorFlow Models; the MediaPipe model card) |
| Input | `waveform_binary`, float32 `[15600]`: 0.975 s of 16 kHz mono audio in −1…1 |
| Output | float32 `[1, 521]`: one score per AudioSet class |
| Labels | `yamnet_label_list.txt`, in the model's metadata (the file is also a zip) |

It is committed, not downloaded at build time, so a build never depends on the
network. `YamnetClassesTest` reads the label list out of this file and checks
every class index the adapter relies on.

To replace it, download the new file, update this table, and run the tests: a
model whose labels moved fails `YamnetClassesTest`.
