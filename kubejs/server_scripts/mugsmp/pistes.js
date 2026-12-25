// MugSMP - pistes vers les boss.
//
// Des avis de recherche se trouvent dans des coffres ordinaires. Contrairement
// aux pages d'indices des mods secrets, ils nomment le boss et disent où le
// chercher. Un avis n'apparaît que si le boss est accessible au palier actuel.
// Les textes se changent ici (utiliser l'apostrophe ’, pas de guillemet droit).

// Chance par coffre : boss qui ouvrent un palier, puis tous les autres.
const MUGSMP_PISTES_CHANCE = 0.12
const MUGSMP_PISTES_CHANCE_AUTRES = 0.05

const MUGSMP_PISTES_COFFRES = [
  'minecraft:chests/simple_dungeon',
  'minecraft:chests/abandoned_mineshaft',
  'minecraft:chests/pillager_outpost',
  'minecraft:chests/village/village_toolsmith',
  'minecraft:chests/village/village_weaponsmith',
  'minecraft:chests/village/village_cartographer',
  'minecraft:chests/shipwreck_supply'
]

// "requis" : ce boss est demandé pour ouvrir un palier.
// "sansAvis" : la piste s'affiche dans /palier, mais jamais dans un coffre.
const MUGSMP_PISTES = [
  { nom: 'Ferrous Wroughtnaut', palier: 1, requis: true, lignes: ['Une armure géante attend dans', 'une salle, près d’une grotte,', 'entre les hauteurs 20 et 50.', 'Elle ne craint que les coups dans', 'le dos, après son grand coup.'] },
  { nom: 'Frostmaw', palier: 1, requis: true, lignes: ['Une bête énorme dort en surface,', 'dans la neige, là où il n’y a', 'pas d’arbres.', 'Les flèches ne lui font rien.'] },
  { nom: 'Ignis', palier: 2, requis: true, lignes: ['Son arène brûle dans le Nether,', 'dans les Nether Wastes ou les', 'plaines et déserts voisins.', 'On l’appelle depuis son autel.'] },
  { nom: 'Netherite Monstrosity', palier: 2, requis: true, lignes: ['Elle dort dans une forge noire,', 'quelque part dans le Nether.'] },
  { nom: 'Elder Guardian', palier: 1, lignes: ['Il garde un monument', 'au fond des océans profonds.'] },
  { nom: 'Invoker', palier: 1, lignes: ['Il se cache dans un manoir,', 'au milieu des forêts sombres.', 'Les cartographes vendent la carte.', 'Il résiste aux sorts de classe.'] },
  { nom: 'Night Lich', palier: 1, lignes: ['Sa tour se dresse', 'dans les régions froides.'] },
  { nom: 'Void Blossom', palier: 1, lignes: ['Une fleur pousse tout en bas,', 'dans une grotte profonde.'] },
  { nom: 'The Dead King', palier: 1, lignes: ['Son trône est sous terre,', 'au cœur de catacombes.'] },
  { nom: 'The Leviathan', palier: 1, lignes: ['Une cité engloutie', 'au fond des océans profonds.'] },
  { nom: 'Ancient Remnant', palier: 1, lignes: ['Une pyramide maudite', 'au milieu du désert.', 'Les flèches ne le blessent que', 's’il est étourdi.'] },
  { nom: 'The Harbinger', palier: 2, lignes: ['Il dort dans une usine oubliée,', 'enterrée très profond. Seule une', 'étoile du Nether le réveille.'] },
  { nom: 'Nether Gauntlet', palier: 2, lignes: ['Son arène est tout en bas', 'du Nether.'] },
  { nom: 'Hydra', palier: 2, lignes: ['Son repaire est dans', 'la Twilight Forest.'] },
  { nom: 'Forgotten Guardian', palier: 3, lignes: ['Il veille sur les catacombes', 'de l’Undergarden.', 'Les flèches ne lui font rien.'] },
  { nom: 'Wither', palier: 2, sansAvis: true, lignes: ['Il s’appelle avec quatre sables', 'des âmes et trois crânes de', 'squelette Wither.'] },
  { nom: 'Ender Dragon', palier: 3, requis: true, sansAvis: true, lignes: ['Il vole dans l’End, derrière', 'le portail aux douze yeux.', 'Posé au sol, il ne craint', 'plus les flèches.'] }
]

// La piste d'un boss sur une ligne, pour /palier. Vide si on n'en a pas.
function mugsmpPisteTexte(nom) {
  let trouvees = MUGSMP_PISTES.filter(piste => piste.nom === nom)
  return trouvees.length > 0 ? '§e' + nom + '§r : ' + trouvees[0].lignes.join(' ') : ''
}

function mugsmpPisteAvis(piste) {
  let texte = (ligne, couleur) => '\'{"text":"' + ligne + '","color":"' + couleur + '","italic":false}\''
  let lignes = piste.lignes.map(ligne => texte(ligne, 'gray'))
  if (piste.requis) lignes.push(texte('Requis pour ouvrir le palier ' + (piste.palier + 1), 'yellow'))
  return Item.of('minecraft:paper[custom_name=' + texte('Avis de recherche : ' + piste.nom, 'red') + ',lore=[' + lignes.join(',') + ']]')
}

LootJS.modifiers(event => {
  let palier = mugsmpComPalier()
  let ouvertes = MUGSMP_PISTES.filter(piste => piste.palier <= palier && !piste.sansAvis)
  // Les boss du prochain palier passent devant ; ceux des paliers déjà ouverts
  // redeviennent des avis ordinaires.
  let prioritaires = ouvertes.filter(piste => piste.requis && piste.palier === palier)
  let autres = ouvertes.filter(piste => prioritaires.indexOf(piste) < 0)
  MUGSMP_PISTES_COFFRES.forEach(table => {
    prioritaires.forEach(piste => {
      event.addTableModifier(table).randomChance(MUGSMP_PISTES_CHANCE / prioritaires.length).addLoot(mugsmpPisteAvis(piste))
    })
    autres.forEach(piste => {
      event.addTableModifier(table).randomChance(MUGSMP_PISTES_CHANCE_AUTRES / autres.length).addLoot(mugsmpPisteAvis(piste))
    })
  })
})
