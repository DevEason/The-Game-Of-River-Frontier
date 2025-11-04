package View.ButtonPane;

import View.UILibrary.QGlowButton;
import net.miginfocom.swing.MigLayout;

import javax.swing.*;
import java.io.IOException;

public class ButtonPane extends JPanel {
    public ButtonPane() throws IOException {

        GlowButton centralHall = new GlowButton("/image/centralHall.png","中央大厅");
        GlowButton game = new GlowButton("/image/boxingRight.png","对战");
        GlowButton battleHistory = new GlowButton("/image/battleHistory.png","历史战绩");
        QGlowButton Setting = new QGlowButton("设置");//"/image/setting.png",

        setLayout(new MigLayout("","[grow]","[25%][25%][25%][25%]"));

        add(centralHall, "cell 0 0, grow");
        add(game, "cell 0 1, grow");
        add(battleHistory, "cell 0 2, grow");
        add(Setting, "cell 0 3, grow");

        ButtonGroup buttonGroup = new ButtonGroup();
        buttonGroup.add(centralHall);
        buttonGroup.add(game);
        buttonGroup.add(battleHistory);
        buttonGroup.add(Setting);
        centralHall.setSelected(true);
    }
}