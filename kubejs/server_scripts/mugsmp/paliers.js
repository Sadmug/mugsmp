// MugSMP - paliers de la saison, communs à tout le serveur.
//
// Un palier s'ouvre pour tout le monde quand deux conditions sont réunies :
//   1. les boss requis ont été vaincus (par n'importe quel joueur),
//   2. un administrateur lance /palier ouvrir.
// Il n'y a pas de date imposée : c'est l'administrateur qui choisit le moment.
//
// Les seize yeux du portail de l'End (End Remastered) sont des objets uniques :
// chacun tombe une seule fois, à la première victoire sur son boss, et ne peut
// être ni fabriqué ni trouvé ailleurs. Le portail en demande douze.
//
// L'état du serveur (palier courant, boss vaincus) est écrit dans
// kubejs/config/mugsmp-etat.json. Ce fichier n'est pas livré avec le pack :
// il appartient au serveur et survit aux mises à jour.

const MUGSMP_ETAT = 'kubejs/config/mugsmp-etat.json'
const MUGSMP_PALIER_MAX = 4

// Boss suivis par le serveur. "oeil" : l'œil unique lâché à la première victoire.
const MUGSMP_SUIVIS = {
  'mowziesmobs:ferrous_wroughtnaut': { nom: 'Ferrous Wroughtnaut', oeil: 'endrem:lost_eye' },
  'mowziesmobs:frostmaw': { nom: 'Frostmaw', oeil: 'endrem:cold_eye' },
  'cataclysm:ignis': { nom: 'Ignis', oeil: 'endrem:nether_eye' },
  'cataclysm:netherite_monstrosity': { nom: 'Netherite Monstrosity', oeil: 'endrem:cursed_eye' },
  'minecraft:wither': { nom: 'Wither', oeil: 'endrem:wither_eye' },
  'minecraft:elder_guardian': { nom: 'Elder Guardian', oeil: 'endrem:guardian_eye' },
  'illagerinvasion:invoker': { nom: 'Invoker', oeil: 'endrem:magical_eye' },
  'bosses_of_mass_destruction:lich': { nom: 'Night Lich', oeil: 'endrem:undead_eye' },
  'bosses_of_mass_destruction:void_blossom': { nom: 'Void Blossom', oeil: 'endrem:exotic_eye' },
  'bosses_of_mass_destruction:gauntlet': { nom: 'Nether Gauntlet', oeil: 'endrem:corrupted_eye' },
  'twilightforest:hydra': { nom: 'Hydra', oeil: 'endrem:rogue_eye' },
  'irons_spellbooks:dead_king': { nom: 'The Dead King', oeil: 'endrem:evil_eye' },
  'cataclysm:the_leviathan': { nom: 'The Leviathan', oeil: 'endrem:black_eye' },
  'cataclysm:ancient_remnant': { nom: 'Ancient Remnant', oeil: 'endrem:old_eye' },
  'cataclysm:the_harbinger': { nom: 'The Harbinger', oeil: 'endrem:witch_eye' },
  'undergarden:forgotten_guardian': { nom: 'Forgotten Guardian', oeil: 'endrem:cryptic_eye' },
  'minecraft:ender_dragon': { nom: 'Ender Dragon', oeil: null }
}

// Boss à vaincre pour ouvrir chaque palier. "tous" : chacun est requis.
// "un" : un seul de la liste suffit.
const MUGSMP_BOSS = {
  2: { tous: ['mowziesmobs:ferrous_wroughtnaut', 'mowziesmobs:frostmaw'], un: [] },
  3: { tous: ['cataclysm:ignis', 'cataclysm:netherite_monstrosity'], un: [] },
  4: { tous: ['minecraft:ender_dragon'], un: [] }
}

// Palier à partir duquel chaque dimension est accessible.
// Une dimension absente de cette liste est toujours ouverte.
// L'End est ouvert dès le palier 3, mais son portail demande douze yeux.
const MUGSMP_DIMENSIONS = {
  'minecraft:the_nether': 2,
  'twilightforest:twilight_forest': 2,
  'the_bumblezone:the_bumblezone': 2,
  'undergarden:undergarden': 3,
  'deeperdarker:otherside': 3,
  'minecraft:the_end': 3,
  'aether:the_aether': 4,
  'eternal_starlight:starlight': 4
}

// Recettes retirées tant que le palier n'est pas ouvert. Chaque entrée est un
// filtre de recette KubeJS, par exemple { output: 'minecraft:diamond_pickaxe' }
// ou { id: 'create:crafting/kinetics/steam_engine' }.
const MUGSMP_RECETTES = {
  2: [],
  3: [],
  4: []
}

