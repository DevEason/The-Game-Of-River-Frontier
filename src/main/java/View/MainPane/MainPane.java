package View.MainPane;

import View.MainPane.BattleHistory.BattleHistory;
import View.MainPane.CentralHall.CentralHall;
import View.MainPane.Game.GameChoose;
import View.MainPane.Setting.Setting;

import javax.swing.*;
import java.awt.*;

public class MainPane extends JPanel{

    CentralHall centralHall = new CentralHall();
    GameChoose gameChoose = new GameChoose();
    BattleHistory battleHistory = new BattleHistory();
    Setting setting = new Setting();

    static CardLayout cardLayout = new CardLayout();
    static JPanel cardPanel = new JPanel(cardLayout);

    public MainPane(){
        setLayout(new BorderLayout());
        add(new JLabel("mainPane"));
        add(cardPanel);

        cardPanel.add(centralHall,"中央大厅");
        cardPanel.add(gameChoose,"对战");
        cardPanel.add(battleHistory,"历史战绩");
        cardPanel.add(setting,"设置");
    }

    public static void setTopCard(String buttonName){
        cardLayout.show(cardPanel, buttonName);
    }

}
