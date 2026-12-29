// node tools/test_phase1.js — logique hors jeu, sans serveur ni données de joueurs.
const fs = require('node:fs')
const assert = require('node:assert/strict')
const vm = require('node:vm')
const root = require('node:path').resolve(__dirname, '../kubejs')
for (const name of fs.readdirSync(root, {recursive: true}).filter(s => s.endsWith('.js'))) {
  new vm.Script(fs.readFileSync(root + '/' + name, 'utf8'), {filename: name})
}

// End Remastered ajoute des yeux à ces deux coffres sans passer par sa configuration.
for (const coffre of ['simple_dungeon', 'shipwreck_treasure']) {
  const table = JSON.parse(fs.readFileSync(root + '/data/endrem/loot_table/minecraft/chests/' + coffre + '.json', 'utf8'))
  assert.deepEqual(table.pools, [], 'aucun œil dans ' + coffre)
}

let recipes
let bloques = null
const noop = () => {}
// Réglages de Tom's Simple Storage, tels que le script les trouve en jeu.
const toms = {invLinkBeaconLvl: 0}
const reglagesToms = {get: () => toms, SERVER: {invLinkBeaconLvl: {get: () => 0}}}
// Relics et Artifacts, réduits à ce que mugsmpReliques touche.
const reliques = {chance: 0.2, mimics: 0.3}
const classesReliques = {
  'it.hurts.sskirillss.relics.init.RelicsConfigs': {LOOT_CONFIG: {setRelicGenChance: v => { reliques.chance = v }}},
  'artifacts.Artifacts': {CONFIG: {general: {campsite: {mimicChance: {set: v => { reliques.mimics = v }}}}}}
}
const classe = bloquer => nom => nom === 'com.tom.storagemod.Config' ? reglagesToms : classesReliques[nom] || {bloquer}
const hooks = new Proxy({}, {get: () => noop})
const files = new Map()
const scope = vm.createContext({
  global: Object.freeze({}), console, PlayerEvents: hooks, EntityEvents: hooks, LootJS: hooks,
  ServerEvents: {recipes: f => { recipes = f }, commandRegistry: noop, tick: noop, tags: noop, loaded: noop},
  Java: {loadClass: classe(liste => { bloques = liste.split(' ').filter(Boolean) })},
  JsonIO: {
    read: k => structuredClone(files.get(k)),
    write: (k, v) => files.set(k, structuredClone(v))
  }
})
for (const name of ['commun', 'ventes', 'paliers', 'pistes']) {
  vm.runInContext(fs.readFileSync(root + '/server_scripts/mugsmp/' + name + '.js', 'utf8'), scope)
}

// Reliques : rares.
scope.mugsmpReliques()
assert.deepEqual(reliques, {chance: 0.05, mimics: 0.1})

