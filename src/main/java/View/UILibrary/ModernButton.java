package View.UILibrary;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.awt.geom.RoundRectangle2D;
import java.awt.geom.Ellipse2D;

public class ModernButton extends JButton {
    // 状态颜色
    private final Color NORMAL_BG = new Color(243, 247, 252);
    private final Color HOVER_BG = new Color(181, 200, 246);
    private final Color PRESSED_BG = new Color(103, 141, 246);
    private final Color SELECTED_BG = new Color(66, 133, 244);
    private final Color RIPPLE_COLOR = new Color(255, 255, 255, 100);
    private final Color SHADOW_COLOR = new Color(0, 0, 0, 50);

    // 状态管理
    private boolean isHovered = false;
    private boolean isPressed = false;
    private boolean isSelected = false;
    private float hoverAlpha = 0.0f;
    private float selectionAlpha = 0.0f; // 用于选中/取消选中时的颜色过渡
    private Timer hoverTimer;
    private Timer selectionTimer;

    // 波纹效果
    private boolean rippleActive = false;
    private float rippleRadius = 0;
    private Point ripplePoint = new Point(0, 0);
    private Timer rippleTimer;

    // 动态字体
    private Font baseFont = new Font("Microsoft YaHei", Font.PLAIN, 16);

    // 阴影效果
    private final int SHADOW_SIZE = 4;
    private final int SHADOW_OFFSET = 2;

    public ModernButton(String text, String emojiLocation) {
        super(text);

        ImageIcon imageIcon = new ImageIcon(getClass().getResource(emojiLocation));
        Image scaledImage = imageIcon.getImage().getScaledInstance(50,50, Image.SCALE_SMOOTH);
        setIcon(new ImageIcon(scaledImage));

        initButton();
    }

    private void initButton() {
        setContentAreaFilled(false);
        setFocusPainted(false);
        setBorderPainted(false);
        setOpaque(false);
        setVerticalTextPosition(SwingConstants.BOTTOM);
        setHorizontalTextPosition(SwingConstants.CENTER);
        setMargin(new Insets(12, 8, 12, 8));
        setFont(baseFont);

        // 鼠标事件监听
        addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                isHovered = true;
                startHoverAnimation(true);
            }

            @Override
            public void mouseExited(MouseEvent e) {
                isHovered = false;
                startHoverAnimation(false);
            }

            @Override
            public void mousePressed(MouseEvent e) {
                // 初始化波纹
                ripplePoint = e.getPoint();
                rippleRadius = 0;
                rippleActive = true;
                rippleTimer.start();
                isPressed = true;
                repaint();
            }

