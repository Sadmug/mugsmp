// MugSMP - boss du samedi.
//
// Chaque samedi à 21 h, un monstre géant apparaît dans l'arène. Tous ceux qui
// l'ont assez frappé sont payés. Ce n'est pas un boss des paliers : il ne donne
// ni œil, ni arme unique, et n'ouvre rien.
//
// À faire une fois : un administrateur se place au centre de l'arène, dans
// l'Overworld, et lance /samedi arene. Prévoir 20 blocs libres autour et 8 de haut.

const MUGSMP_SAMEDI_ETAT = 'kubejs/config/mugsmp-samedi.json'
const MUGSMP_SAMEDI_HEURE = 21
// Le boss s'en va après ce nombre de minutes.
const MUGSMP_SAMEDI_DUREE = 30
// Serveur allume en retard : le boss vient quand meme jusqu'a 23 h.
const MUGSMP_SAMEDI_RETARD = 120
// Paye par participant, multipliée par le palier du serveur.
const MUGSMP_SAMEDI_PAYE = 1000
// Part des dégâts à faire pour être payé.
const MUGSMP_SAMEDI_PART = 0.02

// Un boss par semaine, dans l'ordre. "pouvoir" s'affiche toutes les vingt secondes et
// "effet" s'applique au boss ou aux joueurs de l'arène : cible, effet, secondes, force.
const MUGSMP_SAMEDI_BOSS = [
  { nom: 'Le Taureau du samedi', type: 'minecraft:ravager', taille: 1.8, plus: '', pouvoir: 'il charge', effet: 'boss minecraft:speed 5 2' },
  { nom: 'Le Grand Squelette', type: 'minecraft:wither_skeleton', taille: 2.5, plus: ',HandItems:[{id:"minecraft:netherite_axe",count:1},{}],HandDropChances:[0f,0f]', pouvoir: 'il éteint la lumière', effet: 'joueurs minecraft:darkness 5 0' },
  { nom: 'Le Videur du bastion', type: 'minecraft:piglin_brute', taille: 2.5, plus: ',IsImmuneToZombification:1b,HandItems:[{id:"minecraft:golden_axe",count:1},{}],HandDropChances:[0f,0f]', pouvoir: 'il s\'énerve', effet: 'boss minecraft:strength 5 0' },
  { nom: 'Le Vieux Pharaon', type: 'minecraft:husk', taille: 3, plus: '', pouvoir: 'ses jambes de plomb', effet: 'joueurs minecraft:slowness 5 1' },
  { nom: 'Le Bûcheron fou', type: 'minecraft:vindicator', taille: 2.2, plus: ',HandItems:[{id:"minecraft:iron_axe",count:1},{}],HandDropChances:[0f,0f]', pouvoir: 'il accélère', effet: 'boss minecraft:speed 5 1' },
  { nom: 'Le Sanglier maudit', type: 'minecraft:zoglin', taille: 2, plus: '', pouvoir: 'il fait voler tout le monde', effet: 'joueurs minecraft:levitation 1 2' }
]

// Dégâts par joueur pendant le combat en cours.
let mugsmpSamediCoups = {}

function mugsmpSamediLire() {
  return mugsmpComLire(MUGSMP_SAMEDI_ETAT, { arene: null, semaine: 0, annonce: 0, actif: false, fin: 0, tour: 0 })
}

function mugsmpSamediProchain(etat) {
  return MUGSMP_SAMEDI_BOSS[Math.floor(etat.tour) % MUGSMP_SAMEDI_BOSS.length]
}

