// MugSMP - les objets des mods secrets n'apparaissent pas dans JEI.
// Leurs recettes existent toujours : elles se découvrent par les livres des
// mods eux-mêmes, une fois qu'on y a accès.
RecipeViewerEvents.removeEntries('item', event => {
  event.remove('@mahoutsukai')
  event.remove('@dimdoors')
  event.remove('@goety')
})
