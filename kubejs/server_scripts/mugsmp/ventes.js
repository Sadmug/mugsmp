// MugSMP - vendre au spawn.
//
// Près du spawn, /vendre main échange la pile tenue contre des dinars, sans limite.
// Le prix baisse quand un objet est beaucoup vendu, puis remonte.

// Distance maximum au spawn du monde, en blocs.
const MUGSMP_VENTES_RAYON = 200

// Prix payé au joueur par objet, en dinars. Le travail paie mieux que la
// matière brute. Rester sous le prix de vente du shop, sinon racheter pour
// revendre rapporte sans rien faire.
const MUGSMP_VENTES = {
  'minecraft:stone_bricks': { nom: 'Pierre taillée', prix: 2 },
  'minecraft:glass': { nom: 'Verre', prix: 4 },
  'minecraft:potato': { nom: 'Pomme de terre', prix: 8 },
  'minecraft:bread': { nom: 'Pain', prix: 10 },
  'minecraft:egg': { nom: 'Œuf', prix: 12 },
  'minecraft:coal': { nom: 'Charbon', prix: 15 },
  'create:andesite_alloy': { nom: 'Alliage d\'andésite', prix: 40 },
  'create:zinc_ingot': { nom: 'Lingot de zinc', prix: 60 },
  'minecraft:iron_ingot': { nom: 'Lingot de fer', prix: 70 },
  'create:sweet_roll': { nom: 'Roulé sucré', prix: 80 },
  'create:brass_ingot': { nom: 'Lingot de laiton', prix: 110 },
  'farmersdelight:mixed_salad': { nom: 'Salade composée', prix: 120 },
  'tfmg:steel_ingot': { nom: 'Lingot d\'acier', prix: 140 },
  'farmersdelight:vegetable_soup': { nom: 'Soupe de légumes', prix: 150 },
  'farmersdelight:hamburger': { nom: 'Hamburger', prix: 200 },
  'farmersdelight:beef_stew': { nom: 'Ragoût de bœuf', prix: 250 },
  'minecraft:chicken': { nom: 'Poulet cru', prix: 250 },
  'minecraft:mutton': { nom: 'Mouton cru', prix: 300 },
  'minecraft:gold_ingot': { nom: 'Lingot d\'or', prix: 400 },
  'minecraft:diamond': { nom: 'Diamant', prix: 800 },
  'create:precision_mechanism': { nom: 'Mécanisme de précision', prix: 900 }
}

// Prix qui bougent : quand le serveur a vendu pour cette somme d'un même objet,
// son prix est divisé par deux. Chaque nuit, la moitié des ventes est oubliée et
// le prix remonte. Il ne descend jamais sous la part minimum.
const MUGSMP_VENTES_MOITIE = 20000
const MUGSMP_VENTES_MINIMUM = 0.02
// Une très grosse vente ne pèse pas plus que ça le lendemain.
const MUGSMP_VENTES_REPORT = 60000
const MUGSMP_VENTES_ETAT = 'kubejs/config/mugsmp-ventes.json'

// Plat du jour : un de ces plats, racheté trois fois son prix. Ne pas y mettre
// un objet vendu par le shop, sinon racheter pour revendre rapporte.
const MUGSMP_VENTES_PLAT_FOIS = 3
const MUGSMP_VENTES_PLATS = {
  'farmersdelight:chicken_soup': { nom: 'Soupe de poulet', prix: 180 },
  'farmersdelight:fish_stew': { nom: 'Ragoût de poisson', prix: 180 },
  'farmersdelight:fried_rice': { nom: 'Riz sauté', prix: 150 },
  'farmersdelight:mushroom_rice': { nom: 'Riz aux champignons', prix: 150 },
  'farmersdelight:pumpkin_soup': { nom: 'Soupe de citrouille', prix: 180 },
  'farmersdelight:pasta_with_meatballs': { nom: 'Pâtes aux boulettes', prix: 220 },
  'farmersdelight:pasta_with_mutton_chop': { nom: 'Pâtes au mouton', prix: 220 },
  'farmersdelight:vegetable_noodles': { nom: 'Nouilles aux légumes', prix: 180 },
  'farmersdelight:ratatouille': { nom: 'Ratatouille', prix: 170 },
  'farmersdelight:steak_and_potatoes': { nom: 'Steak et patates', prix: 220 },
  'farmersdelight:roasted_mutton_chops': { nom: 'Côtelettes de mouton', prix: 220 },
  'farmersdelight:grilled_salmon': { nom: 'Saumon grillé', prix: 170 },
  'farmersdelight:bacon_and_eggs': { nom: 'Œufs au bacon', prix: 150 },
  'farmersdelight:mutton_wrap': { nom: 'Wrap au mouton', prix: 180 },
  'farmersdelight:stuffed_potato': { nom: 'Patate farcie', prix: 130 }
}

