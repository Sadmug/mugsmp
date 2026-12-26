// MugSMP - expérience des arbres de compétences que Pufferfish's Skills ne sait
// pas compter seul : les blocs posés et les succès des mods.
// Les arbres eux-mêmes sont écrits par tools/build_skills.py.

// Un point d'expérience « bâtisseur » tous les tant de blocs posés.
const MUGSMP_COMP_BLOCS = 4
// Blocs comptés au maximum par joueur et par minute.
const MUGSMP_COMP_BLOCS_MAX = 60
// Expérience donnée par un succès affiché dans l'écran des succès.
const MUGSMP_COMP_SUCCES = 40

// Arbre qui reçoit l'expérience d'un succès, selon le mod. Les succès de tous
// les autres mods, et ceux du jeu de base, vont à l'aventurier.
const MUGSMP_COMP_MODS = {
  batisseur: ['create', 'tfmg', 'createaddition', 'create_new_age', 'createdieselgenerators', 'createbigcannons', 'create_radar', 'createoreexcavation', 'createnuclear', 'create_sa', 'create_enchantment_industry', 'aeronautics', 'simulated', 'offroad', 'computercraft', 'sophisticatedstorage'],
  mage: ['irons_spellbooks', 'occultism', 'malum', 'psi', 'naturesaura', 'wizards'],
  artisan: ['farmersdelight', 'cuisinedelight', 'vinery', 'meadow', 'brewinandchewin', 'cookingforblockheads', 'corn_delight', 'culturaldelights', 'fruitsdelight', 'mynethersdelight', 'oceansdelight', 'rusticdelight', 'tide', 'fishofthieves', 'solonion']
}

let mugsmpCompPoses = {}

function mugsmpCompDonner(serveur, nom, arbre, quantite) {
  serveur.runCommandSilent('puffish_skills experience add ' + nom + ' puffish_skills:' + arbre + ' ' + quantite)
}

function mugsmpCompArbre(idSucces) {
  let mod = idSucces.split(':')[0]
  let trouve = 'aventurier'
  Object.keys(MUGSMP_COMP_MODS).forEach(arbre => {
    if (MUGSMP_COMP_MODS[arbre].indexOf(mod) >= 0) trouve = arbre
  })
  return trouve
}

BlockEvents.placed(event => {
  let joueur = event.player
  if (!joueur || joueur.isFake() || joueur.isCreative()) return
  let nom = String(joueur.username)
  mugsmpCompPoses[nom] = Math.min((mugsmpCompPoses[nom] || 0) + 1, MUGSMP_COMP_BLOCS_MAX)
})

// Une fois par minute, les blocs posés deviennent de l'expérience.
ServerEvents.tick(event => {
  if (event.server.tickCount % 1200 !== 0) return
  let poses = mugsmpCompPoses
  mugsmpCompPoses = {}
  Object.keys(poses).forEach(nom => {
    let gain = Math.floor(poses[nom] / MUGSMP_COMP_BLOCS)
    if (gain > 0) mugsmpCompDonner(event.server, nom, 'batisseur', gain)
  })
})

PlayerEvents.advancement(event => {
  if (event.player.isFake()) return
  let noeud = event.advancement
  let id = String(noeud.holder().id())
  // Les recettes et les succès techniques n'ont pas d'affichage.
  if (id.indexOf('recipes/') >= 0 || !noeud.advancement().display().isPresent()) return
  mugsmpCompDonner(event.player.server, event.player.username, mugsmpCompArbre(id), MUGSMP_COMP_SUCCES)
})
