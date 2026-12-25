// MugSMP - roulade maniable (touche C, mod Block Factory's Bosses).
//
// Le mod bloque la souris et la direction pendant toute la roulade. Ici on rend
// les deux : la caméra suit la souris, et les touches de déplacement font
// tourner la roulade. Distance, durée, invincibilité et recharge restent celles
// du mod.

const MUGSMP_ROULADE = Java.loadClass('net.unusual.block_factorys_bosses.attachment.entity.RollAttachment')

// Virage maximum, en degrés par tick. Une roulade dure 14 ticks.
const MUGSMP_ROULADE_VIRAGE = 15

let mugsmpRouladeSouris = null
let mugsmpRouladePanne = false
// Vrai pendant une roulade, vu à chaque tick : le reste du temps, rien n'est calculé par image.
let mugsmpRouladeTourne = false

function mugsmpRouladeEnCours() {
  let joueur = Client.player
  return !mugsmpRouladePanne && joueur && MUGSMP_ROULADE.fromPlayer(joueur).isRolling() ? joueur : null
}

// Une seule erreur dans le journal, puis la roulade redevient celle du mod.
function mugsmpRouladeErreur(erreur) {
  mugsmpRouladePanne = true
  mugsmpRouladeTourne = false
  console.error('MugSMP : la roulade garde le comportement du mod. ' + erreur)
}

// Nouvelle direction [x, z], à la même vitesse, tournée vers les touches tenues.
function mugsmpRouladeTourner(x, z, gauche, avant, regard) {
  let vitesse = Math.sqrt(x * x + z * z)
  if (vitesse < 0.001 || (Math.abs(gauche) < 0.01 && Math.abs(avant) < 0.01)) return null
  let angle = regard * Math.PI / 180
  let voulu = Math.atan2(avant * Math.cos(angle) + gauche * Math.sin(angle), gauche * Math.cos(angle) - avant * Math.sin(angle))
  let actuel = Math.atan2(z, x)
  let ecart = voulu - actuel
  if (ecart > Math.PI) ecart -= 2 * Math.PI
  if (ecart < -Math.PI) ecart += 2 * Math.PI
  let limite = MUGSMP_ROULADE_VIRAGE * Math.PI / 180
  let nouveau = actuel + Math.max(-limite, Math.min(limite, ecart))
  return [Math.cos(nouveau) * vitesse, Math.sin(nouveau) * vitesse]
}

ClientEvents.tick(() => {
  try {
    let joueur = mugsmpRouladeEnCours()
    mugsmpRouladeTourne = joueur !== null
    if (!mugsmpRouladeTourne) return
    let elan = joueur.getDeltaMovement()
    let suite = mugsmpRouladeTourner(elan.x(), elan.z(), joueur.input.leftImpulse, joueur.input.forwardImpulse, joueur.getYaw())
    if (suite) joueur.setMotion(suite[0], elan.y(), suite[1])
  } catch (erreur) {
    mugsmpRouladeErreur(erreur)
  }
})

// À chaque image, pour que la caméra reste fluide.
NativeEvents.onEvent('net.neoforged.neoforge.client.event.RenderFrameEvent$Pre', () => {
  if (!mugsmpRouladeTourne) {
    mugsmpRouladeSouris = null
    return
  }
  try {
    let joueur = mugsmpRouladeEnCours()
    let souris = Client.mouseHandler
    if (!joueur || !souris.isMouseGrabbed()) {
      mugsmpRouladeSouris = null
      return
    }
    let x = souris.xpos()
    let y = souris.ypos()
    if (mugsmpRouladeSouris) {
      // Même calcul que le jeu : la sensibilité réglée par le joueur compte.
      let base = Client.options.sensitivity().get() * 0.6 + 0.2
      let force = base * base * base * 8
      let sens = Client.options.invertYMouse().get() ? -1 : 1
      joueur.turn((x - mugsmpRouladeSouris[0]) * force, (y - mugsmpRouladeSouris[1]) * force * sens)
      // Le mod recale le regard sur la tête à chaque tick : elle doit suivre.
      joueur.setYHeadRot(joueur.getYaw())
    }
    mugsmpRouladeSouris = [x, y]
  } catch (erreur) {
    mugsmpRouladeErreur(erreur)
  }
})
