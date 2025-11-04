package View.ButtonPane;

import View.UILibrary.ModernButton;
import net.miginfocom.swing.MigLayout;

import javax.swing.*;
import java.io.IOException;

public class ButtonPane extends JPanel {
    public ButtonPane() throws IOException {

        ModernButton centralHall = new ModernButton("中央大厅",new ImageIcon("/image/centralHall.png"));
        ModernButton game = new ModernButton("对战",new ImageIcon("/image/boxingRight.png"));
        ModernButton battleHistory = new ModernButton("历史战绩",new ImageIcon("/image/battleHistory.png"));
        ModernButton Setting = new ModernButton("设置",new ImageIcon("/image/setting.png"));

        setLayout(new MigLayout("insets 5 10 5 10","[120]","[60]10[60]10[60]10[60]"));

        add(centralHall, "cell 0 0, grow, aligny center");
        add(game, "cell 0 1, grow, aligny center");
        add(battleHistory, "cell 0 2, grow, aligny center");
        add(Setting, "cell 0 3, grow, aligny center");

        ButtonGroup buttonGroup = new ButtonGroup();
        buttonGroup.add(centralHall);
        buttonGroup.add(game);
        buttonGroup.add(battleHistory);
        buttonGroup.add(Setting);
        centralHall.setSelected(true);
    }
}