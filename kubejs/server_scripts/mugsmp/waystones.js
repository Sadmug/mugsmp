// MugSMP: waystones are found in the world, never crafted.
// Removes every recipe added by Waystones (waystones, sharestones, warp stone,
// warp plates, scrolls), so teleport points stay tied to exploration.
ServerEvents.recipes(event => {
  event.remove({ mod: 'waystones' })
})