function mugsmpNom(id) {
  return MUGSMP_SUIVIS[id].nom
}

function mugsmpEstUnOeil(idObjet) {
  let id = String(idObjet)
  return id.indexOf('endrem:') === 0 && id.lastIndexOf('_eye') === id.length - 4
}

function mugsmpEtat() {
  let etat = { palier: 1, boss: {} }
  let lu = null
  try {
    lu = JsonIO.read(MUGSMP_ETAT)
  } catch (erreur) {
    lu = null
  }
  if (lu) {
    if (lu.palier) etat.palier = Math.max(1, Math.min(MUGSMP_PALIER_MAX, Math.floor(Number(lu.palier))))
    if (lu.boss) {
      Object.keys(MUGSMP_SUIVIS).forEach(id => {
        if (lu.boss[id]) etat.boss[id] = true
      })
    }
  }
  return etat
}

function mugsmpEcrire(etat) {
  JsonIO.write(MUGSMP_ETAT, { palier: etat.palier, boss: etat.boss })
}

// Liste des boss qu'il reste à vaincre pour ouvrir le palier.
function mugsmpBossManquants(palier, etat) {
  let regle = MUGSMP_BOSS[palier]
  if (!regle) return []
  let manquants = regle.tous.filter(id => !etat.boss[id]).map(mugsmpNom)
  if (regle.un.length > 0 && !regle.un.some(id => etat.boss[id])) {
    manquants.push('un parmi : ' + regle.un.map(mugsmpNom).join(', '))
  }
  return manquants
}

function mugsmpYeux(etat) {
  let porteurs = Object.keys(MUGSMP_SUIVIS).filter(id => MUGSMP_SUIVIS[id].oeil)
  return {
    obtenus: porteurs.filter(id => etat.boss[id]).length,
    total: porteurs.length,
    restants: porteurs.filter(id => !etat.boss[id])
  }
}

function mugsmpResume(etat) {
  let lignes = ['Palier actuel : ' + etat.palier + ' sur ' + MUGSMP_PALIER_MAX]
  let yeux = mugsmpYeux(etat)
  lignes.push('Yeux de l\'End obtenus : ' + yeux.obtenus + ' sur ' + yeux.total + ' (le portail en demande 12)')
  if (yeux.restants.length > 0) {
    lignes.push('Boss qui portent encore un œil : ' + yeux.restants.map(mugsmpNom).join(', '))
  }
  if (etat.palier >= MUGSMP_PALIER_MAX) return lignes
  let suivant = etat.palier + 1
  let manquants = mugsmpBossManquants(suivant, etat)
  if (manquants.length > 0) {
    lignes.push('Pour ouvrir le palier ' + suivant + ', il reste à vaincre : ' + manquants.join(' ; '))
  } else {
    lignes.push('Le palier ' + suivant + ' peut être ouvert par un administrateur.')
  }
  return lignes
}

// Recettes : tout ce qui appartient à un palier fermé est retiré, et les yeux
// ne se fabriquent jamais.
ServerEvents.recipes(event => {
  event.remove({ output: /^endrem:.*_eye$/ })
  let palier = mugsmpEtat().palier
  Object.keys(MUGSMP_RECETTES).forEach(cle => {
    if (palier < Number(cle)) {
      MUGSMP_RECETTES[cle].forEach(filtre => event.remove(filtre))
    }
  })
})

// Boss : à la première victoire, on note le boss et son œil tombe sur place.
// L'œil au sol ne disparaît pas avec le temps et ne craint ni le feu, ni la
// lave, ni les explosions.
EntityEvents.death(event => {
  let id = String(event.entity.type)
  let suivi = MUGSMP_SUIVIS[id]
  if (!suivi) return
  let etat = mugsmpEtat()
  if (etat.boss[id]) return
  etat.boss[id] = true
  mugsmpEcrire(etat)
  event.server.tell('[MugSMP] ' + suivi.nom + ' a été vaincu pour la première fois !')
  if (suivi.oeil) {
    let objet = event.level.createEntity('minecraft:item')
    objet.item = Item.of(suivi.oeil)
    objet.setPosition(event.entity.x, event.entity.y + 0.5, event.entity.z)
    objet.mergeNbt({ Invulnerable: true, Age: -32768, PickupDelay: 40, Glowing: true })
    objet.spawn()
    let yeux = mugsmpYeux(etat)
    event.server.tell('[MugSMP] Il a lâché un œil de l\'End : ' + yeux.obtenus + ' sur ' + yeux.total + '.')
  }
  if (etat.palier < MUGSMP_PALIER_MAX && mugsmpBossManquants(etat.palier + 1, etat).length === 0) {
    event.server.tell('[MugSMP] Tous les boss du palier ' + (etat.palier + 1) + ' sont vaincus.')
  }
})

