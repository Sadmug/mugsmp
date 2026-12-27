// MugSMP - équilibrage des armes et des boss suivis par les paliers.
//
// Quatre réglages, tous modifiables ici :
// 1. Groupe : la vie d'un boss grandit avec le nombre de joueurs présents.
// 2. Armes : les coups et les tirs des joueurs font plus mal à tout ce qui n'est
//    pas un joueur. Le PvP ne change pas. Aucun plafond de dégâts sur les boss.
// 3. Boss : leurs coups font plus mal aux joueurs.
// 4. Retard : un boss affronté après son palier prévu frappe encore plus fort.

// Rayon dans lequel un joueur compte comme participant au combat.
const MUGSMP_COMBAT_RAYON = 64
// Vie ajoutée par joueur au-delà du premier (0.5 = +50 % de la vie de base).
const MUGSMP_COMBAT_VIE_PAR_JOUEUR = 0.5
// Part de la vie gardée pour le premier joueur : un boss affronté seul ou à deux
// durait trop longtemps à 1, et devenait trop facile à 0.65 (essais de décembre 2026).
// Presque sans effet à dix.
const MUGSMP_COMBAT_VIE_SEUL = 0.8
// Nombre de joueurs au-delà duquel la vie ne grandit plus.
const MUGSMP_COMBAT_JOUEURS_MAX = 12
// Dégâts des armes des joueurs hors PvP (1.25 = +25 %).
const MUGSMP_COMBAT_ARMES = 1.25
// Ce qui compte comme une arme : coup au corps à corps, flèche, trident.
const MUGSMP_COMBAT_GENRES = ['player', 'arrow', 'trident']
// Dégâts des boss contre les joueurs (1.3 = +30 %). Le boss du samedi a sa propre force.
const MUGSMP_COMBAT_DEGATS_BOSS = 1.3
// Dégâts ajoutés par palier de retard (0.25 = +25 % par palier).
const MUGSMP_COMBAT_DEGATS_PAR_PALIER = 0.25

// Palier auquel chaque boss est prévu : celui où sa dimension est ouverte.
const MUGSMP_COMBAT_BOSS = {
  'mowziesmobs:ferrous_wroughtnaut': 1,
  'mowziesmobs:frostmaw': 1,
  'minecraft:elder_guardian': 1,
  'illagerinvasion:invoker': 1,
  'bosses_of_mass_destruction:lich': 1,
  'bosses_of_mass_destruction:void_blossom': 1,
  'irons_spellbooks:dead_king': 1,
  'cataclysm:the_leviathan': 1,
  'cataclysm:ancient_remnant': 1,
  'cataclysm:the_harbinger': 2,
  'cataclysm:ignis': 2,
  'cataclysm:netherite_monstrosity': 2,
  'minecraft:wither': 2,
  'bosses_of_mass_destruction:gauntlet': 2,
  'twilightforest:hydra': 2,
  'undergarden:forgotten_guardian': 3,
  'minecraft:ender_dragon': 3
}

// Boss hors paliers qui ont aussi une vie de groupe (sans bonus de retard).
const MUGSMP_COMBAT_GROUPE_AUSSI = [
  'twilightforest:naga', 'twilightforest:lich', 'twilightforest:minoshroom', 'twilightforest:knight_phantom',
  'twilightforest:ur_ghast', 'twilightforest:alpha_yeti', 'twilightforest:snow_queen',
  'aether:valkyrie_queen', 'aether:slider', 'aether:sun_spirit',
  'mowziesmobs:umvuthi', 'eternal_starlight:lunar_monstrosity', 'eternal_starlight:permafrost',
  'legendary_monsters:cloud_golem', 'legendary_monsters:overgrown_colossus', 'legendary_monsters:ancient_guardian',
  'legendary_monsters:posessed_paladin', 'legendary_monsters:annihilation_pursuer',
  'eternal_starlight:the_gatekeeper', 'eternal_starlight:starlight_golem', 'eternal_starlight:solar_creeper',
  'cataclysm:maledictus', 'cataclysm:scylla', 'cataclysm:ender_guardian', 'bosses_of_mass_destruction:obsidilith',
  'alexscaves:luxtructosaurus', 'alexscaves:hullbreaker', 'alexscaves:forsaken'
]
// Vie ajoutee par joueur quand 0.5 ne convient pas. Le Wroughtnaut n'encaisse qu'un
// coup ou deux par ouverture ; les autres ont si peu de vie qu'un groupe les tue
// en moins d'une minute.
const MUGSMP_COMBAT_VIE_PAR_JOUEUR_BOSS = {
  'mowziesmobs:ferrous_wroughtnaut': 0.1,
  'minecraft:elder_guardian': 2,
  'mowziesmobs:frostmaw': 1, 'mowziesmobs:umvuthi': 1,
  'bosses_of_mass_destruction:lich': 1, 'undergarden:forgotten_guardian': 1,
  'twilightforest:naga': 1, 'twilightforest:lich': 1, 'twilightforest:minoshroom': 1,
  'twilightforest:alpha_yeti': 1, 'twilightforest:snow_queen': 1,
  'legendary_monsters:overgrown_colossus': 1, 'legendary_monsters:ancient_guardian': 1,
  'legendary_monsters:posessed_paladin': 1
}

