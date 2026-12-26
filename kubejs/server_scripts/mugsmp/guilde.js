// MugSMP - la guilde : un mur d'affiches et une réceptionniste au spawn.
//
// Un administrateur tape :
//   /guilde placer   puis clique sur un bloc ou sur un personnage ;
//   /guilde mur      puis clique sur deux coins opposés : tout le mur compte ;
//   /guilde retirer  puis clique sur ce qu'il faut enlever.
// Casser un bloc du mur le retire aussi. Un clic droit sur la face des feuilles ouvre alors l'écran des affiches (EcranGuilde, dans notre mod),
// avec le lieu, un conseil et la prime. Une affiche par boss et par joueur :
//   1. on la prend (facultatif : la prime monte de moitié),
//   2. on bat le boss, seul ou à plusieurs,
//   3. on revient la valider et toucher la prime.
// Tous les joueurs proches du boss à sa mort peuvent valider.
//
// Les affiches de chaque joueur sont aussi accrochées sur les blocs eux-mêmes
// (MurGuilde, dans notre mod), du côté où l'administrateur a cliqué. Des murs
// voisins ne font qu'un seul panneau, avec une feuille par boss. Une demande
// validée disparaît du mur, un nouveau palier en ajoute.
//
// En créatif et accroupi, le clic garde son effet normal : pour remplir un
// tableau d'affichage ou régler le personnage.
//
// Les lieux viennent de pistes.js et de geants.js. Les conseils se changent ici.

const MUGSMP_GUILDE_ETAT = 'kubejs/config/mugsmp-guilde.json'
// Prime en dinars selon le palier du boss, payée une fois par joueur.
const MUGSMP_GUILDE_PRIME = { 1: 300, 2: 600, 3: 900, 4: 1200 }
// Un boss qui ouvre un palier paie plus, une affiche prise avant le combat aussi.
const MUGSMP_GUILDE_REQUIS = 1.5
const MUGSMP_GUILDE_AFFICHE = 1.5
const MUGSMP_GUILDE_RANGS = { 1: 'B', 2: 'A', 3: 'S', 4: 'SS' }
// Temps entre deux annonces d'un même joueur dans le chat, en ticks.
const MUGSMP_GUILDE_ANNONCE = 6000
// Taille maximum d'un mur, en blocs, et distance pour cliquer une affiche.
const MUGSMP_GUILDE_MUR = 400
const MUGSMP_GUILDE_PORTEE = 12

// Conseil et objet montré sur l'affiche. Les boss suivis montrent leur œil.
const MUGSMP_GUILDE_BOSS = {
  'mowziesmobs:ferrous_wroughtnaut': { conseil: 'Fais-lui rater son grand coup, puis frappe-le dans le dos.' },
  'mowziesmobs:frostmaw': { conseil: 'Laisse ton arc. Quand il souffle la glace, cours sur le côté.' },
  'minecraft:elder_guardian': { conseil: 'Potion de respiration, et du lait contre la fatigue de minage.' },
  'illagerinvasion:invoker': { conseil: 'Viens avec une vraie arme : il résiste aux sorts de classe.' },
  'bosses_of_mass_destruction:lich': { conseil: 'Bouge tout le temps, il tire de loin et appelle des renforts.' },
  'bosses_of_mass_destruction:void_blossom': { conseil: 'Casse les petites fleurs autour : elles le soignent.' },
  'irons_spellbooks:dead_king': { conseil: 'Garde des soins : il se relève une fois, plus fort.' },
  'cataclysm:the_leviathan': { conseil: 'Combat sous l’eau : potion de respiration obligatoire.' },
  'cataclysm:ancient_remnant': { conseil: 'Reste près de lui et évite ses charges. L’arc ne sert que s’il est étourdi.' },
  'cataclysm:ignis': { conseil: 'Potion de résistance au feu. Il accélère quand sa vie baisse.' },
  'cataclysm:netherite_monstrosity': { conseil: 'Potion de résistance au feu. Ne reste jamais devant elle.' },
  'cataclysm:the_harbinger': { conseil: 'Commence à l’arc, finis à l’épée : les flèches ne lui font plus rien ensuite.' },
  'bosses_of_mass_destruction:gauntlet': { conseil: 'Frappe son œil quand la main s’ouvre. Fermée, elle ne craint rien.' },
  'twilightforest:hydra': { conseil: 'Vise les têtes quand la gueule est ouverte.' },
  'minecraft:wither': { conseil: 'À mi-vie, les flèches ne lui font plus rien. Prévois du lait.' },
  'undergarden:forgotten_guardian': { conseil: 'Laisse ton arc et combats au corps à corps.' },
  'minecraft:ender_dragon': { icone: 'minecraft:dragon_head', conseil: 'Casse les cristaux des tours d’abord, ils le soignent.' },
  'cataclysm:maledictus': { icone: 'minecraft:blue_ice' },
  'cataclysm:scylla': { icone: 'minecraft:trident' },
  'cataclysm:ender_guardian': { icone: 'minecraft:end_stone_bricks' },
  'bosses_of_mass_destruction:obsidilith': { icone: 'minecraft:obsidian' },
  'legendary_monsters:annihilation_pursuer': { icone: 'minecraft:end_rod' },
  'aether:sun_spirit': { icone: 'minecraft:magma_block' },
  'eternal_starlight:lunar_monstrosity': { icone: 'minecraft:echo_shard' }
}
const MUGSMP_GUILDE_CONSEIL_GEANT = 'À faire en groupe, avec votre meilleur équipement.'

