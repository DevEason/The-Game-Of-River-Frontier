import View.GlobalFrame;

import javax.swing.*;

public class Entry {
    public static void main(String[] args) {
        //初始化
        Initialize.init();
        //创建窗口
        SwingUtilities.invokeLater(GlobalFrame::new);

    }
}
