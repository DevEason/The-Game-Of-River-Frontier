package com.chess.UI.component.panel;

import com.chess.Game.Data;
import com.chess.Game.GameRecord.GameRecord;
import com.chess.Game.GameRecord.State;
import com.chess.Game.Model.*;
import com.chess.UI.component.otherComponents.PieceComponent;
import com.chess.UI.service.GameService;

import javax.imageio.ImageIO;
import javax.swing.*;
import java.awt.*;
import java.awt.font.GlyphVector;
import java.awt.geom.AffineTransform;
import java.awt.geom.Rectangle2D;
import java.awt.image.BufferedImage;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public class universalContentPane extends JPanel {
    private final Data.AccountInfo.Skin skin;

    private final String text, font;

    private final int textSize, textHeight;
    public final int width, height;
    private final int sideLength;
    private final int stripeHeight;

    private ArrayList<Color> colorList;

    private boolean forGame = false;
    private boolean seeHistory = false;

    private BufferedImage snapShot;
    BgPhoto bgPhoto = null;
    Image scaledImage = null;
    int bgX = 0, bgY = 0;

    public static List<Place> validPlaces = null;
    public static Place nearestValidPlace = Place.NULL_PLACE;
    public Place targetHighlightPlace = Place.NULL_PLACE;
    private static final int displayedDiameter = ChessBoard.PIECE_DIAMETER - 8;

    private static final Image chessBoard = Toolkit.getDefaultToolkit().getImage(universalContentPane.class.getClassLoader().
                    getResource("image/ChessBoard.jpg")).getScaledInstance(800,800,Image.SCALE_SMOOTH);

    private static final Image meiHua = loadImage("/image/bg1.png");
    private static final Image taiJi = loadImage("/image/bg2.png");
    private static final Image heiShan = loadImage("/image/bg3.png");
    private static final Image zhuZi = loadImage("/image/bg4.png");
    private static final Image hongRi = loadImage("/image/bg5.png");

    private static Image loadImage(String path) {
        try {
            System.out.println("try load: " + path);
            Image img = ImageIO.read(
                    Objects.requireNonNull(universalContentPane.class.getResource(path),
                            "资源未找到: " + path));
            System.out.println(img.getWidth(null) + " " + img.getHeight(null));
            return img;
        } catch (Exception e) {
            throw new RuntimeException("图片加载失败: " + path, e);
        }
    }

    public universalContentPane(Data.AccountInfo.Skin skin, String text,
                                String font, int textSize, int textHeight,
                                int width, int height,
                                int sideLength,int stripeHeight) {
        this.skin = skin;
        this.text = text;
        this.font = font;
        this.textSize = textSize;
        this.textHeight = textHeight;
        this.width = width;
        this.height = height;
        this.sideLength = sideLength;
        this.stripeHeight = stripeHeight;
        if(skin == Data.AccountInfo.Skin.Wooden_Background){
            this.colorList = generateRandomWoodenColor(stripeHeight, height);
        }
    }

    public universalContentPane(Data.AccountInfo.Skin skin, String text,
                                String font, int textSize, int textHeight, int width, int height,
                                int sideLength, int stripeHeight, BgPhoto bgPhoto){
        this(skin, text, font, textSize, textHeight, width, height, sideLength, stripeHeight);
        this.bgPhoto = bgPhoto;
    }

    public universalContentPane(Data.AccountInfo.Skin skin, String text,
                                String font, int textSize, int textHeight, int width, int height,
                                int sideLength, int stripeHeight, BgPhoto bgPhoto, int bgX, int bgY){
        this(skin, text, font, textSize, textHeight, width, height, sideLength, stripeHeight, bgPhoto);
        this.bgX = bgX; this.bgY = bgY;
    }

    public universalContentPane(Data.AccountInfo.Skin skin, String text,
                                String font, int textSize, int textHeight, int width, int height,
                                int sideLength,int stripeHeight,boolean forGame,boolean seeHistory, BgPhoto bgPhoto){
        this(skin, text, font, textSize, textHeight, width, height, sideLength, stripeHeight, forGame, seeHistory);
        this.bgPhoto = bgPhoto;
    }

    public universalContentPane(Data.AccountInfo.Skin skin, String text,
                                String font, int textSize, int textHeight,
                                int width, int height,
                                int sideLength,int stripeHeight,boolean forGame,boolean seeHistory) {
        this.skin = skin;
        this.text = text;
        this.font = font;
        this.textSize = textSize;
        this.textHeight = textHeight;
        this.width = width;
        this.height = height;
        this.sideLength = sideLength;
        this.stripeHeight = stripeHeight;
        if(skin == Data.AccountInfo.Skin.Wooden_Background){
            this.colorList = generateRandomWoodenColor(stripeHeight, height);
        }
        this.forGame = forGame;
        this.seeHistory = seeHistory;
        if(forGame){
            GameService.gameContentPaneListener = new GameService.PieceOuterListener() {
                @Override
                public void showValidPlace(Piece source) {
                    validPlaces = source.role.rule.findAllValidPlace(Piece.currentPieces,source.part,source.currentPlace);
                    repaint();
                    if(validPlaces != null){
                        for(Place p : validPlaces){
                            Piece piece = Piece.currentPieces[p.x][p.y];
                            if(piece != Piece.Null_Piece){
                                piece.pieceComponent.changeColor(false,true);
                            }
                        }
                    }
                }
                @Override
                public void showNearestValidPlace(Piece source, Point point) {
                    Place nearestPlace = ChessBoard.convertPointToPlace(ChessBoard.getNearestGridPoint(point));
                    if(validPlaces != null && validPlaces.contains(nearestPlace)){
                        nearestValidPlace = nearestPlace;
                        repaint();
                    }else{
                        nearestValidPlace = Place.NULL_PLACE;
                    }
                    if(nearestValidPlace != Place.NULL_PLACE){
                        Piece piece = Piece.currentPieces[nearestValidPlace.x][nearestValidPlace.y];
                        if(piece != Piece.Null_Piece){
                            piece.pieceComponent.changeColor(true);
                        }else{
                            PieceComponent.notifyEmptyGreen();
                        }
                    }else{
                        PieceComponent.notifyEmptyGreen();
                    }
                }
                @Override
                public void showTargetPlace(Place place){
                    targetHighlightPlace = place;
                    repaint();
                }
                @Override
                public void stopShowing(){
                    validPlaces = null;
                    nearestValidPlace = Place.NULL_PLACE;
                    targetHighlightPlace = Place.NULL_PLACE;
                    repaint();
                    PieceComponent.notifyEmptyColor();
                }
                @Override
                public void update(){
                    repaint();
                }
            };
        }
        setLayout(null);
    }

    @Override
    protected void paintComponent (Graphics g){
        //改用更为强大的Graphics2D来绘制
        Graphics2D g2d = (Graphics2D) g;
        //抗锯齿
        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2d.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        g2d.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
        //画背景
        if(Data.data.accountInfo.skin == Data.AccountInfo.Skin.Classic || bgPhoto == null){
            Data.AccountInfo.historySoundIndex = 0;
            if(skin == Data.AccountInfo.Skin.Wooden_Background){
                // 画木板桌面
                if(forGame) {
                    drawGameWindow(g2d);
                }else {
                    if(snapShot == null){
                        snapShot = new BufferedImage(width,height,BufferedImage.TYPE_INT_ARGB);
                        Graphics2D snapShotG2d = snapShot.createGraphics();
                        int index = 0;
                        for (int y = 0; y < height; y += stripeHeight) {
                            snapShotG2d.setColor(colorList.get(index++));
                            snapShotG2d.fillRect(0, y, width, stripeHeight);
                        }
                        snapShotG2d.dispose();
                    }
                    g2d.drawImage(snapShot,0,0,null);
                }
            }else if(skin == Data.AccountInfo.Skin.Grid_Background){
                // 画背景：从上到下颜色渐变
                GradientPaint gp = new GradientPaint(
                        0, 0, new Color(143, 175, 254),      // 起始颜色（顶部）
                        0, height, new Color(99, 132, 255) // 结束颜色（底部）
                );
                g2d.setPaint(gp);
                g2d.fillRect(0, 0, width, height);

                //画方格
                g2d.setColor(Color.white);
                //画横线
                for (int i = 1; i <= height/sideLength; i++) {
                    int y = sideLength * i;
                    g2d.drawLine(0,y,width,y);
                }
                //画竖线
                for (int i = 1; i <= width/sideLength; i++) {
                    int x = sideLength * i;
                    g2d.drawLine(x,0,x,height);
                }
            }
        }else if(Data.data.accountInfo.skin == Data.AccountInfo.Skin.Photo){
            Data.AccountInfo.historySoundIndex = 1;
            if(forGame) drawGameWindow(g2d);
            else g2d.drawImage(getScaledImage(), bgX, bgY, null);
        }

        if (text != null) {
            //画text字样
            Font font = new Font(this.font, Font.BOLD, textSize);
            GlyphVector gv = font.createGlyphVector(g2d.getFontRenderContext(), text);
            Shape textShape = gv.getOutline();

            // 调整位置
            Rectangle2D bounds = textShape.getBounds2D();
            double x = (width - bounds.getWidth()) / 2 - bounds.getX();
            AffineTransform at = AffineTransform.getTranslateInstance(x, textHeight);
            Shape centeredText = at.createTransformedShape(textShape);

            // 先画描边再填充
            // 描边
            g2d.setStroke(new BasicStroke(4.5f));//粗细
            g2d.setColor(new Color(97, 73, 36));
            g2d.draw(centeredText);

            // 内部填色
            g2d.setColor(new Color(255, 230, 120));
            g2d.fill(centeredText);
        }

        //为GameWindow定制高亮显示
        //黄色高亮所有合法落子点
        if(validPlaces != null){
            g2d.setColor(new Color(255, 251, 134, 184));
            for(Place place : validPlaces){
                Point p = ChessBoard.convertPlaceToPoint(place);
                g2d.fillOval(p.x + 5 - ChessBoard.PIECE_RADIUS, p.y + 5 - ChessBoard.PIECE_RADIUS, displayedDiameter, displayedDiameter);
            }
        }

        //黄色高亮指定的点
        if(targetHighlightPlace != Place.NULL_PLACE){
            g2d.setColor(new Color(255, 251, 134, 184));
            Point p = ChessBoard.convertPlaceToPoint(targetHighlightPlace);
            g2d.fillOval(p.x + 5 - ChessBoard.PIECE_RADIUS, p.y + 5 - ChessBoard.PIECE_RADIUS, displayedDiameter, displayedDiameter);
        }

        //如果距离最近的点是合法落子点，就用绿色高亮
        if(nearestValidPlace != Place.NULL_PLACE){
            Point p = ChessBoard.convertPlaceToPoint(nearestValidPlace);
            g2d.setColor(new Color(180, 255, 149, 184));
            g2d.fillOval(p.x + 5 - ChessBoard.PIECE_RADIUS, p.y + 5 - ChessBoard.PIECE_RADIUS, displayedDiameter, displayedDiameter);
        }
        //写上当前状态
        if(forGame){
            GameRecord gameRecord = Data.data.listOfGameRecord.get(GameService.currentGameIndex);
            Part part;
            State state;
            int textY;
            if(!seeHistory){
                part = gameRecord.listOfPart.getLast();
                state = gameRecord.listOfState.getLast();
                textY = 50;
            }else{
                part = gameRecord.listOfPart.get(GameService.currentStep);
                state = gameRecord.listOfState.get(GameService.currentStep);
                textY = 290;
            }
            Color innerColor;
            if(part == Part.Black) innerColor = new Color(23, 22, 19);
            else innerColor = new Color(180, 30, 30);

            Shape textShape = new Font("黑体", Font.BOLD, 40).
                    createGlyphVector(g2d.getFontRenderContext(), state.toString()).getOutline();

            // 调整位置
            Shape positionedText = AffineTransform.getTranslateInstance(1070, textY).
                    createTransformedShape(textShape);

            // 先描边再填充
            // 描边
            g2d.setStroke(new BasicStroke(3f));//粗细
            g2d.setColor(Color.WHITE);
            g2d.draw(positionedText);

            // 内部填色
            g2d.setColor(innerColor);
            g2d.fill(positionedText);
        }
        //写上当前步骤
        if(forGame && !seeHistory){
            g2d.setFont(new Font("黑体", Font.PLAIN, 25));
            g2d.setColor(Color.DARK_GRAY);
            g2d.drawString(String.valueOf(GameService.currentStep), 1230, 75);
        }

        revalidate();
    }

    private void drawGameWindow(Graphics2D g2d){
        if(snapShot == null){
            snapShot = new BufferedImage(250, height, BufferedImage.TYPE_INT_ARGB);
            Graphics2D snapShotG2d = snapShot.createGraphics();
            int index = 0;
            for (int y = 0; y < height; y += stripeHeight) {
                snapShotG2d.setColor(colorList.get(index++));
                snapShotG2d.fillRect(0, y, 250, stripeHeight);
            }
            snapShotG2d.dispose();
        }
        g2d.drawImage(snapShot,0,0,null);
        g2d.drawImage(snapShot,1050,0,null);
        //画棋盘
        g2d.drawImage(chessBoard,250,0,this);
    }

    //生成木制桌面颜色数组
    public static ArrayList<Color> generateRandomWoodenColor (int stripeHeight, int height){
        ArrayList<Color> colorList = new ArrayList<>();
        for (int y = 0; y < height; y += stripeHeight) {
            // 为每块“木板”随机一点点颜色差异
            float factor = 0.9f + (float) Math.random() * 0.2f; // 0.9~1.1
            colorList.add(new Color(
                    (int) (220 * factor),
                    (int) (194 * factor),
                    (int) (131 * factor)
            ));
        }
        return colorList;
    }

    //如果只在外部用getParent().paint(snapShot.createGraphics())，
    //就会递归并绘制所有子组件，无法实现只绘制父容器
    //而getParent().paintComponent(snapShot.createGraphics())就能只绘制父容器
    //但是paintComponent()只有protected访问权限，所以必须在此创建public方法
    public BufferedImage snapMyself(){
        BufferedImage snapShot = new BufferedImage(getWidth(), getHeight(), BufferedImage.TYPE_INT_ARGB);
        paintComponent(snapShot.createGraphics());
        return snapShot;
    }

    public enum BgPhoto {
        MeiHua,
        TaiJi,
        HeiShan,
        ZhuZi,
        HongRi;
        public Image toImage(){
            return switch (this){
                case MeiHua -> meiHua;
                case TaiJi -> taiJi;
                case HeiShan -> heiShan;
                case ZhuZi -> zhuZi;
                case HongRi -> hongRi;
            };
        }
    }

    public Image getScaledImage() {
        if(scaledImage == null){
            System.out.println("scaledImage == null");
            int imgW = bgPhoto.toImage().getWidth(null);
            int imgH = bgPhoto.toImage().getHeight(null);
            System.out.println(bgPhoto.toImage().getWidth(null) + " " + bgPhoto.toImage().getHeight(null));
            if (imgW <= 0 || imgH <= 0) throw new IllegalStateException("图片大小不合法");
            int width, height;
            if ((double) this.width / imgW * imgH < this.height) {
                height = this.height;
                width = (int) ((double) this.height / imgH * imgW);
            } else {
                width = this.width;
                height = (int) ((double) this.width / imgW * imgH);
            }
            scaledImage = bgPhoto.toImage().getScaledInstance(width, height, Image.SCALE_SMOOTH);
        }
        return scaledImage;
    }
}