// Administrateurs qui vont cliquer : nom -> { geste, coin }.
let mugsmpGuildeAttente = {}
// Où chaque joueur a ouvert l'écran, pour refuser un clic envoyé de loin.
let mugsmpGuildeOuverts = {}
let mugsmpGuildeAnnonces = {}
let mugsmpGuildeCombats = {}
let mugsmpGuildeConseils = {}
let mugsmpGuildePanne = false
// Murs et personnages, gardés en mémoire : le fichier n'est pas relu à chaque
// clic de chaque joueur. Un mur : 'dimension x1 y1 z1 x2 y2 z2 face', puis les
// blocs qui n'en font plus partie, 'x,y,z' chacun. Un bloc n'est que dans un mur.
let mugsmpGuildeLieux = null
// Dernières feuilles envoyées à chaque joueur : rien ne part sans changement.
let mugsmpGuildeFeuilles = {}

function mugsmpGuildeLire() {
  return mugsmpComLire(MUGSMP_GUILDE_ETAT, { murs: [], personnages: [], joueurs: {} })
}

function mugsmpGuildeJoueur(etat, nom) {
  if (!etat.joueurs[nom]) etat.joueurs[nom] = { mission: '', faits: {} }
  return etat.joueurs[nom]
}

// Tout ce qu'on sait d'un boss : nom, palier, lieu, conseil, prime de base.
function mugsmpGuildeFiche(id) {
  let boss = MUGSMP_GUILDE_BOSS[id]
  if (!boss) return null
  let suivi = MUGSMP_SUIVIS[id]
  if (!suivi) {
    let geant = MUGSMP_GEANTS[id]
    return {
      nom: geant.nom, palier: MUGSMP_GEANTS_PALIER, requis: false, icone: boss.icone, conseil: MUGSMP_GUILDE_CONSEIL_GEANT,
      lignes: [geant.piste.charAt(0).toUpperCase() + geant.piste.slice(1)], prime: MUGSMP_GUILDE_PRIME[MUGSMP_GEANTS_PALIER]
    }
  }
  let piste = MUGSMP_PISTES.filter(ligne => ligne.nom === suivi.nom)[0]
  return {
    nom: suivi.nom, palier: piste.palier, requis: !!piste.requis, icone: boss.icone || suivi.oeil, conseil: boss.conseil,
    lignes: piste.lignes, prime: MUGSMP_GUILDE_PRIME[piste.palier] * (piste.requis ? MUGSMP_GUILDE_REQUIS : 1)
  }
}

// Ce que l'écran montre d'une affiche. Une affiche scellée ne dit pas quel boss.
function mugsmpGuildeAffiche(etat, nom, id, palier) {
  let fiche = mugsmpGuildeFiche(id)
  if (fiche.palier > palier) return { palier: fiche.palier, etat: 'scellee' }
  let moi = etat.joueurs[nom] || { mission: '', faits: {} }
  let fait = moi.faits[id]
  let prise = moi.mission === id
  return {
    id: id, nom: fiche.nom, palier: fiche.palier, rang: MUGSMP_GUILDE_RANGS[fiche.palier], requis: fiche.requis,
    lieu: fiche.lignes.join(' '), conseil: fiche.conseil, icone: fiche.icone,
    prime: mugsmpGuildePrime(fiche, fait ? fait.affiche : prise),
    etat: fait ? fait.valide ? 'validee' : 'vaincue' : prise ? 'prise' : 'libre',
    chasseurs: Object.keys(etat.joueurs).filter(autre => autre !== nom && etat.joueurs[autre].mission === id)
  }
}

