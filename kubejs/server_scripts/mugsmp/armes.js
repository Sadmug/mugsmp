// MugSMP - les armes légendaires évoluent avec les paliers.
//
// Une arme légendaire trouvée tôt est loin de sa vraie puissance. Elle se
// renforce toute seule, dans l'inventaire de son porteur, à chaque palier que
// le serveur ouvre.
//
// Armes uniques de Simply Swords : leur niveau d'éveil (0 à 8) suit le palier.
// Il règle les dégâts, la vitesse, l'effet unique (actif dès le niveau 4) et les
// gemmes. La Runic Forge marche toujours, mais ne dépasse pas le palier.
// Armes uniques d'Arsenal : leur puissance change en pourcentage.

// Niveau d'éveil de chaque palier, et dégâts ajoutés en plus.
const MUGSMP_ARMES_EVEIL = { 1: 4, 2: 6, 3: 8, 4: 8 }
const MUGSMP_ARMES_DEGATS = { 1: 1, 2: 2, 3: 3, 4: 6 }
// Puissance des armes d'Arsenal à chaque palier (0.25 = +25 %).
const MUGSMP_ARMES_ARSENAL = { 1: -0.4, 2: -0.2, 3: 0, 4: 0.25 }

const MUGSMP_ARMES_MELEE = ['minecraft:generic.attack_damage']
// Ce que chaque famille d'Arsenal fait monter. Les boucliers ne changent pas.
const MUGSMP_ARMES_FAMILLES = {
  shield: [],
  longbow: ['ranged_weapon:damage'],
  heavy_crossbow: ['ranged_weapon:damage'],
  staff_damage: ['spell_power:arcane', 'spell_power:fire', 'spell_power:frost'],
  staff_heal: ['spell_power:healing', 'spell_power:arcane']
}

let mugsmpArmesApi = null
let mugsmpArmesPanne = false

function mugsmpArmesEveil() {
  if (!mugsmpArmesApi) mugsmpArmesApi = Java.loadClass('net.sweenus.simplyswords.api.AwakeningApi')
  return mugsmpArmesApi
}

// 'simplyswords', 'arsenal' ou null si l'objet n'est pas une arme légendaire.
function mugsmpArmesGenre(pile, id) {
  if (id.indexOf('simplyswords:') === 0) return mugsmpArmesEveil().usesAwakeningProgression(pile) ? 'simplyswords' : null
  if (id.indexOf('arsenal:unique_') === 0) return mugsmpArmesAttributs(id).length > 0 ? 'arsenal' : null
  return null
}

function mugsmpArmesAttributs(id) {
  let famille = Object.keys(MUGSMP_ARMES_FAMILLES).filter(nom => id.indexOf('arsenal:unique_' + nom) === 0)[0]
  return famille ? MUGSMP_ARMES_FAMILLES[famille] : MUGSMP_ARMES_MELEE
}

function mugsmpArmesRegler(joueur, rang, palier) {
  let pile = joueur.inventory.getItem(rang)
  if (pile.isEmpty()) return
  let id = String(pile.id)
  let genre = mugsmpArmesGenre(pile, id)
  if (!genre) return
  let donnees = pile.customData
  let marque = donnees ? donnees.getInt('mugsmpArme') : 0
  let niveau = 0
  if (genre === 'simplyswords') {
    let api = mugsmpArmesEveil()
    let actuel = Number(api.getLevel(pile))
    // Un palier qui s'ouvre éveille l'arme. Entre deux paliers, on retire
    // seulement ce qui dépasse : on ne rend pas les tablettes enlevées à la
    // forge, sinon elles se dupliqueraient.
    niveau = marque < palier ? MUGSMP_ARMES_EVEIL[palier] : Math.min(actuel, MUGSMP_ARMES_EVEIL[palier])
    // La Runic Forge reconstruit les attributs et efface notre bonus : on le remet.
    let present = String(pile.get('minecraft:attribute_modifiers')).indexOf('mugsmp:palier') >= 0
    if (marque === palier && actuel === niveau && donnees.getInt('mugsmpNiveau') === niveau && present) return
    if (actuel !== niveau) api.setLevel(pile, niveau)
  } else if (marque === palier) return
  let bonus = genre === 'simplyswords'
    ? [{ attribute: MUGSMP_ARMES_MELEE[0], amount: MUGSMP_ARMES_DEGATS[palier], operation: 'add_value' }]
    : mugsmpArmesAttributs(id).map(nom => ({ attribute: nom, amount: MUGSMP_ARMES_ARSENAL[palier], operation: 'add_multiplied_base' }))
  bonus.forEach(ligne => {
    ligne.id = 'mugsmp:palier'
    ligne.slot = 'mainhand'
  })
  let texte = palier < 4 ? 'Légendaire, palier ' + palier + ' sur 4 : elle grandira encore' : 'Légendaire, pleine puissance'
  let reglage = {
    function: 'minecraft:sequence',
    functions: [
      { function: 'minecraft:set_attributes', modifiers: bonus, replace: false },
      { function: 'minecraft:set_custom_data', tag: { mugsmpArme: palier, mugsmpNiveau: niveau } },
      { function: 'minecraft:set_lore', lore: [{ text: texte, color: 'gold', italic: false }], mode: 'replace_all' }
    ]
  }
  let place = rang === 40 ? 'weapon.offhand' : 'container.' + rang
  joueur.server.runCommandSilent('item modify entity ' + joueur.username + ' ' + place + ' ' + JSON.stringify(reglage))
  if (marque > 0 && marque < palier) joueur.tell('§6Ton arme légendaire se réveille un peu plus : palier ' + palier + '.')
}

// Toutes les cinq secondes : barre, sac et seconde main.
PlayerEvents.tick(event => {
  if (mugsmpArmesPanne || !mugsmpComMoment(event.server, event.player, 100)) return
  let palier = Math.max(1, Math.min(4, mugsmpComPalier()))
  try {
    for (let rang = 0; rang < 36; rang++) mugsmpArmesRegler(event.player, rang, palier)
    mugsmpArmesRegler(event.player, 40, palier)
  } catch (erreur) {
    mugsmpArmesPanne = true
    console.error('MugSMP : les armes légendaires ne suivent plus les paliers. ' + erreur)
  }
})