// Un boss tué par un laser de Mekanism ne compte pas, un boss combattu compte.
{
  let mort = null
  const disque = new Map()
  const monde = vm.createContext({
    global: Object.freeze({}), console, PlayerEvents: hooks, LootJS: hooks, ServerEvents: hooks,
    EntityEvents: {death: f => { mort = f }, spawned: noop},
    Item: {of: x => x}, Java: {loadClass: classe(noop)},
    JsonIO: {read: k => structuredClone(disque.get(k)), write: (k, v) => disque.set(k, structuredClone(v))}
  })
  for (const name of ['commun', 'paliers']) vm.runInContext(fs.readFileSync(root + '/server_scripts/mugsmp/' + name + '.js', 'utf8'), monde)
  const id = vm.runInContext('Object.keys(MUGSMP_SUIVIS)[0]', monde)
  const vaincu = () => vm.runInContext('mugsmpEtat()', monde).boss[id] === true
  const tuer = source => mort({
    entity: {type: id, x: 0, y: 0, z: 0}, source: {getType: () => source}, server: {tell: noop},
    level: {createEntity: () => ({setPosition: noop, mergeNbt: noop, spawn: noop})}
  })
  tuer('mekanism.laser')
  assert.equal(vaincu(), false, 'laser compté')
  tuer('player')
  assert.equal(vaincu(), true, 'combat non compté')
}
// Vol avant le palier 4 : le balai d'EvilCraft fait descendre.
{
  const disque = new Map()
  const monde = vm.createContext({
    global: Object.freeze({}), console, PlayerEvents: hooks, LootJS: hooks, ServerEvents: hooks, EntityEvents: hooks,
    Java: {loadClass: classe(noop)},
    JsonIO: {read: k => structuredClone(disque.get(k)), write: (k, v) => disque.set(k, structuredClone(v))}
  })
  for (const name of ['commun', 'paliers']) vm.runInContext(fs.readFileSync(root + '/server_scripts/mugsmp/' + name + '.js', 'utf8'), monde)
  const descend = type => {
    let descendu = false
    monde.pilote = {
      isFallFlying: () => false, getVehicle: () => ({type}), isCreative: () => false, isSpectator: () => false,
      level: {dimension: 'minecraft:overworld'}, stopRiding: () => { descendu = true }, stopFallFlying: noop,
      potionEffects: {add: noop}, tell: noop
    }
    vm.runInContext('mugsmpGardeVol(pilote)', monde)
    return descendu
  }
  for (const palier of [2, 3]) {
    monde.mugsmpEcrire({palier, boss: {}})
    assert.equal(descend('evilcraft:broom'), true, 'balai libre au palier ' + palier)
    assert.equal(descend('minecraft:horse'), false, 'cheval bloqué')
  }
  monde.mugsmpEcrire({palier: 4, boss: {}})
  assert.equal(descend('evilcraft:broom'), false, 'balai bloqué au palier 4')
}
const rules = vm.runInContext('MUGSMP_RECETTES', scope)
for (let tier = 1; tier <= 4; tier++) {
  scope.mugsmpEcrire({palier: tier, boss: {}})
  let calls = 0
  recipes({remove(filters) {
    calls++
    assert(filters[0].output.test('endrem:lost_eye'))
    const expected = Object.keys(rules).filter(k => Number(k) > tier).flatMap(k => rules[k])
    assert.equal(filters[1].mod, 'draconicevolution', 'Draconic reste fermé, même au palier 4')
    assert.deepEqual([...filters].slice(2), expected)
    console.log('Palier', tier, filters.length, 'filtres en une passe')
  }})
  assert.equal(calls, 1)
  // Apparitions : seuls les monstres des paliers encore fermés sont bloqués.
  const monstres = vm.runInContext('MUGSMP_APPARITIONS', scope)
  assert.deepEqual(bloques, Object.keys(monstres).filter(k => Number(k) > tier).flatMap(k => [...monstres[k]]))
  assert(!bloques.some(m => m.startsWith('minecraft:')), 'le jeu de base reste libre')
  assert.equal(toms.invLinkBeaconLvl, tier < 4 ? -1 : 0, 'liaisons à distance au palier ' + tier)
}
assert.deepEqual(bloques, [], 'tout apparaît au palier 4')
// Draconic Evolution : ouvert seulement au palier 4 et par la commande.
for (const [palier, draconic, ferme] of [[3, true, true], [4, false, true], [4, true, false]]) {
  scope.mugsmpEcrire({palier, boss: {}, draconic})
  assert.equal(scope.mugsmpEtat().draconic, draconic, 'le réglage est gardé')
  recipes({remove(filters) { assert.equal([...filters].some(f => f.mod === 'draconicevolution'), ferme) }})
}
scope.mugsmpEcrire({palier: 4, boss: {}})
files.delete('kubejs/config/mugsmp-etat.json')
assert.equal(scope.mugsmpEtat().palier, 4)

let balance = 20
const coin = {id: 'numismatics:bevel', count: 2, isEmpty() { return !this.count },
  getCount() { return this.count }, shrink(n) { this.count -= n }}
const bank = {getBalance: () => balance, setBalance: n => { balance = n }, markDirty: noop}
const player = {inventory: {getItem: i => i === 0 ? coin : {isEmpty: () => true}},
  getUuid: () => 'p1', tell: noop}
scope.mugsmpComCompte = () => bank
for (const n of [37, 0, -4, NaN, 1.5]) assert.equal(scope.mugsmpComPayer(player, n), false)
assert.equal(coin.count, 2)
assert.equal(balance, 20)
assert.equal(scope.mugsmpComPayer(player, 23), true)
assert.equal(balance, 13)
assert.equal(coin.count, 0)

const id = 'minecraft:stone_bricks'
scope.mugsmpTravauxVente = () => 1
scope.mugsmpJournalAjouter = noop
scope.mugsmpVentesAuSpawn = () => true
let paid = 0
scope.mugsmpComVerser = (_, n) => { paid += n }
function sell(count) {
  const stack = {...coin, count, id}
  player.getMainHandItem = () => stack
  const sold = scope.mugsmpVentesVendre(player)
  assert.equal(stack.count, count - sold)
  return sold
}
scope.mugsmpComEcrire('kubejs/config/mugsmp-ventes.json',
  {jour: scope.mugsmpComTemps().jour, vendu: {[id]: 980000}})