            @Override
            public void mouseReleased(MouseEvent e) {
                isPressed = false;
                repaint();
            }
        });

        // 初始化悬停动画计时器
        hoverTimer = new Timer(16, e -> {
            hoverAlpha += isHovered ? 0.1f : -0.1f;
            hoverAlpha = Math.min(Math.max(hoverAlpha, 0.0f), 1.0f);
            repaint();
            if (hoverAlpha == 0.0f || hoverAlpha == 1.0f) hoverTimer.stop();
        });

        // 初始化波纹动画计时器
        rippleTimer = new Timer(16, e -> {
            rippleRadius += 3.5f;
            if (rippleRadius > getWidth() * 1.5f) {
                rippleActive = false;
                rippleTimer.stop();
            }
            repaint();
        });
        rippleTimer.setInitialDelay(0);

        // 初始化选中状态动画计时器
        selectionTimer = new Timer(15, e -> {
            // 根据 isSelected 状态增加或减少 alpha 值
            selectionAlpha += isSelected ? 0.07f : -0.07f;
            selectionAlpha = Math.min(1.0f, Math.max(0.0f, selectionAlpha));
            repaint();
            // 当动画完成时停止计时器
            if (selectionAlpha == 1.0f || selectionAlpha == 0.0f) {
                ((javax.swing.Timer) e.getSource()).stop();
            }
        });
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2d = (Graphics2D) g.create();
        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2d.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

        int width = getWidth();
        int height = getHeight();
        int arc = 12;

        // 1. 绘制阴影 (仅在未选中时)
        if (!isSelected) {
            g2d.setColor(SHADOW_COLOR);
            g2d.fill(new RoundRectangle2D.Float(SHADOW_OFFSET, SHADOW_OFFSET, width - SHADOW_OFFSET * 2, height - SHADOW_OFFSET * 2, arc, arc));
        }

        // 创建剪裁区域
        Shape clip = new RoundRectangle2D.Float(0, 0, width, height, arc, arc);
        g2d.setClip(clip);

        // 2. 绘制背景
        Color bgColor = interpolateColor(NORMAL_BG, HOVER_BG, SELECTED_BG, hoverAlpha, selectionAlpha);
        if (isPressed) {
            // 按下时，立即混合按下颜色
            int R = (bgColor.getRed() + PRESSED_BG.getRed()) / 2;
            int G = (bgColor.getGreen() + PRESSED_BG.getGreen()) / 2;
            int B = (bgColor.getBlue() + PRESSED_BG.getBlue()) / 2;
            bgColor = new Color(R, G, B);
        }
        g2d.setColor(bgColor);
        g2d.fillRect(0, 0, width, height);

        // 新增：3. 绘制玻璃边框
        // 创建一个比背景色更亮、半透明的颜色作为边框色
        Color borderColor = new Color(
                Math.min(255, bgColor.getRed() + 35),
                Math.min(255, bgColor.getGreen() + 35),
                Math.min(255, bgColor.getBlue() + 35),
                200 // 设置透明度以使其看起来更柔和
        );
        g2d.setColor(borderColor);
        g2d.setStroke(new BasicStroke(2.5f)); // 设置边框粗细
        // 在按钮内部绘制边框，稍微内缩一点以获得更好的视觉效果
        g2d.draw(new RoundRectangle2D.Float(1, 1, width - 2, height - 2, arc, arc));


        // 4. 绘制波纹效果
        if (rippleActive) {
            g2d.setComposite(AlphaComposite.SrcOver.derive(0.5f));
            g2d.setColor(RIPPLE_COLOR);
            g2d.fill(new Ellipse2D.Float(ripplePoint.x - rippleRadius, ripplePoint.y - rippleRadius, rippleRadius * 2, rippleRadius * 2));
        }

        g2d.dispose();

        // 5. 动态设置前景颜色
        if (isSelected) {
            setForeground(Color.WHITE);
        } else {
            setForeground(new Color(50, 50, 50));
        }

        // 6. 最后调用父类方法绘制图标和文字
        super.paintComponent(g);
    }

    // 外部调用：设置选中状态
    public void setSelected(boolean selected) {
        if (this.isSelected == selected) return; // 如果状态没有变化，则不执行操作
        this.isSelected = selected;
        selectionTimer.start(); // 启动选中动画
    }

    // 启动悬停动画
    private void startHoverAnimation(boolean hoverIn) {
        if (hoverIn && hoverAlpha < 1.0f) hoverTimer.start();
        if (!hoverIn && hoverAlpha > 0.0f) hoverTimer.start();
    }

    @Override
    public Dimension getPreferredSize() {
        // 确保按钮有最小尺寸
        Dimension size = super.getPreferredSize();
        return new Dimension(Math.max(size.width, 80), Math.max(size.height, 40));
    }

    private Color interpolateColor(Color normal, Color hover, Color selected, float hoverAlpha, float selectionAlpha) {
        // 首先混合普通色和悬停色
        float r1 = normal.getRed() + (hover.getRed() - normal.getRed()) * hoverAlpha;
        float g1 = normal.getGreen() + (hover.getGreen() - normal.getGreen()) * hoverAlpha;
        float b1 = normal.getBlue() + (hover.getBlue() - normal.getBlue()) * hoverAlpha;

        // 然后在上述结果的基础上，混合选中色
        float r2 = r1 + (selected.getRed() - r1) * selectionAlpha;
        float g2 = g1 + (selected.getGreen() - g1) * selectionAlpha;
        float b2 = b1 + (selected.getBlue() - b1) * selectionAlpha;

        return new Color(
                Math.min(255, Math.max(0, (int) r2)),
                Math.min(255, Math.max(0, (int) g2)),
                Math.min(255, Math.max(0, (int) b2))
        );
    }
}