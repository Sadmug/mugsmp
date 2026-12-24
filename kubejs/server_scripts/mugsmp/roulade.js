// MugSMP - roulade maniable, côté serveur (voir client_scripts/mugsmp/roulade.js).
//
// Pendant une roulade, le mod recale le regard du joueur sur sa tête, et la tête
// ne bouge plus. On la fait suivre, pour que le serveur et les autres joueurs
// voient la bonne direction.
//
// Une erreur ici expulserait le joueur (« Internal server error »), puis encore à
// chaque reconnexion, car le mod sauvegarde la roulade en cours. D'où le try.

const MUGSMP_ROULADE_ETAT = Java.loadClass('net.unusual.block_factorys_bosses.attachment.entity.RollAttachment')
const MUGSMP_ROULADE_JOUEUR = Java.loadClass('net.minecraft.server.level.ServerPlayer')

let mugsmpRouladeArret = false

NativeEvents.onEvent('net.neoforged.neoforge.event.tick.PlayerTickEvent$Pre', event => {
  if (mugsmpRouladeArret) return
  try {
    let joueur = event.getEntity()
    if (joueur instanceof MUGSMP_ROULADE_JOUEUR && MUGSMP_ROULADE_ETAT.fromPlayer(joueur).isRolling()) joueur.setYHeadRot(joueur.getYaw())
  } catch (erreur) {
    mugsmpRouladeArret = true
    console.error('MugSMP : regard des roulades coupé côté serveur. ' + erreur)
  }
})