assert.equal(sell(13), 13)
assert.equal(sell(13), 0)
assert.equal(paid, 1)
let sold = 13
for (let i = 0; i < 1000; i++) sold += sell(13 + i % 52)
assert.equal(paid, Math.round(sold * 0.04))
console.log('Ventes au plancher :', sold, 'objets,', paid, 'dinars. Tests OK.')

// /palier : chaque boss suivi a une piste, et les lignes s'affichent.
const pistes = vm.runInContext('Object.keys(MUGSMP_SUIVIS).map(id => [MUGSMP_SUIVIS[id].nom, mugsmpPisteTexte(MUGSMP_SUIVIS[id].nom)])', scope)
for (const [nom, texte] of pistes) assert(texte, 'pas de piste pour ' + nom)
const resume = (palier, boss) => [...scope.mugsmpResume({palier, boss})].join('\n')
assert.match(resume(1, {}), /Ferrous Wroughtnaut§r : .*\n.*Frostmaw§r : /)
assert.doesNotMatch(resume(1, {'mowziesmobs:frostmaw': true}), /Frostmaw§r/)
assert.match(resume(3, {}), /Ender Dragon§r : /)
assert.doesNotMatch(resume(4, {}), /§r : /)
assert.doesNotMatch([...scope.mugsmpPistesYeux({palier: 1, boss: {}})].join(), /Hydra|Wither/)
assert.match([...scope.mugsmpPistesYeux({palier: 2, boss: {}})].join(), /Hydra.*Wither/)

// Quêtes de boss : numéros à jour, et seuls les joueurs proches comptent.
let mort
const groupe = vm.createContext({EntityEvents: {death: f => { mort = f }}})
vm.runInContext(fs.readFileSync(root + '/server_scripts/mugsmp/quetes_boss.js', 'utf8'), groupe)
const table = vm.runInContext('MUGSMP_QUETES_BOSS', groupe)
const livre = {}
const chapitres = root + '/../config/ftbquests/quests/chapters/'
for (const nom of fs.readdirSync(chapitres)) {
  for (const [, tache] of fs.readFileSync(chapitres + nom, 'utf8').matchAll(/\{([^{}]*type: "kill"[^{}]*)\}/g)) {
    // La commande du script finit la tâche d'un coup : une tâche à plusieurs victoires reste comptée par FTB Quests.
    if (!/value: 1L/.test(tache)) continue
    const entite = tache.match(/entity: "([^"]+)"/)[1]
    ;(livre[entite] ||= []).push(tache.match(/id: "(\w+)"/)[1])
  }
}
for (const boss of Object.keys(table)) assert.deepEqual([...table[boss]].sort(), (livre[boss] || []).sort(), boss)
// Niveaux des modèles de données : les numéros du livre, et une seule commande par niveau atteint.
{
  let filtre, change
  const envois = []
  const monde = vm.createContext({PlayerEvents: {inventoryChanged: (objet, f) => { filtre = objet; change = f }}, Java: {loadClass: () => ({getData: pile => pile.donnees})}})
  vm.runInContext(fs.readFileSync(root + '/server_scripts/mugsmp/quetes_modeles.js', 'utf8'), monde)
  const taches = [...vm.runInContext('MUGSMP_MODELES_NIVEAUX', monde)].map(n => n.tache)
  const chapitre = fs.readFileSync(chapitres + 'simulations.snbt', 'utf8')
  for (const tache of taches) assert.match(chapitre, new RegExp('\\{[^{}]*id: "' + tache + '"[^{}]*type: "custom"|\\{[^{}]*type: "custom"[^{}]*id: "' + tache + '"'), tache)
  assert.equal(filtre, 'hostilenetworks:data_model')
  const tenir = (donnees, creatif = false) => change({item: {donnees}, player: {username: 'ana', isCreative: () => creatif, isSpectator: () => false}, server: {runCommandSilent: x => envois.push(x)}})
  tenir(5); tenir(1254, true)
  assert.equal(envois.length, 0)
  tenir(60); tenir(60)
  assert.deepEqual(envois, taches.slice(0, 2).map(t => 'ftbquests change_progress ana complete ' + t))
  tenir(2000)
  assert.equal(envois.length, 4)
}
const commandes = []
const joueur = (username, x, dimension = 'nether', mode = '') => ({
  username, x, y: 0, z: 0, level: {dimension}, isCreative: () => mode === 'creatif', isSpectator: () => mode === 'spectateur'
})
const tuer = type => mort({
  entity: {type, x: 0, y: 0, z: 0, level: {dimension: 'nether'}},
  server: {
    players: [joueur('a', 5), joueur('b', 99), joueur('loin', 101), joueur('ailleurs', 5, 'end'), joueur('admin', 5, 'nether', 'creatif'), joueur('mort', 5, 'nether', 'spectateur')],
    runCommandSilent: c => commandes.push(c)
  }
})
tuer('minecraft:zombie')
assert.equal(commandes.length, 0)
tuer('irons_spellbooks:dead_king')
assert.deepEqual(commandes.map(c => c.split(' ')[2]), ['a', 'a', 'b', 'b'])
console.log('Quêtes de boss :', Object.keys(table).length, 'boss,', pistes.length, 'pistes. Tests OK.')

