package tablut;

import tablut.global.Configuration;
import tablut.view.MenuPrincipalView;
import java.awt.Dimension;
import javax.swing.*;

public class Main {
    private static final String DIR = "res/data";

    public static void main(String[] args) {
        Configuration.createDirectory(DIR);
        Configuration.createDirectory(DIR + "/scores");

        JFrame frame = new JFrame("Tablut");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setSize(1280, 720);
        frame.setMinimumSize(new Dimension(1280, 720));
        frame.setLocationRelativeTo(null);
        frame.add(new MenuPrincipalView());
        frame.setVisible(true);
    }
}