const MUGSMP_COMBAT_VIE = 'minecraft:generic.max_health'
// Vie la plus haute que le jeu accepte. Au-delà, les coups reçus sont réduits
// d'autant, ce qui revient au même pour la durée du combat.
const MUGSMP_COMBAT_VIE_LIMITE = 1024

function mugsmpCombatPalier() {
  return mugsmpComPalier()
}

// Joueurs en survie ou aventure dans le rayon du boss.
function mugsmpCombatJoueurs(boss) {
  let total = 0
  let dimension = String(boss.level.dimension)
  boss.server.getPlayerList().getPlayers().forEach(joueur => {
    if (joueur.isCreative() || joueur.isSpectator()) return
    if (String(joueur.level.dimension) !== dimension) return
    let dx = joueur.getX() - boss.getX()
    let dy = joueur.getY() - boss.getY()
    let dz = joueur.getZ() - boss.getZ()
    if (dx * dx + dy * dy + dz * dz <= MUGSMP_COMBAT_RAYON * MUGSMP_COMBAT_RAYON) total++
  })
  return Math.min(total, MUGSMP_COMBAT_JOUEURS_MAX)
}

function mugsmpCombatEstSamedi(entite) {
  return entite.getTags().contains('mugsmp_samedi')
}

function mugsmpCombatEstBoss(entite, id) {
  return MUGSMP_COMBAT_BOSS[id] !== undefined || MUGSMP_COMBAT_GROUPE_AUSSI.indexOf(id) >= 0 || mugsmpCombatEstSamedi(entite)
}

// Ajuste la vie du boss au plus grand groupe vu pendant le combat. Le groupe
// retenu ne redescend pas tant que le boss est entame. A pleine vie, c'est un
// nouveau combat : on repart des joueurs presents. La vie est ecrite dans la
// valeur de base, qui survit au dechargement du chunk et au redemarrage.
// Renvoie la vie voulue, meme au-dessus de la limite du jeu.
function mugsmpCombatGroupe(boss) {
  let donnees = boss.persistentData
  let base = donnees.getDouble('mugsmpVieBase')
  if (base <= 0) {
    base = boss.getAttributeBaseValue(MUGSMP_COMBAT_VIE)
    donnees.putDouble('mugsmpVieBase', base)
  }
  let avant = boss.getMaxHealth()
  let retenu = boss.getHealth() >= avant * 0.99 ? 0 : donnees.getInt('mugsmpJoueurs')
  let groupe = Math.max(retenu, mugsmpCombatJoueurs(boss), 1)
  let part = mugsmpCombatEstSamedi(boss) ? 1 : MUGSMP_COMBAT_VIE_PAR_JOUEUR_BOSS[String(boss.type)] || MUGSMP_COMBAT_VIE_PAR_JOUEUR
  let seul = mugsmpCombatEstSamedi(boss) ? 1 : MUGSMP_COMBAT_VIE_SEUL
  let voulu = base * (seul + part * (groupe - 1))
  donnees.putInt('mugsmpJoueurs', groupe)
  if (boss.getAttributeBaseValue(MUGSMP_COMBAT_VIE) === voulu) return voulu
  let proportion = boss.getHealth() / avant
  boss.setAttributeBaseValue(MUGSMP_COMBAT_VIE, voulu)
  boss.setHealth(boss.getMaxHealth() * proportion)
  return voulu
}

