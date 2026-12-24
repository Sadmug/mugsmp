// node tools/test_phase1.js — logique hors jeu, sans serveur ni données de joueurs.
const fs = require('node:fs')
const assert = require('node:assert/strict')
const vm = require('node:vm')
const root = require('node:path').resolve(__dirname, '../kubejs')
for (const name of fs.readdirSync(root, {recursive: true}).filter(s => s.endsWith('.js'))) {
  new vm.Script(fs.readFileSync(root + '/' + name, 'utf8'), {filename: name})
}

let recipes
const noop = () => {}
const hooks = new Proxy({}, {get: () => noop})
const files = new Map()
const scope = vm.createContext({
  console, PlayerEvents: hooks, EntityEvents: hooks, LootJS: hooks,
  ServerEvents: {recipes: f => { recipes = f }, commandRegistry: noop, tick: noop, tags: noop},
  JsonIO: {
    read: k => structuredClone(files.get(k)),
    write: (k, v) => files.set(k, structuredClone(v))
  }
})
for (const name of ['commun', 'ventes', 'paliers']) {
  vm.runInContext(fs.readFileSync(root + '/server_scripts/mugsmp/' + name + '.js', 'utf8'), scope)
}
const rules = vm.runInContext('MUGSMP_RECETTES', scope)
for (let tier = 1; tier <= 4; tier++) {
  scope.mugsmpEcrire({palier: tier, boss: {}})
  let calls = 0
  recipes({remove(filters) {
    calls++
    assert(filters[0].output.test('endrem:lost_eye'))
    const expected = Object.keys(rules).filter(k => Number(k) > tier).flatMap(k => rules[k])
    assert.deepEqual([...filters].slice(1), expected)
    console.log('Palier', tier, filters.length, 'filtres en une passe')
  }})
  assert.equal(calls, 1)
}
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
