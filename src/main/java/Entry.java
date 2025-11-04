import View.GlobalFrame;

import javax.swing.*;
import java.io.IOException;

public class Entry {
    public static void main(String[] args) {
        //初始化
        Initialize.init();
        //创建窗口
        SwingUtilities.invokeLater(()->{
            try {
                new GlobalFrame();
            } catch (IOException e) {
                System.out.println("ERROR: Fail to set up GlobalFrame.");;
            }
        });

    }
}
