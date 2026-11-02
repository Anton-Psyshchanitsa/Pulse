import assert from 'node:assert/strict'
import { readFile } from 'node:fs/promises'
import test from 'node:test'

const rotationSource = await readFile(
  new URL('../../main/assets/orbit/rotation-pause.js', import.meta.url),
  'utf8'
)
const { createRotationPause } = await import(
  `data:text/javascript;base64,${Buffer.from(rotationSource).toString('base64')}`
)

function controlledTimers() {
  let nextId = 0
  const pending = new Map()
  return {
    pending,
    setTimeout(callback, delay) {
      const id = ++nextId
      pending.set(id, { callback, delay })
      return id
    },
    clearTimeout(id) {
      pending.delete(id)
    },
    fire(id) {
      const timer = pending.get(id)
      pending.delete(id)
      timer?.callback()
    }
  }
}

test('resumes rotation three seconds after the card closes', () => {
  const timers = controlledTimers()
  const rotation = createRotationPause(3000, timers)

  rotation.selectionOpened()
  assert.equal(rotation.isPaused(), true)
  rotation.selectionClosed()

  const [timerId] = timers.pending.keys()
  assert.equal(timers.pending.get(timerId).delay, 3000)
  assert.equal(rotation.isPaused(), true)
  timers.fire(timerId)
  assert.equal(rotation.isPaused(), false)
})

test('a globe gesture postpones resume without resetting the orientation', () => {
  const timers = controlledTimers()
  const rotation = createRotationPause(3000, timers)

  rotation.selectionOpened()
  rotation.selectionClosed()
  const closeTimer = [...timers.pending.keys()][0]
  rotation.globeMoved()
  const gestureTimer = [...timers.pending.keys()][0]

  assert.notEqual(gestureTimer, closeTimer)
  assert.equal(timers.pending.has(closeTimer), false)
  timers.fire(gestureTimer)
  assert.equal(rotation.isPaused(), false)
})

test('non-user selection clearing does not create a three-second delay', () => {
  const timers = controlledTimers()
  const rotation = createRotationPause(3000, timers)

  rotation.selectionOpened()
  rotation.selectionCleared()

  assert.equal(rotation.isPaused(), false)
  assert.equal(timers.pending.size, 0)
})