// Apres un coup, le jeu ignore pendant une demi-seconde tout coup plus faible.
// Better Combat leve ce delai pour les armes de melee, mais ni pour les fleches
// et les sorts d'Iron's Spells, ni pour les tetes du dragon et de l'hydre.
const MUGSMP_COMBAT_PARTIES = ['minecraft:ender_dragon', 'twilightforest:hydra']
let mugsmpCombatDerniers = {}
let mugsmpCombatMenage = 0
let mugsmpCombatArret = false
NativeEvents.onEvent('net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent', event => {
  if (mugsmpCombatArret) return
  try {
    let cible = event.entity
    if (cible.isPlayer()) return
    let id = String(cible.type)
    if (!mugsmpCombatEstBoss(cible, id)) return
    let auteur = event.source.getActual()
    if (!auteur || !auteur.isPlayer()) return
    let genre = String(event.source.getType())
    let tir = genre === 'arrow' || genre === 'trident' || genre.slice(-6) === '_magic'
    let partie = genre === 'player' && MUGSMP_COMBAT_PARTIES.indexOf(id) >= 0
    if (!tir && !partie) return
    let cle = cible.getStringUuid() + ' ' + auteur.username + ' ' + genre
    let tick = cible.server.tickCount
    // Les vieux combats sont oubliés chaque minute, sinon la liste grossit sans fin.
    if (tick < mugsmpCombatMenage || tick - mugsmpCombatMenage > 1200) {
      mugsmpCombatDerniers = {}
      mugsmpCombatMenage = tick
    }
    let dernier = mugsmpCombatDerniers[cle]
    if (dernier !== undefined && tick >= dernier && tick - dernier < (partie ? 1 : 10)) return
    mugsmpCombatDerniers[cle] = tick
    cible.invulnerableTime = 0
  } catch (erreur) {
    mugsmpCombatArret = true
    console.error('MugSMP : delai des boss desactive. ' + erreur)
  }
})

EntityEvents.beforeHurt(event => {
  let cible = event.entity
  let id = String(cible.type)

  let auteur = event.source.getActual()

  // Coups reçus par une créature : vie de groupe des boss, puis bonus des armes.
  if (!cible.isPlayer()) {
    if (!cible.isLiving()) return
    let genre = String(event.source.getType())
    if (genre === 'genericKill' || genre === 'outOfWorld') return
    let voulu = mugsmpCombatEstBoss(cible, id) ? mugsmpCombatGroupe(cible) : cible.getAttributeBaseValue(MUGSMP_COMBAT_VIE)
    let facteur = voulu > MUGSMP_COMBAT_VIE_LIMITE ? Math.min(1, cible.getMaxHealth() / voulu) : 1
    if (auteur && auteur.isPlayer() && MUGSMP_COMBAT_GENRES.indexOf(genre) >= 0) {
      facteur *= MUGSMP_COMBAT_ARMES
    }
    let degats = event.damage * facteur
    if (facteur !== 1) event.setDamage(degats)
    // En dernier : un souci dans le bilan ne doit pas toucher au combat.
    if (auteur && auteur.isPlayer() && mugsmpCombatEstBoss(cible, id)) mugsmpGuildeCoup(cible, auteur, degats)
    return
  }

  // Coups donnés par un boss à un joueur, plus forts encore s'il est affronté en retard.
  if (!auteur) return
  let agresseur = String(auteur.type)
  let prevu = MUGSMP_COMBAT_BOSS[agresseur]
  if (prevu === undefined && MUGSMP_COMBAT_GROUPE_AUSSI.indexOf(agresseur) < 0) return
  let facteur = mugsmpCombatEstSamedi(auteur) ? 1 : MUGSMP_COMBAT_DEGATS_BOSS
  let retard = prevu === undefined ? 0 : mugsmpCombatPalier() - prevu
  if (retard > 0) facteur *= 1 + MUGSMP_COMBAT_DEGATS_PAR_PALIER * retard
  if (facteur !== 1) event.setDamage(event.damage * facteur)
})
