package com.chess.UI.dialog.DialogForSetting;

import com.chess.Game.Data;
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

public class SettingDialog extends AbstractDialog<AbstractService> {
    private BetterSlider AIDepthSlider;
    private BetterSlider VolumeSlider;
    public SettingDialog(AbstractWindow<?> parent) {
        super(parent, "设置", new Dimension(500,600),AbstractService.class);
        setCloseAction(_ -> {
            closeDialog();
            Data.data.accountInfo.defaultAIDepth = AIDepthSlider.getValue();
            Data.data.accountInfo.defaultVolume = VolumeSlider.getValue();
        });
        initDialogContent();
    }

    /**
     * 设置的内容：默认AI深度，默认音量，默认的对手IP地址(便于快速加入房间)，设置皮肤(经典模式，图片模式)
     */
    private void initDialogContent() {
        setContentPane(new universalContentPane(Data.AccountInfo.Skin.Wooden_Background,
                "设置","黑体",40,50,500,600,40,1));
        if(GameService.isVisitor) {
            setLayout(new MigLayout("insets 0",
                    "20%[20%]10%[30%]20%", "20%[10%]5%[25%]10%[15%]15%"));
            addComponent(this, "settingDialogForVisitor.JLabel.defaultAIDepth",
                    new JLabel("默认AI搜索深度", SwingConstants.CENTER), "cell 0 0",
                    label -> {
                        label.setFont(new Font("黑体", Font.BOLD, 18));
                        label.setForeground(Color.BLACK);
                    });
            addComponent(this, "settingDialogForVisitor.JLabel.defaultVolume",
                    new JLabel("默认音量", SwingConstants.CENTER), "cell 1 0",
                    label -> {
                        label.setFont(new Font("黑体", Font.BOLD, 18));
                        label.setForeground(Color.BLACK);
                    });
            addComponent(this, "settingDialogForVisitor.BetterSlider.defaultAIDepth",
                    new BetterSlider(1, 8, Data.data.accountInfo.defaultAIDepth), "cell 0 1, grow",
                    betterSlider -> AIDepthSlider = betterSlider);
            addComponent(this, "settingDialogForVisitor.BetterSlider.defaultVolume",
                    new BetterSlider(0, 100, Data.data.accountInfo.defaultVolume), "cell 1 1, grow",
                    betterSlider -> VolumeSlider = betterSlider);
            addComponent(this, "settingDialogForVisitor.JLabel.skin",
                    new JLabel("设置皮肤", SwingConstants.RIGHT), "cell 0 2",
                    label -> {
                        label.setFont(new Font("黑体", Font.BOLD, 18));
                        label.setForeground(Color.BLACK);
                    });
//            addComponent(this, "settingDialogForVisitor.MenuBar.setSkin",
//                    new JMenu(), "cell 1 2", JMenu -> {
//                        JCheckBoxMenuItem classic = new JCheckBoxMenuItem("经典");
//                        JCheckBoxMenuItem photo = new JCheckBoxMenuItem("图片");
//                        classic.addActionListener(_ -> Data.data.accountInfo.skin = Data.AccountInfo.Skin.Classic);
//                        photo.addActionListener(_ -> Data.data.accountInfo.skin = Data.AccountInfo.Skin.Photo);
//                        JMenu.add(classic); JMenu.add(photo);
//                    });
            addComponent(this, "settingDialogForVisitor.BetterComboBox.setSkin",
                    new BetterComboBox<>(new String[]{"经典", "图片"}) {{
                        setSelectedIndex(Data.data.accountInfo.skin == Data.AccountInfo.Skin.Classic ? 0 : 1);
                    }}, "cell 1 2, growx", combo -> {
                        combo.addActionListener(_ -> {
                            int index = combo.getSelectedIndex();
                            if (index == 0) {
                                Data.data.accountInfo.skin = Data.AccountInfo.Skin.Classic;
                            } else {
                                Data.data.accountInfo.skin = Data.AccountInfo.Skin.Photo;
                            }
                        });
                    });
        }
        else setLayout(new MigLayout("insets 0", "5%[10%]5%[20%]20%[20%]5%[10%]5%", "15%[10%]5%[25%]5%[15%]5%[15%]5%"));

    }
}