function mugsmpVentesLire() {
  let jour = mugsmpComTemps().jour
  let etat = mugsmpComLire(MUGSMP_VENTES_ETAT, { jour: jour, vendu: {}, arrondis: {} })
  let nuits = jour - etat.jour
  if (nuits > 0) {
    Object.keys(etat.vendu).forEach(id => {
      etat.vendu[id] = Math.floor(Math.min(etat.vendu[id], MUGSMP_VENTES_REPORT) * Math.pow(0.5, nuits))
      if (etat.vendu[id] <= 0) delete etat.vendu[id]
    })
  }
  etat.jour = jour
  return etat
}

// Le plat change chaque jour et revient quand tous les autres sont passés.
function mugsmpVentesPlat() {
  let plats = Object.keys(MUGSMP_VENTES_PLATS)
  return plats[(mugsmpComTemps().jour * 7) % plats.length]
}

function mugsmpVentesPrix(id, etat) {
  let fiche = MUGSMP_VENTES[id] || MUGSMP_VENTES_PLATS[id]
  if (!fiche) return 0
  let part = Math.max(MUGSMP_VENTES_MINIMUM, 1 / (1 + (etat.vendu[id] || 0) / MUGSMP_VENTES_MOITIE))
  return fiche.prix * part * mugsmpTravauxVente() * (id === mugsmpVentesPlat() ? MUGSMP_VENTES_PLAT_FOIS : 1)
}

// Somme payée quand le total vendu passe de avant à après : le prix baisse au fil
// de la pile, comme si les objets étaient vendus un par un.
function mugsmpVentesSomme(avant, apres) {
  let seuil = MUGSMP_VENTES_MOITIE * (1 / MUGSMP_VENTES_MINIMUM - 1)
  let aire = v => MUGSMP_VENTES_MOITIE * Math.log(1 + Math.min(v, seuil) / MUGSMP_VENTES_MOITIE) + Math.max(0, v - seuil) * MUGSMP_VENTES_MINIMUM
  return aire(apres) - aire(avant)
}

function mugsmpVentesTexte(prix) {
  return String(prix >= 20 ? Math.floor(prix) : Math.floor(prix * 10) / 10).replace('.', ',')
}

function mugsmpVentesAnnonce() {
  let fiche = MUGSMP_VENTES_PLATS[mugsmpVentesPlat()]
  return '§6[Plat du jour]§r ' + fiche.nom + ' : le spawn paie ' + MUGSMP_VENTES_PLAT_FOIS + ' fois le prix, jusqu\'à minuit.'
}

function mugsmpVentesAuSpawn(joueur) {
  let monde = joueur.server.overworld()
  if (String(joueur.level.dimension).indexOf('minecraft:overworld') < 0) return false
  let spawn = monde.getSharedSpawnPos()
  let dx = joueur.x - spawn.getX()
  let dz = joueur.z - spawn.getZ()
  return dx * dx + dz * dz <= MUGSMP_VENTES_RAYON * MUGSMP_VENTES_RAYON
}

