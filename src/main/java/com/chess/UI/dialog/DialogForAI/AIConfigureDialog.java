package com.chess.UI.dialog.DialogForAI;

import com.chess.Game.Data;
import com.chess.Game.GameRecord.GameMode;
import com.chess.Game.Model.Part;
import com.chess.UI.component.button.BetterButton;
import com.chess.UI.component.otherComponents.BetterSlider;
import com.chess.UI.component.otherComponents.universalContentPane;
import com.chess.UI.dialog.AbstractDialog;
import com.chess.UI.service.GameService;
import com.chess.UI.window.AbstractWindow;
import com.chess.UI.window.GameWindow;
import net.miginfocom.swing.MigLayout;

import javax.swing.*;
import java.awt.*;

public class AIConfigureDialog extends AbstractDialog<GameService> {
    private final AbstractWindow<?> parent;
    private Part myPart;
    private JLabel myPartLabel;
    private JLabel aiPartLabel;
    private JLabel messageLabel;
    private BetterSlider betterSlider;
    public AIConfigureDialog(AbstractWindow<?> parent){
        super(parent, "AI陪练设置", new Dimension(500, 400), GameService.class);
        this.parent = parent;
        setCloseAction(_ -> {
            parent.openWindow();
            this.closeDialog();
        });
        initChoosePartDialog();
    }
    private void initChoosePartDialog(){
        setContentPane(new universalContentPane(Data.AccountInfo.Skin.Wooden_Background,
                "选择势力和AI搜索深度", "黑体", 26, 40, 500, 400, 30, 1,
                universalContentPane.BgPhoto.HeiShan, -70, 0));
        setLayout(new MigLayout("insets 0", "10%[2%]10%[18%]13%[20%]5%[12%]10%", "15%[12%]5%[12%]5%[12%]5%[12%]5%[12%]5%"));
        addComponent(this, "AIConfigureDialog.JLabel.myPart",
                new JLabel("我：", SwingConstants.CENTER), "cell 0 0, span 2 1, grow",
                label -> {
                    label.setFont(new Font("黑体", Font.BOLD, 25));
                    label.setForeground(Color.BLACK);
                    myPartLabel = label;
                });
        addComponent(this, "AIConfigureDialog.JLabel.enemyPart",
                new JLabel("AI：", SwingConstants.CENTER), "cell 2 0, span 2 1, grow",
                label -> {
                    label.setFont(new Font("黑体", Font.BOLD, 25));
                    label.setForeground(Color.BLACK);
                    aiPartLabel = label;
                });
        addComponent(this, "AIConfigureDialog.BetterButton.selectRed",
                new BetterButton("选择红方", Color.RED), "cell 0 1, span 2 1, grow",
                betterButton -> betterButton.addActionListener(_ ->{
                    myPart = Part.Red;
                    myPartLabel.setText("<html>我：<font color='red'>红方</font></html>");
                    aiPartLabel.setText("<html>AI：<font color='black'>黑方</font></html>");
                    if(messageLabel != null) messageLabel.setText("");
                }));
        addComponent(this, "AIConfigureDialog.BetterButton.selectBlack",
                new BetterButton("选择黑方", Color.BLACK), "cell 0 2, span 2 1, grow",
                betterButton -> betterButton.addActionListener(_ ->{
                    myPart = Part.Black;
                    myPartLabel.setText("<html>我：<font color='black'>黑方</font></html>");
                    aiPartLabel.setText("<html>AI：<font color='red'>红方</font></html>");
                    if(messageLabel != null) messageLabel.setText("");
                }));
        addComponent(this, "AIConfigureDialog.BetterButton.randomSelect",
                new BetterButton("随机选择", new Color(50, 73, 55)), "cell 0 3, span 2 1, grow",
                betterButton -> betterButton.addActionListener(_ -> {
                    myPart = Part.values()[(int)(Math.random() * 2)];
                    if(myPart == Part.Red) {
                        myPartLabel.setText("<html>我：<font color='red'>红方</font></html>");
                        aiPartLabel.setText("<html>AI：<font color='black'>黑方</font></html>");
                    }
                    else {
                        myPartLabel.setText("<html>我：<font color='black'>黑方</font></html>");
                        aiPartLabel.setText("<html>AI：<font color='red'>红方</font></html>");
                    }
                    if(messageLabel != null) messageLabel.setText("");
                }));
        addComponent(this, "AIConfigureDialog.BetterSlider.chooseAIDepth",
                new BetterSlider(1, 8, Data.data.accountInfo.defaultAIDepth), "cell 3 1, span 1 3, grow",
                betterSlider -> this.betterSlider = betterSlider);
        addComponent(this, "AIConfigureDialog.JLabel.stateMessage",
                new JLabel("", SwingConstants.CENTER), "cell 0 4, span 3 1, grow",
                label -> {
                    label.setFont(new Font("黑体", Font.BOLD, 20));
                    label.setForeground(Color.BLACK);
                    messageLabel = label;
                });
        addComponent(this, "AIConfigureDialog.JLabel.AIDepth",
                new JLabel("AI搜索深度", SwingConstants.CENTER), "cell 2 1, span 1 3, grow",
                label -> {
                    label.setFont(new Font("黑体", Font.BOLD, 22));
                    label.setForeground(Color.BLACK);
                });
        addComponent(this, "AIConfigureDialog.BetterButton.next",
                new BetterButton(null, "/image/goNext.png", 0, 5), "cell 3 4, grow",
                betterButton -> betterButton.addActionListener(_ -> {
                    if(myPart == null){
                        messageLabel.setText("势力不能为空");
                    }else {
                        messageLabel.setText("");
                        this.closeDialog();
                        parent.hideWindow();
                        GameService.aiDepth = betterSlider.getValue();
                        new GameWindow(GameMode.playWithAI, this, null, myPart).openWindow();
                    }
                }));
    }
}