// Un œil jeté ou tombé d'un inventaire reste indestructible.
EntityEvents.spawned(event => {
  let entite = event.entity
  if (String(entite.type) !== 'minecraft:item') return
  if (!entite.item || !mugsmpEstUnOeil(entite.item.id)) return
  entite.mergeNbt({ Invulnerable: true, Age: -32768 })
})

// Dimensions : un joueur qui entre dans une dimension fermée est renvoyé au
// point d'apparition du monde. Les joueurs en mode créatif ne sont pas concernés.
PlayerEvents.tick(event => {
  let joueur = event.player
  if (event.server.tickCount % 40 !== 0) return
  let dimension = String(joueur.level.dimension)
  let requis = 0
  Object.keys(MUGSMP_DIMENSIONS).forEach(cle => {
    if (dimension === cle || dimension.endsWith(' ' + cle + ']')) requis = MUGSMP_DIMENSIONS[cle]
  })
  if (!requis) return
  if (joueur.isCreative() || joueur.isSpectator()) return
  if (mugsmpEtat().palier >= requis) return
  let spawn = event.server.overworld().getSharedSpawnPos()
  event.server.runCommandSilent(
    'execute in minecraft:overworld run tp ' + joueur.username + ' ' + spawn.getX() + ' ' + spawn.getY() + ' ' + spawn.getZ()
  )
  joueur.tell('[MugSMP] Cette dimension s\'ouvrira au palier ' + requis + '.')
})

// Commandes : /palier pour tout le monde ; /palier ouvrir, /palier forcer et
// /palier oeil <nom> pour les administrateurs.
ServerEvents.commandRegistry(event => {
  const Commands = event.commands

  let afficher = contexte => {
    mugsmpResume(mugsmpEtat()).forEach(ligne => contexte.source.sendSystemMessage(Text.of(ligne)))
    return 1
  }

  let ouvrir = (contexte, forcer) => {
    let etat = mugsmpEtat()
    if (etat.palier >= MUGSMP_PALIER_MAX) {
      contexte.source.sendSystemMessage(Text.of('Le dernier palier est déjà ouvert.'))
      return 0
    }
    let suivant = etat.palier + 1
    let manquants = mugsmpBossManquants(suivant, etat)
    if (!forcer && manquants.length > 0) {
      contexte.source.sendSystemMessage(Text.of('Le palier ' + suivant + ' ne peut pas encore s\'ouvrir.'))
      mugsmpResume(etat).forEach(ligne => contexte.source.sendSystemMessage(Text.of(ligne)))
      return 0
    }
    etat.palier = suivant
    mugsmpEcrire(etat)
    let serveur = contexte.source.server
    serveur.tell('[MugSMP] Le palier ' + suivant + ' est ouvert pour tout le serveur !')
    serveur.runCommandSilent('title @a title {"text":"Palier ' + suivant + '","color":"gold"}')
    serveur.runCommandSilent('reload')
    return 1
  }

  // Secours : redonne un œil perdu (tombé dans le vide, joueur parti avec).
  let oeil = Commands.literal('oeil').requires(source => source.hasPermission(2))
  Object.keys(MUGSMP_SUIVIS).forEach(id => {
    let objet = MUGSMP_SUIVIS[id].oeil
    if (!objet) return
    oeil.then(
      Commands.literal(objet.replace('endrem:', '')).executes(contexte => {
        contexte.source.server.runCommandSilent('give ' + contexte.source.getTextName() + ' ' + objet)
        contexte.source.sendSystemMessage(Text.of('Œil redonné : ' + objet + ' (' + MUGSMP_SUIVIS[id].nom + ').'))
        return 1
      })
    )
  })

  event.register(
    Commands.literal('palier')
      .executes(afficher)
      .then(
        Commands.literal('ouvrir')
          .requires(source => source.hasPermission(2))
          .executes(contexte => ouvrir(contexte, false))
      )
      .then(
        Commands.literal('forcer')
          .requires(source => source.hasPermission(2))
          .executes(contexte => ouvrir(contexte, true))
      )
      .then(oeil)
  )
})