// Vie du serveur : géants, repaires, boss du samedi, contrats et ouverture.
{
  const heures = {t: Date.UTC(2026, 11, 25, 12)}
  const fichiers = {}
  const suivi = {EntityEvents: [], ServerEvents: [], PlayerEvents: [], BlockEvents: []}
  let fichier = ''
  const capteur = nom => new Proxy({}, {get: (_, k) => f => suivi[nom].push([k, f, fichier])})
  const dits = []
  const lances = []
  const monde = vm.createContext({
    global: Object.freeze({}), console, Date: class extends Date { static now() { return heures.t } },
    JsonIO: {read: p => fichiers[p] ? JSON.parse(fichiers[p]) : null, write: (p, o) => { fichiers[p] = JSON.stringify(o) }},
    LootJS: {modifiers: () => {}}, Item: {of: x => x}, Text: {of: x => x}, Java: {loadClass: () => { throw Error('pas de jeu ici') }},
    EntityEvents: capteur('EntityEvents'), ServerEvents: capteur('ServerEvents'), PlayerEvents: capteur('PlayerEvents'), BlockEvents: capteur('BlockEvents')
  })
  for (const nom of ['commun', 'ventes', 'paliers', 'pistes', 'journal', 'quetes_boss', 'geants', 'repaires', 'contrats', 'samedi', 'ouverture', 'exploits']) {
    fichier = nom
    vm.runInContext(fs.readFileSync(root + '/server_scripts/mugsmp/' + nom + '.js', 'utf8'), monde, {filename: nom})
  }
  const lire = code => vm.runInContext(code, monde)
  monde.MUGSMP_COMBAT_TEST = fs.readFileSync(root + '/server_scripts/mugsmp/combat.js', 'utf8')
  // Chaque repaire a son étiquette, un nom et un lieu.
  for (const [id, fiche] of Object.entries(lire('MUGSMP_REPAIRES'))) {
    assert(JSON.parse(fs.readFileSync(root + '/data/mugsmp/tags/worldgen/structure/repaire/' + fiche.repaire + '.json')).values.length, id)
    assert(monde.mugsmpRepaireNom(id) && lire('MUGSMP_REPAIRES_LIEUX')[fiche.dimension], id)
  }
  for (const id of Object.keys(lire('MUGSMP_GEANTS'))) assert(lire('MUGSMP_COMBAT_TEST').includes("'" + id + "'"), 'vie de groupe ' + id)
  for (const contrat of lire('MUGSMP_CONTRATS')) assert(contrat.prix || lire('MUGSMP_VENTES')[contrat.objet], 'prix ' + contrat.objet)
  // Les boss du prochain palier sont révélés d'abord ; sans carte, on donne la piste.
  const serveur = {tickCount: 0, players: [], tell: x => dits.push(x), runCommandSilent: x => lances.push(x), getPlayerCount: () => 1, getAllLevels: () => { throw Error('pas de carte') }}
  const erreurs = console.error
  console.error = () => {}
  assert.match(monde.mugsmpRepaireReveler(serveur, []).texte, /Ferrous Wroughtnaut§r : /)
  assert.equal(monde.mugsmpRepaireReveler(serveur, ['mowziesmobs:ferrous_wroughtnaut']).id, 'mowziesmobs:frostmaw')
  console.error = erreurs
  // Ouverture : le jour se débloque après 45 minutes, une seule fois.
  const battre = () => { serveur.tickCount += 200; for (const [k, f, d] of suivi.ServerEvents) if (k === 'tick' && (d === 'ouverture' || d === 'samedi')) f({server: serveur}) }
  monde.mugsmpOuvertureLancer(serveur)
  heures.t += 44 * 60000; battre()
  assert(!lances.includes('gamerule doDaylightCycle true'))
  heures.t += 2 * 60000; battre(); battre()
  assert.equal(lances.filter(x => x === 'gamerule doDaylightCycle true').length, 1)
  // Samedi : annoncé une fois le vendredi, pouvoir valable pour chaque boss.
  monde.mugsmpComEcrire(lire('MUGSMP_SAMEDI_ETAT'), {arene: {x: 0, y: 64, z: 0}, semaine: 0, annonce: 0, actif: false, fin: 0, tour: 0})
  battre(); battre()
  assert.equal(dits.filter(x => /Demain à 21 h : §cLe Taureau/.test(x)).length, 1)
  for (const boss of lire('MUGSMP_SAMEDI_BOSS')) assert.match(boss.effet, /^(boss|joueurs) minecraft:\w+ \d+ \d$/)
  console.log('Vie du serveur : tests OK.')
}

