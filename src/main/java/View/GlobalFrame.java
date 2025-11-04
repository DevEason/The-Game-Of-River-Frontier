package View;

import View.ButtonPane.ButtonPane;
import com.formdev.flatlaf.FlatDarkLaf;
import net.miginfocom.swing.MigLayout;

import javax.swing.*;
import java.awt.*;
import java.io.IOException;

/**GlobalFrame为顶级容器，包含ButtonPane和MainPane两个子容器*/
public class GlobalFrame extends JFrame {
    public GlobalFrame() throws IOException {
        init();
    }

    private void init() throws IOException {
        try {
            UIManager.setLookAndFeel(new FlatDarkLaf());
        } catch (UnsupportedLookAndFeelException e) {
            throw new RuntimeException(e);
        }

        JFrame frame = new JFrame("中国象棋");
        frame.setFont(new Font("KaiTi",Font.BOLD,12));
        MigLayout globalFrameLayout = new MigLayout("debug","[10][grow]","[grow]");
        frame.setLayout(globalFrameLayout);
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        frame.setSize(600, 500);
        Dimension screenSize = Toolkit.getDefaultToolkit().getScreenSize();
        int x = (int) (screenSize.getWidth()/2 - frame.getWidth()/2);
        int y = (int) (screenSize.getHeight()/2 - frame.getHeight()/2);
        frame.setLocation(x, y);
        frame.setMinimumSize(new Dimension(400,300));
        frame.add(new ButtonPane(),"cell 0 0, grow");

        frame.setVisible(true);
    }
}
