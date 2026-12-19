package tp.tp3.exercice6;

import java.awt.Color;
import java.awt.Graphics;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.net.URL;
import javax.imageio.ImageIO;
import javax.swing.*;
import tp.tp3.Fenetres;

public class ImagePanneau extends JPanel {
    private final BufferedImage image;
    private final boolean imageDuPdf;

    public ImagePanneau() throws IOException {
        URL ressource = getClass().getResource("/tp3/phare-source.png");
        if (ressource == null) throw new IOException("Image du phare introuvable.");
        image = ImageIO.read(ressource);
        imageDuPdf = true;
        setBackground(Color.WHITE);
    }

    public ImagePanneau(String chemin) throws IOException {
        image = ImageIO.read(new File(chemin));
        if (image == null) throw new IOException("Format d'image non reconnu.");
        imageDuPdf = false;
        setBackground(Color.WHITE);
    }

    @Override
    protected void paintComponent(Graphics dessin) {
        super.paintComponent(dessin);
        if (imageDuPdf) {
            // Afficher la photo sans le cadre de la capture du PDF.
            dessin.drawImage(image, 0, 0, getWidth(), getHeight(),
                    21, 35, image.getWidth() - 7, image.getHeight() - 7, this);
        } else {
            dessin.drawImage(image, 0, 0, getWidth(), getHeight(), this);
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(new Runnable() {
            @Override public void run() {
                try {
                    ImagePanneau panneau;
                    if (args.length > 0) panneau = new ImagePanneau(args[0]);
                    else panneau = new ImagePanneau();
                    Fenetres.afficher("Une fenêtre avec une image", panneau, 290, 350);
                } catch (IOException e) {
                    JOptionPane.showMessageDialog(null, e.getMessage(), "Image", JOptionPane.ERROR_MESSAGE);
                }
            }
        });
    }
}
