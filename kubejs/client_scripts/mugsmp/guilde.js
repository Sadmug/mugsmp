// MugSMP - l'écran de la guilde (fr.mugsmp.correctif.client.EcranGuilde).
//
// Le serveur envoie les affiches, l'écran renvoie le boss cliqué. Les règles
// sont toutes dans server_scripts/mugsmp/guilde.js.

NetworkEvents.dataReceived('mugsmp_guilde', event => {
  Java.loadClass('fr.mugsmp.correctif.client.EcranGuilde').recevoir(
    event.data.getString('json'),
    event.data.getBoolean('ouvrir'),
    id => Client.player.sendData('mugsmp_guilde', { id: String(id) })
  )
})

// Les feuilles accrochées sur les blocs de la guilde. Un clic sur leur
// face du mur renvoie le bloc touché : 'x y z face'.
NetworkEvents.dataReceived('mugsmp_guilde_mur', event => {
  Java.loadClass('fr.mugsmp.correctif.client.MurGuilde').recevoir(
    event.data.getString('json'),
    bloc => Client.player.sendData('mugsmp_guilde_mur', { bloc: String(bloc) })
  )
})
