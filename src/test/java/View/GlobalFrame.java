package View;

import View.ButtonPane.ButtonPane;
import View.MainPane.MainPane;
import com.formdev.flatlaf.FlatDarkLaf;
import com.sun.tools.javac.Main;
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
        MigLayout globalFrameLayout = new MigLayout("insets 0, debug","[10]0[grow]","[grow]");
        frame.setLayout(globalFrameLayout);
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        //大小和位置
        frame.setSize(400, 400);
        Dimension screenSize = Toolkit.getDefaultToolkit().getScreenSize();
        int x = (int) (screenSize.getWidth() - frame.getWidth());
        int y = (int) (screenSize.getHeight() - frame.getHeight());

        frame.setLocation(x, y);
        frame.setMinimumSize(new Dimension(400,300));
        frame.setAlwaysOnTop(true);

        //子容器
        MainPane mainPane = new MainPane();
        ButtonPane buttonPane = new ButtonPane();

        frame.add(mainPane, "cell 1 0, grow");
        frame.add(buttonPane,"cell 0 0, grow");

        frame.setVisible(true);
    }
}
