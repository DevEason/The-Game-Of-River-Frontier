package View.UILibrary;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.awt.geom.RoundRectangle2D;
import java.awt.geom.Ellipse2D;
import java.awt.image.BufferedImage;
import java.util.ArrayList;
import java.util.Arrays;

public class ModernButton extends JButton {
    // 状态颜色
    private final Color NORMAL_BG = new Color(240, 240, 240);
    private final Color HOVER_BG = new Color(220, 230, 255);
    private final Color PRESSED_BG = new Color(180, 200, 255);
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
    private float minFontSize = 8f;
    private float maxFontSize = 14f;
    private Font baseFont = new Font("Microsoft YaHei", Font.PLAIN, 12);

    // 阴影效果
    private final int SHADOW_SIZE = 4;
    private final int SHADOW_OFFSET = 2;

    public ModernButton(String text, Icon icon) {
        super(text, icon);
        initButton();
    }

    private void initButton() {
        setContentAreaFilled(false);
        setFocusPainted(false);
        setBorderPainted(false);
        setOpaque(false);
        setVerticalAlignment(SwingConstants.TOP);
        setHorizontalAlignment(SwingConstants.CENTER);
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
            rippleRadius += 2.5f;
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
        g2d.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);

        int width = getWidth();
        int height = getHeight();
        int arc = 12; // 圆角半径

        // 1. 绘制阴影
        if (!isSelected) {
            g2d.setColor(SHADOW_COLOR);
            g2d.fill(new RoundRectangle2D.Float(
                    SHADOW_OFFSET, SHADOW_OFFSET,
                    width - SHADOW_OFFSET * 2, height - SHADOW_OFFSET * 2,
                    arc, arc
            ));
        }

        // 创建一个剪裁区域，使后续绘制都在圆角矩形内
        Shape clip = new RoundRectangle2D.Float(0, 0, width, height, arc, arc);
        g2d.setClip(clip);

        // 2. 绘制背景
        // 使用插值函数计算当前应显示的背景颜色
        Color bgColor = interpolateColor(NORMAL_BG, HOVER_BG, SELECTED_BG, hoverAlpha, selectionAlpha);

        // 如果鼠标被按下，则将当前计算出的颜色与按下颜色进行混合
        if (isPressed) {
            // 为了实现按下效果，我们直接将当前颜色向 PRESSED_BG 靠近
            // 这里使用一个固定的比例（例如 50%）来混合，以产生立即的视觉反馈
            int R = (bgColor.getRed() + PRESSED_BG.getRed()) / 2;
            int G = (bgColor.getGreen() + PRESSED_BG.getGreen()) / 2;
            int B = (bgColor.getBlue() + PRESSED_BG.getBlue()) / 2;
            bgColor = new Color(R, G, B);
        }

        g2d.setColor(bgColor);
        g2d.fillRect(0, 0, width, height);


        // 3. 绘制波纹效果
        if (rippleActive) {
            g2d.setComposite(AlphaComposite.SrcOver.derive(0.5f));
            g2d.setColor(RIPPLE_COLOR);
            g2d.fill(new Ellipse2D.Float(
                    ripplePoint.x - rippleRadius,
                    ripplePoint.y - rippleRadius,
                    rippleRadius * 2,
                    rippleRadius * 2
            ));
            g2d.setComposite(AlphaComposite.SrcOver);
        }

        // 绘制完背景效果后，重置剪裁区域，以便绘制文字和图标
        g2d.setClip(null);

        // 4. 动态字体调整
        float fontSize = calculateFontSize(width);
        Font font = baseFont.deriveFont(fontSize);
        g2d.setFont(font);
        FontMetrics fm = g2d.getFontMetrics();

        // 5. 绘制图标
        Icon icon = getIcon();
        if (icon != null) {
            int iconSize = Math.min(24, height / 2); // 限制最大图标尺寸
            Image iconImage = scaleIcon(icon, iconSize, iconSize);

            int iconY = (height - iconSize) / 3;
            g2d.drawImage(iconImage, (width - iconSize) / 2, iconY, iconSize, iconSize, this);
        }

