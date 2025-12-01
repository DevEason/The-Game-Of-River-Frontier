package com.chess.UI.component.JField;

import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

public class BetterPasswordField extends JPasswordField{
    private static final Image eyeOpen = Toolkit.getDefaultToolkit().
            getImage(BetterPasswordField.class.getClassLoader().
                    getResource("image/eyeOpen.png")).
            getScaledInstance(30,30,Image.SCALE_SMOOTH);
    private static final Image eyeClose = Toolkit.getDefaultToolkit().
            getImage(BetterPasswordField.class.getClassLoader().
                    getResource("image/eyeClose.png")).
            getScaledInstance(30,30,Image.SCALE_SMOOTH);
    private boolean seeOrigin = false;
    private boolean isHover = false;
    private final boolean isTransParent;
    //private BufferedImage parentSnapshot;
    //private boolean isFirstCast = true;

    public BetterPasswordField(boolean isTransParent) {
        this.isTransParent = isTransParent;
        final Rectangle eyeRect = new Rectangle(240, getHeight() / 2 - 15, 30, 30);
        setOpaque(false);// 去掉默认背景
        setFont(new Font("微软雅黑", Font.PLAIN, 22)); // 设置字体和大小
        setForeground(Color.BLACK);                    // 设置文字颜色
        setBorder(BorderFactory.createEmptyBorder(0, 10, 0, 10)); // 左内边距 8px
        addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
            if (isAtEye(e)) {
                seeOrigin = !seeOrigin;
                repaint();
            }
            }
        });
        addMouseMotionListener(new MouseAdapter() {
            @Override
            public void mouseMoved(MouseEvent e) {
            if(isAtEye(e)){
                isHover = true;
                // 悬停在眼睛区域：显示箭头光标，禁止输入
                setCursor(Cursor.getPredefinedCursor(Cursor.DEFAULT_CURSOR));
                setEditable(false);
                setFocusable(false);
                repaint();
            }else{
                isHover = false;
                // 离开眼睛区域：恢复文本光标和可编辑
                setCursor(Cursor.getPredefinedCursor(Cursor.TEXT_CURSOR));
                setEditable(true);
                setFocusable(true);
                repaint();
            }
            }
        });
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        //抗锯齿，提高平滑度
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                RenderingHints.VALUE_ANTIALIAS_ON);//图形抗锯齿（圆角矩形边缘平滑）
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING,
                RenderingHints.VALUE_TEXT_ANTIALIAS_ON);//文字抗锯齿
        g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION,
                RenderingHints.VALUE_INTERPOLATION_BILINEAR);//图像双线性插值抗锯齿
        //画边框
        g2.setStroke(new BasicStroke(2f));
        if(isTransParent){
            //设置组件为透明背景时，只能投射父容器的相应位置图像，而且只能用截图
            //避免重复创建BufferImage导致栈溢出
//            if(isFirstCast){
//                if (parentSnapshot == null) {
//                    Component p = getParent();
//                    parentSnapshot = new BufferedImage(
//                            p.getWidth(), p.getHeight(), BufferedImage.TYPE_INT_ARGB);
//                    Graphics2D pg = parentSnapshot.createGraphics();
//                    p.paint(pg);
//                }else {
//                    g2.drawImage(parentSnapshot, -getX(), -getY(), null);
//                }
//                isFirstCast = false;
//            }
            setOpaque(false);
            g2.setColor(new Color(97, 58, 35));
            g2.drawRoundRect(2, 2, getWidth()-4, getHeight()-4, 10, 10);
        }else{
            g2.setColor(new Color(159, 180, 252));
            g2.fillRoundRect(0, 0, getWidth(), getHeight(), 10, 10);
            g2.setColor(new Color(83, 118, 254));
            g2.drawRoundRect(1, 1, getWidth() - 2, getHeight() - 2, 10, 10);
        }
        //画是否显示密码的按钮
        if(seeOrigin){
            g2.drawImage(eyeOpen,getWidth()-40,getHeight()/2 - 15,this);
            setEchoChar((char) 0);
        }else{
            g2.drawImage(eyeClose,getWidth()-40,getHeight()/2 - 15,this);
            setEchoChar('*');
        }
        if(isHover){
            g2.setColor(new Color(255, 255, 255, 75));
            g2.fillRoundRect(getWidth()-40, getHeight()/2 - 15, 30, 30, 10, 10);
        }
        super.paintComponent(g2);
        g2.dispose();
    }

    private boolean isAtEye(MouseEvent e){
        Rectangle eyeRect = new Rectangle(getWidth()-40, getHeight() / 2 - 15, 30, 30);
        return eyeRect.contains(e.getX(), e.getY());
    }
}