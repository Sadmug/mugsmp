// MugSMP - les niveaux de monde d'Apotheosis suivent les paliers du serveur.
//
// Apotheosis laisse chaque joueur monter son propre niveau de monde (haven,
// frontier, ascent, summit, pinnacle), qui décide de la rareté du butin à
// affixes et de la force des créatures. Ici, le palier du serveur fixe le
// niveau le plus haut qu'un joueur peut activer. Un joueur au-dessus est
// ramené à ce niveau ; ses succès restent acquis et il pourra remonter dès que
// le palier suivant s'ouvre.

const MUGSMP_APOTH_NIVEAUX = ['haven', 'frontier', 'ascent', 'summit', 'pinnacle']

// Niveau le plus haut permis à chaque palier.
const MUGSMP_APOTH_MAX = {
  1: 'frontier',
  2: 'ascent',
  3: 'summit',
  4: 'pinnacle'
}

let mugsmpApothClasse = null
let mugsmpApothPanne = false

// Rang du niveau de monde du joueur (0 = haven), ou -1 si illisible.
function mugsmpApothRang(joueur) {
  if (mugsmpApothPanne) return -1
  try {
    if (!mugsmpApothClasse) mugsmpApothClasse = Java.loadClass('dev.shadowsoffire.apotheosis.tiers.WorldTier')
    return Number(mugsmpApothClasse.getTier(joueur).ordinal())
  } catch (erreur) {
    mugsmpApothPanne = true
    console.error('MugSMP : niveau de monde Apotheosis illisible, le plafond par palier est désactivé. ' + erreur)
    return -1
  }
}

PlayerEvents.tick(event => {
  let joueur = event.player
  if (event.server.tickCount % 100 !== 0) return
  let etat = JsonIO.read('kubejs/config/mugsmp-etat.json')
  let palier = etat && etat.palier ? Number(etat.palier) : 1
  let permis = MUGSMP_APOTH_NIVEAUX.indexOf(MUGSMP_APOTH_MAX[Math.min(palier, 4)])
  let rang = mugsmpApothRang(joueur)
  if (rang <= permis) return
  let nom = MUGSMP_APOTH_NIVEAUX[permis]
  event.server.runCommandSilent('apoth set_world_tier ' + joueur.username + ' ' + nom)
  joueur.tell('Le niveau de monde « ' + MUGSMP_APOTH_NIVEAUX[rang] + ' » d\'Apotheosis s\'ouvrira avec un palier plus avancé. Tu restes en « ' + nom + ' » pour l\'instant.')
})
