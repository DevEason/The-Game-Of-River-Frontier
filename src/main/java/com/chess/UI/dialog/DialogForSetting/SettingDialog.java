package com.chess.UI.dialog.DialogForSetting;

import com.chess.Game.Data;
import com.chess.UI.component.JField.BetterTextField;
import com.chess.UI.component.otherComponents.BetterComboBox;
import com.chess.UI.component.otherComponents.BetterSlider;
import com.chess.UI.component.otherComponents.universalContentPane;
import com.chess.UI.dialog.AbstractDialog;
import com.chess.UI.service.AbstractService;
import com.chess.UI.service.GameService;
import com.chess.UI.window.AbstractWindow;
import net.miginfocom.swing.MigLayout;

import javax.swing.*;
import java.awt.*;

public class SettingDialog extends AbstractDialog<GameService> {
    private AbstractWindow<?> parent;
    public SettingDialog(AbstractWindow<?> parent) {
        super(parent, "设置", new Dimension(500,600),GameService.class);
        this.parent = parent;
        setCloseAction(_ -> {
            closeDialog();
            Data.data.accountInfo.defaultAIDepth = ((BetterSlider)getComponent("settingDialog.BetterSlider.defaultAIDepth")).getValue();
            Data.data.accountInfo.defaultVolume = ((BetterSlider)getComponent("settingDialog.BetterSlider.defaultVolume")).getValue();
            if(!GameService.isVisitor) Data.data.accountInfo.lan.opponentIP = ((BetterTextField)getComponent("settingDialog.BetterTextField.enterOpponentIP")).getText();
        });
        initDialogContent();
    }

    /**
     * 设置的内容：默认AI深度，默认音量，默认的对手IP地址(便于快速加入房间)，设置皮肤(经典模式，图片模式)
     */
    private void initDialogContent() {
        setContentPane(new universalContentPane(Data.AccountInfo.Skin.Wooden_Background,
                "设置","黑体",40,80,500,600,40,1, universalContentPane.BgPhoto.TaiJi));
        if(GameService.isVisitor) setLayout(new MigLayout("insets 0",
                    "10%[10%][15%]5%[5%]10%[10%][15%]5%[5%]10%", "20%[10%]5%[35%]10%[5%]15%"));
        else setLayout(new MigLayout("insets 0",
                    "10%[10%][15%][10%]10%[10%][15%][10%]10%", "15%[10%]5%[35%]5%[5%]5%[10%]10%"));
        addComponent(this, "settingDialog.JLabel.defaultAIDepth",
                new JLabel("默认AI搜索深度", SwingConstants.CENTER), "cell 0 0, span 3 1, grow",
                label -> {
                    label.setFont(new Font("黑体", Font.BOLD, 18));
                    label.setForeground(Color.BLACK);
                });
        addComponent(this, "settingDialog.JLabel.defaultVolume",
                new JLabel("默认音量", SwingConstants.CENTER), "cell 3 0, span 3 1, grow",
                label -> {
                    label.setFont(new Font("黑体", Font.BOLD, 18));
                    label.setForeground(Color.BLACK);
                });
        addComponent(this, "settingDialog.BetterSlider.defaultAIDepth",
                new BetterSlider(1, 8, Data.data.accountInfo.defaultAIDepth), "cell 1 1, grow");
        addComponent(this, "settingDialog.BetterSlider.defaultVolume",
                new BetterSlider(0, 100, Data.data.accountInfo.defaultVolume), "cell 4 1, grow");
        addComponent(this, "settingDialog.JLabel.skin",
                new JLabel("设置皮肤", SwingConstants.CENTER), "cell 0 2, span 3 1, grow",
                label -> {
                    label.setFont(new Font("黑体", Font.BOLD, 18));
                    label.setForeground(Color.BLACK);
                });
        addComponent(this, "settingDialog.BetterComboBox.setSkin",
                new BetterComboBox<>(new String[]{"经典", "图片"}) {{
                    setSelectedIndex(Data.data.accountInfo.skin == Data.AccountInfo.Skin.Classic ? 0 : 1);
                }}, "cell 3 2, span 3 1, grow", combo -> {
                    combo.addActionListener(_ -> {
                        int index = combo.getSelectedIndex();
                        if (index == 0) {
                            Data.data.accountInfo.skin = Data.AccountInfo.Skin.Classic;
                        } else {
                            Data.data.accountInfo.skin = Data.AccountInfo.Skin.Photo;
                        }
                        getContentPane().repaint();
                        parent.repaint();
                    });
                });
        if(!GameService.isVisitor){
            addComponent(this, "settingDialog.JLabel.defaultOpponentIP",
                    new JLabel("默认对手IP", SwingConstants.CENTER), "cell 0 3, span 2 1, grow", label -> {
                        label.setFont(new Font("黑体", Font.BOLD, 18));
                        label.setForeground(Color.BLACK);
                    });
            addComponent(this, "settingDialog.BetterTextField.enterOpponentIP",
                    new BetterTextField(true), "cell 2 3, span 5 1, grow",
                    betterTextField -> betterTextField.setText(Data.data.accountInfo.lan.opponentIP));
        }
    }


}
