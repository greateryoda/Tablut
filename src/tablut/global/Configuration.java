package tablut.global;

import java.io.File;
import java.net.URL;
import java.awt.Image;
import javax.swing.ImageIcon;

public class Configuration {

    /**
     * Crée un répertoire s'il n'existe pas déjà.
     * @param path Le chemin du répertoire à créer.
     */
    public static void createDirectory(String path) {
        File dir = new File(path);
        if (!dir.exists()) {
            dir.mkdirs();
        }
    }

    /**
     * Charge une image
     * @param path Chemin relatif de la ressource (ex: "/images/back.jpg")
     * @param description Description de l'image
     * @return Image chargée ou null si échec
     */
    public static Image loadImage(String path, String description) {
        URL url = Configuration.class.getResource(path);
        if (url == null) {
            System.err.println(description + " non trouvée");
            return null;
        }
        return new ImageIcon(url).getImage();
    }
}