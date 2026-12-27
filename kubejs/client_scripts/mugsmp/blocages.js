// MugSMP - objets bloqués, masqués dans JEI.
RecipeViewerEvents.removeEntries('item', event => {
  // Armure Excelsius et tenue d'ingénieur (recettes retirées dans correctifs_recettes.js)
  event.remove(/^cataclysm_spellbooks:excelsius_.+$/)
  event.remove(/^cataclysm_spellbooks:engineer_(hood|suit|leggings|boots)$/)
})