function mugsmpGuildePrime(fiche, affiche) {
  return Math.round(fiche.prime * (affiche ? MUGSMP_GUILDE_AFFICHE : 1))
}

function mugsmpGuildeDonnees(nom) {
  let etat = mugsmpGuildeLire()
  let palier = mugsmpComPalier()
  let ids = Object.keys(MUGSMP_GUILDE_BOSS)
  let faits = etat.joueurs[nom] ? etat.joueurs[nom].faits : {}
  return {
    palier: palier, total: ids.length, remplies: ids.filter(id => faits[id] && faits[id].valide).length,
    affiches: ids.map(id => mugsmpGuildeAffiche(etat, nom, id, palier))
  }
}

function mugsmpGuildeEnvoyer(joueur, ouvrir) {
  joueur.sendData('mugsmp_guilde', { json: JSON.stringify(mugsmpGuildeDonnees(String(joueur.username))), ouvrir: ouvrir })
}

// Feuilles accrochées au mur pour ce joueur : ni scellées, ni déjà validées.
// Toujours dans le même ordre, avec la prime de base : prendre une mission ne
// déplace et n'agrandit aucune feuille.
function mugsmpGuildeMur(nom) {
  let etat = mugsmpGuildeLire()
  if (etat.murs.length === 0) return { murs: [], affiches: [] }
  let palier = mugsmpComPalier()
  let affiches = Object.keys(MUGSMP_GUILDE_BOSS).map(id => mugsmpGuildeAffiche(etat, nom, id, palier))
    .filter(affiche => affiche.etat !== 'scellee' && affiche.etat !== 'validee')
    .map(affiche => ({ id: affiche.id, nom: affiche.nom, icone: affiche.icone, prime: affiche.prime, base: Math.round(mugsmpGuildeFiche(affiche.id).prime), requis: affiche.requis, etat: affiche.etat }))
  return { murs: etat.murs, affiches: affiches }
}

function mugsmpGuildeAccrocher(serveur) {
  serveur.players.forEach(joueur => {
    let nom = String(joueur.username)
    let json = JSON.stringify(mugsmpGuildeMur(nom))
    if (mugsmpGuildeFeuilles[nom] === json) return
    mugsmpGuildeFeuilles[nom] = json
    joueur.sendData('mugsmp_guilde_mur', { json: json })
  })
}

ServerEvents.tick(event => {
  if (event.server.tickCount % 60 !== 0) return
  mugsmpGuildeVerifier(event.server)
  mugsmpGuildeAccrocher(event.server)
})

PlayerEvents.loggedIn(event => {
  delete mugsmpGuildeFeuilles[String(event.player.username)]
})

function mugsmpGuildeOuvrir(joueur) {
  mugsmpGuildeOuverts[String(joueur.username)] = { dimension: String(joueur.level.dimension), x: joueur.x, y: joueur.y, z: joueur.z, tick: 0 }
  mugsmpGuildeEnvoyer(joueur, true)
}

// Une affiche cliquée dans l'écran. Rien n'est cru sur parole : le joueur doit
// être vivant, encore devant le panneau, et désigner un vrai boss.
NetworkEvents.dataReceived('mugsmp_guilde', event => {
  let joueur = event.player
  let ouvert = mugsmpGuildeOuverts[String(joueur.username)]
  let id = String(event.data.getString('id'))
  if (!ouvert || !joueur.isAlive() || joueur.isSpectator() || Object.keys(MUGSMP_GUILDE_BOSS).indexOf(id) < 0) return
  let tick = joueur.server.tickCount
  if (tick >= ouvert.tick && tick - ouvert.tick < 4) {
    // Double clic : rien à faire, mais sans réponse le bouton resterait gris.
    mugsmpGuildeEnvoyer(joueur, false)
    return
  }
  ouvert.tick = tick
  let dx = joueur.x - ouvert.x
  let dy = joueur.y - ouvert.y
  let dz = joueur.z - ouvert.z
  if (String(joueur.level.dimension) !== ouvert.dimension || dx * dx + dy * dy + dz * dz > MUGSMP_GUILDE_PORTEE * MUGSMP_GUILDE_PORTEE) {
    joueur.tell('§d[Guilde]§r Reviens devant le panneau.')
  } else {
    mugsmpGuildeCliquer(joueur, id)
    mugsmpGuildeAccrocher(joueur.server)
  }
  mugsmpGuildeEnvoyer(joueur, false)
})