// Le pouvoir du boss en cours. Le tour a déjà avancé d'un quand il est apparu.
function mugsmpSamediPouvoir(serveur, etat) {
  let boss = MUGSMP_SAMEDI_BOSS[(Math.floor(etat.tour) - 1) % MUGSMP_SAMEDI_BOSS.length]
  let a = etat.arene
  let parts = boss.effet.split(' ')
  let ici = 'execute in minecraft:overworld positioned ' + a.x + ' ' + a.y + ' ' + a.z + ' if entity @e[tag=mugsmp_samedi,distance=..24] run '
  let joueurs = '@a[distance=..24,gamemode=!creative,gamemode=!spectator]'
  let cible = parts[0] === 'boss' ? '@e[tag=mugsmp_samedi,distance=..24]' : joueurs
  serveur.runCommandSilent(ici + 'effect give ' + cible + ' ' + parts.slice(1).join(' '))
  serveur.runCommandSilent(ici + 'title ' + joueurs + ' actionbar ' + JSON.stringify({ text: boss.nom + ' : ' + boss.pouvoir + ' !', color: 'red' }))
}

function mugsmpSamediEst(entite) {
  return entite.getTags().contains('mugsmp_samedi')
}

function mugsmpSamediLancer(serveur, etat) {
  let boss = mugsmpSamediProchain(etat)
  let palier = mugsmpComPalier()
  // Vie pour un joueur seul. combat.js ajoute la vie de groupe (+100 % par joueur present).
  let vie = 600
  let attribut = (id, valeur) => '{id:"minecraft:generic.' + id + '",base:' + valeur + 'd}'
  let a = etat.arene
  mugsmpSamediCoups = {}
  etat.coups = {}
  etat.actif = true
  etat.fin = Math.floor(Date.now() / 60000) + MUGSMP_SAMEDI_DUREE
  etat.tour++
  mugsmpComEcrire(MUGSMP_SAMEDI_ETAT, etat)
  serveur.runCommandSilent('execute in minecraft:overworld run forceload add ' + a.x + ' ' + a.z)
  serveur.runCommandSilent('execute in minecraft:overworld run summon ' + boss.type + ' ' + a.x + ' ' + a.y + ' ' + a.z +
    ' {Tags:["mugsmp_samedi","mugsmp_samedi_' + Math.floor(etat.tour) + '"],CustomName:\'{"text":"' + boss.nom + '","color":"red"}\',CustomNameVisible:1b,PersistenceRequired:1b,Glowing:1b,Health:' + vie + 'f,attributes:[' +
    [attribut('max_health', vie), attribut('scale', boss.taille), attribut('attack_damage', 8 + 4 * palier), attribut('knockback_resistance', 1)].join(',') + ']' + boss.plus + '}')
  serveur.tell('§4[Boss du samedi]§r ' + boss.nom + ' est dans l\'arène ! ' + mugsmpSamediOu(etat))
  serveur.runCommandSilent('execute as @a at @s run playsound minecraft:event.raid.horn master @s ~ ~ ~ 60 1')
}

function mugsmpSamediAnnonce(etat, temps) {
  return '§4[Boss du samedi]§r ' + (temps.jourSemaine === 5 ? 'Demain' : 'Ce soir') + ' à ' + MUGSMP_SAMEDI_HEURE + ' h : §c' + mugsmpSamediProchain(etat).nom + '§r. ' + mugsmpSamediOu(etat)
}

// Du vendredi au samedi soir, chaque joueur qui se connecte est prévenu.
PlayerEvents.loggedIn(event => {
  let etat = mugsmpSamediLire()
  let temps = mugsmpComTemps()
  if (mugsmpComNouveau(event.player) || !etat.arene || etat.actif || etat.semaine === temps.semaine) return
  if (temps.jourSemaine === 5 || (temps.jourSemaine === 6 && temps.minute < MUGSMP_SAMEDI_HEURE * 60)) event.player.tell(mugsmpSamediAnnonce(etat, temps))
})

function mugsmpSamediOu(etat) {
  return etat.arene ? 'Arène : ' + etat.arene.x + ' ' + etat.arene.y + ' ' + etat.arene.z + '.' : 'L\'arène n\'est pas encore placée.'
}

function mugsmpSamediFinir(serveur, etat) {
  etat.actif = false
  mugsmpComEcrire(MUGSMP_SAMEDI_ETAT, etat)
  serveur.runCommandSilent('execute in minecraft:overworld run forceload remove ' + etat.arene.x + ' ' + etat.arene.z)
}

