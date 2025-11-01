package View;

import View.ButtonPane.ButtonPane;
import com.formdev.flatlaf.FlatDarkLaf;
import net.miginfocom.swing.MigLayout;

import javax.swing.*;
import java.awt.*;

/**GlobalFrame为顶级容器，包含ButtonPane和MainPane两个子容器*/
public class GlobalFrame extends JFrame {
    public GlobalFrame() {
        init();
    }

    private void init(){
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
        frame.setSize(500, 400);
        frame.getContentPane().add(new ButtonPane(),"cell 0 0, grow");


        frame.setVisible(true);
    }
}
