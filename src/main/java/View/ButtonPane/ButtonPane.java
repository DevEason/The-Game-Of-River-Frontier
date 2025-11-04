package View.ButtonPane;

import View.UILibrary.ModernButton;
import net.miginfocom.swing.MigLayout;

import javax.swing.*;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;

public class ButtonPane extends JPanel {
    public ButtonPane() throws IOException {

        ModernButton centralHall = new ModernButton("中央大厅",new ImageIcon("/image/centralHall.png"));
        ModernButton game = new ModernButton("对战",new ImageIcon("/image/boxingRight.png"));
        ModernButton battleHistory = new ModernButton("历史战绩",new ImageIcon("/image/battleHistory.png"));
        ModernButton settings = new ModernButton("设置",new ImageIcon("/image/setting.png"));

        setLayout(new MigLayout("insets 5 10 5 10","[150]","[60]10[60]10[60]10[60]"));

        add(centralHall, "cell 0 0, grow, aligny center");
        add(game, "cell 0 1, grow, aligny center");
        add(battleHistory, "cell 0 2, grow, aligny center");
        add(settings, "cell 0 3, grow, aligny center");

        //设定其中一个按钮被点击后，其他按钮都取消点击
        centralHall.setSelected(true);
        ArrayList<ModernButton> btnList = new ArrayList<>(Arrays.asList(centralHall, game, battleHistory, settings));
        for (ModernButton btn : btnList) {
            btn.addActionListener(e -> {
                for(ModernButton other : btnList){
                    other.setSelected(false);
                }
                btn.setSelected(true);
            });
        }
    }
}