ServerEvents.tick(event => {
  let serveur = event.server
  if (serveur.tickCount % 200 !== 0) return
  let etat = mugsmpSamediLire()
  if (!etat.arene) return
  if (etat.actif) {
    if (Math.floor(Date.now() / 60000) < etat.fin) {
      let a = etat.arene
      serveur.runCommandSilent('execute in minecraft:overworld positioned ' + a.x + ' ' + a.y + ' ' + a.z +
        ' as @e[tag=mugsmp_samedi,distance=24..] run tp @s ' + a.x + ' ' + a.y + ' ' + a.z)
      if (Object.keys(mugsmpSamediCoups).length > 0) {
        etat.coups = mugsmpSamediCoups
        mugsmpComEcrire(MUGSMP_SAMEDI_ETAT, etat)
      }
      if (serveur.tickCount % 400 === 0) mugsmpSamediPouvoir(serveur, etat)
      return
    }
    mugsmpSamediFinir(serveur, etat)
    serveur.runCommandSilent('kill @e[tag=mugsmp_samedi]')
    serveur.tell('§4[Boss du samedi]§r Trop tard, il est reparti. À samedi prochain.')
    mugsmpJournalNoter('samedi', 'le boss du samedi a gagné, la honte')
    return
  }
  let temps = mugsmpComTemps()
  // La veille, une annonce générale. Ceux qui arrivent plus tard la voient en entrant.
  if (temps.jourSemaine === 5 && etat.annonce < temps.semaine * 10 && serveur.getPlayerCount() > 0) {
    etat.annonce = temps.semaine * 10
    mugsmpComEcrire(MUGSMP_SAMEDI_ETAT, etat)
    serveur.tell(mugsmpSamediAnnonce(etat, temps))
    return
  }
  if (temps.jourSemaine !== 6 || etat.semaine === temps.semaine) return
  let avant = MUGSMP_SAMEDI_HEURE * 60 - temps.minute
  if (avant > 60 || avant <= -MUGSMP_SAMEDI_RETARD) return
  if (avant > 0) {
    // Deux rappels : une heure avant, puis dix minutes avant.
    let rappel = avant > 10 ? 1 : 2
    let numero = temps.semaine * 10 + rappel
    if (etat.annonce >= numero) return
    etat.annonce = numero
    mugsmpComEcrire(MUGSMP_SAMEDI_ETAT, etat)
    serveur.tell('§4[Boss du samedi]§r Il arrive dans ' + avant + ' minutes. ' + mugsmpSamediOu(etat))
    return
  }
  if (serveur.getPlayerCount() === 0) return
  // Serveur allumé en retard : cinq minutes pour que tout le monde se connecte.
  if (serveur.tickCount < 6000) {
    if (etat.annonce >= temps.semaine * 10 + 3) return
    etat.annonce = temps.semaine * 10 + 3
    mugsmpComEcrire(MUGSMP_SAMEDI_ETAT, etat)
    serveur.tell('§4[Boss du samedi]§r Le serveur vient de s\'ouvrir : il arrive dans ' + Math.ceil((6000 - serveur.tickCount) / 1200) + ' min. ' + mugsmpSamediOu(etat))
    return
  }
  etat.semaine = temps.semaine
  mugsmpSamediLancer(serveur, etat)
})

// Un boss oublie dans un chunk decharge disparait des qu'il se recharge.
EntityEvents.spawned(event => {
  if (event.entity.isPlayer() || !mugsmpSamediEst(event.entity)) return
  let etat = mugsmpSamediLire()
  if (!etat.actif || !event.entity.getTags().contains('mugsmp_samedi_' + Math.floor(etat.tour))) event.cancel()
})

