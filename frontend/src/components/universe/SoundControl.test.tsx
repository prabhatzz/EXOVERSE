import { act, fireEvent, render, screen } from "@testing-library/react";
import userEvent from "@testing-library/user-event";
import { afterEach, beforeEach, expect, it, vi } from "vitest";
import { stubReducedMotion } from "../../test/reducedMotion";
import { playCue, setVolume, turnSoundOff } from "./sound";
import { SoundControl } from "./SoundControl";

const createSoundscape = vi.hoisted(() => vi.fn());
const cue = vi.fn(), fadeTo = vi.fn();
vi.mock("./soundscape", () => ({ createSoundscape }));

/** What the browser's audio context is asked to do; what comes out of it is heard only in a real browser. */
class FakeContext {
  static made: FakeContext[] = [];
  resume = vi.fn(async () => {});
  suspend = vi.fn(async () => {});
  close = vi.fn(async () => {});
  constructor() { FakeContext.made.push(this); }
}

beforeEach(() => {
  FakeContext.made = [];
  createSoundscape.mockReset().mockReturnValue({ cue, ring: vi.fn(), fadeTo });
  cue.mockClear();
  fadeTo.mockClear();
  vi.stubGlobal("AudioContext", FakeContext);
});
afterEach(() => {
  act(() => { turnSoundOff(); setVolume(0.5); });
  vi.unstubAllGlobals();
});

it("makes no audio context until the visitor asks for sound, and says in words whether it is on", async () => {
  const user = userEvent.setup();
  render(<SoundControl />);
  playCue("enter"); // a moment that has a sound, in a silent visit
  expect(FakeContext.made).toHaveLength(0);
  expect(screen.queryByRole("slider")).not.toBeInTheDocument();

  await user.click(screen.getByRole("button", { name: "Sound off" }));
  expect(FakeContext.made).toHaveLength(1);
  expect(createSoundscape).toHaveBeenCalledWith(FakeContext.made[0], 0.5);
  playCue("enter");
  expect(cue).toHaveBeenCalledExactlyOnceWith("enter");

  await user.click(screen.getByRole("button", { name: "Sound on" }));
  expect(fadeTo).toHaveBeenLastCalledWith(0, expect.any(Number));
  await vi.waitFor(() => expect(FakeContext.made[0]!.close).toHaveBeenCalledOnce());
  playCue("leave");
  expect(cue).toHaveBeenCalledOnce();
  expect(screen.getByRole("button", { name: "Sound off" })).toBeInTheDocument();
});

it("sets the volume, and keeps nothing of it or of the sound for the next visit", async () => {
  const user = userEvent.setup();
  render(<SoundControl />);
  await user.click(screen.getByRole("button", { name: "Sound off" }));
  fireEvent.change(screen.getByRole("slider", { name: "Volume" }), { target: { value: "20" } });
  expect(fadeTo).toHaveBeenLastCalledWith(0.2, expect.any(Number));
  expect(screen.getByRole("slider")).toHaveValue("20");
  expect(localStorage).toHaveLength(0);
  expect(sessionStorage).toHaveLength(0);
});

it("falls silent while nobody is looking at the page", async () => {
  const user = userEvent.setup(), hidden = vi.spyOn(document, "hidden", "get");
  render(<SoundControl />);
  await user.click(screen.getByRole("button", { name: "Sound off" }));
  const context = FakeContext.made[0]!;
  hidden.mockReturnValue(true);
  document.dispatchEvent(new Event("visibilitychange"));
  expect(context.suspend).toHaveBeenCalledOnce();
  hidden.mockReturnValue(false);
  document.dispatchEvent(new Event("visibilitychange"));
  expect(context.resume).toHaveBeenCalledTimes(2);

  act(() => turnSoundOff());
  document.dispatchEvent(new Event("visibilitychange"));
  expect(context.resume).toHaveBeenCalledTimes(2); // turned off is off
  hidden.mockRestore();
});

it("has no sounds of movement where movement is reduced", async () => {
  stubReducedMotion(true);
  vi.stubGlobal("AudioContext", FakeContext); // stubReducedMotion undoes every stub at the end of the test
  const user = userEvent.setup();
  render(<SoundControl />);
  await user.click(screen.getByRole("button", { name: "Sound off" }));
  playCue("enter");
  expect(cue).not.toHaveBeenCalled();
});

it("offers no control where the browser cannot make sound", () => {
  vi.stubGlobal("AudioContext", undefined);
  const { container } = render(<SoundControl />);
  expect(container).toBeEmptyDOMElement();
});