// Guilde : chaque affiche a un nom, un lieu, un conseil et une place.
{
  const capteur = new Proxy({}, {get: () => noop})
  const clics = {}
  const monde = vm.createContext({global: Object.freeze({}), console, JsonIO: {read: () => null, write: noop}, LootJS: {modifiers: noop}, Item: {of: x => x}, Text: {of: x => x}, ServerEvents: capteur, PlayerEvents: capteur, EntityEvents: capteur, BlockEvents: capteur, NetworkEvents: {dataReceived: (canal, f) => { clics[canal] = f }}, NativeEvents: {onEvent: noop}, Java: {loadClass: () => { throw Error('pas de jeu ici') }}})
  for (const nom of ['commun', 'paliers', 'pistes', 'quetes_boss', 'geants', 'guilde']) vm.runInContext(fs.readFileSync(root + '/server_scripts/mugsmp/' + nom + '.js', 'utf8'), monde, {filename: nom})
  const lire = code => vm.runInContext(code, monde)
  const ids = Object.keys(lire('MUGSMP_GUILDE_BOSS'))
  assert.deepEqual([...ids].sort(), [...Object.keys(lire('MUGSMP_SUIVIS')), ...Object.keys(lire('MUGSMP_GEANTS'))].sort())
  assert.equal(monde.mugsmpGuildeDonnees('ana').affiches.length, ids.length)
  for (const id of ids) {
    const fiche = monde.mugsmpGuildeFiche(id)
    assert(fiche.nom && fiche.conseil && fiche.icone && fiche.lignes.length && fiche.prime > 0, id)
    // Une affiche scellée ne dit pas quel boss elle cache.
    const vue = monde.mugsmpGuildeAffiche({joueurs: {}}, 'ana', id, 1)
    assert.deepEqual(Object.keys(vue).includes('nom'), fiche.palier <= 1, id)
  }
  // Feuilles du mur : ni scellées ni validées, toujours dans le même ordre, renvoyées seulement si elles changent.
  const petits = ids.filter(id => monde.mugsmpGuildeFiche(id).palier <= 1)
  const etat = {murs: ['minecraft:overworld 0 64 0 4 66 0'], personnages: [], joueurs: {ana: {mission: petits[1], faits: {[petits[0]]: {valide: true}, [petits[2]]: {valide: false}}}}}
  let palier = 1
  monde.mugsmpGuildeLire = () => etat
  monde.mugsmpComPalier = () => palier
  monde.mugsmpComEcrire = noop
  const feuilles = monde.mugsmpGuildeMur('ana').affiches
  assert.equal(feuilles.length, petits.length - 1)
  assert.deepEqual([feuilles[0].id, feuilles[0].etat, feuilles[1].id, feuilles[1].etat], [petits[1], 'prise', petits[2], 'vaincue'])
  // Prendre une mission, même la dernière, ne change ni l'ordre ni la prime de base : les feuilles ne bougent pas.
  const places = nom => monde.mugsmpGuildeMur(nom).affiches.map(f => [f.id, f.base])
  const avantMission = places('bob')
  etat.joueurs.bob = {mission: petits.at(-1), faits: {}}
  assert.deepEqual(places('bob'), avantMission)
  assert(monde.mugsmpGuildeMur('bob').affiches.at(-1).prime > avantMission.at(-1)[1])
  delete etat.joueurs.bob
  assert.equal(monde.mugsmpGuildeMur('bob').affiches.length, petits.length)
  const recus = []
  const ana = {username: 'ana', tell: noop, sendData: (canal, data) => recus.push(JSON.parse(data.json))}
  const serveur = {players: [ana]}
  ana.server = serveur
  monde.mugsmpGuildeAccrocher(serveur); monde.mugsmpGuildeAccrocher(serveur)
  assert.equal(recus.length, 1)
  palier = 4
  monde.mugsmpGuildeAccrocher(serveur)
  assert.equal(recus[1].affiches.length, ids.length - 1)
  // Refaire le même mur, même enregistré avant les feuilles, ne change que son côté.
  for (const face of ['south', 'north']) {
    monde.mugsmpGuildePoserBloc(ana, {geste: 'mur', coin: {dimension: 'minecraft:overworld', x: 4, y: 66, z: 0}}, 'minecraft:overworld', 0, 64, 0, face)
    assert.equal(etat.murs.join(), 'minecraft:overworld 0 64 0 4 66 0 ' + face)
    assert.equal(recus.at(-1).murs.join(), etat.murs.join())
  }
  assert(monde.mugsmpGuildeDansMur(etat.murs[0], 'minecraft:overworld', 2, 65, 0))
  // Un bloc cassé quitte le panneau ; le dernier emporte le mur.
  monde.mugsmpGuildeEnregistrer(noop)
  assert(monde.mugsmpGuildeRetirer('minecraft:overworld', (x, y, z) => x === 2 && y === 65 && z === 0))
  assert(!monde.mugsmpGuildeRetirer('minecraft:overworld', (x, y, z) => x === 2 && y === 65 && z === 0))
  assert.equal(etat.murs[0], 'minecraft:overworld 0 64 0 4 66 0 north 2,65,0')
  assert(!monde.mugsmpGuildeDansMur(etat.murs[0], 'minecraft:overworld', 2, 65, 0))
  assert(monde.mugsmpGuildeDansMur(etat.murs[0], 'minecraft:overworld', 3, 65, 0))
  // Un mur posé en partie sur un autre lui prend ses blocs, dans la même dimension seulement.
  etat.murs = ['minecraft:the_nether 0 64 0 4 66 0 north', 'minecraft:overworld 0 64 0 1 64 0 north']
  monde.mugsmpGuildePoserBloc(ana, {geste: 'placer', coin: null}, 'minecraft:overworld', 1, 64, 0, 'south')
  assert.equal(etat.murs.join(';'), 'minecraft:the_nether 0 64 0 4 66 0 north;minecraft:overworld 0 64 0 1 64 0 north 1,64,0;minecraft:overworld 1 64 0 1 64 0 south')
  // Vérification : côté donné, doublons et air retirés, rien loin des joueurs.
  const place = {...ana, x: 0, y: 64, z: 5, level: {dimension: 'minecraft:overworld', getBlock: x => ({blockState: {isAir: () => x === 3}})}}
  etat.murs = ['minecraft:overworld 0 64 0 3 64 0', 'minecraft:overworld 0 64 0 0 64 0 north', 'minecraft:overworld 500 64 0 503 64 0']
  monde.mugsmpGuildeEnregistrer(noop)
  monde.mugsmpGuildeVerifier({players: [place]})
  assert.equal(etat.murs.join(';'), 'minecraft:overworld 0 64 0 3 64 0 south 0,64,0 3,64,0;minecraft:overworld 0 64 0 0 64 0 north;minecraft:overworld 500 64 0 503 64 0')
  assert.equal(lire('mugsmpGuildeVerifPanne'), false)
  // Clic sur une feuille : ouvre de près, sur un bloc du panneau, et rien d'autre.
  const ouverts = []
  monde.mugsmpGuildeOuvrir = () => ouverts.push(1)
  const clic = bloc => clics.mugsmp_guilde_mur({player: {...place, isAlive: () => true, isSpectator: () => false}, data: {getString: () => bloc}})
  for (const bloc of ['1 64 0 south', '0 64 0 north', '3 64 0 south', '500 64 0 south', 'x 64 0 south', '']) clic(bloc)
  assert.equal(ouverts.length, 2)
  etat.murs = ['minecraft:overworld 0 64 0 4 66 0 north']
  // Dessus, dessous ou tranche : le grand côté, face au joueur, même s'il est loin sur le côté.
  for (const [x, z, bas, haut, face, attendu] of [
    [9, 2, [0, 64, 0], [4, 66, 0], 'up', 'south'], [9, -2, [0, 64, 0], [4, 66, 0], 'east', 'north'],
    [-3, 9, [0, 64, 0], [0, 66, 4], 'down', 'west'], [3, 9, [0, 64, 0], [0, 66, 4], 'south', 'east'],
    [3, 0.5, [0, 64, 0], [0, 64, 0], 'up', 'east'], [0, 0, [0, 64, 0], [0, 66, 0], 'west', 'west']
  ]) assert.equal(monde.mugsmpGuildeCote({x, z}, bas, haut, face), attendu)
  monde.mugsmpGuildeEnregistrer(noop)
  monde.mugsmpGuildePoserBloc(ana, {geste: 'retirer'}, 'minecraft:overworld', 2, 65, 0, 'south')
  assert.deepEqual([...recus.at(-1).affiches], [])
  console.log('Guilde :', ids.length, 'affiches,', ids.reduce((s, id) => s + monde.mugsmpGuildePrime(monde.mugsmpGuildeFiche(id), true), 0), 'dinars au plus par joueur. Tests OK.')
}