function mugsmpGuildeCliquer(joueur, id) {
  let etat = mugsmpGuildeLire()
  let nom = String(joueur.username)
  let moi = mugsmpGuildeJoueur(etat, nom)
  let fiche = mugsmpGuildeFiche(id)
  let serveur = joueur.server
  let fait = moi.faits[id]
  if (fiche.palier > mugsmpComPalier()) {
    joueur.tell('§d[Guilde]§r Cette affiche s\'ouvre au palier ' + fiche.palier + '.')
    return
  }
  if (fait && fait.valide) {
    joueur.tell('§d[Guilde]§r Tu as déjà rempli cette demande.')
    return
  }
  if (fait) {
    // Écrit avant de payer : un double clic ne paie pas deux fois.
    let prime = mugsmpGuildePrime(fiche, fait.affiche)
    fait.valide = true
    mugsmpComEcrire(MUGSMP_GUILDE_ETAT, etat)
    mugsmpComVerser(joueur, prime)
    // La quête du livre est déjà validée à la mort du boss ; ceci la rattrape au besoin.
    let taches = MUGSMP_QUETES_BOSS[id] || []
    taches.forEach(tache => serveur.runCommandSilent('ftbquests change_progress ' + nom + ' complete ' + tache))
    serveur.tell('§d[Guilde]§r §e' + nom + '§r a rempli la demande §e' + fiche.nom + '§r : ' + prime + ' dinars.')
    return
  }
  if (moi.mission === id) {
    moi.mission = ''
    mugsmpComEcrire(MUGSMP_GUILDE_ETAT, etat)
    joueur.tell('§d[Guilde]§r Tu remets l\'affiche ' + fiche.nom + ' sur le panneau.')
    return
  }
  moi.mission = id
  mugsmpComEcrire(MUGSMP_GUILDE_ETAT, etat)
  mugsmpGuildeRappel(joueur)
  let tick = serveur.tickCount
  let derniere = mugsmpGuildeAnnonces[nom]
  if (derniere !== undefined && tick - derniere < MUGSMP_GUILDE_ANNONCE) return
  mugsmpGuildeAnnonces[nom] = tick
  serveur.tell('§d[Guilde]§r §e' + nom + '§r part chasser §e' + fiche.nom + '§r. Qui l\'accompagne ?')
}

function mugsmpGuildeRappel(joueur) {
  let moi = mugsmpGuildeLire().joueurs[String(joueur.username)]
  let aValider = moi ? Object.keys(moi.faits).filter(id => !moi.faits[id].valide) : []
  if (aValider.length > 0) joueur.tell('§d[Guilde]§r À valider au panneau : ' + aValider.map(id => {
    let fiche = mugsmpGuildeFiche(id)
    return fiche.nom + (fiche.palier > mugsmpComPalier() ? ' (au palier ' + fiche.palier + ')' : '')
  }).join(', ') + '.')
  if (!moi || !moi.mission) {
    if (aValider.length === 0) joueur.tell('§d[Guilde]§r Tu n\'as pas de mission. Les affiches sont au panneau du spawn.')
    return
  }
  let fiche = mugsmpGuildeFiche(moi.mission)
  joueur.tell('§d[Guilde]§r Ta mission : §e' + fiche.nom + '§r. ' + fiche.lignes.join(' '))
  joueur.tell('§b' + fiche.conseil)
}

// --- Murs et personnages : passe avant les protections de terrain, pour que
// tout le monde puisse lire les affiches dans un spawn protégé.

function mugsmpGuildeEnregistrer(changer) {
  let etat = mugsmpGuildeLire()
  changer(etat)
  mugsmpComEcrire(MUGSMP_GUILDE_ETAT, etat)
  mugsmpGuildeLieux = { murs: etat.murs, personnages: etat.personnages }
}

function mugsmpGuildeDansMur(mur, dimension, x, y, z) {
  let m = mur.split(' ')
  return m[0] === dimension && x >= Number(m[1]) && y >= Number(m[2]) && z >= Number(m[3]) &&
    x <= Number(m[4]) && y <= Number(m[5]) && z <= Number(m[6]) && m.indexOf(x + ',' + y + ',' + z) < 0
}

// Le mur sans les blocs que "retire" désigne, ou null s'il n'en reste aucun.
function mugsmpGuildeTrouer(mur, retire) {
  let m = mur.split(' ')
  let trous = {}
  m.slice(8).forEach(trou => { trous[trou] = true })
  let reste = false
  for (let x = Number(m[1]); x <= Number(m[4]); x++) {
    for (let y = Number(m[2]); y <= Number(m[5]); y++) {
      for (let z = Number(m[3]); z <= Number(m[6]); z++) {
        let cle = x + ',' + y + ',' + z
        if (trous[cle]) continue
        if (retire(x, y, z)) m.push(cle)
        else reste = true
      }
    }
  }
  return reste ? m.join(' ') : null
}

