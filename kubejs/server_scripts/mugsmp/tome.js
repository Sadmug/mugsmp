// MugSMP - ouvre un livre du Tome akashique choisi avec la touche L.
//
// Le client envoie le rang du livre. Le livre passe dans la main le temps d'être
// utilisé, puis l'objet tenu revient aussitôt : rien ne change dans l'inventaire.
// Un rang ne peut désigner qu'un livre du tome que le joueur a sur lui.

function mugsmpTomeLivresDe(joueur) {
  let formes = Java.loadClass('vazkii.akashictome.MorphingHandler')
  let donnees = Java.loadClass('vazkii.akashictome.Registries')
  let sac = joueur.inventory
  for (let rang = 0; rang < 41; rang++) {
    let pile = sac.getItem(rang)
    if (!formes.isAkashicTome(pile)) continue
    let tome = String(pile.id) === 'akashictome:tome' ? pile : formes.getShiftStackForMod(pile, 'minecraft')
    let contenu = tome.get(donnees.TOOL_CONTENT.get())
    return contenu ? contenu.getItems() : null
  }
  return null
}

NetworkEvents.dataReceived('mugsmp_tome', event => {
  let joueur = event.player
  if (!joueur.isAlive() || joueur.isSpectator()) return
  let livres = mugsmpTomeLivresDe(joueur)
  let rang = event.data.getInt('rang')
  if (!livres || rang < 0 || rang >= livres.size()) return
  let livre = livres.get(rang).copy()
  let sac = joueur.inventory
  let place = joueur.selectedSlot
  let tenu = sac.getItem(place)
  sac.setItem(place, livre)
  try {
    livre.use(joueur.level, joueur, Java.loadClass('net.minecraft.world.InteractionHand').MAIN_HAND)
  } finally {
    sac.setItem(place, tenu)
  }
})

// Un tome perdu se redemande avec /tome.

// Minutes à attendre entre deux tomes.
const MUGSMP_TOME_DELAI = 30
// Les livres du tome : mod, objet, livre Patchouli. Le tome retrouve un livre par
// son mod : un deuxième livre du même mod prend _1, puis _2. Garder la même liste que le
// kit de départ (config/serilum/starterkit/kits/Default.txt).
const MUGSMP_TOME_LIVRES = [
  ['ftbquests', 'ftbquests:book'],
  ['silentgear', 'silentgear:material_book'],
  ['irons_spellbooks', 'patchouli:guide_book', 'irons_spellbooks:iss_guide_book'],
  ['apotheosis', 'patchouli:guide_book', 'apotheosis:apoth_chronicle'],
  ['naturesaura', 'patchouli:guide_book', 'naturesaura:book'],
  ['psi', 'patchouli:guide_book', 'psi:encyclopaedia_psionica'],
  ['malum', 'malum:encyclopedia_arcana'],
  ['occultism', 'occultism:dictionary_of_spirits'],
  ['modulargolems', 'patchouli:guide_book', 'modulargolems:golem_guide'],
  ['alshanex_familiars', 'alshanex_familiars:familiar_guide'],
  ['aether', 'aether:book_of_lore'],
  ['tide', 'tide:fishing_journal'],
  ['solonion', 'solonion:food_book'],
  ['cookingforblockheads', 'cookingforblockheads:recipe_book'],
  ['modernfoundry', 'modernfoundry:materials_and_you'],
  ['modernfoundry_1', 'modernfoundry:puny_smelting'],
  ['modernfoundry_2', 'modernfoundry:mighty_smelting'],
  ['modernfoundry_3', 'modernfoundry:tinkers_gadgetry'],
  ['modernfoundry_4', 'modernfoundry:fantastic_foundry'],
  ['modernfoundry_5', 'modernfoundry:encyclopedia'],
  ['botania', 'botania:lexicon'],
  ['alexsmobs', 'alexsmobs:animal_dictionary']
]

function mugsmpTomeContenu() {
  return '[' + MUGSMP_TOME_LIVRES.map(livre =>
    '{count:1,id:"' + livre[1] + '",components:{' + (livre[2] ? '"patchouli:book":"' + livre[2] + '",' : '') +
    '"akashictome:defined_mod":"' + livre[0] + '"}}').join(',') + ']'
}