// Duels : le coup fatal est arrêté, le gagnant prend tout, une panne rend les mises.
{
  const fichiers = {'kubejs/config/mugsmp-duels.json': JSON.stringify({donnees: JSON.stringify([{a: 'ana', b: 'bob', mise: 40}])})}
  const suivi = {}
  const capteur = new Proxy({}, {get: (_, k) => f => (suivi[k] = suivi[k] || []).push(f)})
  let degats = null
  const monde = vm.createContext({
    global: Object.freeze({}), console, JsonIO: {read: p => fichiers[p] ? JSON.parse(fichiers[p]) : null, write: (p, o) => { fichiers[p] = JSON.stringify(o) }},
    ServerEvents: capteur, PlayerEvents: capteur, EntityEvents: capteur, NativeEvents: {onEvent: (rang, nom, f) => { degats = f }}, mugsmpJournalNoter: noop
  })
  for (const nom of ['commun', 'duels']) vm.runInContext(fs.readFileSync(root + '/server_scripts/mugsmp/' + nom + '.js', 'utf8'), monde, {filename: nom})
  const bourse = {ana: 100, bob: 100}
  monde.mugsmpComPayer = (j, n) => bourse[j.username] >= n && ((bourse[j.username] -= n), true)
  monde.mugsmpComVerserNom = (_, nom, n) => { bourse[nom] += n }
  suivi.loaded.forEach(f => f({}))
  assert.deepEqual(JSON.parse(JSON.parse(fichiers['kubejs/config/mugsmp-dus.json']).donnees), {ana: 40, bob: 40})
  const serveur = {tickCount: 0, players: [], tell: noop, runCommandSilent: noop}
  const creer = nom => ({
    username: nom, x: 0, y: 0, z: 0, vie: 6, level: {dimension: 'sol'}, server: serveur, tell: noop, isPlayer: () => true, isCreative: () => false, isSpectator: () => false,
    isAlive: () => true, getHealth() { return this.vie }, setHealth(v) { this.vie = v }, getMaxHealth: () => 20, getAbsorptionAmount: () => 0, clearFire: noop, getKillCredit: () => null,
    torse: null, getHeadArmorItem: () => null, getChestArmorItem() { return this.torse }, getLegsArmorItem: () => null, getFeetArmorItem: () => null
  })
  const [ana, bob] = [creer('ana'), creer('bob')]
  serveur.players = [ana, bob]
  const frapper = n => { const coup = {n, getEntity: () => bob, getSource: () => ({getType: () => 'player', getActual: () => ana}), getNewDamage: () => coup.n, setNewDamage: v => { coup.n = v }}; degats(coup); return coup.n }
  // Une MekaSuit arrête tous les coups : pas de duel, que ce soit l'un ou l'autre qui la porte.
  for (const porteur of [ana, bob]) {
    porteur.torse = {id: 'mekanism:mekasuit_bodyarmor'}
    assert.equal(monde.mugsmpDuelsProposer(ana, bob, 60), 0)
    porteur.torse = {id: 'minecraft:netherite_chestplate'}
  }
  assert.equal(monde.mugsmpDuelsProposer(ana, bob, 60), 1)
  assert.equal(monde.mugsmpDuelsRepondre(bob, true), 1)
  assert.equal(frapper(3), 0)
  serveur.tickCount = 200
  assert.equal(frapper(3), 3)
  assert.equal(frapper(9), 0)
  assert.equal(bob.vie, 20)
  assert.deepEqual(bourse, {ana: 160, bob: 40})
  assert.equal(frapper(9), 9)
  // Douze joueurs : jamais deux vérifications au même instant, une par joueur toutes les cinq secondes.
  const instants = []
  for (let j = 0; j < 12; j++) for (let t = 1; t <= 100; t++) if (monde.mugsmpComMoment({tickCount: t}, {username: 'j' + j}, 100)) instants.push(t)
  assert.equal(instants.length, 12)
  assert.equal(new Set(instants).size, 12)
  // Dans le moteur de KubeJS, charCodeAt ne rend pas un nombre.
  for (const nom of fs.readdirSync(root + '/server_scripts/mugsmp')) assert(!fs.readFileSync(root + '/server_scripts/mugsmp/' + nom, 'utf8').includes('charCodeAt'), nom)
  console.log('Duels et étalement : tests OK.')
}

