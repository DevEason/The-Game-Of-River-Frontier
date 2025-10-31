import View.GlobalFrame;
import com.formdev.flatlaf.FlatIntelliJLaf;

import javax.swing.*;
import java.awt.*;

public class Initialize {
    public static void init(){
        try{
            UIManager.setLookAndFeel(new FlatIntelliJLaf());
        }catch(Exception e){
            System.out.println("初始化FlatIntelliJLaf风格主题失败");
        }

        JFrame frame = new JFrame("主题风格窗口");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setSize(600, 400);
        frame.setLayout(new BorderLayout());

        // 添加组件
        JLabel label = new JLabel("欢迎使用新主题风格！", SwingConstants.CENTER);
        label.setFont(new Font("Arial", Font.BOLD, 18));
        frame.add(label, BorderLayout.NORTH);

        JButton button = new JButton("点击我");
        frame.add(button, BorderLayout.CENTER);

        JPanel panel = new JPanel();
        panel.add(new JLabel("底部信息："));
        panel.add(new JTextField(15));
        frame.add(panel, BorderLayout.SOUTH);

        // 显示窗口
        frame.setVisible(true);

    }
}
