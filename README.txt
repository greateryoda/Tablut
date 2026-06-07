dans ce répertoire
1) make run (compilation et execution)
2) enjoy

Commandes annexes:
make (compile uniquement)
make clean (supprime les .class)
make rebuild (clean puis make)

Pour faire un jar.
MANIFEST.MF
Main-Class: tablut.Main
(ligne vide)

Ensuite:
jar cfm MonApp.jar MANIFEST.MF -C bin . -C res . -C temp .

Pour lancer en réseau:
make
Puis démarrer le serveur
java -cp bin tablut.network.ServeurCentral
puis un joueur host
puis un joueur rejoint

