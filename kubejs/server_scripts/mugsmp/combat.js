// MugSMP - équilibrage des boss suivis par les paliers.
//
// Trois réglages, tous modifiables ici :
// 1. Groupe : la vie d'un boss grandit avec le nombre de joueurs présents.
// 2. Plafond : un coup ne retire jamais plus qu'une part fixe de la vie de base,
//    pour qu'un équipement avancé ne tue pas un boss en trois coups.
// 3. Retard : un boss affronté après son palier prévu frappe plus fort.

// Rayon dans lequel un joueur compte comme participant au combat.
const MUGSMP_COMBAT_RAYON = 64
// Vie ajoutée par joueur au-delà du premier (0.5 = +50 % de la vie de base).
const MUGSMP_COMBAT_VIE_PAR_JOUEUR = 0.5
// Nombre de joueurs au-delà duquel la vie ne grandit plus.
const MUGSMP_COMBAT_JOUEURS_MAX = 12
// Part de la vie de base qu'un seul coup peut retirer au maximum.
const MUGSMP_COMBAT_PLAFOND = 0.06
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
  'cataclysm:the_harbinger': 1,
  'cataclysm:ignis': 2,
  'cataclysm:netherite_monstrosity': 2,
  'minecraft:wither': 2,
  'bosses_of_mass_destruction:gauntlet': 2,
  'twilightforest:hydra': 2,
  'undergarden:forgotten_guardian': 3,
  'minecraft:ender_dragon': 3
}

const MUGSMP_COMBAT_VIE = 'minecraft:generic.max_health'
const MUGSMP_COMBAT_CLE = 'mugsmp:groupe'

function mugsmpCombatPalier() {
  let etat = JsonIO.read('kubejs/config/mugsmp-etat.json')
  return etat && etat.palier ? Number(etat.palier) : 1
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

// Ajuste la vie du boss au plus grand groupe vu pendant le combat. Le groupe
// retenu ne redescend jamais, pour qu'on ne puisse pas faire fondre la vie en
// s'éloignant.
function mugsmpCombatGroupe(boss) {
  let donnees = boss.persistentData
  let retenu = donnees.getInt('mugsmpJoueurs')
  let presents = mugsmpCombatJoueurs(boss)
  let groupe = Math.max(retenu, presents, 1)
  let base = boss.getAttributeBaseValue(MUGSMP_COMBAT_VIE)
  let voulu = base * (1 + MUGSMP_COMBAT_VIE_PAR_JOUEUR * (groupe - 1))
  let avant = boss.getMaxHealth()
  if (groupe === retenu && avant >= voulu * 0.99) return
  boss.modifyAttribute(MUGSMP_COMBAT_VIE, MUGSMP_COMBAT_CLE, MUGSMP_COMBAT_VIE_PAR_JOUEUR * (groupe - 1), 'add_multiplied_base')
  donnees.putInt('mugsmpJoueurs', groupe)
  let apres = boss.getMaxHealth()
  // La vie restante garde la même proportion quand le groupe grandit.
  if (groupe > retenu && avant > 0 && apres > avant) {
    boss.setHealth(Math.min(apres, boss.getHealth() * apres / avant))
  }
}

EntityEvents.beforeHurt(event => {
  let cible = event.entity
  let id = String(cible.type)

  // Coups reçus par un boss : vie de groupe, puis plafond par coup.
  if (MUGSMP_COMBAT_BOSS[id] !== undefined) {
    let genre = String(event.source.getMsgId())
    if (genre === 'genericKill' || genre === 'outOfWorld') return
    mugsmpCombatGroupe(cible)
    let plafond = cible.getAttributeBaseValue(MUGSMP_COMBAT_VIE) * MUGSMP_COMBAT_PLAFOND
    if (event.damage > plafond) event.setDamage(plafond)
    return
  }

  // Coups donnés par un boss à un joueur : plus forts s'il est affronté en retard.
  if (!cible.isPlayer()) return
  let auteur = event.source.getEntity()
  if (!auteur) return
  let prevu = MUGSMP_COMBAT_BOSS[String(auteur.type)]
  if (prevu === undefined) return
  let retard = mugsmpCombatPalier() - prevu
  if (retard <= 0) return
  event.setDamage(event.damage * (1 + MUGSMP_COMBAT_DEGATS_PAR_PALIER * retard))
})
