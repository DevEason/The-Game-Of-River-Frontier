package View.UILibrary;

import net.miginfocom.swing.MigLayout;

import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.event.MouseMotionAdapter;
import java.awt.geom.Ellipse2D;
import java.awt.geom.RoundRectangle2D;
import java.awt.RadialGradientPaint;

/**继承JButton，制作Q弹美观的按钮*/
public class QGlowButton extends JButton {

    // 动画状态变量
    private float hoverGlowAlpha = 0f;          // 悬停光晕透明度
    private float clickScale = 1f;              // 点击缩放比例 (1.0 = 原始)
    private Point hoverPoint = null;            // 鼠标在按钮内的相对位置

    // 动画控制器
    private Timer animationTimer;
    private long clickStartTime = -1;
    private static final int DURATION_CLICK = 300; // Q弹总时长 (ms)

    public QGlowButton(String text) {
        super(text);
        setOpaque(false);
        setContentAreaFilled(false);
        setBorderPainted(false);
        setFocusPainted(false);
        setForeground(Color.WHITE);
        setFont(getFont().deriveFont(Font.BOLD, 14f));
        setHorizontalAlignment(LEFT);

        // 鼠标事件监听
        // 在构造函数中，替换原来的鼠标监听器
        addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                hoverPoint = e.getPoint();
            }
            @Override
            public void mouseExited(MouseEvent e) {
                hoverPoint = null;
            }
            @Override
            public void mousePressed(MouseEvent e) {
                clickStartTime = System.currentTimeMillis();
                hoverPoint = e.getPoint(); // 点击时也更新位置
            }
        });

        // 监听鼠标在按钮内移动
        addMouseMotionListener(new MouseMotionAdapter() {
            @Override
            public void mouseMoved(MouseEvent e) {
                if (hoverPoint != null) { // 只有悬停时才更新
                    hoverPoint = e.getPoint();
                    repaint();
                }
            }
        });

        // 启动全局动画定时器 (~60 FPS)
        animationTimer = new Timer(16, e -> {
            boolean needsRepaint = false;

            // 悬停光晕动画
            if (hoverPoint != null) {
                if (hoverGlowAlpha < 1f) {
                    hoverGlowAlpha = Math.min(1f, hoverGlowAlpha + 0.08f);
                    needsRepaint = true;
                }
            } else {
                if (hoverGlowAlpha > 0f) {
                    hoverGlowAlpha = Math.max(0f, hoverGlowAlpha - 0.05f);
                    needsRepaint = true;
                }
            }

            // 点击Q弹动画
            if (clickStartTime > 0) {
                long elapsed = System.currentTimeMillis() - clickStartTime;
                if (elapsed < DURATION_CLICK) {
                    // 使用弹簧函数模拟Q弹：先压缩，再超调回弹
                    float t = (float) elapsed / DURATION_CLICK;
                    clickScale = computeBounceScale(t);
                    needsRepaint = true;
                } else {
                    clickScale = 1f; // 动画结束
                    clickStartTime = -1;
                    needsRepaint = true;
                }
            }

            if (needsRepaint) repaint();
        });
        animationTimer.start();
    }

    // 在 QGlowButton.java 中
    // 弹簧Q弹函数：模拟压缩 → 回弹 → 超调 → 稳定
    private float computeBounceScale(float t) {
        // 使用一个单一的衰减正弦函数来模拟整个Q弹过程
        // t=0时, scale=1; t>0时, scale会先减小到约0.95, 然后超调到约1.03, 最后稳定在1.0
        double angle = t * Math.PI * 2.5; // 调整周期
        double decay = Math.exp(-t * 3.0); // 调整衰减速度
        return (float) (1.0 - 0.05 * Math.sin(angle) * decay);
    }


    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2d = (Graphics2D) g.create();
        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2d.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);

        int w = getWidth();
        int h = getHeight();

        // 应用Q弹缩放（以中心为锚点）
        if (clickScale != 1f) {
            g2d.translate(w / 2f, h / 2f);
            g2d.scale(clickScale, clickScale);
            g2d.translate(-w / 2f, -h / 2f);
        }

        // 1. 定义按钮形状（用于裁剪）
        float arc = 24f;
        Shape buttonShape = new RoundRectangle2D.Float(0, 0, w, h, arc, arc);

        // 2. 绘制背景
        g2d.setColor(new Color(70, 130, 255));
        g2d.fill(buttonShape);

        // 3. 绘制光晕（裁剪到按钮形状内）
        if (hoverPoint != null && hoverGlowAlpha > 0) {
            // 保存原始 clip
            Shape originalClip = g2d.getClip();

            // 设置裁剪区域为按钮形状
            g2d.setClip(buttonShape);

            float glowRadius = 30f;
            float centerX = hoverPoint.x;
            float centerY = hoverPoint.y;

            RadialGradientPaint rgp = new RadialGradientPaint(
                centerX, centerY,
                glowRadius,
                new float[]{0.0f, 0.8f, 1.0f},
                new Color[]{
                        new Color(200, 230, 255, (int)(hoverGlowAlpha * 180)),
                        new Color(150, 200, 255, (int)(hoverGlowAlpha * 80)),
                        new Color(100, 150, 255, 0)
                }
            );
            g2d.setPaint(rgp);
            g2d.fill(new Ellipse2D.Float(
                centerX - glowRadius,
                centerY - glowRadius,
                glowRadius * 2,
                glowRadius * 2
            ));

            // 恢复原始 clip（否则文字可能被裁）
            g2d.setClip(originalClip);
        }

        g2d.dispose();

        // 绘制文字（不受裁剪影响）
        super.paintComponent(g);
    }

    @Override
    public void removeNotify() {
        super.removeNotify();
        animationTimer.stop(); // 防止内存泄漏
    }

//    static void main() {
//        JFrame frame = new JFrame("QGlowButton");
//        frame.setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);
//        frame.setBounds(600,400,600,400);
//        frame.setLayout(new MigLayout("", "[20%]","[grow]"));
//        frame.add(new QGlowButton("QGlowButton"),"cell 0 0 , aligny center, growx, hmax 200");
//        frame.getContentPane().setBackground(new Color(187, 217, 244));
//        frame.setVisible(true);
//    }
}