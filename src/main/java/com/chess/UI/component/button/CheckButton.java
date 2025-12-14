package com.chess.UI.component.button;

import javax.swing.*;
import java.awt.*;
import java.awt.geom.RoundRectangle2D;

public class CheckButton extends JComponent {
    Graphics2D g2d;
    int outerMargin = 2;
    int innerMargin = 4;
    int r, a;
    int circleX;
    private boolean isSelected;

    public CheckButton(){
        SwingUtilities.invokeLater(() -> {
            r = getHeight() / 2 - outerMargin;
            a = getWidth() - 2 * r - 2 * outerMargin;
        });
    }

    public void actionPerformer(){
        isSelected = !isSelected;
        changeWithAnimation();
    }

    public void setSelected(boolean isSelected){
        this.isSelected = isSelected;
        SwingUtilities.invokeLater(() -> {
            circleX = isSelected ? a : 0;
            repaint();
        });
    }

    public boolean isSelected() {
        return isSelected;
    }

    private void changeWithAnimation(){
        new Thread(() -> {
            for(double i = 0; i <= 1; i += 0.02){
                circleX = isSelected ? (int)(i * a) : (int)((1 - i) * a);
                repaint();
                try{Thread.sleep(1);}catch(InterruptedException _){}
            }
        }).start();
    }

    @Override
    protected void paintComponent(Graphics g){
        //改用更为强大的Graphics2D来绘制
        g2d = (Graphics2D) g.create();
        //抗锯齿
        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2d.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        //正式开始绘制按钮
        //背景色
        if(isSelected) g2d.setColor(new Color(98, 139, 255));
        else g2d.setColor(new Color(151, 151, 151));
        //胶囊
        RoundRectangle2D.Double capsule = new RoundRectangle2D.Double(
                outerMargin, outerMargin, getWidth() - 2 * outerMargin, 2 * r, 2 * r, 2 * r);
        g2d.fill(capsule);
        //圆按钮
        g2d.setColor(new Color(255, 255, 255));
        g2d.fillOval(outerMargin + innerMargin + circleX, outerMargin + innerMargin,
                2 * r - 2 * innerMargin, 2 * r - 2 * innerMargin);
    }
}
