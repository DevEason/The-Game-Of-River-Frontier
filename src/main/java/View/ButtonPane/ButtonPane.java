package View.ButtonPane;

import View.MainPane.MainPane;
import View.UILibrary.ModernButton;
import net.miginfocom.swing.MigLayout;

import javax.swing.*;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;

public class ButtonPane extends JPanel {
    private static final ModernButton centralHall = new ModernButton("中央大厅","/image/centralHall.png");;
    private static final ModernButton game = new ModernButton("对战","/image/boxingRight.png");
    private static final ModernButton battleHistory = new ModernButton("历史战绩","/image/battleHistory.png");
    private static final ModernButton settings = new ModernButton("设置","/image/setting.png");

    public ButtonPane() throws IOException {
        setLayout(new MigLayout("debug, insets 10 10 10 10","[50]","[10%::25%][10%::25%][10%::25%][10%::25%]"));

        add(centralHall, "cell 0 0, left");
        add(game, "cell 0 1, left");
        add(battleHistory, "cell 0 2, left");
        add(settings, "cell 0 3, left");

        //设定其中一个按钮被点击后，其他按钮都取消点击
        ArrayList<ModernButton> btnList = new ArrayList<>(Arrays.asList(centralHall, game, battleHistory, settings));
        for (ModernButton btn : btnList) {
            btn.addActionListener(e -> {
                for(ModernButton other : btnList) other.setSelected(false);
                btn.setSelected(true);
                MainPane.setTopCard(btn.getText());
            });
        }

    }

    public static ModernButton nameToButton(String name){
        return switch (name) {
            case "中央大厅" -> centralHall;
            case "对战" -> game;
            case "历史战绩" -> battleHistory;
            case "设置" -> settings;
            default -> {
                System.out.println("Error: Failure in nameToButton.");
                yield null;
            }
        };
    }
}