EntityEvents.beforeHurt(event => {
  if (event.entity.isPlayer() || !mugsmpSamediEst(event.entity)) return
  let genre = String(event.source.getType())
  if (genre === 'genericKill' || genre === 'outOfWorld') return
  let auteur = event.source.getActual()
  if (!auteur || !auteur.isPlayer() || auteur.isCreative()) return
  // Les géants frappent de près et pas plus haut que leur tête : un joueur
  // perché au-dessus ne risque rien, ses coups ne comptent pas.
  if (auteur.y - event.entity.y > event.entity.getBbHeight()) {
    event.setDamage(0)
    auteur.setStatusMessage('Descends dans l\'arène : tes coups ne comptent pas de là-haut.')
    return
  }
  let nom = String(auteur.username)
  // Apres un redemarrage en plein combat, on reprend les coups enregistres.
  if (Object.keys(mugsmpSamediCoups).length === 0) mugsmpSamediCoups = mugsmpSamediLire().coups || {}
  mugsmpSamediCoups[nom] = (mugsmpSamediCoups[nom] || 0) + Math.min(event.damage, event.entity.getHealth())
})

EntityEvents.death(event => {
  if (event.entity.isPlayer() || !mugsmpSamediEst(event.entity)) return
  let etat = mugsmpSamediLire()
  if (!etat.actif) return
  mugsmpSamediFinir(event.server, etat)
  let noms = Object.keys(mugsmpSamediCoups).sort((a, b) => mugsmpSamediCoups[b] - mugsmpSamediCoups[a])
  let total = noms.reduce((somme, nom) => somme + mugsmpSamediCoups[nom], 0)
  let payes = noms.filter(nom => mugsmpSamediCoups[nom] >= total * MUGSMP_SAMEDI_PART)
  let paye = MUGSMP_SAMEDI_PAYE * mugsmpComPalier()
  payes.forEach((nom, rang) => mugsmpComVerserNom(event.server, nom, rang === 0 ? Math.round(paye * 1.5) : paye))
  if (payes.length === 0) {
    event.server.tell('§4[Boss du samedi]§r Il est tombé tout seul. Personne n\'est payé.')
    return
  }
  event.server.tell('§4[Boss du samedi]§r Il est tombé ! ' + paye + ' dinars pour ' + payes.join(', ') + '. Meilleur frappeur : ' + payes[0] + ', payé une fois et demie.')
  mugsmpJournalNoter('samedi', 'le boss du samedi est tombé, ' + payes[0] + ' a le plus tapé')
})

// /samedi : prochain rendez-vous. Administrateurs : /samedi arene, /samedi lancer.
ServerEvents.commandRegistry(event => {
  const Commands = event.commands
  event.register(
    Commands.literal('samedi')
      .executes(contexte => {
        contexte.source.sendSystemMessage(Text.of('§4[Boss du samedi]§r Tous les samedis à ' + MUGSMP_SAMEDI_HEURE + ' h, heure d\'Alger. Prochain : §c' + mugsmpSamediProchain(mugsmpSamediLire()).nom + '§r. ' + mugsmpSamediOu(mugsmpSamediLire())))
        return 1
      })
      .then(
        Commands.literal('arene')
          .requires(source => source.hasPermission(2))
          .executes(contexte => {
            let joueur = contexte.source.getPlayer()
            if (!joueur || String(joueur.level.dimension).indexOf('minecraft:overworld') < 0) return 0
            let etat = mugsmpSamediLire()
            etat.arene = { x: Math.floor(joueur.x), y: Math.floor(joueur.y), z: Math.floor(joueur.z) }
            mugsmpComEcrire(MUGSMP_SAMEDI_ETAT, etat)
            contexte.source.sendSystemMessage(Text.of('Arène placée. ' + mugsmpSamediOu(etat)))
            return 1
          })
      )
      .then(
        Commands.literal('lancer')
          .requires(source => source.hasPermission(2))
          .executes(contexte => {
            let etat = mugsmpSamediLire()
            if (!etat.arene || etat.actif) {
              contexte.source.sendSystemMessage(Text.of(etat.actif ? 'Un combat est déjà en cours.' : 'Place d\'abord l\'arène avec /samedi arene.'))
              return 0
            }
            mugsmpSamediLancer(contexte.source.server, etat)
            return 1
          })
      )
  )
})
