package View.ButtonPane;

import View.UILibrary.QGlowButton;
import net.miginfocom.swing.MigLayout;

import javax.swing.*;

public class ButtonPane extends JPanel {
    public ButtonPane(){
        QGlowButton centralHall = new QGlowButton("中央大厅\uD83C\uDFE0");
        QGlowButton game = new QGlowButton("对战\uD83E\uDD1C\uD83E\uDD1B");
        QGlowButton battleHistory = new QGlowButton("历史战绩\uD83D\uDCC5");
        QGlowButton Setting = new QGlowButton("设置⚙️");

        setLayout(new MigLayout("","[grow]","[25%][25%][25%][25%]"));

        add(centralHall, "cell 0 0, alignx left, grow");
        add(game, "cell 0 1, alignx left, grow");
        add(battleHistory, "cell 0 2, alignx left, grow");
        add(Setting, "cell 0 3, alignx left, grow");

        ButtonGroup buttonGroup = new ButtonGroup();
        buttonGroup.add(centralHall);
        buttonGroup.add(game);
        buttonGroup.add(battleHistory);
        buttonGroup.add(Setting);
        centralHall.setSelected(true);
    }
}