// MugSMP - équilibrage des créatures ordinaires.
//
// À chaque palier ouvert, les monstres qui apparaissent ont un peu plus de vie
// et frappent un peu plus fort, pour suivre l'équipement du serveur. Les boss
// ont leurs propres réglages dans combat.js. Apotheosis ajoute de son côté de
// l'armure aux monstres selon le niveau de monde : ne pas trop monter ici.

// Vie et dégâts ajoutés par palier au-delà du premier (0.15 = +15 %).
const MUGSMP_CREA_VIE = 0.15
const MUGSMP_CREA_DEGATS = 0.1
// Au-dessus de cette vie de base, la créature est un boss : on n'y touche pas.
const MUGSMP_CREA_VIE_MAX = 150

const MUGSMP_CREA_ATTRIBUT = 'minecraft:generic.max_health'

let mugsmpCreaPalier = 0

// Le palier est relu toutes les cinq secondes, pas à chaque créature.
function mugsmpCreaLire() {
  let etat = JsonIO.read('kubejs/config/mugsmp-etat.json')
  mugsmpCreaPalier = etat && etat.palier ? Number(etat.palier) : 1
}

ServerEvents.tick(event => {
  if (event.server.tickCount % 100 === 0) mugsmpCreaLire()
})

function mugsmpCreaOrdinaire(entite) {
  return entite.isLiving() && !entite.isPlayer() && entite.isMonster() &&
    entite.getAttributeBaseValue(MUGSMP_CREA_ATTRIBUT) < MUGSMP_CREA_VIE_MAX
}

EntityEvents.spawned(event => {
  if (mugsmpCreaPalier === 0) mugsmpCreaLire()
  if (mugsmpCreaPalier <= 1) return
  let entite = event.entity
  if (!mugsmpCreaOrdinaire(entite)) return
  // L'événement revient à chaque chargement du chunk : une créature déjà
  // réglée garde sa vie et n'est pas soignée.
  if (entite.persistentData.getInt('mugsmpCrea') > 0) return
  entite.persistentData.putInt('mugsmpCrea', mugsmpCreaPalier)
  let avant = entite.getMaxHealth()
  entite.modifyAttribute(MUGSMP_CREA_ATTRIBUT, 'mugsmp:palier', MUGSMP_CREA_VIE * (mugsmpCreaPalier - 1), 'add_multiplied_base')
  let apres = entite.getMaxHealth()
  if (avant > 0 && apres > avant) entite.setHealth(entite.getHealth() * apres / avant)
})

EntityEvents.beforeHurt(event => {
  if (mugsmpCreaPalier <= 1 || !event.entity.isPlayer()) return
  let auteur = event.source.getActual()
  if (!auteur || !mugsmpCreaOrdinaire(auteur)) return
  event.setDamage(event.damage * (1 + MUGSMP_CREA_DEGATS * (mugsmpCreaPalier - 1)))
})
