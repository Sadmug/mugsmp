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
// Paye par participant, multipliée par le palier du serveur.
const MUGSMP_SAMEDI_PAYE = 1000
// Part des dégâts à faire pour être payé, et part de la vie qu'un coup peut retirer.
const MUGSMP_SAMEDI_PART = 0.02
const MUGSMP_SAMEDI_COUP = 0.05

const MUGSMP_SAMEDI_BOSS = [
  { nom: 'Le Taureau du samedi', type: 'minecraft:ravager', taille: 1.8, plus: '' },
  { nom: 'Le Grand Squelette', type: 'minecraft:wither_skeleton', taille: 2.5, plus: ',HandItems:[{id:"minecraft:netherite_axe",count:1},{}],HandDropChances:[0f,0f]' },
  { nom: 'Le Videur du bastion', type: 'minecraft:piglin_brute', taille: 2.5, plus: ',IsImmuneToZombification:1b,HandItems:[{id:"minecraft:golden_axe",count:1},{}],HandDropChances:[0f,0f]' }
]

// Dégâts par joueur pendant le combat en cours.
let mugsmpSamediCoups = {}

function mugsmpSamediLire() {
  return mugsmpComLire(MUGSMP_SAMEDI_ETAT, { arene: null, semaine: 0, annonce: 0, actif: false, fin: 0, tour: 0 })
}

function mugsmpSamediEst(entite) {
  return entite.getTags().contains('mugsmp_samedi')
}

function mugsmpSamediLancer(serveur, etat) {
  let boss = MUGSMP_SAMEDI_BOSS[etat.tour % MUGSMP_SAMEDI_BOSS.length]
  let palier = mugsmpComPalier()
  let vie = Math.min(1024, Math.round((200 + 100 * serveur.getPlayerCount()) * (1 + 0.25 * (palier - 1))))
  let attribut = (id, valeur) => '{id:"minecraft:generic.' + id + '",base:' + valeur + 'd}'
  let a = etat.arene
  serveur.runCommandSilent('execute in minecraft:overworld run forceload add ' + a.x + ' ' + a.z)
  serveur.runCommandSilent('execute in minecraft:overworld run summon ' + boss.type + ' ' + a.x + ' ' + a.y + ' ' + a.z +
    ' {Tags:["mugsmp_samedi"],CustomName:\'{"text":"' + boss.nom + '","color":"red"}\',CustomNameVisible:1b,PersistenceRequired:1b,Glowing:1b,Health:' + vie + 'f,attributes:[' +
    [attribut('max_health', vie), attribut('scale', boss.taille), attribut('attack_damage', 8 + 4 * palier), attribut('knockback_resistance', 1)].join(',') + ']' + boss.plus + '}')
  mugsmpSamediCoups = {}
  etat.actif = true
  etat.fin = Math.floor(Date.now() / 60000) + MUGSMP_SAMEDI_DUREE
  etat.tour++
  mugsmpComEcrire(MUGSMP_SAMEDI_ETAT, etat)
  serveur.tell('§4[Boss du samedi]§r ' + boss.nom + ' est dans l\'arène ! ' + mugsmpSamediOu(etat))
  serveur.runCommandSilent('execute as @a at @s run playsound minecraft:event.raid.horn master @s ~ ~ ~ 60 1')
}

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
    if (Math.floor(Date.now() / 60000) < etat.fin) return
    mugsmpSamediFinir(serveur, etat)
    serveur.runCommandSilent('kill @e[tag=mugsmp_samedi]')
    serveur.tell('§4[Boss du samedi]§r Trop tard, il est reparti. À samedi prochain.')
    mugsmpJournalNoter('samedi', 'le boss du samedi a gagné, la honte')
    return
  }
  let temps = mugsmpComTemps()
  if (temps.jourSemaine !== 6 || etat.semaine === temps.semaine) return
  let avant = MUGSMP_SAMEDI_HEURE * 60 - temps.minute
  if (avant > 60 || avant <= -MUGSMP_SAMEDI_DUREE) return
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
  etat.semaine = temps.semaine
  mugsmpSamediLancer(serveur, etat)
})

EntityEvents.beforeHurt(event => {
  if (event.entity.isPlayer() || !mugsmpSamediEst(event.entity)) return
  let genre = String(event.source.getType())
  if (genre === 'genericKill' || genre === 'outOfWorld') return
  let plafond = event.entity.getMaxHealth() * MUGSMP_SAMEDI_COUP
  if (event.damage > plafond) event.setDamage(plafond)
  let auteur = event.source.getActual()
  if (!auteur || !auteur.isPlayer() || auteur.isCreative()) return
  let nom = String(auteur.username)
  mugsmpSamediCoups[nom] = (mugsmpSamediCoups[nom] || 0) + Math.min(event.damage, plafond)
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
        contexte.source.sendSystemMessage(Text.of('§4[Boss du samedi]§r Tous les samedis à ' + MUGSMP_SAMEDI_HEURE + ' h, heure d\'Alger. ' + mugsmpSamediOu(mugsmpSamediLire())))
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