// Retire des blocs de tous les murs d'une dimension. Vrai si quelque chose a changé.
function mugsmpGuildeRetirer(dimension, retire) {
  let avant = mugsmpGuildeLieux.murs
  let apres = avant.map(mur => mur.split(' ')[0] === dimension && mur.split(' ').length > 7 ? mugsmpGuildeTrouer(mur, retire) : mur).filter(mur => mur !== null)
  if (apres.join(';') === avant.join(';')) return false
  mugsmpGuildeEnregistrer(etat => { etat.murs = apres })
  return true
}

// Les blocs partis autrement qu'à la main (explosion, piston, commande), et les
// murs d'avant : sans côté, ou posés l'un sur l'autre. Seulement près d'un joueur.
let mugsmpGuildeVerifPanne = false
function mugsmpGuildeVerifier(serveur) {
  if (mugsmpGuildeVerifPanne || mugsmpGuildePanne) return
  try {
    if (mugsmpGuildeLieux === null) mugsmpGuildeEnregistrer(() => {})
    let avant = mugsmpGuildeLieux.murs
    if (avant.length === 0) return
    let apres = avant.map((mur, rang) => {
      let m = mur.split(' ')
      let bas = [Number(m[1]), Number(m[2]), Number(m[3])]
      let haut = [Number(m[4]), Number(m[5]), Number(m[6])]
      let proche = null
      serveur.players.forEach(joueur => {
        if (proche || String(joueur.level.dimension) !== m[0]) return
        let ou = [joueur.x, joueur.y, joueur.z]
        if (ou.every((v, i) => v > bas[i] - 32 && v < haut[i] + 33)) proche = joueur
      })
      if (!proche) return mur
      if (m.length < 8) mur += ' ' + mugsmpGuildeCote(proche, bas, haut, '')
      let dessus = avant.slice(rang + 1).filter(autre => {
        let a = autre.split(' ')
        return a[0] === m[0] && [0, 1, 2].every(i => Number(a[i + 1]) <= haut[i] && Number(a[i + 4]) >= bas[i])
      })
      let niveau = proche.level
      return mugsmpGuildeTrouer(mur, (x, y, z) => dessus.some(autre => mugsmpGuildeDansMur(autre, m[0], x, y, z)) || niveau.getBlock(x, y, z).blockState.isAir())
    }).filter(mur => mur !== null)
    if (apres.join(';') !== avant.join(';')) mugsmpGuildeEnregistrer(etat => { etat.murs = apres })
  } catch (erreur) {
    mugsmpGuildeVerifPanne = true
    console.error('MugSMP : vérification des murs de la guilde coupée. ' + erreur)
  }
}

// En dernier : un bloc protégé que personne n'a pu casser reste sur le panneau.
NativeEvents.onEvent('lowest', 'net.neoforged.neoforge.event.level.BlockEvent$BreakEvent', event => {
  if (mugsmpGuildePanne || mugsmpGuildeLieux === null || mugsmpGuildeLieux.murs.length === 0 || event.isCanceled()) return
  try {
    let joueur = event.getPlayer()
    let bloc = event.getPos()
    let ici = [Number(bloc.getX()), Number(bloc.getY()), Number(bloc.getZ())]
    let dimension = String(joueur.level.dimension)
    if (!mugsmpGuildeLieux.murs.some(mur => mugsmpGuildeDansMur(mur, dimension, ici[0], ici[1], ici[2]))) return
    if (mugsmpGuildeRetirer(dimension, (x, y, z) => x === ici[0] && y === ici[1] && z === ici[2])) mugsmpGuildeAccrocher(joueur.server)
  } catch (erreur) {
    // La vérification régulière rattrapera ce bloc.
    console.error('MugSMP : bloc de la guilde cassé. ' + erreur)
  }
})

// Côté du mur qui porte les feuilles : la face cliquée. Cliqué par-dessus, par-dessous
// ou sur la tranche d'un mur, c'est le grand côté tourné vers le joueur.
function mugsmpGuildeCote(joueur, bas, haut, face) {
  let nordSud = haut[0] - bas[0] - (haut[2] - bas[2])
  let grand = nordSud > 0 ? ['north', 'south'] : nordSud < 0 ? ['west', 'east'] : ['north', 'south', 'west', 'east']
  if (grand.indexOf(face) >= 0) return face
  let dx = joueur.x - (bas[0] + haut[0] + 1) / 2
  let dz = joueur.z - (bas[2] + haut[2] + 1) / 2
  if (nordSud > 0 || nordSud === 0 && Math.abs(dz) >= Math.abs(dx)) return dz < 0 ? 'north' : 'south'
  return dx < 0 ? 'west' : 'east'
}

