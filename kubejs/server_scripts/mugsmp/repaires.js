// MugSMP - la zone d'un repaire de boss, donnée quand un contrat est rempli.
//
// Chaque repaire est une étiquette de structure (kubejs/data/mugsmp/tags/worldgen/
// structure/repaire). La position est arrondie : il reste à chercher sur place.
// Hydra et le Wither n'y sont pas : la carte de la Twilight Forest montre déjà
// le repaire de l'Hydra, et le Wither s'appelle où l'on veut.

const MUGSMP_REPAIRES = {
  'mowziesmobs:ferrous_wroughtnaut': { dimension: 'minecraft:overworld', palier: 1, repaire: 'mowziesmobs_ferrous_wroughtnaut' },
  'mowziesmobs:frostmaw': { dimension: 'minecraft:overworld', palier: 1, repaire: 'mowziesmobs_frostmaw' },
  'cataclysm:ignis': { dimension: 'minecraft:the_nether', palier: 2, repaire: 'cataclysm_ignis' },
  'cataclysm:netherite_monstrosity': { dimension: 'minecraft:the_nether', palier: 2, repaire: 'cataclysm_netherite_monstrosity' },
  'minecraft:elder_guardian': { dimension: 'minecraft:overworld', palier: 1, repaire: 'minecraft_elder_guardian' },
  'illagerinvasion:invoker': { dimension: 'minecraft:overworld', palier: 1, repaire: 'illagerinvasion_invoker' },
  'bosses_of_mass_destruction:lich': { dimension: 'minecraft:overworld', palier: 1, repaire: 'bosses_of_mass_destruction_lich' },
  'bosses_of_mass_destruction:void_blossom': { dimension: 'minecraft:overworld', palier: 1, repaire: 'bosses_of_mass_destruction_void_blossom' },
  'irons_spellbooks:dead_king': { dimension: 'minecraft:overworld', palier: 1, repaire: 'irons_spellbooks_dead_king' },
  'cataclysm:the_leviathan': { dimension: 'minecraft:overworld', palier: 1, repaire: 'cataclysm_the_leviathan' },
  'cataclysm:ancient_remnant': { dimension: 'minecraft:overworld', palier: 1, repaire: 'cataclysm_ancient_remnant' },
  'cataclysm:the_harbinger': { dimension: 'minecraft:overworld', palier: 2, repaire: 'cataclysm_the_harbinger' },
  'bosses_of_mass_destruction:gauntlet': { dimension: 'minecraft:the_nether', palier: 2, repaire: 'bosses_of_mass_destruction_gauntlet' },
  'undergarden:forgotten_guardian': { dimension: 'undergarden:undergarden', palier: 3, repaire: 'undergarden_forgotten_guardian' },
  'cataclysm:maledictus': { dimension: 'minecraft:overworld', palier: 4, repaire: 'cataclysm_maledictus' },
  'cataclysm:scylla': { dimension: 'minecraft:overworld', palier: 4, repaire: 'cataclysm_scylla' },
  'cataclysm:ender_guardian': { dimension: 'minecraft:the_end', palier: 4, repaire: 'cataclysm_ender_guardian' },
  'bosses_of_mass_destruction:obsidilith': { dimension: 'minecraft:the_end', palier: 4, repaire: 'bosses_of_mass_destruction_obsidilith' },
  'legendary_monsters:annihilation_pursuer': { dimension: 'minecraft:the_end', palier: 4, repaire: 'legendary_monsters_annihilation_pursuer' }
}

// Portée de la recherche, en cases de la grille de chaque structure. Plus grand
// trouve plus loin, mais arrête le jeu plus longtemps.
const MUGSMP_REPAIRES_PORTEE = 8
// Arrondi de la position donnée, en blocs.
const MUGSMP_REPAIRES_ARRONDI = 200

const MUGSMP_REPAIRES_LIEUX = {
  'minecraft:overworld': 'dans l\'Overworld',
  'minecraft:the_nether': 'dans le Nether',
  'minecraft:the_end': 'dans l\'End',
  'undergarden:undergarden': 'dans l\'Undergarden'
}