        // 6. 绘制文字
        String text = getText();
        if (text != null && !text.isEmpty()) {
            g2d.setColor(isSelected ? Color.WHITE : new Color(50, 50, 50));
            int textY = (height + fm.getAscent() + fm.getDescent()) / 2 + 5;
            g2d.drawString(text, (width - fm.stringWidth(text)) / 2, textY);
        }

        g2d.dispose();
    }

    // 动态计算字体大小
    private float calculateFontSize(int width) {
        float ratio = width / 100f;
        float size = ratio * 1.2f + 10f;
        return Math.min(Math.max(size, minFontSize), maxFontSize);
    }

    // 缩放图标（保持矢量效果）
    private Image scaleIcon(Icon icon, int width, int height) {
        BufferedImage img = new BufferedImage(width, height, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g2 = img.createGraphics();
        g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
        icon.paintIcon(null, g2, 0, 0);
        g2.dispose();
        return img;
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

class ModernButtonDemo {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            JFrame frame = new JFrame("Modern Button Demo");
            frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            frame.setSize(800, 600);
            frame.setLayout(new BorderLayout());
            frame.getContentPane().setBackground(Color.WHITE);

            // 创建侧边栏
            JPanel sidebar = new JPanel();
            sidebar.setLayout(new GridLayout(7, 1, 5, 5));
            sidebar.setBorder(BorderFactory.createEmptyBorder(15, 10, 15, 10));
            sidebar.setBackground(Color.WHITE);
            sidebar.setPreferredSize(new Dimension(120, 0));

            // 创建自定义图标
            Icon gameIcon = createIcon(Color.RED);
            Icon appIcon = createIcon(Color.BLUE);
            Icon searchIcon = createIcon(Color.GRAY);
            Icon booksIcon = createIcon(Color.GREEN);
            Icon kidsIcon = createIcon(Color.ORANGE);
            Icon libraryIcon = createIcon(Color.MAGENTA);
            Icon settingsIcon = createIcon(Color.DARK_GRAY);

            // 添加按钮
            ModernButton btn1 = new ModernButton("游戏", gameIcon);
            ModernButton btn2 = new ModernButton("应用", appIcon);
            ModernButton btn3 = new ModernButton("搜索", searchIcon);
            ModernButton btn4 = new ModernButton("图书", booksIcon);
            ModernButton btn5 = new ModernButton("儿童", kidsIcon);
            ModernButton btn6 = new ModernButton("图书馆", libraryIcon);
            ModernButton btn7 = new ModernButton("设置", settingsIcon);

            btn1.setSelected(true);

            //批量添加并设置单选

            ArrayList<ModernButton> btnList = new ArrayList<>(Arrays.asList(btn1,btn2,btn3,btn4,btn5,btn6,btn7));

            //设定其中一个按钮被点击后，其他按钮都取消点击
            for (ModernButton btn : btnList) {
                sidebar.add(btn);
                btn.addActionListener(e -> {
                    for(ModernButton other : btnList){
                        other.setSelected(false);
                    }
                    btn.setSelected(true);
                });
            }

            frame.add(sidebar, BorderLayout.WEST);
            frame.add(new JLabel("现代化优美按钮展示", SwingConstants.LEFT), BorderLayout.CENTER);
            frame.setVisible(true);
        });
    }

    // 创建简单矢量图标
    private static Icon createIcon(Color color) {
        return new Icon() {
            @Override
            public void paintIcon(Component c, Graphics g, int x, int y) {
                Graphics2D g2d = (Graphics2D) g.create();
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2d.setColor(color);
                g2d.fillOval(2, 2, 20, 20);
                g2d.dispose();
            }

            @Override
            public int getIconWidth() {
                return 24;
            }

            @Override
            public int getIconHeight() {
                return 24;
            }
        };
    }
}