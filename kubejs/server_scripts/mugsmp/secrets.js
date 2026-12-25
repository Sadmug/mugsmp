// MugSMP - mods secrets : Mahou Tsukai, Dimensional Doors et Goety.
//
// Leurs objets d'entrée ne se fabriquent plus. On ne peut y accéder qu'en
// trouvant un lot rare, dans un coffre précis ou sur une créature précise.
// Une fois le lot en main, tout le reste du mod se fabrique normalement.
// "table" est la table de butin où le lot peut apparaître.
//
// Avec Lootr, chaque joueur a son propre tirage dans chaque coffre.

const MUGSMP_SECRETS = [
  {
    // Sans mortier ni pilon, aucune poudre, donc aucun cercle magique.
    nom: 'Mahou Tsukai',
    recettes: ['mahoutsukai:mortar', 'mahoutsukai:pestle', 'mahoutsukai:guidebook', 'mahoutsukai:attuner', 'mahoutsukai:dagger'],
    table: 'minecraft:chests/ancient_city',
    chance: 0.02,
    lot: ['mahoutsukai:mortar', 'mahoutsukai:pestle', 'mahoutsukai:guidebook']
  },
  {
    // Sans signature de faille, aucune faille, donc aucun fil du monde ni porte.
    nom: 'Dimensional Doors',
    recettes: ['dimdoors:rift_signature', 'dimdoors:stabilized_rift_signature'],
    table: 'minecraft:chests/woodland_mansion',
    chance: 0.05,
    lot: ['dimdoors:rift_signature', 'dimdoors:rift_remover', 'dimdoors:tesselating_loom']
  },
  {
    // L'infuseur maudit transforme l'émeraude, le fer et la pierre en matériaux
    // du mod. Sans lui, rien ne démarre. Il se prend sur les sorciers du mod.
    nom: 'Goety',
    recettes: ['goety:cursed_infuser'],
    table: 'goety:entities/warlock',
    chance: 0.08,
    lot: ['goety:cursed_infuser']
  }
]

ServerEvents.recipes(event => {
  MUGSMP_SECRETS.forEach(secret => {
    secret.recettes.forEach(objet => event.remove({ output: objet }))
  })
})

LootJS.modifiers(event => {
  MUGSMP_SECRETS.forEach(secret => {
    let modificateur = event.addTableModifier(secret.table).randomChance(secret.chance)
    secret.lot.forEach(objet => modificateur.addLoot(objet))
  })
})

// JEED explique les effets de potion dans JEI : ceux des mods secrets restent cachés.
// Leurs objets et leurs potions sont retirés par notre correctif (SecretsEffetsMixin).
ServerEvents.tags('mob_effect', event => {
  event.add('jeed:hidden', [/^mahoutsukai:/, /^dimdoors:/, /^goety:/])
})
