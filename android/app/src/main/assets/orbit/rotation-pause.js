export function createRotationPause(delayMs = 3000, timers = globalThis) {
  let paused = false
  let resumeTimer = null

  function cancelResume() {
    if (resumeTimer !== null) timers.clearTimeout(resumeTimer)
    resumeTimer = null
  }

  function pause() {
    cancelResume()
    paused = true
  }

  function resumeLater() {
    pause()
    resumeTimer = timers.setTimeout(() => {
      paused = false
      resumeTimer = null
    }, delayMs)
  }

  function selectionCleared() {
    cancelResume()
    paused = false
  }

  return {
    isPaused: () => paused,
    selectionOpened: pause,
    selectionClosed: resumeLater,
    selectionCleared,
    globeMoved: resumeLater
  }
}
