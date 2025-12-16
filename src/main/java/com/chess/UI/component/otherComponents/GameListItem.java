package com.chess.UI.component.otherComponents;

import com.chess.Game.GameRecord.GameMode;
import com.chess.Game.GameRecord.GameRecord;
import com.chess.Game.GameRecord.State;
import com.chess.Game.Model.Part;

import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.function.Consumer;

public class GameListItem extends JComponent {
    private final GameRecord gameRecord;
    private boolean mouseOver = false;
    private Runnable clickAction = () -> {};
    private Image image;

    private final JPopupMenu popupMenu = new JPopupMenu();

    public GameListItem(GameRecord gameRecord) {
        this.gameRecord = gameRecord;
        this.setPreferredSize(new Dimension(0, 80));
        this.add(popupMenu);
        this.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                mouseOver = true;
                GameListItem.this.repaint();
            }

            @Override
            public void mouseExited(MouseEvent e) {
                mouseOver = false;
                GameListItem.this.repaint();
            }

            @Override
            public void mouseClicked(MouseEvent e) {
                if(e.getButton() == MouseEvent.BUTTON1)
                    clickAction.run();
                else if (e.getButton() == MouseEvent.BUTTON3)
                    popupMenu.show(GameListItem.this, e.getX(), e.getY());
            }
        });
    }

    public void setClickAction(Runnable clickAction){
        this.clickAction = clickAction;
    }

    public void configurePopupMenu(Consumer<JPopupMenu> consumer){
        consumer.accept(this.popupMenu);
    }

    @Override
    protected void paintComponent(Graphics g){
        //改用更为强大的Graphics2D来绘制
        Graphics2D g2d = (Graphics2D) g.create();
        //抗锯齿
        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2d.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        g2d.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
        //鼠标悬停模板
        if(mouseOver) {
            g2d.setColor(new Color(134, 166, 255, 127));
            g2d.fillRoundRect(5, 5, getWidth() - 10, getHeight() - 10, 10, 10);
        }
        //哈希色
        g2d.setColor(hashColor((gameRecord.startTime.toLocalDate().toString() + "  " +
                gameRecord.startTime.toLocalTime().withNano(0)).hashCode()));
        g2d.fillRoundRect(10, 25, 35, 35, 10, 10);
        //游戏ID
        g2d.setColor(Color.WHITE);
        g2d.setFont(new Font("黑体", Font.PLAIN, 22));
        g2d.drawString(String.valueOf(gameRecord.gameID), getCenterX(g2d,10,35, String.valueOf(gameRecord.gameID)), 50);
        //游戏名
        g2d.setColor(new Color(54, 108, 241));
        g2d.setFont(new Font("黑体", Font.PLAIN, 22));
        g2d.drawString(gameRecord.gameName, 60, 35);
        //游戏模式
        g2d.setColor(new Color(14, 9, 41));
        g2d.setFont(new Font("黑体", Font.BOLD, 15));
        g2d.drawString(gameRecord.gameMode.toSimpleString(),
                getWidth() - g2d.getFontMetrics().stringWidth(gameRecord.gameMode.toSimpleString()) - 15, 27);
        //游戏开始时间
        g2d.setFont(new Font("黑体", Font.PLAIN, 15));
        g2d.setColor(Color.BLACK);
        g2d.drawString(gameRecord.startTime.toLocalDate().toString() + "  " +
                gameRecord.startTime.toLocalTime().withNano(0), 55, 60);
        //游戏状态
        if(!State.isOver(gameRecord.listOfState.getLast())){
            if(gameRecord.listOfPart.getLast() == Part.Red) g2d.setColor(Color.RED);
            else g2d.setColor(Color.BLACK);
        }else{
            g2d.setColor(new Color(155, 115, 254));
        }
        g2d.setFont(new Font("黑体", Font.BOLD, 20));
        g2d.drawString(gameRecord.listOfState.getLast().toString(), 340, 60);
        //步数
        g2d.setColor(new Color(8, 10, 46));
        g2d.setFont(new Font("黑体", Font.BOLD, 20));
        g2d.drawString(gameRecord.listOfMove.size() + "步", 280, 60);
        //AI搜索深度
        if(gameRecord.gameMode == GameMode.playWithAI){
            g2d.setColor(new Color(8, 10, 46));
            g2d.setFont(new Font("黑体", Font.PLAIN, 15));
            g2d.drawString("AI深度:" + gameRecord.aiDepth, 290, 30);
        }
        //网络对战的对手和等级
        if(gameRecord.gameMode == GameMode.playOnWebsite){
            g2d.setColor(new Color(8, 10, 46));
            g2d.setFont(new Font("黑体", Font.PLAIN, 15));
            g2d.drawString("对手:" + gameRecord.webOpponentName + " [" + gameRecord.webOpponentLevel + "级]", 290, 30);
        }
        //我方
        if(gameRecord.gameMode == GameMode.playWithAI || gameRecord.gameMode == GameMode.playOnWebsite){
            if(gameRecord.myPart == Part.Red) g2d.setColor(Color.RED);
            else g2d.setColor(Color.BLACK);
            g2d.setFont(new Font("黑体", Font.BOLD, 17));
            if(gameRecord.myPart != null) g2d.drawString("我方：" + gameRecord.myPart.getName(), 190, 32);
            else g2d.drawString("我方:未记录", 190, 32);
        }
        //状态标识
        int imageX = 230, imageY = 36;
        if(!State.isOver(gameRecord.listOfState.getLast())){
            //未完待续
            g2d.drawImage(getImage("/image/toContinue.png"), imageX, imageY, this);
        }else if(gameRecord.gameMode != GameMode.playWithMyself && gameRecord.myPart != null){
            if(gameRecord.listOfState.getLast() == State.Draw){
                //平
                g2d.drawImage(getImage("/image/draw.png"), imageX, imageY, this);
            }else if(State.isWin(gameRecord.myPart, gameRecord.listOfState.getLast())){
                //胜
                g2d.drawImage(getImage("/image/victory.png"), imageX, imageY, this);
            }else{
                //负
                g2d.drawImage(getImage("/image/lose.png"), imageX, imageY, this);
            }
        }else if(gameRecord.gameMode == GameMode.playWithMyself){
            g2d.drawImage(getImage("/image/gameMachine.png"), imageX, imageY, this);
        }else{
            g2d.drawImage(getImage("/image/unknown.png"), imageX, imageY, this);
        }
        //外边框
        g2d.setStroke(new BasicStroke(0.5f));
        g2d.setColor(new Color(33, 23, 10, 255));
        g2d.drawRoundRect(5, 5, getWidth() - 10, getHeight() - 10, 10, 10);
    }

    /**
     * 根据哈希值随机选择一个颜色
     * @return 颜色
     */
    private Color hashColor(int hashCode){
        Color[] colors = {Color.PINK, Color.ORANGE, new Color(0, 201, 87), new Color(160, 102, 211),
                        new Color(134, 166, 255), new Color(221, 160, 221), new Color(51, 161, 210),
                        new Color(255, 227, 50), new Color(252, 230, 201), new Color(203, 189, 225),
                        new Color(180, 255, 149), new Color(217, 255, 0), new Color(244, 159, 105)};
        int index = Math.abs(hashCode) % colors.length;
        return colors[index];
    }

    private int getCenterX(Graphics gr, int start, int containerWidth, String text){
        return start + (containerWidth - gr.getFontMetrics().stringWidth(text)) / 2;
    }

    private Image getImage(String iconPath){
        if(image == null){
            java.net.URL resource = getClass().getResource(iconPath);
            if (resource == null) return null;
            ImageIcon imageIcon = new ImageIcon(resource);
            Image scaledImage = imageIcon.getImage().getScaledInstance(-1, 35, Image.SCALE_SMOOTH);
            image = new ImageIcon(scaledImage).getImage();
        }
        return image;
    }
}
