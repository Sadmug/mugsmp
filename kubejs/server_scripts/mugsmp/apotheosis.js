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
// Dernier niveau vu pour chaque joueur, pour annoncer les changements.
let mugsmpApothVus = {}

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
  if (!mugsmpComMoment(event.server, joueur, 100)) return
  let palier = mugsmpComPalier()
  let permis = MUGSMP_APOTH_NIVEAUX.indexOf(MUGSMP_APOTH_MAX[Math.min(palier, 4)])
  let rang = mugsmpApothRang(joueur)
  // Un monstre garde le niveau du joueur le plus proche : on prévient tout le monde.
  let pseudo = String(joueur.username)
  let vu = mugsmpApothVus[pseudo]
  mugsmpApothVus[pseudo] = Math.min(rang, permis)
  if (vu !== undefined && rang > vu && rang <= permis) {
    event.server.tell(pseudo + ' passe en « ' + MUGSMP_APOTH_NIVEAUX[rang] + ' » : les monstres qui apparaissent près de lui sont plus forts pour tout le groupe.')
  }
  if (rang <= permis) return
  let nom = MUGSMP_APOTH_NIVEAUX[permis]
  event.server.runCommandSilent('apoth set_world_tier ' + joueur.username + ' ' + nom)
  joueur.tell('Le niveau de monde « ' + MUGSMP_APOTH_NIVEAUX[rang] + ' » d\'Apotheosis s\'ouvrira avec un palier plus avancé. Tu restes en « ' + nom + ' » pour l\'instant.')
})