// Clic d'un administrateur après /guilde placer, mur ou retirer.
function mugsmpGuildePoserBloc(joueur, attente, dimension, x, y, z, face) {
  let nom = String(joueur.username)
  if (attente.geste === 'retirer') {
    delete mugsmpGuildeAttente[nom]
    let avant = mugsmpGuildeLieux.murs.length
    mugsmpGuildeEnregistrer(etat => { etat.murs = etat.murs.filter(mur => !mugsmpGuildeDansMur(mur, dimension, x, y, z)) })
    mugsmpGuildeAccrocher(joueur.server)
    joueur.tell(mugsmpGuildeLieux.murs.length < avant ? '§d[Guilde]§r Panneau retiré.' : '§d[Guilde]§r Ce bloc n\'était pas un panneau.')
    return
  }
  let coin = attente.coin
  if (attente.geste === 'mur' && !coin) {
    attente.coin = { dimension: dimension, x: x, y: y, z: z }
    joueur.tell('§d[Guilde]§r Premier coin noté. Clic droit sur le coin opposé.')
    return
  }
  delete mugsmpGuildeAttente[nom]
  if (!coin) coin = { dimension: dimension, x: x, y: y, z: z }
  let bas = [Math.min(x, coin.x), Math.min(y, coin.y), Math.min(z, coin.z)]
  let haut = [Math.max(x, coin.x), Math.max(y, coin.y), Math.max(z, coin.z)]
  let taille = (haut[0] - bas[0] + 1) * (haut[1] - bas[1] + 1) * (haut[2] - bas[2] + 1)
  if (coin.dimension !== dimension || taille > MUGSMP_GUILDE_MUR) {
    joueur.tell('§d[Guilde]§r Mur trop grand (' + MUGSMP_GUILDE_MUR + ' blocs au plus). Recommence avec /guilde mur.')
    return
  }
  let mur = [dimension].concat(bas).concat(haut).join(' ')
  mur += ' ' + mugsmpGuildeCote(joueur, bas, haut, face)
  // Le nouveau mur prend ses blocs aux anciens : jamais deux couches de feuilles.
  mugsmpGuildeEnregistrer(etat => {
    etat.murs = etat.murs.map(autre => autre.split(' ').length > 7 ? autre : autre + ' ' + mugsmpGuildeCote(joueur, bas, haut, ''))
      .map(autre => mugsmpGuildeTrouer(autre, (a, b, c) => mugsmpGuildeDansMur(mur, autre.split(' ')[0], a, b, c)))
      .filter(autre => autre !== null).concat([mur])
  })
  mugsmpGuildeAccrocher(joueur.server)
  joueur.tell('§d[Guilde]§r ' + (taille > 1 ? 'Mur de ' + taille + ' blocs enregistré.' : 'Ce bloc est maintenant un panneau de la guilde.'))
}

function mugsmpGuildePoserPersonnage(joueur, attente, cible, cle) {
  delete mugsmpGuildeAttente[String(joueur.username)]
  let connu = mugsmpGuildeLieux.personnages.indexOf(cle) >= 0
  if (attente.geste === 'retirer') {
    if (connu) mugsmpGuildeEnregistrer(etat => { etat.personnages = etat.personnages.filter(autre => autre !== cle) })
    joueur.tell(connu ? '§d[Guilde]§r Ce personnage ne travaille plus pour la guilde.' : '§d[Guilde]§r Ce personnage n\'était pas de la guilde.')
    return
  }
  if (cible.isPlayer()) {
    joueur.tell('§d[Guilde]§r Pas un joueur : choisis un personnage.')
    return
  }
  // Personne ne doit pouvoir tuer la réceptionniste.
  cible.setInvulnerable(true)
  if (!connu) mugsmpGuildeEnregistrer(etat => { etat.personnages.push(cle) })
  joueur.tell('§d[Guilde]§r Ce personnage tient maintenant l\'accueil de la guilde.')
}

