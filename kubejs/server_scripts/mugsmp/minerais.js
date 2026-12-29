// Un seul minerai par métal, partagé par Create, TFMG, Mekanism et Create Nuclear.
//  - plomb et acier : ceux de TFMG ;
//  - uranium : celui de Mekanism, qui remplace aussi les anciens minerais de thorium ;
//  - thorium : il sort maintenant de l'uranium brut passé au broyeur.
// La génération en double est coupée dans kubejs/data/<mod>/neoforge/biome_modifier.
// Les blocs déjà posés et les objets déjà rangés sont convertis par notre correctif
// (tools/correctif-equipes/res/mugsmp_conversions.json).

ServerEvents.tags('item', event => {
  // Une poudre de Create Nuclear vaut un neuvième de lingot. Rangée avec les vraies
  // poussières, elle donnait neuf lingots d'uranium pour un seul minerai.
  event.remove('c:dusts/uranium', 'createnuclear:uranium_powder')
  // Le silicium de TFMG sert aussi aux circuits d'Applied Energistics 2
  event.add('c:silicon', 'tfmg:silicon_ingot')
})

ServerEvents.recipes(event => {
  // Uranium liquide : 25 mB par poudre, donc 225 mB pour une poussière entière
  event.remove({ id: 'createnuclear:mixing/uranium_fluid' })
  event.custom({
    type: 'create:mixing',
    ingredients: [{ item: 'createnuclear:uranium_powder' }],
    results: [{ id: 'createnuclear:uranium', amount: 25 }]
  }).id('mugsmp:minerais/uranium_poudre')
  event.custom({
    type: 'create:mixing',
    ingredients: [{ tag: 'c:dusts/uranium' }],
    results: [{ id: 'createnuclear:uranium', amount: 225 }]
  }).id('mugsmp:minerais/uranium_poussiere')

  // Le thorium accompagne l'uranium
  event.remove({ id: 'create:crushing/raw_uranium' })
  event.custom({
    type: 'create:crushing',
    ingredients: [{ tag: 'c:raw_materials/uranium' }],
    processing_time: 400,
    results: [
      { id: 'create:crushed_raw_uranium' },
      { id: 'create:experience_nugget', chance: 0.75 },
      { id: 'createnuclear:raw_thorium', chance: 0.35 }
    ]
  }).id('mugsmp:minerais/uranium_brut')
})