function mugsmpRepaireNom(id) {
  return MUGSMP_SUIVIS[id] ? MUGSMP_SUIVIS[id].nom : MUGSMP_GEANTS[id].nom
}

function mugsmpRepaireVaincu(id) {
  return MUGSMP_SUIVIS[id] ? !!mugsmpEtat().boss[id] : !!mugsmpGeantsLire().vaincus[id]
}

// Les boss encore debout : ceux du prochain palier d'abord, puis les yeux,
// puis les géants. Un boss déjà révélé passe après les autres.
function mugsmpRepaireCandidats(dejaVus) {
  let palier = mugsmpEtat().palier
  let regle = MUGSMP_BOSS[palier + 1]
  let requis = regle ? regle.tous.concat(regle.un) : []
  let rang = id => (dejaVus.indexOf(id) >= 0 ? 10 : 0) + (requis.indexOf(id) >= 0 ? 0 : MUGSMP_SUIVIS[id] ? 1 : 2)
  return Object.keys(MUGSMP_REPAIRES)
    .filter(id => MUGSMP_REPAIRES[id].palier <= palier && !mugsmpRepaireVaincu(id))
    .sort((a, b) => rang(a) - rang(b))
}

// Position du repaire le plus proche du centre du monde, ou null.
function mugsmpRepaireChercher(serveur, id) {
  let fiche = MUGSMP_REPAIRES[id]
  try {
    let monde = null
    let mondes = serveur.getAllLevels().iterator()
    while (mondes.hasNext()) {
      let candidat = mondes.next()
      if (String(candidat.dimension) === fiche.dimension) monde = candidat
    }
    if (!monde) return null
    let depart = fiche.dimension === 'minecraft:overworld' ? serveur.overworld().getSharedSpawnPos() : Java.loadClass('net.minecraft.core.BlockPos').ZERO
    let nom = Java.loadClass('net.minecraft.resources.ResourceLocation').parse('mugsmp:repaire/' + fiche.repaire)
    let registre = Java.loadClass('net.minecraft.core.registries.Registries').STRUCTURE
    let etiquette = Java.loadClass('net.minecraft.tags.TagKey').create(registre, nom)
    let lieu = monde.findNearestMapStructure(etiquette, depart, MUGSMP_REPAIRES_PORTEE, false)
    return lieu ? { x: lieu.getX(), z: lieu.getZ() } : null
  } catch (erreur) {
    console.error('[MugSMP] repaire introuvable, ' + id + ' : ' + erreur)
    return null
  }
}

// Le prochain repaire est cherché au démarrage, quand personne ne joue encore :
// remplir un contrat n'arrête donc pas le jeu.
let mugsmpRepairePret = {}

ServerEvents.loaded(event => {
  let id = mugsmpRepaireCandidats(mugsmpContratLire().reveles)[0]
  if (id) mugsmpRepairePret[id] = mugsmpRepaireChercher(event.server, id)
})

// Texte à annoncer pour un boss : la zone si on la trouve, sinon sa piste.
function mugsmpRepaireReveler(serveur, dejaVus) {
  let id = mugsmpRepaireCandidats(dejaVus)[0]
  if (!id) return null
  let nom = mugsmpRepaireNom(id)
  if (mugsmpRepairePret[id] === undefined) mugsmpRepairePret[id] = mugsmpRepaireChercher(serveur, id)
  let lieu = mugsmpRepairePret[id]
  let rond = nombre => Math.round(nombre / MUGSMP_REPAIRES_ARRONDI) * MUGSMP_REPAIRES_ARRONDI
  let texte = lieu
    ? '§e' + nom + '§r se cache ' + MUGSMP_REPAIRES_LIEUX[MUGSMP_REPAIRES[id].dimension] + ', vers x ' + rond(lieu.x) + ', z ' + rond(lieu.z) + ' (à ' + MUGSMP_REPAIRES_ARRONDI + ' blocs près).'
    : MUGSMP_SUIVIS[id] ? mugsmpPisteTexte(nom) : '§e' + nom + '§r : ' + MUGSMP_GEANTS[id].piste
  return { id: id, texte: texte }
}
