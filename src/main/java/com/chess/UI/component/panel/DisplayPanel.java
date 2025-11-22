package com.chess.UI.component.panel;

import com.chess.UI.component.button.BetterButton;
import com.chess.UI.service.GameService;
import net.miginfocom.swing.MigLayout;

import javax.swing.*;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;

public class DisplayPanel extends AbstractPanel<GameService> {
    public DisplayPanel(){
        super(new Dimension(200,200),GameService.class);
        setLayout(new MigLayout("insets 0","10%[20%]10%[20%]10%[20%]10%","40%[20%]10%[20%]10%"));
        initPanelContent();
    }
    public void initPanelContent(){
        addComponent("gameWindow.displayPanel.button.display",
            new BetterButton(null,"/image/display.png","/image/pause.png","点击暂停","点击播放"),
            "cell 1 0, grow", button -> button.addActionListener(_ -> service.displayOrPause()));
        addComponent("gameWindow.displayPanel.button.previous",
            new BetterButton(null,"/image/previous.png","上一步"),
            "cell 0 0, grow", button -> {
                    button.addActionListener(_ -> {
                        service.previous(); notifyStepChange();
                    }); addStepChangeListener(this::repaint);
                });
        addComponent("gameWindow.displayPanel.button.next",
            new BetterButton(null,"/image/next.png","下一步"),
            "cell 2 0, grow", button -> {
            button.addActionListener(_ -> {
                        service.next(); notifyStepChange();
                }); addStepChangeListener(this::repaint);
            });
        addComponent("gameWindow.displayPanel.button.first",
            new BetterButton(null,"/image/first.png","第一步"),
            "cell 0 1, grow", button -> {
                    button.addActionListener(_ -> {
                        service.first(); notifyStepChange();
                    }); addStepChangeListener(this::repaint);
                });
        addComponent("gameWindow.displayPanel.button.last",
            new BetterButton(null,"/image/last.png","最后一步"),
            "cell 2 1, grow", button -> {
                    button.addActionListener(_ -> {
                        service.last(); notifyStepChange();
                    }); addStepChangeListener(this::repaint);
                });
        addComponent("gameWindow.displayPanel.label.currentStep",
            (new JLabel(String.valueOf(GameService.currentStep),SwingConstants.CENTER)), "cell 1 1, grow, center",
                label -> {
            label.setFont(new Font("黑体",Font.BOLD,25));
            addStepChangeListener(() -> {
                label.setText(String.valueOf(GameService.currentStep));
            });
        });
        setOpaque(false);
    }

    @Override
    public void paintComponent(Graphics g){
        super.paintComponent(g);
        Graphics2D g2d = (Graphics2D) g;
        //抗锯齿
        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2d.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        g2d.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
        //画边框
        g2d.setColor(new Color(162, 132, 93));
        g2d.setStroke(new BasicStroke(3));
        g2d.drawRoundRect(10,10,getWidth()-20,getHeight()-20,10,10);
    }

    //DisplayPanel内部组件通信
    interface StepChangeListener {
        void onStepChange();
    }
    private final List<StepChangeListener> listeners = new ArrayList<>();
    private void addStepChangeListener(StepChangeListener listener) {
        listeners.add(listener);
    }
    private void notifyStepChange() {
        for (StepChangeListener listener : listeners) {
            listener.onStepChange();
        }
    }
}
