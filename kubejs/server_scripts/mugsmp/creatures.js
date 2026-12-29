// MugSMP - difficulté des créatures.
//
// Deux choses rendent un monstre plus dur, et elles s'ajoutent :
// 1. Son rang, de 1 à 4 : celui de son mod ou de la dimension où il apparaît,
//    le plus haut des deux. Un monstre de l'Aether est donc toujours plus dur
//    qu'un zombie de l'Overworld.
// 2. Le palier du serveur : à chaque ouverture, tous les monstres montent.
//
// Les boss sont concernés aussi. La vie de groupe des boss reste dans combat.js.
// Apotheosis ajoute de son côté de l'armure selon le niveau de monde : ne pas
// trop monter ici.

// Vie et dégâts ajoutés par rang au-dessus du premier (0.25 = +25 %).
const MUGSMP_CREA_RANG_VIE = 0.25
const MUGSMP_CREA_RANG_DEGATS = 0.15
// Vie et dégâts ajoutés par palier ouvert au-delà du premier.
const MUGSMP_CREA_VIE = 0.2
const MUGSMP_CREA_DEGATS = 0.12

// Rang des mods. Un mod absent de cette liste est de rang 1.
const MUGSMP_CREA_MODS = {
  // Donjons, grottes et boss de l'Overworld, Nether, Twilight Forest, Bumblezone
  alexscaves: 2,
  aquamirae: 2,
  artifacts: 2,
  betternether: 2,
  block_factorys_bosses: 2,
  bosses_of_mass_destruction: 2,
  bygonenether: 2,
  cataclysm: 2,
  cataclysm_spellbooks: 2,
  evilcraft: 2,
  goety: 2,
  graveyard: 2,
  illagerinvasion: 2,
  irons_spellbooks: 2,
  legendary_monsters: 2,
  mobs_of_mythology: 2,
  mowziesmobs: 2,
  mutantmonsters: 2,
  occultism: 2,
  the_bumblezone: 2,
  twilightforest: 2,
  // Undergarden, Otherside, End
  betterend: 3,
  deeperdarker: 3,
  goety_cataclysm: 3,
  undergarden: 3,
  // Aether, Eternal Starlight
  aether: 4,
  deep_aether: 4,
  eternal_starlight: 4
}

const MUGSMP_CREA_ATTRIBUT = 'minecraft:generic.max_health'
// Hors boss, Apotheosis ajoute deja beaucoup d'armure : on garde moins de la moitie du bonus de vie.
const MUGSMP_CREA_VIE_HORS_BOSS = 0.45
// Vie normale : le Slider ne craint que la pioche, l'enderman sert aux fermes a chute.
const MUGSMP_CREA_VIE_NORMALE = ['aether:slider', 'aether:sun_spirit', 'minecraft:enderman']
// Allies invoques ou apprivoises que leur mod range parmi les monstres.
const MUGSMP_CREA_ALLIES = /_servant$|_pet$|:summoned_|^evilcraft:controlled_zombie$/

let mugsmpCreaPalier = 0

// Le palier est relu toutes les cinq secondes, pas à chaque créature.
function mugsmpCreaLire() {
  mugsmpCreaPalier = mugsmpComPalier()
}

ServerEvents.tick(event => {
  if (event.server.tickCount % 100 === 0) mugsmpCreaLire()
})

// Le boss du samedi a déjà ses propres réglages (samedi.js).
function mugsmpCreaConcernee(entite) {
  return entite.isLiving() && !entite.isPlayer() &&
    (entite.isMonster() || MUGSMP_COMBAT_BOSS[String(entite.type)] !== undefined) &&
    !entite.getTags().contains('mugsmp_samedi') && !MUGSMP_CREA_ALLIES.test(String(entite.type))
}

function mugsmpCreaRang(entite) {
  let mod = MUGSMP_CREA_MODS[String(entite.type).split(':')[0]] || 1
  let dimension = MUGSMP_DIMENSIONS[String(entite.level.dimension)] || 1
  return Math.max(mod, dimension)
}

// Vie d'une créature à un palier, par rapport à sa vie d'origine.
function mugsmpCreaVie(entite, palier) {
  let bonus = MUGSMP_CREA_RANG_VIE * (mugsmpCreaRang(entite) - 1) + MUGSMP_CREA_VIE * (palier - 1)
  if (!mugsmpCombatEstBoss(entite, String(entite.type))) bonus *= MUGSMP_CREA_VIE_HORS_BOSS
  return 1 + bonus
}

EntityEvents.spawned(event => {
  let entite = event.entity
  if (!mugsmpCreaConcernee(entite)) return
  // L'événement revient à chaque chargement du chunk : une créature déjà réglée
  // pour ce palier n'est ni renforcée deux fois, ni soignée. Un gardien né sous
  // un palier plus bas est remis à niveau.
  if (mugsmpCreaPalier === 0) mugsmpCreaLire()
  let ancien = entite.persistentData.getInt('mugsmpCrea')
  if (ancien >= mugsmpCreaPalier) return
  entite.persistentData.putInt('mugsmpCrea', mugsmpCreaPalier)
  if (MUGSMP_CREA_VIE_NORMALE.indexOf(String(entite.type)) >= 0) return
  let facteur = mugsmpCreaVie(entite, mugsmpCreaPalier) / (ancien > 0 ? mugsmpCreaVie(entite, ancien) : 1)
  if (facteur <= 1) return
  let avant = entite.getMaxHealth()
  // La vie de base est enregistrée avec la créature : elle survit au
  // déchargement du chunk et au redémarrage.
  entite.setAttributeBaseValue(MUGSMP_CREA_ATTRIBUT, entite.getAttributeBaseValue(MUGSMP_CREA_ATTRIBUT) * facteur)
  let apres = entite.getMaxHealth()
  if (avant > 0 && apres > avant) entite.setHealth(entite.getHealth() * apres / avant)
})

EntityEvents.beforeHurt(event => {
  if (!event.entity.isPlayer()) return
  let auteur = event.source.getActual()
  if (!auteur || !mugsmpCreaConcernee(auteur)) return
  if (mugsmpCreaPalier === 0) mugsmpCreaLire()
  let bonus = MUGSMP_CREA_RANG_DEGATS * (mugsmpCreaRang(auteur) - 1)
  // Les boss suivis ont déjà un bonus de retard par palier dans combat.js.
  if (MUGSMP_COMBAT_BOSS[String(auteur.type)] === undefined) bonus += MUGSMP_CREA_DEGATS * (mugsmpCreaPalier - 1)
  if (bonus > 0) event.setDamage(event.damage * (1 + bonus))
})