{
  // Création d'un monde solo : deux copies des scripts vivent en même temps.
  // Ce que l'une écrit doit être vu par l'autre.
  const brut = {}
  vm.runInNewContext(fs.readFileSync(root + '/startup_scripts/mugsmp_commun.js', 'utf8'), {global: brut})
  // Comme dans KubeJS : un script serveur ne peut rien ajouter à global.
  const commun = new Proxy(brut, {set() { throw Error("'global' cannot be assigned to") }})
  const disque = {}
  const copie = () => {
    const c = vm.createContext({global: commun, console, PlayerEvents: hooks, ServerEvents: hooks, EntityEvents: hooks, JsonIO: {read: p => disque[p] ? JSON.parse(disque[p]) : null, write: (p, o) => { disque[p] = JSON.stringify(o) }}})
    vm.runInContext(fs.readFileSync(root + '/server_scripts/mugsmp/commun.js', 'utf8'), c)
    return c
  }
  const chemin = 'kubejs/config/mugsmp-etat.json'
  const commandes = copie()
  const jeu = copie()
  commandes.mugsmpComGarder(chemin, {palier: 2, boss: {}})
  assert.equal(jeu.mugsmpComPalier(), 2)
  commandes.mugsmpComGarder(chemin, {palier: 4, boss: {}})
  assert.equal(jeu.mugsmpComPalier(), 4)
  jeu.mugsmpComGarder(chemin, {palier: 3, boss: {}})
  assert.equal(commandes.mugsmpComPalier(), 3)
  console.log('Deux copies des scripts : tests OK.')
}

