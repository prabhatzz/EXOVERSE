import { useSyncExternalStore } from "react";
import { prefersReducedMotion } from "../../lib/reducedMotion";
import { createSoundscape, type Cue, type Soundscape } from "./soundscape";

/**
 * The one place that makes sound. It is off until the visitor turns it on: before that no audio context exists.
 * The choice lives in memory only, so that every new visit is silent (VIS-D15), and it lasts from page to page
 * because it does not belong to any of them.
 */
type Sound = { on: boolean; volume: number };
let sound: Sound = { on: false, volume: 0.5 };
let playing: { context: AudioContext; soundscape: Soundscape; bells: number } | null = null;
const listeners = new Set<() => void>();

function change(next: Partial<Sound>) {
  sound = { ...sound, ...next };
  listeners.forEach(listener => listener());
}

/** A page nobody is looking at makes no sound. It comes back only if the sound is still on. */
function followVisibility() {
  if (document.hidden) void playing?.context.suspend();
  else void playing?.context.resume();
}

export const soundAvailable = () => typeof window.AudioContext === "function";

/** Call it from a click or a key press only: browsers allow sound to start nowhere else. */
export function turnSoundOn() {
  if (playing || !soundAvailable()) return;
  const context = new AudioContext({ latencyHint: "playback" });
  void context.resume();
  const soundscape = createSoundscape(context, sound.volume);
  // Bells are rare. In a hidden page the context is suspended, and a note asked for then would only pile up.
  const bells = window.setInterval(() => { if (!document.hidden && Math.random() < 0.6) soundscape.ring(); }, 9000);
  playing = { context, soundscape, bells };
  document.addEventListener("visibilitychange", followVisibility);
  change({ on: true });
}

export function turnSoundOff() {
  if (!playing) return;
  const { context, soundscape, bells } = playing;
  playing = null;
  window.clearInterval(bells);
  document.removeEventListener("visibilitychange", followVisibility);
  soundscape.fadeTo(0, 0.2);
  window.setTimeout(() => void context.close(), 300);
  change({ on: false });
}

/** 0 to 1. */
export function setVolume(volume: number) {
  playing?.soundscape.fadeTo(volume, 0.1);
  change({ volume });
}

/**
 * Sounds a moment, if the sound is on. It always accompanies something visible and never replaces it. The cues
 * describe movement, so where movement is reduced there is none to describe.
 */
export function playCue(cue: Cue) {
  if (playing && !prefersReducedMotion()) playing.soundscape.cue(cue);
}

const subscribe = (listener: () => void) => {
  listeners.add(listener);
  return () => void listeners.delete(listener);
};
export const useSound = () => useSyncExternalStore(subscribe, () => sound);
