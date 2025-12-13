package com.chess.UI.dialog.DialogForSetting;

import com.chess.Game.Data;
import com.chess.UI.component.JField.BetterTextField;
import com.chess.UI.component.button.CheckButton;
import com.chess.UI.component.otherComponents.BetterComboBox;
import com.chess.UI.component.otherComponents.BetterSlider;
import com.chess.UI.component.otherComponents.universalContentPane;
import com.chess.UI.dialog.AbstractDialog;
import com.chess.UI.service.GameService;
import com.chess.UI.window.AbstractWindow;
import com.chess.UI.window.EntryWindow;
import com.chess.UI.window.EntryWindowForVisitor;
import net.miginfocom.swing.MigLayout;

import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

public class SettingDialog extends AbstractDialog<GameService> {
    private final AbstractWindow<?> parent;
    public SettingDialog(AbstractWindow<?> parent) {
        super(parent, "设置", new Dimension(500,600),GameService.class);
        this.parent = parent;
        setCloseAction(_ -> {
            closeDialog();
            Data.data.accountInfo.defaultAIDepth = ((BetterSlider)getComponent("settingDialog.BetterSlider.defaultAIDepth")).getValue();
            Data.data.accountInfo.buttonAlpha = ((BetterSlider)getComponent("settingDialog.BetterSlider.buttonAlpha")).getValue();
            if(!GameService.isVisitor) Data.data.accountInfo.lan.opponentIP = ((BetterTextField)getComponent("settingDialog.BetterTextField.enterOpponentIP")).getText();
        });
        initDialogContent();
    }

    /**
     * 设置的内容：默认AI深度，按钮透明度，默认的对手IP地址(便于快速加入房间)，设置皮肤(经典模式，图片模式)
     */
    private void initDialogContent() {
        setContentPane(new universalContentPane(Data.AccountInfo.Skin.Wooden_Background,
                "设置","黑体",40,60,500,600,40,1,
                universalContentPane.BgPhoto.HongRi, -250, 0));
        if(GameService.isVisitor) setLayout(new MigLayout("insets 0",
                    "[10%][15%][10%][9%][15%][6%][10%][15%][10%]", "20%[5%]3%[35%]17%[5%]15%"));
        else setLayout(new MigLayout("insets 0",
                    "[10%][15%][10%][9%][15%][6%][10%][15%][10%]", "15%[8%]2%[35%]5%[5%]5%[10%]5%[2%]6%"));
        addComponent(this, "settingDialog.JLabel.defaultAIDepth",
                new JLabel("默认AI搜索深度", SwingConstants.CENTER), "cell 0 0, span 3 1, grow",
                label -> {
                    label.setFont(new Font("黑体", Font.BOLD, 20));
                    label.setForeground(Color.BLACK);
                });
        addComponent(this, "settingDialog.JLabel.buttonAlpha",
                new JLabel("  按钮透明度", SwingConstants.CENTER), "cell 3 0, span 3 1, grow",
                label -> {
                    label.setFont(new Font("黑体", Font.BOLD, 20));
                    label.setForeground(Color.BLACK);
                });
        addComponent(this, "settingDialog.JLabel.sliderAlpha",
                new JLabel("滑动条透明度", SwingConstants.CENTER), "cell 6 0, span 3 1, grow",
                label -> {
                    label.setFont(new Font("黑体", Font.BOLD, 20));
                    label.setForeground(Color.BLACK);
                });
        addComponent(this, "settingDialog.BetterSlider.defaultAIDepth",
                new BetterSlider(1, 8, Data.data.accountInfo.defaultAIDepth), "cell 1 1, grow",
                betterSlider -> betterSlider.addMouseListener(new MouseAdapter() {
                    @Override
                    public void mouseReleased(MouseEvent e) {
                        Data.data.accountInfo.defaultAIDepth = betterSlider.getValue();
                    }
                }));
        addComponent(this, "settingDialog.BetterSlider.buttonAlpha",
                new BetterSlider(0, 255, Data.data.accountInfo.buttonAlpha), "cell 4 1, grow",
                betterSlider -> betterSlider.addChangeListener(_ -> {
                    Data.data.accountInfo.buttonAlpha = betterSlider.getValue();
                    if(GameService.isVisitor) EntryWindowForVisitor.getEntryWindowForVisitor().updateButton();
                    else {
                        EntryWindow.getEntryWindow().updateButton();
                        getComponent("settingDialog.CheckButton.saveUnstartedGame").repaint();
                    }
                }));
        addComponent(this, "settingDialog.BetterSlider.sliderAlpha",
                new BetterSlider(0, 255, Data.data.accountInfo.sliderAlpha), "cell 7 1, grow",
                betterSlider -> betterSlider.addChangeListener(_ -> {
                    Data.data.accountInfo.sliderAlpha = betterSlider.getValue();
                    getComponent("settingDialog.BetterSlider.defaultAIDepth").repaint();
                    getComponent("settingDialog.BetterSlider.buttonAlpha").repaint();
                }));
        addComponent(this, "settingDialog.JLabel.skin",
                new JLabel("设置皮肤", SwingConstants.CENTER), "cell 2 2, span 2 1, grow",
                label -> {
                    label.setFont(new Font("黑体", Font.BOLD, 20));
                    label.setForeground(Color.BLACK);
                });
        addComponent(this, "settingDialog.BetterComboBox.setSkin",
                new BetterComboBox<>(new String[]{"经典", "图片"}) {{
                    setSelectedIndex(Data.data.accountInfo.skin == Data.AccountInfo.Skin.Classic ? 0 : 1);
                }}, "cell 5 2, span 3 1, grow", combo -> combo.addActionListener(_ -> {
                    if (combo.getSelectedIndex() == 0) Data.data.accountInfo.skin = Data.AccountInfo.Skin.Classic;
                    else Data.data.accountInfo.skin = Data.AccountInfo.Skin.Photo;
                    getContentPane().repaint();
                    parent.repaint();
                }));
        if(!GameService.isVisitor){
            addComponent(this, "settingDialog.JLabel.defaultOpponentIP",
                    new JLabel("默认对手IP", SwingConstants.CENTER), "cell 1 3, span 2 1, grow", label -> {
                        label.setFont(new Font("黑体", Font.BOLD, 20));
                        label.setForeground(Color.BLACK);
                    });
            addComponent(this, "settingDialog.BetterTextField.enterOpponentIP",
                    new BetterTextField(true), "cell 3 3, span 5 1, grow",
                    betterTextField -> betterTextField.setText(Data.data.accountInfo.lan.opponentIP));

            addComponent(this, "settingDialog.JLabel.saveUnstartedGame",
                    new JLabel("<html>保存新建且未开始的棋局<br>[仅作用于自娱自乐和AI陪练]</html>", SwingConstants.CENTER),
                    "cell 0 4, span 6 1, grow", label -> {
                        label.setFont(new Font("黑体", Font.BOLD, 20));
                        label.setForeground(Color.BLACK);
                    });
            addComponent(this, "settingDialog.CheckButton.saveUnstartedGame",
                    new CheckButton(), "cell 6 4, span 2 1",
                    checkButton -> {
                            checkButton.setPreferredSize(new Dimension(80, 50));
                            checkButton.setSelected(Data.data.accountInfo.saveUnstartedGame);
                            checkButton.addMouseListener(new MouseAdapter() {
                            @Override
                            public void mouseClicked(MouseEvent e) {
                                checkButton.actionPerformer();
                                Data.data.accountInfo.saveUnstartedGame = checkButton.isSelected();
                            }
                        });
                    });
        }
    }
}
