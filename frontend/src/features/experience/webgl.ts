/**
 * True when the browser can create a WebGL 2 context (recent Three.js requires it). Call it only
 * when the visitor asks for the scene: it creates a GPU context, which it releases straight away so
 * the probe does not count against the browser's limit on live contexts.
 */
export function hasWebGL2(): boolean {
  try {
    const gl = document.createElement("canvas").getContext("webgl2");
    if (!gl) return false;
    gl.getExtension("WEBGL_lose_context")?.loseContext();
    return true;
  } catch {
    return false;
  }
}
