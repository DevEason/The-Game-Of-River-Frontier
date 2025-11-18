import View.ButtonPane.ButtonPane;
import View.GlobalFrame;
import View.MainPane.MainPane;

import javax.swing.*;
import java.io.IOException;

public class Initialize {
    public static void init(){
        launchGlobalFrame();
        setDefaultCard("中央大厅");
    }

    private static void launchGlobalFrame(){
        SwingUtilities.invokeLater(()->{
            try {
                new GlobalFrame();
            } catch (IOException e) {
                System.out.println("ERROR: Fail to set up GlobalFrame.");;
            }
        });
    }

    private static void setDefaultCard(String buttonName){
        SwingUtilities.invokeLater(() ->{
            ButtonPane.nameToButton(buttonName).setSelected(true);
            MainPane.setTopCard(buttonName);
        });
    }

    private static void loadBattleHistory(){

    }
}