// Vrai si le clic est pour la guilde. "action" ne part que pour la main droite.
function mugsmpGuildeClic(event, connu, action) {
  let joueur = event.getEntity()
  let attente = mugsmpGuildeAttente[String(joueur.username)]
  if (!attente && (!connu || joueur.isCreative() && joueur.isShiftKeyDown())) return
  event.setCancellationResult(Java.loadClass('net.minecraft.world.InteractionResult').SUCCESS)
  event.setCanceled(true)
  if (String(event.getHand()) !== 'MAIN_HAND') return
  // Le jeu du joueur croit avoir posé le bloc qu'il tient : on lui renvoie son vrai sac.
  joueur.inventoryMenu.sendAllDataToRemote()
  if (attente) action(joueur, attente)
  else if (!joueur.isSpectator()) mugsmpGuildeOuvrir(joueur)
}

function mugsmpGuildeEcouter(type, chercher) {
  NativeEvents.onEvent('highest', 'net.neoforged.neoforge.event.entity.player.PlayerInteractEvent$' + type, event => {
    if (mugsmpGuildePanne) return
    try {
      if (event.getLevel().isClientSide() || event.getEntity().isFake()) return
      if (mugsmpGuildeLieux === null) mugsmpGuildeEnregistrer(() => {})
      chercher(event)
    } catch (erreur) {
      mugsmpGuildePanne = true
      console.error('MugSMP : guilde coupée. ' + erreur)
    }
  })
}

mugsmpGuildeEcouter('RightClickBlock', event => {
  let dimension = String(event.getEntity().level.dimension)
  let bloc = event.getPos()
  let x = Number(bloc.getX())
  let y = Number(bloc.getY())
  let z = Number(bloc.getZ())
  let face = String(event.getFace())
  // Lire les affiches passe par le clic sur la face des feuilles, plus bas. Ici, seulement
  // l'administrateur qui choisit des blocs.
  mugsmpGuildeClic(event, false, (joueur, attente) => mugsmpGuildePoserBloc(joueur, attente, dimension, x, y, z, face))
})

// Clic sur la face des feuilles, trouvé par le jeu du joueur (MurGuilde) : 'x y z face'.
NetworkEvents.dataReceived('mugsmp_guilde_mur', event => {
  let joueur = event.player
  let m = String(event.data.getString('bloc')).split(' ')
  let ici = m.slice(0, 3).map(Number)
  if (mugsmpGuildePanne || mugsmpGuildeLieux === null || m.length !== 4 || ici.some(isNaN) || !joueur.isAlive() || joueur.isSpectator()) return
  let dx = joueur.x - ici[0]
  let dy = joueur.y - ici[1]
  let dz = joueur.z - ici[2]
  if (dx * dx + dy * dy + dz * dz > MUGSMP_GUILDE_PORTEE * MUGSMP_GUILDE_PORTEE) return
  let dimension = String(joueur.level.dimension)
  if (!mugsmpGuildeLieux.murs.some(mur => mugsmpGuildeDansMur(mur, dimension, ici[0], ici[1], ici[2]))) return
  let attente = mugsmpGuildeAttente[String(joueur.username)]
  if (attente) mugsmpGuildePoserBloc(joueur, attente, dimension, ici[0], ici[1], ici[2], m[3])
  else mugsmpGuildeOuvrir(joueur)
})

// Le jeu envoie deux événements par clic sur un personnage, presque ensemble.
// Le premier fait le travail, le second est seulement arrêté : sinon le dialogue
// du personnage s'ouvrirait par-dessus.
let mugsmpGuildeDoubles = {}

function mugsmpGuildeClicPersonnage(event) {
  let joueur = event.getEntity()
  let cible = event.getTarget()
  let cle = String(cible.getStringUuid())
  let double = String(joueur.username) + ' ' + event.getHand()
  let tick = joueur.server.tickCount
  let dernier = mugsmpGuildeDoubles[double]
  if (dernier && dernier.cle === cle && tick >= dernier.tick && tick - dernier.tick < 3) {
    event.setCancellationResult(Java.loadClass('net.minecraft.world.InteractionResult').SUCCESS)
    event.setCanceled(true)
    return
  }
  mugsmpGuildeClic(event, mugsmpGuildeLieux.personnages.indexOf(cle) >= 0, (qui, attente) =>
    mugsmpGuildePoserPersonnage(qui, attente, cible, cle))
  if (event.isCanceled()) mugsmpGuildeDoubles[double] = { cle: cle, tick: tick }
}
mugsmpGuildeEcouter('EntityInteractSpecific', mugsmpGuildeClicPersonnage)
mugsmpGuildeEcouter('EntityInteract', mugsmpGuildeClicPersonnage)