// Ajoute au tome du joueur les livres de la liste qui lui manquent, sans toucher aux
// autres. Rend le nombre de livres ajoutés, ou -1 s'il n'a pas de tome sur lui.
function mugsmpTomeCompleter(joueur) {
  let formes = Java.loadClass('vazkii.akashictome.MorphingHandler')
  let donnees = Java.loadClass('vazkii.akashictome.Registries')
  let Contenu = Java.loadClass('vazkii.akashictome.data_components.ToolContentComponent')
  let Liste = Java.loadClass('java.util.ArrayList')
  let sac = joueur.inventory
  for (let rang = 0; rang < 41; rang++) {
    let pile = sac.getItem(rang)
    if (!formes.isAkashicTome(pile)) continue
    let tome = String(pile.id) === 'akashictome:tome' ? pile.copy() : formes.getShiftStackForMod(pile, 'minecraft')
    let contenu = tome.get(donnees.TOOL_CONTENT.get())
    if (!contenu) return 0
    let livres = new Liste(contenu.getItems())
    let modele = Item.of('akashictome:tome[akashictome:tool_content=' + mugsmpTomeContenu() + ']')
    let ajoutes = 0
    let complet = modele.get(donnees.TOOL_CONTENT.get()).getItems()
    for (let numero = 0; numero < complet.size(); numero++) {
      let livre = complet.get(numero)
      if (contenu.hasDefinedMod(livre.get(donnees.DEFINED_MOD.get()))) continue
      livres.add(livre.copy())
      ajoutes++
    }
    if (ajoutes) {
      tome.set(donnees.TOOL_CONTENT.get(), new Contenu(livres))
      sac.setItem(rang, tome)
    }
    return ajoutes
  }
  return -1
}

// Quand la liste change, les tomes déjà distribués se complètent à la connexion, une
// seule fois : un livre retiré exprès ne revient pas.
PlayerEvents.loggedIn(event => {
  let joueur = event.player
  if (joueur.persistentData.getInt('mugsmpTomeListe') === MUGSMP_TOME_LIVRES.length) return
  try {
    let ajoutes = mugsmpTomeCompleter(joueur)
    if (ajoutes < 0) return
    joueur.persistentData.putInt('mugsmpTomeListe', MUGSMP_TOME_LIVRES.length)
    if (ajoutes) joueur.tell('§aTon Tome akashique a reçu ' + ajoutes + (ajoutes > 1 ? ' nouveaux livres.' : ' nouveau livre.'))
  } catch (erreur) {
    console.error('MugSMP : le tome n’a pas été complété. ' + erreur)
  }
})

function mugsmpTomeDemander(joueur) {
  let ajoutes = mugsmpTomeCompleter(joueur)
  if (ajoutes > 0) {
    joueur.tell('§aTon Tome akashique a reçu ' + ajoutes + (ajoutes > 1 ? ' nouveaux livres.' : ' nouveau livre.') + ' Appuie sur L pour l’ouvrir.')
    return 1
  }
  if (ajoutes === 0) {
    joueur.tell('§eTu as déjà ton Tome akashique sur toi. Appuie sur L pour l’ouvrir.')
    return 0
  }
  let minute = Math.floor(Date.now() / 60000)
  let reste = joueur.persistentData.getInt('mugsmpTome') + MUGSMP_TOME_DELAI - minute
  if (reste > 0) {
    joueur.tell('§eTu pourras redemander un tome dans ' + reste + (reste > 1 ? ' minutes.' : ' minute.'))
    return 0
  }
  joueur.persistentData.putInt('mugsmpTome', minute)
  joueur.server.runCommandSilent('give ' + joueur.username + ' akashictome:tome[akashictome:tool_content=' + mugsmpTomeContenu() + ']')
  joueur.tell('§aVoilà un nouveau Tome akashique. Appuie sur L pour l’ouvrir.')
  return 1
}

ServerEvents.commandRegistry(event => {
  const Commands = event.commands
  event.register(Commands.literal('tome').executes(contexte => {
    let joueur = contexte.source.getPlayer()
    return joueur ? mugsmpTomeDemander(joueur) : 0
  }))
})