// Combat : dégâts des boss et vie en solo.
{
  let frapper
  let palier = 1
  const bac = vm.createContext({
    console, mugsmpComPalier: () => palier, mugsmpGuildeCoup: () => {},
    NativeEvents: {onEvent: () => {}}, EntityEvents: {beforeHurt: f => { frapper = f }}
  })
  vm.runInContext(fs.readFileSync(root + '/server_scripts/mugsmp/combat.js', 'utf8'), bac)
  const coup = (type, tags = []) => {
    const e = {damage: 10, entity: {type: 'minecraft:player', isPlayer: () => true}, setDamage(d) { this.damage = d },
      source: {getActual: () => ({type, getTags: () => ({contains: t => tags.includes(t)})})}}
    frapper(e)
    return Math.round(e.damage * 100) / 100
  }
  assert.equal(coup('bosses_of_mass_destruction:void_blossom'), 13)
  assert.equal(coup('twilightforest:naga'), 13)
  assert.equal(coup('minecraft:zombie'), 10)
  assert.equal(coup('minecraft:wither', ['mugsmp_samedi']), 10)
  palier = 2
  assert.equal(coup('bosses_of_mass_destruction:void_blossom'), 16.25)
  assert.equal(coup('twilightforest:naga'), 13)

  const vie = nombre => {
    let base = 350, pv = 350
    const donnees = {}
    const joueur = {isCreative: () => false, isSpectator: () => false, level: {dimension: 'a'}, getX: () => 0, getY: () => 0, getZ: () => 0}
    bac.boss = {type: 'bosses_of_mass_destruction:void_blossom', level: {dimension: 'a'}, getX: () => 0, getY: () => 0, getZ: () => 0,
      server: {getPlayerList: () => ({getPlayers: () => Array(nombre).fill(joueur)})}, getTags: () => ({contains: () => false}),
      persistentData: {getDouble: k => donnees[k] || 0, getInt: k => donnees[k] || 0, putDouble: (k, v) => { donnees[k] = v }, putInt: (k, v) => { donnees[k] = v }},
      getAttributeBaseValue: () => base, setAttributeBaseValue: (k, v) => { base = v }, getMaxHealth: () => base, getHealth: () => pv, setHealth: v => { pv = v }}
    return Math.round(vm.runInContext('mugsmpCombatGroupe(boss)', bac))
  }
  assert.deepEqual([vie(1), vie(2), vie(10)], [280, 455, 1855])
  console.log('Combat : dégâts et vie des boss OK.')
}
