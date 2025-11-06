package View.MainPane.CentralHall;

import javax.swing.*;
import java.awt.*;

public class CentralHall extends JPanel {

    public CentralHall(){
        init();
    }

    public void init(){
        setBackground(new Color(144, 142, 73));
        add(new JLabel("中央大厅"));
    }
}
