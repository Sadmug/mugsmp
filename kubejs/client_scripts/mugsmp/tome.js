// MugSMP - la touche des succès (L) ouvre le Tome akashique.
//
// Le tome peut être n'importe où dans l'inventaire : pas besoin de le prendre en
// main. On clique un livre dans l'interface du mod, il s'ouvre tout de suite.
// Les succès restent accessibles par le menu Échap.

const MUGSMP_TOME_SUCCES = Java.loadClass('net.minecraft.client.gui.screens.advancements.AdvancementsScreen')
const MUGSMP_TOME_ECRAN = Java.loadClass('vazkii.akashictome.client.TomeScreen')
const MUGSMP_TOME_FORMES = Java.loadClass('vazkii.akashictome.MorphingHandler')
const MUGSMP_TOME_DONNEES = Java.loadClass('vazkii.akashictome.Registries')
const MUGSMP_TOME_MAIN = Java.loadClass('net.minecraft.world.InteractionHand').MAIN_HAND

// Les livres montrés par l'écran que la touche a ouvert, ou null. Un tome ouvert
// d'un clic droit garde le fonctionnement du mod.
let mugsmpTomeLivres = null
// Dernière page lue de chaque livre de Tinkers, le temps de la partie.
const mugsmpTomePages = {}

// Le tome du joueur, ramené à sa forme fermée, ou null. Même recherche que dans
// server_scripts/mugsmp/tome.js : les deux doivent trouver la même liste.
function mugsmpTomeChercher(joueur) {
  let sac = joueur.inventory
  for (let rang = 0; rang < 41; rang++) {
    let pile = sac.getItem(rang)
    if (!MUGSMP_TOME_FORMES.isAkashicTome(pile)) continue
    return String(pile.id) === 'akashictome:tome' ? pile : MUGSMP_TOME_FORMES.getShiftStackForMod(pile, 'minecraft')
  }
  return null
}

NativeEvents.onEvent('highest', 'net.neoforged.neoforge.client.event.ScreenEvent$Opening', event => {
  // Tout nouvel écran oublie le tome précédent, même refermé sans choisir.
  mugsmpTomeLivres = null
  // Écran en cours : on vient du menu Échap, qui montre bien les succès.
  if (event.getCurrentScreen() || !(event.getNewScreen() instanceof MUGSMP_TOME_SUCCES)) return
  let joueur = Client.player
  if (!joueur) return
  try {
    let tome = mugsmpTomeChercher(joueur)
    if (!tome) {
      event.setCanceled(true)
      joueur.setStatusMessage('§eTon Tome akashique n’est pas dans ton inventaire. Perdu ? Tape /tome.')
      return
    }
    let ecran = new MUGSMP_TOME_ECRAN(tome)
    let contenu = tome.get(MUGSMP_TOME_DONNEES.TOOL_CONTENT.get())
    // Annuler, et non remplacer l'écran : Better Advancements regarde l'écran
    // demandé au départ et ouvrirait quand même les succès par-dessus.
    event.setCanceled(true)
    Client.setScreen(ecran)
    mugsmpTomeLivres = contenu ? contenu.getItems() : null
  } catch (erreur) {
    console.error('MugSMP : la touche du tome ouvre les succès. ' + erreur)
  }
})

// Rang du livre sous la souris, ou -1. Même grille que TomeScreen : six livres
// par ligne, une case tous les 20 pixels.
function mugsmpTomeRang(largeur, hauteur, x, y, nombre) {
  let gauche = Math.floor(largeur / 2) - 60
  let haut = Math.floor(hauteur / 2) - (Math.floor(nombre / 6) + 1) * 20 + 45
  for (let rang = 0; rang < nombre; rang++) {
    let dx = Math.floor(x) - gauche - (rang % 6) * 20
    let dy = Math.floor(y) - haut - Math.floor(rang / 6) * 20
    if (dx > 0 && dx <= 16 && dy > 0 && dy <= 16) return rang
  }
  return -1
}

NativeEvents.onEvent('net.neoforged.neoforge.client.event.ScreenEvent$MouseButtonPressed$Pre', event => {
  if (!mugsmpTomeLivres || event.getButton() !== 0) return
  let ecran = event.getScreen()
  if (!(ecran instanceof MUGSMP_TOME_ECRAN)) return
  // Une erreur dans un clic ferme le jeu : on la note au lieu de la laisser passer.
  try {
    let rang = mugsmpTomeRang(ecran.width, ecran.height, event.getMouseX(), event.getMouseY(), mugsmpTomeLivres.size())
    if (rang < 0) return
    event.setCanceled(true)
    let livre = mugsmpTomeLivres.get(rang).copy()
    mugsmpTomeLivres = null
    Client.setScreen(null)
    // Un livre de Tinkers refermé note sa page dans l'objet que le joueur tient :
    // on l'ouvre sans passer par la main, et la page est retenue ici.
    let nom = String(livre.id)
    if (nom.startsWith('modernfoundry:')) {
      livre.getItem().getBook(livre).openGui(livre.getHoverName(), mugsmpTomePages[nom] || '', page => { mugsmpTomePages[nom] = String(page) })
      return
    }
    let joueur = Client.player
    // Certains livres s'ouvrent depuis le serveur, d'autres depuis le client.
    joueur.sendData('mugsmp_tome', { rang: rang })
    let sac = joueur.inventory
    let place = joueur.selectedSlot
    let tenu = sac.getItem(place)
    sac.setItem(place, livre)
    try {
      livre.use(joueur.level, joueur, MUGSMP_TOME_MAIN)
    } finally {
      sac.setItem(place, tenu)
    }
  } catch (erreur) {
    console.error('MugSMP : le livre du tome ne s’est pas ouvert. ' + erreur)
  }
})
