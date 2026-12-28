import { setVolume, soundAvailable, turnSoundOff, turnSoundOn, useSound } from "./sound";

/** Turns the ambience on and off, on every page, and says in words which it is. The volume appears with the sound. */
export function SoundControl() {
  const { on, volume } = useSound();
  if (!soundAvailable()) return null;
  return <div className="flex items-center gap-3">
    {on && <input type="range" min={0} max={100} value={Math.round(volume * 100)} aria-label="Volume"
      onChange={event => setVolume(Number(event.target.value) / 100)} className="volume max-sm:hidden" />}
    <button type="button" data-lean onClick={on ? turnSoundOff : turnSoundOn}
      className={`inline-flex min-h-11 min-w-6 cursor-pointer items-center gap-1.5 hover:text-ice ${on ? "text-starlight" : "text-mist"}`}>
      <svg aria-hidden="true" width="16" height="16" viewBox="0 0 18 18" fill="none" stroke="currentColor" strokeWidth="1.5" className="shrink-0">
        <path d="M2.5 7v4h2.8l3.7 3V4L5.3 7Z" strokeLinejoin="round" />
        {on ? <path d="M12 6.4a4 4 0 0 1 0 5.2M14.2 4.2a7 7 0 0 1 0 9.6" /> : <path d="M12 7l4 4M16 7l-4 4" />}
      </svg>
      <span className="max-sm:sr-only">Sound {on ? "on" : "off"}</span>
    </button>
  </div>;
}
