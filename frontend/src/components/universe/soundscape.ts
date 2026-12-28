/** Moments that have a sound of their own. */
export type Cue = "enter" | "leave" | "select";

/** A low open chord (Hz): fifths and a ninth, neither major nor minor, so that it never resolves. */
const CHORD = [55, 82.41, 110, 123.47];
/** The notes that now and then ring out, high above it. */
const BELLS = [493.88, 659.26, 739.99, 987.77, 1108.73] as const;

/** Seconds of noise; `decay` above 0 makes it die away, as an echo in an enormous space does. */
function noise(context: BaseAudioContext, seconds: number, decay = 0) {
  const buffer = context.createBuffer(2, Math.ceil(seconds * context.sampleRate), context.sampleRate);
  for (let channel = 0; channel < 2; channel++) {
    const samples = buffer.getChannelData(channel);
    for (let i = 0; i < samples.length; i++) samples[i] = (Math.random() * 2 - 1) * (decay ? (1 - i / samples.length) ** decay : 1);
  }
  return buffer;
}

/**
 * Exoverse's sound, made by the browser as it plays: there is no recording, so there is no file to download, to
 * license or to keep in Git. It is composed, like film music. It is not a recording of space, and nothing in it
 * stands for a measurement.
 *
 * It takes any audio context, so that a test can render it faster than it plays and measure it.
 */
export function createSoundscape(context: BaseAudioContext, volume: number) {
  const master = context.createGain(), limiter = context.createDynamicsCompressor(), echo = context.createConvolver();
  const start = context.currentTime;
  echo.buffer = noise(context, 5, 3.2);
  const echoLevel = context.createGain();
  echoLevel.gain.value = 0.5;
  echo.connect(echoLevel).connect(master);
  master.gain.setValueAtTime(0, start);
  master.gain.linearRampToValueAtTime(volume, start + 2.5);
  master.connect(limiter).connect(context.destination);

  /** Slowly moves a parameter up and down around its value, so that the ambience never quite repeats. */
  function sway(target: AudioParam, amount: number, seconds: number) {
    const wave = context.createOscillator(), depth = context.createGain();
    wave.frequency.value = 1 / seconds;
    depth.gain.value = amount;
    wave.connect(depth).connect(target);
    wave.start(start);
  }

  // The chord: two slightly detuned voices to each note, heard through a filter that opens and closes.
  const veil = context.createBiquadFilter();
  veil.type = "lowpass";
  veil.frequency.value = 320;
  sway(veil.frequency, 170, 47);
  veil.connect(master);
  veil.connect(echo);
  CHORD.forEach((frequency, i) => {
    const level = context.createGain();
    level.gain.value = 0.05 / (1 + i * 0.35);
    sway(level.gain, level.gain.value * 0.7, 19 + i * 8.3);
    level.connect(veil);
    for (const detune of [-5, 6]) {
      const voice = context.createOscillator();
      voice.type = i < 2 ? "triangle" : "sine";
      voice.frequency.value = frequency;
      voice.detune.value = detune;
      voice.connect(level);
      voice.start(start);
    }
  });

  // Under it, something like a very distant wind.
  const wind = context.createBufferSource(), windTone = context.createBiquadFilter(), windLevel = context.createGain();
  wind.buffer = noise(context, 7);
  wind.loop = true;
  windTone.type = "bandpass";
  windTone.frequency.value = 210;
  windTone.Q.value = 0.8;
  sway(windTone.frequency, 90, 31);
  windLevel.gain.value = 0.035;
  sway(windLevel.gain, 0.02, 23);
  wind.connect(windTone).connect(windLevel).connect(master);
  wind.start(start);

  function bell(frequency: number, level: number, at: number) {
    const tone = context.createOscillator(), envelope = context.createGain();
    tone.frequency.value = frequency;
    envelope.gain.setValueAtTime(0, at);
    envelope.gain.linearRampToValueAtTime(level, at + 0.03);
    envelope.gain.exponentialRampToValueAtTime(0.0001, at + 3.2);
    tone.connect(envelope).connect(echo);
    tone.start(at);
    tone.stop(at + 3.3);
  }
  /** Air passing by: rising on the way in, falling on the way out. */
  function passage(from: number, to: number, seconds: number, at: number) {
    const air = context.createBufferSource(), tone = context.createBiquadFilter(), envelope = context.createGain();
    air.buffer = wind.buffer;
    tone.type = "bandpass";
    tone.Q.value = 1.1;
    tone.frequency.setValueAtTime(from, at);
    tone.frequency.exponentialRampToValueAtTime(to, at + seconds);
    envelope.gain.setValueAtTime(0, at);
    envelope.gain.linearRampToValueAtTime(0.13, at + seconds * 0.55);
    envelope.gain.linearRampToValueAtTime(0, at + seconds);
    air.connect(tone).connect(envelope);
    envelope.connect(master);
    envelope.connect(echo);
    air.start(at);
    air.stop(at + seconds);
  }

  return {
    cue(name: Cue) {
      const at = context.currentTime + 0.01;
      if (name === "select") return bell(BELLS[2], 0.05, at);
      if (name === "enter") { passage(120, 900, 1.6, at); bell(BELLS[0], 0.05, at + 1.1); bell(BELLS[1], 0.035, at + 1.3); }
      else passage(700, 110, 0.9, at);
    },
    /** One distant note, a different one each time. */
    ring() { bell(BELLS[Math.floor(Math.random() * BELLS.length)]!, 0.014 + Math.random() * 0.012, context.currentTime + 0.01); },
    /** Fades to a volume from wherever a fade already under way has got to. */
    fadeTo(level: number, seconds: number) {
      master.gain.cancelAndHoldAtTime?.(context.currentTime);
      master.gain.setTargetAtTime(level, context.currentTime, seconds / 4);
    },
  };
}
export type Soundscape = ReturnType<typeof createSoundscape>;
