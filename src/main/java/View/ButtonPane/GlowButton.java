package View.ButtonPane;

import javax.imageio.ImageIO;
import javax.swing.*;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;

public class GlowButton extends JCheckBox{

    public GlowButton(String emojiLocation, String text) throws IOException {
        super(text);

        ImageIcon imageIcon = new ImageIcon(getClass().getResource(emojiLocation));
        Image scaledImage = imageIcon.getImage().getScaledInstance(50,50, Image.SCALE_SMOOTH);
        setIcon(new ImageIcon((scaledImage)));

    }

}
