package edu.sustech.xiangqi;

import edu.sustech.xiangqi.model.ChessBoardModel;
import edu.sustech.xiangqi.ui.ChessBoardPanel;
import net.miginfocom.swing.MigLayout;

import javax.swing.*;
import java.io.File;
import java.io.IOException;
import java.util.Scanner;

public class XiangqiApplication {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            JFrame frame = new JFrame("中国象棋");
            frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

            frame.setSize(800,700);

            ChessBoardModel model = new ChessBoardModel();
            ChessBoardPanel boardPanel = new ChessBoardPanel(model);


            JButton button = new JButton("登录");

            frame.add(button);
            frame.add(boardPanel);
            button.setBounds(650,100,100,50);
            button.addActionListener(e -> {
                JDialog dialog = new JDialog(frame,"登录");
                MigLayout migLayout = new MigLayout("","[25%]5%[70%]","[25%]10%[25%]10%[40%]");
                dialog.setLayout(migLayout);
                dialog.setBounds(600 , 400,300,200);

                JLabel label = new JLabel("请输入账号");
                JTextField textField = new JTextField(30);

                JLabel label2 = new JLabel("请输入密码");
                JPasswordField passwordField = new JPasswordField(30);

                JButton button2 = new JButton("登录");

                dialog.add(label,"cell 0 0, right");
                dialog.add(textField,"cell 1 0, growx");
                dialog.add(label2,"cell 0 1, right");
                dialog.add(passwordField,"cell 1 1, growx");
                dialog.add(button2,"cell 0 2, span 2, center");

                dialog.setVisible(true);

                button2.addActionListener(event ->{
                    String inputAccount = textField.getText();
                    String inputPassword = new String(passwordField.getPassword());
                    System.out.println(inputAccount);
                    System.out.println(inputPassword);
                    File file = new File("src\\main\\resources\\account\\administrator.txt");
                    try{
                        Scanner scn = new Scanner(file);
                        String account = scn.next();
                        String password = scn.next();
                        JDialog dialog2 = new JDialog(dialog,"提示");
                        dialog2.setBounds(650,450,200,100);
                        JLabel label3 = new JLabel();
                        if(account.equals(inputAccount) && password.equals(inputPassword)){
                            label3.setText("登录成功");
                        }
                        else{
                            label3.setText("登录失败");
                        }
                        dialog2.add(label3);
                        dialog2.setVisible(true);
                    }catch(IOException E){
                        System.out.println("error");
                    }

                });

            });

            frame.setLocationRelativeTo(null);
            frame.setVisible(true);
        });
    }
}
