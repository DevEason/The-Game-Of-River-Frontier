package View.MainPane.BattleHistory;

import net.miginfocom.layout.Grid;
import net.miginfocom.swing.MigLayout;

import javax.swing.*;
import java.awt.*;
import java.sql.Struct;

public class BattleHistory extends JPanel {
    JPanel gridPanel;

    public BattleHistory(){
        init();
    }

    public void init(){
        JLabel title = new JLabel("历史战绩");
        setLayout(new MigLayout("debug","[grow]","[50]10[grow]"));
        ScrollPane scrollPane = new ScrollPane();

        gridPanel = new JPanel(new GridLayout());

        add(title,"cell 0 0, center, growy");
        add(gridPanel, "cell 0 1, grow");

        setBackground(new Color(99, 143, 241));
    }

    public void addBattle(Struct newBattle) throws Exception{
        JLabel battleName = new JLabel(newBattle.getSQLTypeName());
        gridPanel.add(battleName);
    }
}