function mugsmpVentesVendre(joueur) {
  if (!mugsmpVentesAuSpawn(joueur)) {
    joueur.tell('§6[Vente]§r On vend au spawn : approche-toi avec /spawn.')
    return 0
  }
  let pile = joueur.getMainHandItem()
  let id = pile.isEmpty() ? '' : String(pile.id)
  let fiche = MUGSMP_VENTES[id] || MUGSMP_VENTES_PLATS[id]
  if (!fiche) {
    joueur.tell('§6[Vente]§r Le spawn n\'achète pas ça. §e/vendre§r montre la liste.')
    return 0
  }
  let etat = mugsmpVentesLire()
  let nombre = pile.getCount()
  let avant = etat.vendu[id] || 0
  let fois = mugsmpTravauxVente() * (id === mugsmpVentesPlat() ? MUGSMP_VENTES_PLAT_FOIS : 1)
  // Reporter la fraction par joueur. Au prix plancher, 13 pierres taillées
  // valent 0,52 dinar : arrondir chaque lot permettait de doubler le gain.
  let cle = String(joueur.getUuid())
  let valeur = mugsmpVentesSomme(avant, avant + nombre * fiche.prix) * fois
  let total = valeur + (etat.arrondis[cle] || 0)
  let somme = Math.round(total + 1e-9)
  if (somme <= 0) {
    joueur.tell('§6[Vente]§r Il en faut plus que ça pour faire un dinar.')
    return 0
  }
  pile.shrink(nombre)
  etat.arrondis[cle] = total - somme
  // Au-delà du prix minimum, le surplus ne compte pas : le prix remonte dès la nuit suivante.
  etat.vendu[id] = Math.min(avant + nombre * fiche.prix, MUGSMP_VENTES_MOITIE * (1 / MUGSMP_VENTES_MINIMUM - 1))
  mugsmpComEcrire(MUGSMP_VENTES_ETAT, etat)
  mugsmpComVerser(joueur, somme)
  joueur.tell('§6[Vente]§r ' + nombre + ' x ' + fiche.nom + ' : +' + somme + ' dinars.')
  mugsmpJournalAjouter('ventes', String(joueur.username), somme)
  return nombre
}

// Annonce du plat à chaque nouveau jour et à la connexion.
let mugsmpVentesJour = 0

ServerEvents.tick(event => {
  if (event.server.tickCount % 1200 !== 0) return
  let jour = mugsmpComTemps().jour
  if (mugsmpVentesJour !== 0 && mugsmpVentesJour !== jour) event.server.tell(mugsmpVentesAnnonce())
  mugsmpVentesJour = jour
})

PlayerEvents.loggedIn(event => {
  if (!mugsmpComNouveau(event.player)) event.player.tell(mugsmpVentesAnnonce())
})

// /vendre : la liste des prix. /vendre main : vend la pile tenue.
ServerEvents.commandRegistry(event => {
  const Commands = event.commands
  event.register(
    Commands.literal('vendre')
      .executes(contexte => {
        let dire = ligne => contexte.source.sendSystemMessage(Text.of(ligne))
        let etat = mugsmpVentesLire()
        dire('§6Le spawn achète (en dinars, par objet, prix du moment) :')
        let prix = Object.keys(MUGSMP_VENTES).map(id => {
          let actuel = mugsmpVentesPrix(id, etat)
          let couleur = actuel < MUGSMP_VENTES[id].prix * 0.75 ? '§c' : '§e'
          return MUGSMP_VENTES[id].nom + ' ' + couleur + mugsmpVentesTexte(actuel) + '§r'
        })
        for (let i = 0; i < prix.length; i += 3) dire(prix.slice(i, i + 3).join(', '))
        dire(mugsmpVentesAnnonce())
        dire('En rouge : trop vendu ces jours-ci, le prix remonte chaque nuit.')
        dire('Tiens la pile en main et fais §e/vendre main§r.')
        return 1
      })
      .then(
        Commands.literal('main').executes(contexte => {
          let joueur = contexte.source.getPlayer()
          return joueur ? mugsmpVentesVendre(joueur) : 0
        })
      )
  )
})
