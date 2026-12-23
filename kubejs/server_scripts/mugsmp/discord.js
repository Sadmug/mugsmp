// MugSMP - prévient chaque client du palier du serveur, pour l'affichage
// Discord (kubejs/client_scripts/mugsmp/discord.js).
function mugsmpDiscordEnvoyer(joueur, palier) {
  joueur.sendData('mugsmp_palier', { palier: palier })
}

PlayerEvents.loggedIn(event => {
  mugsmpDiscordEnvoyer(event.player, mugsmpComPalier())
})
