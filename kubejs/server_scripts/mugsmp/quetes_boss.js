// MugSMP - quêtes de boss validées pour tout le groupe.
//
// FTB Quests ne compte une victoire que pour l'équipe du joueur qui donne le
// dernier coup, et la plupart des boss ne reviennent pas. Ici, chaque joueur
// proche du boss à sa mort voit sa quête avancer. Si les quêtes d'avant ne sont
// pas finies, la victoire est gardée et compte dès qu'elles le sont.
//
// Les numéros sont ceux des tâches « vaincre » du livre, donnés par
// tools/build_quests.py. tools/test_phase1.js vérifie qu'ils sont à jour.

// Distance, en blocs, à laquelle un joueur compte comme présent.
const MUGSMP_QUETES_BOSS_DISTANCE = 100

const MUGSMP_QUETES_BOSS = {
  // Boss des paliers et des yeux
  'mowziesmobs:ferrous_wroughtnaut': ['4EE2ABFC8BC17167'],
  'mowziesmobs:frostmaw': ['1F279DCE3EEE2053'],
  'cataclysm:ignis': ['69867773AD5FDFD6'],
  'cataclysm:netherite_monstrosity': ['15687213CF639EEA'],
  'minecraft:ender_dragon': ['5B4BF2066339676D'],
  'minecraft:elder_guardian': ['521EC786B6331C06'],
  'illagerinvasion:invoker': ['090C709EC1D0DE6F'],
  'bosses_of_mass_destruction:lich': ['78C55D62CD8B35B2'],
  'bosses_of_mass_destruction:void_blossom': ['0977469F85298601'],
  'irons_spellbooks:dead_king': ['48F0BF62EB9F41AF', '16C18B5F65EBE1DB'],
  'cataclysm:the_leviathan': ['54CBA7BF1D989B6F'],
  'cataclysm:ancient_remnant': ['7060968BF65E7425'],
  'cataclysm:the_harbinger': ['3955169A0948D3D5'],
  'minecraft:wither': ['7B9658646CBA00A3'],
  'bosses_of_mass_destruction:gauntlet': ['17AEAF720DADD8C7'],
  'twilightforest:hydra': ['087E17875E3D9177'],
  'undergarden:forgotten_guardian': ['76B7077877BFD20C'],
  // Autres boss du monde
  'graveyard:lich': ['53BB0D6CE2CBD359'],
  'legendary_monsters:overgrown_colossus': ['09908F4332FA1393'],
  'legendary_monsters:frostbitten_golem': ['34AEF93368B216B1'],
  'legendary_monsters:dune_sentinel': ['29F0F0CFF1709582'],
  'legendary_monsters:cloud_golem': ['0BDFAE13342947CC'],
  'legendary_monsters:posessed_paladin': ['261326E8621C6F63'],
  'legendary_monsters:ancient_guardian': ['14C6A393DEF612EE'],
  'mowziesmobs:umvuthi': ['63E939447F6893F1'],
  'aquamirae:maze_mother': ['6692704C17C73EFF', '6436D8687623012E'],
  'aquamirae:captain_cornelia': ['7F6EEFF01A0674CF', '6647A14F46DCC708'],
  'irons_spellbooks:fire_boss': ['5CDC77906CCC7F7E'],
  'minecraft:warden': ['259C0C67A3DA3938'],
  'deeperdarker:stalker': ['0CB00F42156DC968'],
  'cataclysm:maledictus': ['6DD6AB8E3FCF8683'],
  'cataclysm:scylla': ['72588329D30181F0'],
  'cataclysm:ender_guardian': ['1EEABDFB9B222566'],
  'bosses_of_mass_destruction:obsidilith': ['6822CF4CB72385EC'],
  'legendary_monsters:the_obliterator': ['7D5FE5E35F6F885A'],
  'block_factorys_bosses:infernal_dragon': ['7C0D61E1934CA0E3'],
  'block_factorys_bosses:sandworm': ['771FCE5756E5CF80'],
  'block_factorys_bosses:yeti': ['643703CCEDCFB772'],
  'block_factorys_bosses:kraken': ['28E73A2DE5FB7BC0'],
  'block_factorys_bosses:underworld_knight': ['20C9360DB34E0743'],
  // Twilight Forest
  'twilightforest:naga': ['55BF45E69595B8B7'],
  'twilightforest:lich': ['73D6061F6100DD10'],
  'twilightforest:minoshroom': ['6C794CE33FCFF82E'],
  'twilightforest:ur_ghast': ['16E4C2C4D207F804'],
  'twilightforest:alpha_yeti': ['144400A18A74013B'],
  'twilightforest:snow_queen': ['184B81163B7383DD'],
  // End, Aether et Eternal Starlight
  'legendary_monsters:shulker_mimic': ['3D19A7971F0325A5'],
  'legendary_monsters:endersent': ['42A39C7850271C2F'],
  'legendary_monsters:annihilation_pursuer': ['0208B4037D6963DC'],
  'aether:slider': ['18E34D142C0EAAB9'],
  'aether:valkyrie_queen': ['5315D72499A23F3F'],
  'aether:sun_spirit': ['65EED54FA46F9760'],
  'deep_aether:eots_controller': ['4AC47B4555B57CE7'],
  'eternal_starlight:starlight_golem': ['3A3FB7CDD0184C9A'],
  'eternal_starlight:lunar_monstrosity': ['00756071795D7027']
}

// Joueurs en survie, dans la même dimension et assez près du boss. Sert aussi à geants.js.
function mugsmpBossPresents(boss, serveur) {
  let dimension = String(boss.level.dimension)
  let presents = []
  serveur.players.forEach(joueur => {
    if (joueur.isCreative() || joueur.isSpectator()) return
    if (String(joueur.level.dimension) !== dimension) return
    let dx = joueur.x - boss.x
    let dy = joueur.y - boss.y
    let dz = joueur.z - boss.z
    if (dx * dx + dy * dy + dz * dz <= MUGSMP_QUETES_BOSS_DISTANCE * MUGSMP_QUETES_BOSS_DISTANCE) presents.push(joueur)
  })
  return presents
}

EntityEvents.death(event => {
  let taches = MUGSMP_QUETES_BOSS[String(event.entity.type)]
  if (!taches) return
  mugsmpBossPresents(event.entity, event.server).forEach(joueur => {
    taches.forEach(tache => event.server.runCommandSilent('ftbquests change_progress ' + joueur.username + ' complete ' + tache))
  })
})