// --- Combats : durée, dégâts de chacun, conseil au premier coup. Appelé par
// combat.js à chaque coup d'un joueur sur un boss.
function mugsmpGuildeCoup(boss, joueur, degats) {
  let cle = String(boss.getStringUuid())
  let tick = boss.server.tickCount
  let combat = mugsmpGuildeCombats[cle]
  // Boss de nouveau en pleine forme, ou oublié cinq minutes : nouveau combat.
  if (!combat || tick < combat.dernier || tick - combat.dernier > 6000 || boss.getHealth() >= boss.getMaxHealth() * 0.99) {
    Object.keys(mugsmpGuildeCombats).forEach(autre => {
      let age = tick - mugsmpGuildeCombats[autre].dernier
      if (age > 6000 || age < 0) delete mugsmpGuildeCombats[autre]
    })
    combat = mugsmpGuildeCombats[cle] = { debut: tick, dernier: tick, coups: {} }
  }
  combat.dernier = tick
  let nom = String(joueur.username)
  combat.coups[nom] = (combat.coups[nom] || 0) + Number(degats)
  let id = String(boss.type)
  if (mugsmpGuildeConseils[nom + ' ' + id] || !MUGSMP_GUILDE_BOSS[id]) return
  mugsmpGuildeConseils[nom + ' ' + id] = true
  joueur.tell('§d[Guilde]§r §b' + mugsmpGuildeFiche(id).conseil)
}

EntityEvents.death(event => {
  let boss = event.entity
  let id = String(boss.type)
  let fiche = mugsmpGuildeFiche(id)
  if (!fiche || mugsmpCombatEstSamedi(boss)) return
  let presents = mugsmpBossPresents(boss, event.server)
  let cle = String(boss.getStringUuid())
  let combat = mugsmpGuildeCombats[cle]
  delete mugsmpGuildeCombats[cle]
  if (presents.length === 0) return
  if (combat) {
    let secondes = Math.round((event.server.tickCount - combat.debut) / 20)
    let duree = (secondes >= 60 ? Math.floor(secondes / 60) + ' min ' : '') + secondes % 60 + ' s'
    let premier = Object.keys(combat.coups).sort((a, b) => combat.coups[b] - combat.coups[a])[0]
    let bilan = fiche.nom + ' vaincu en ' + duree + (presents.length > 1 ? ' à ' + presents.length : ' en solo') + '. Plus gros frappeur : ' + premier + '.'
    presents.forEach(joueur => joueur.tell('§d[Guilde]§r ' + bilan))
    // Gardé dans le journal du serveur, pour régler la vie des boss.
    console.info('MugSMP combat : ' + bilan)
  }
  let etat = mugsmpGuildeLire()
  let change = false
  presents.forEach(joueur => {
    let moi = mugsmpGuildeJoueur(etat, String(joueur.username))
    let prise = moi.mission === id
    if (prise) moi.mission = ''
    if (moi.faits[id]) {
      change = change || prise
      return
    }
    moi.faits[id] = { valide: false, affiche: prise }
    change = true
    joueur.tell('§d[Guilde]§r Demande remplie ! ' + (fiche.palier > mugsmpComPalier()
      ? 'Ta prime t\'attendra au panneau du spawn dès le palier ' + fiche.palier + '.'
      : 'Passe au panneau du spawn pour ta prime.'))
  })
  if (change) mugsmpComEcrire(MUGSMP_GUILDE_ETAT, etat)
})

ServerEvents.commandRegistry(event => {
  const Commands = event.commands
  let attendre = (geste, phrase) => Commands.literal(geste).requires(source => source.hasPermission(2)).executes(contexte => {
    if (!contexte.source.isPlayer()) {
      contexte.source.sendSystemMessage(Text.of('À taper en jeu.'))
      return 0
    }
    // Après une erreur, la commande relance la guilde sans redémarrer.
    mugsmpGuildePanne = false
    mugsmpGuildeVerifPanne = false
    mugsmpGuildeAttente[String(contexte.source.getPlayer().username)] = { geste: geste, coin: null }
    contexte.source.sendSystemMessage(Text.of(phrase))
    return 1
  })
  event.register(
    Commands.literal('guilde')
      .executes(contexte => {
        if (!contexte.source.isPlayer()) {
          contexte.source.sendSystemMessage(Text.of('À taper en jeu.'))
          return 0
        }
        mugsmpGuildeRappel(contexte.source.getPlayer())
        return 1
      })
      .then(attendre('placer', '§d[Guilde]§r Clic droit sur le bloc ou le personnage de la guilde.'))
      .then(attendre('mur', '§d[Guilde]§r Clic droit sur un coin du mur, puis sur le coin opposé.'))
      .then(attendre('retirer', '§d[Guilde]§r Clic droit sur le panneau ou le personnage à retirer.'))
  )
})
