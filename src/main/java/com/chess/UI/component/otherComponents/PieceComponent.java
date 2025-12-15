package com.chess.UI.component.otherComponents;

import com.chess.Game.AI.ParallelAlphaBeta;
import com.chess.Game.Audio.ChessSound;
import com.chess.Game.Audio.SoundType;
import com.chess.Game.Data;
import com.chess.Game.GameRecord.GameMode;
import com.chess.Game.GameRecord.GameRecord;
import com.chess.Game.GameRecord.Move;
import com.chess.Game.GameRecord.State;
import com.chess.Game.Model.*;
import com.chess.UI.component.panel.universalContentPane;
import com.chess.UI.service.GameService;
import com.chess.UI.service.WebsiteService;

import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.Ellipse2D;

/**
 * 棋子组件
 */
public class PieceComponent extends JComponent {
    private final Piece piece;

    //视觉参数
    private boolean isHover = false;
    private boolean isSelected = false;
    private boolean yellow = false;
    private boolean green = false;
    //操作是否响应
    private boolean isActive = true;
    //位置参数
    private int selectedX = 0;
    private int selectedY = 0;
    private int pieceCenterX = 0;
    private int pieceCenterY = 0;
    //父容器（GameWindow）
    //private Container parent;
    //线程
    private Thread thread;
    private volatile boolean running;
    private boolean aiThinking = false;
    private static final Object aiSearchingLock = new Object();
    public static volatile boolean previousMoveHasEnd = true;
    private int i;
    //被吃的棋子队列
    public static int deathRedIndex = 0;
    public static int deathBlackIndex = 0;

    //绘图参数
    private final int x = (ChessBoard.PIECE_DIAMETER - ChessBoard.displayedDiameter) / 2;  //绘图起点x
    private final int y = (ChessBoard.PIECE_DIAMETER - ChessBoard.displayedDiameter) / 2;  //绘图起点y
    private final Ellipse2D boundary = new Ellipse2D.Double(x,y, ChessBoard.displayedDiameter, ChessBoard.displayedDiameter);//碰撞箱

    public PieceComponent(Piece piece){
        this.piece = piece;
        //监听鼠标悬停和点击
        addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e){
                if(isActive){
                    isHover = true;
                    repaint();
                }
            }
            @Override
            public void mouseExited(MouseEvent e){
                if(isActive){
                    isHover = false;
                    repaint();
                }
            }
            @Override
            public void mouseClicked(MouseEvent e){
                if(isActive){
                    if (SwingUtilities.isLeftMouseButton(e)) {
                        isSelected = !isSelected;
                        if (isSelected) {
                            //如果左键选中
                            ChessSound.playSound(SoundType.PIECE_SELSECT, false);
                            GameService.gameContentPaneListener.stopShowing(); isSelected = true;
                            if(GameService.tipLabel != null) GameService.tipLabel.setText("");
                            selectedX = e.getX();
                            selectedY = e.getY();
                            getParent().setComponentZOrder(PieceComponent.this, 0);//置顶
                            changePiecesActivityBySelected(false);
                            GameService.gameContentPaneListener.showValidPlace(PieceComponent.this.piece);
                        }else{
                            //如果左键确认落子
                            Point nearestValidPoint = ChessBoard.convertPlaceToPoint(universalContentPane.nearestValidPlace);
                            //走子合法
                            if(universalContentPane.nearestValidPlace != Place.NULL_PLACE){
                                setLocation(nearestValidPoint.x - ChessBoard.PIECE_RADIUS,nearestValidPoint.y - ChessBoard.PIECE_RADIUS);
                                //更新位置参数
                                pieceCenterX = nearestValidPoint.x;
                                pieceCenterY = nearestValidPoint.y;
                                Place previousPlace = Place.copyPlace(piece.currentPlace);
                                piece.currentPlace = universalContentPane.nearestValidPlace;
                                //吃子
                                Piece p = Piece.currentPieces[piece.currentPlace.x][piece.currentPlace.y];
                                if(p != Piece.Null_Piece) {
                                    p.currentPlace = Place.NULL_PLACE;
                                    p.pieceComponent.goDie(true);
                                    ChessSound.playCaptureSound();
                                }else ChessSound.playSound(SoundType.PIECE_MOVE, false);
                                //记录
                                GameService.currentStep++;
                                Piece[][] pieces = Piece.copyCurrentPieces();
                                GameRecord gameRecord = Data.data.listOfGameRecord.get(GameService.currentGameIndex);
                                    gameRecord.listOfMove.add(new Move
                                            (pieces, previousPlace, Place.copyPlace(piece.currentPlace))); //记录当前Move
                                    System.out.println("move: " + gameRecord.listOfMove.getLast());
                                    Piece.updateCurrentPieces();//当前棋盘更新时机必须在记录完Move之后

                                    gameRecord.listOfPieces.add(Piece.copyCurrentPieces()); //记录当前Move之后的棋盘

                                    State state = State.checkState(Piece.copyCurrentPieces(), piece.part, gameRecord);
                                    if (State.isOver(state)) {
                                        if (GameService.gameRecord.gameMode == GameMode.playWithMyself)
                                        {
                                            ChessSound.stopSound(SoundType.GAME_START);
                                            ChessSound.playStateSound(State.Draw, GameService.gameRecord.myPart);
                                        } else
                                        {
                                            ChessSound.stopSound(SoundType.GAME_START);
                                            ChessSound.playStateSound(state, GameService.gameRecord.myPart);
                                        }
                                    } else if (state == State.Red_Be_Checked || state == State.Black_Be_Checked) {
                                        ChessSound.playStateSound(state, GameService.gameRecord.myPart);
                                    }
                                    gameRecord.listOfState.add(state); //记录当前Move之后的棋局状态
                                    System.out.println(state + "\n======");

                                    gameRecord.listOfPart.add(Part.getOpposite(piece.part)); //记录下一步走子方
                                //换方
                                if(GameService.gameRecord.gameMode == GameMode.playWithMyself) {
                                    if(GameService.gameRecord.listOfState.getLast() == State.Draw && !Data.data.accountInfo.canMoveWhenDraw){
                                        inActivateAllPieces();
                                    }else changePiecesActivityByPart(piece.part);
                                }
                                else if(GameService.gameRecord.gameMode == GameMode.playOnWebsite){
                                    inActivateAllPieces();
                                    WebsiteService.getService().sendMoveToOtherSide(gameRecord.listOfMove.getLast());
                                    WebsiteService.getService().setGameComeEnd(State.isOver(state));
                                }else handleAIMove(Part.getOpposite(GameService.myPart), true);
                            } else {
                                //走子不合法
                                ChessSound.playSound(SoundType.INVALID, false);
                                //显示不合法原因
                                Point nearestPoint = ChessBoard.getNearestGridPoint(new Point(pieceCenterX,pieceCenterY));
                                Place to = ChessBoard.convertPointToPlace(nearestPoint);
                                String reason = piece.role.rule.reportToMistake(Piece.copyCurrentPieces(), piece.part, piece.currentPlace, to);
                                if(GameService.tipLabel != null) GameService.tipLabel.setText(reason);
                                System.out.println("invalid: " + reason);
                                //棋子移动到原来位置
                                Point p = ChessBoard.convertPlaceToPoint(piece.currentPlace);
                                setLocation(p.x - ChessBoard.PIECE_RADIUS, p.y - ChessBoard.PIECE_RADIUS);
                                repaint();
                                //切换棋子状态
                                changePiecesActivityBySelected(true);
                                changePiecesActivityByPart(Part.getOpposite(piece.part));
                            }
                            GameService.gameContentPaneListener.stopShowing();
                            //System.out.println("currentPlace: " + piece.currentPlace + "\n======");
                        }
                    } else if(SwingUtilities.isRightMouseButton(e)){
                        //如果左键选中棋子以后想取消选中，可以直接右键，棋子会直接回到上次的位置
                        System.out.println("取消");
                        isSelected = false;
                        repaint();
                        Point p = ChessBoard.convertPlaceToPoint(piece.currentPlace);
                        pieceCenterX = p.x;
                        pieceCenterY = p.y;
                        setLocation(pieceCenterX - ChessBoard.PIECE_RADIUS, pieceCenterY - ChessBoard.PIECE_RADIUS);
                        GameService.gameContentPaneListener.stopShowing();
                        changePiecesActivityBySelected(true);
                        changePiecesActivityByPart(Part.getOpposite(piece.part));
                    }
                }

            }
        });

        //每个棋子都要在接口注册，实现棋子之间的通信
        GameService.listeners.add(new GameService.PieceInnerListener() {
            //控制其中一个棋子选中后其他棋子都无相应，从根本上杜绝一次移动多个棋子的行为
            @Override
            public void toInActivateAll(){
                isActive = false;
                isHover = false;
                repaint();
            }
            @Override
            public void toInActivateExceptMe(Piece source) {
                if(piece != source) isActive = false;
            }
            @Override
            public void toActivate(Piece source) {
                if(piece.isAlive()) isActive = true;
            }
            @Override
            public void changeActivityByPart(Part part){
                if(piece.isAlive()){
                    if(part == piece.part){
                        isHover = false;
                        isActive = false;
                    }else isActive = true;
                }
            }
            @Override
            public void emptyColor(){
                isSelected = false;
                changeColor(false,false);
            }
            @Override
            public void emptyGreen(){
                changeColor(false);
            }
        });
    }

    public void handleAIMove(Part part, boolean moveOnlyOnce) {
        inActivateAllPieces();
        if(!State.isOver(GameService.gameRecord.listOfState.getLast())){
            new Thread(() -> {
                i = 0;
                previousMoveHasEnd = true;
                Move[] aiMove = new Move[1];
                Part aiPart;
                GameService.aiEndPlay = false;
                while (true){
                    if (State.isOver(GameService.gameRecord.listOfState.getLast())) break;
                    //加锁并等待：机机对战必须等到上一步完全做完再做下一步，否则会ArrayIndexOutOfBoundException: index -1 out of length
                    if (i >= 1 && !previousMoveHasEnd) synchronized (aiSearchingLock){try {aiSearchingLock.wait();} catch (InterruptedException _) {}}
                    //开始αβ搜索
                    startAIThinkingUI();
                    aiPart = (i % 2 == 0) ? part : Part.getOpposite(part);
                    aiMove[0] = ParallelAlphaBeta.search(Piece.copyCurrentPieces(), aiPart, GameService.aiDepth, GameService.gameRecord);
                    stopAIThinkingUI();
                    //AI走子完成
                    //System.out.println("currentPieces: " + GameRecord.PiecesToString(Piece.copyCurrentPieces()));
                    System.out.println("AICurrentPart: " + aiPart);
                    System.out.println("aiMove: " + aiMove[0]);
                    if (i >= 1) GameService.gameContentPaneListener.stopShowing();
                    if (aiMove[0] == Move.NULL_MOVE) System.out.println("异常：AI走子返回了NULL_MOVE");
                    else { //放音乐
                        ChessSound.playSound(SoundType.PIECE_MOVE, false);
                        previousMoveHasEnd = false;
                        //更新UI，更新游戏记录，自动换方
                        GameService.updatePieceAndRecord(aiMove[0]);
                        GameService.highlightMove(aiMove[0]);
                    }
                    if(!GameService.aiPlayForMe && i % 2 != 0) {
                        changePiecesActivityByPart(aiPart);
                        System.out.println("break");
                        break;
                    }
                    if(moveOnlyOnce) break;
                    i++;
                }
                GameService.aiEndPlay = true;
            }).start();
        }
    }

    private void stopAIThinkingUI() {
        aiThinking = false;
        synchronized (this) {this.notifyAll();}
    }
    private void startAIThinkingUI() {
        new Thread(() -> {
            aiThinking = true;
            while (true){
                if(!aiThinking) break;
                GameService.aiThinkingLabel.setText("AI思考中");
                synchronized (this) {try{this.wait(300);}catch(InterruptedException _){}}
                if(!aiThinking) break;
                GameService.aiThinkingLabel.setText("AI思考中.");
                synchronized (this) {try{this.wait(300);}catch(InterruptedException _){}}
                if(!aiThinking) break;
                GameService.aiThinkingLabel.setText("AI思考中..");
                synchronized (this) {try{this.wait(300);}catch(InterruptedException _){}}
                if(!aiThinking) break;
                GameService.aiThinkingLabel.setText("AI思考中...");
                synchronized (this) {try{this.wait(400);}catch(InterruptedException _){}}
            }
            GameService.aiThinkingLabel.setText("");
        }).start();
    }
    public void changeColor(boolean green, boolean yellow){
        this.green = green; this.yellow = yellow;
        repaint();
    }
    public void changeColor(boolean green){
        this.green = green;
        repaint();
    }
    public void setActive(Boolean isActive){
        this.isActive = isActive;
    }
    //每次结束游戏后调用，让棋子组件更新状态
    public void refreshPiece(){
        isActive = true;
        isSelected = false;
        deathBlackIndex = 0;
        deathRedIndex = 0;
        //该步骤会关闭所有32个棋子的线程，会花一点时间，为了不阻塞主线程，把它放到一个新线程中执行
        new Thread(this::closeMouseLocationMonitor).start();
    }
    //被吃以后，棋子组件死亡，进入墓碑模式
    public void goDie(boolean animation){
        isActive = false;//失活
        //把棋子移动到墓碑位置
        if(piece.part == Part.Red){
            if(piece.role == Role.Boss){
                if(animation) movePieceWithAnimation(getLocation(),ChessBoard.redTomb[15], 4,  true);
                else setLocation(ChessBoard.redTomb[15]);
            }else{
                if(animation) movePieceWithAnimation(getLocation(),ChessBoard.redTomb[deathRedIndex], 4, true);
                else setLocation(ChessBoard.redTomb[deathRedIndex]);
            }
            deathRedIndex++;
        }else{
            if(piece.role == Role.Boss){
                if(animation) movePieceWithAnimation(getLocation(),ChessBoard.blackTomb[15], 4, true);
                else setLocation(ChessBoard.blackTomb[15]);
            }else{
                if(animation) movePieceWithAnimation(getLocation(),ChessBoard.blackTomb[deathBlackIndex], 4, true);
                else setLocation(ChessBoard.blackTomb[deathBlackIndex]);
            }
            deathBlackIndex++;
        }
    }
    //关闭旧的鼠标位置监听与棋子跟随线程
    public void closeMouseLocationMonitor(){
        running = false;
        synchronized(this){
            this.notifyAll();
        }
        if(thread != null && thread.isAlive()) {
            try {
                thread.join();
            } catch (InterruptedException e) {
                System.out.println(piece.name() + " fail to close thread.  Error: \n" + e.getMessage());
            }
        }
    }
    //创建一个新的鼠标位置监听与棋子实时跟随线程
    public void addMouseLocationMonitor(Container parent){
        running = true;
        thread = new Thread(() -> {
            while(running){
                if(isActive && isSelected){
                    //实现棋子跟随
                    PointerInfo info = MouseInfo.getPointerInfo();//获取光标
                    Point p = info.getLocation();//获取光标在屏幕上的位置
                    SwingUtilities.convertPointFromScreen(p, parent);//获取光标在棋盘中的位置
                    //更新棋子位置参数
                    pieceCenterX = p.x - parent.getInsets().left - selectedX + ChessBoard.PIECE_RADIUS;
                    pieceCenterY = p.y - parent.getInsets().top - selectedY + ChessBoard.PIECE_RADIUS;
                    setLocation(pieceCenterX - ChessBoard.PIECE_RADIUS, pieceCenterY - ChessBoard.PIECE_RADIUS);//棋子实时跟随
                    //实时更新最近合法点为绿色高亮
                    GameService.gameContentPaneListener.showNearestValidPlace(this.piece,new Point(pieceCenterX,pieceCenterY));
                }
                //防止CPU过载，同时避免忙等待，可被中断/唤醒
                synchronized (this) {
                    try {this.wait(10);} catch (InterruptedException _) {}
                }
            }
        });
        thread.start();
    }
    //棋子之间的通信
    //根据选中情况设置响应/不响应
    private void changePiecesActivityBySelected(boolean toActivate) {
        for (GameService.PieceInnerListener listener : GameService.listeners) {
            if(toActivate)listener.toActivate(piece);
            else listener.toInActivateExceptMe(piece);
        }
    }
    //让所有棋子失去相应（用于AI和联网）
    public void inActivateAllPieces(){
        for (GameService.PieceInnerListener listener : GameService.listeners) {
            listener.toInActivateAll();
        }
    }
    //根据走子方设置相应/不响应
    public void changePiecesActivityByPart(Part part){
        for (GameService.PieceInnerListener listener : GameService.listeners) {
            listener.changeActivityByPart(part);
        }
    }
    //清除棋子上标记的所有颜色
    public static void notifyEmptyColor(){
        for(GameService.PieceInnerListener listener : GameService.listeners){
            listener.emptyColor();
        }
    }
    //清除棋子上标记的绿色
    public static void notifyEmptyGreen(){
        for(GameService.PieceInnerListener listener : GameService.listeners){
            listener.emptyGreen();
        }
    }
    //棋子移动的动画
    public void movePieceWithAnimation(Point start, Point end, int stepLength, Runnable inProcess, Runnable onFinish, boolean notifyAISearchLock){
        if(piece.isAlive()) getParent().setComponentZOrder(PieceComponent.this, 0);
        new Thread(() -> {
            pureMovePieceWithAnimation(piece, start, end, stepLength, () -> {
                if(notifyAISearchLock && (GameService.aiPlayForMe || i % 2 == 0)){
                    previousMoveHasEnd = true;
                    synchronized (aiSearchingLock){aiSearchingLock.notifyAll();}
                }
            });
            if(inProcess == null){
                if(piece.isAlive()){
                    changePiecesActivityByPart(Part.getOpposite(GameService.gameRecord.listOfPart.get(GameService.currentStep)));
                }
            } else inProcess.run();
            if (onFinish != null) {
                try{ Thread.sleep(200);} catch (InterruptedException _) {}
                onFinish.run();
            }
        }).start();
    }

    public void movePieceWithAnimation(Point start, Point end, int stepLength, Runnable inProcess, Runnable onFinish){
        movePieceWithAnimation(start, end, stepLength, inProcess ,onFinish, false);
    }

    public void movePieceWithAnimation(Point start, Point end, int stepLength, boolean notifyAISearchLock){
        movePieceWithAnimation(start, end, stepLength, null ,null, notifyAISearchLock);
    }

    public void movePieceWithAnimationForRegret(Piece piece, Point start, Point end, int stepLength, Runnable onFinish){
        if(piece.isAlive()) getParent().setComponentZOrder(PieceComponent.this, 0);
        new Thread(() -> {
            pureMovePieceWithAnimation(piece, start, end, stepLength);
            if(GameService.gameRecord.gameMode == GameMode.playWithAI &&
                    GameService.gameRecord.listOfPart.get(GameService.currentStep) == Part.getOpposite(GameService.myPart)){
                inActivateAllPieces();
            }else{
                changePiecesActivityByPart(Part.getOpposite(GameService.gameRecord.listOfPart.get(GameService.currentStep)));
            }
            if (onFinish != null) {
                try{ Thread.sleep(200);} catch (InterruptedException _) {}
                onFinish.run();
            }
        }).start();
    }

    private void pureMovePieceWithAnimation(Piece piece, Point start, Point end, int stepLength) {
        pureMovePieceWithAnimation(piece, start, end, stepLength, null);
    }

    private void pureMovePieceWithAnimation(Piece piece, Point start, Point end, int stepLength, Runnable onFinish) {
        int steps = (int) start.distance(end) / stepLength;
        for (int i = 0; i < steps; i++) {
            double t = (double) i / steps;
            int newX = (int) (start.x + t * (end.x - start.x));
            int newY = (int) (start.y + t * (end.y - start.y));
            setLocation(newX, newY);
            if (i == steps - 1) setLocation(end);
            try{ Thread.sleep(1);
            } catch (InterruptedException _) {}
        }
        if(piece.isAlive()) setLocation(PieceComponent.getDisplayPiecePoint(ChessBoard.convertPlaceToPoint(piece.currentPlace)));
        if(onFinish != null) onFinish.run();
    }

    //设置碰撞箱为圆形（默认是矩形）
    @Override
    public boolean contains(int x, int y) {
        return boundary.contains(x, y);
    }

    //画画
    @Override
    public void paintComponent(Graphics g){
        Graphics2D g2d = (Graphics2D) g;
        //抗锯齿
        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2d.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

        //棋子基色（稍微偏暖的象牙色）
        Color baseColor = new Color(245, 230, 196);
        Color edgeDark = new Color(210, 185, 145);
        Color highlight = new Color(255, 255, 255, 220);

        // 背景透明处理
        g2d.setComposite(AlphaComposite.SrcOver);

        // 1. 使用径向渐变模拟立体感
        float cx = getWidth() / 2f;
        float cy = y + ChessBoard.displayedDiameter * 0.35f; // 高光偏上
        float radius = ChessBoard.displayedDiameter / 2f;
        RadialGradientPaint bodyPaint = new RadialGradientPaint(
            new Point((int) cx, (int) cy),
            radius,
            new float[]{0f, 0.55f, 1f},
            new Color[]{ highlight, baseColor, edgeDark }
        );
        g2d.setPaint(bodyPaint);
        g2d.fillOval(x, y, ChessBoard.displayedDiameter, ChessBoard.displayedDiameter);

        // 2. 外圈描边（深色木纹边）
        g2d.setStroke(new BasicStroke(3f));
        g2d.setColor(new Color(140, 110, 80));
        g2d.drawOval(x, y, ChessBoard.displayedDiameter, ChessBoard.displayedDiameter);

        // 3. 内圈描边（稍细一点，增加层次）
        int innerMargin = 6;
        g2d.setStroke(new BasicStroke(2f));
        g2d.drawOval(x + innerMargin, y + innerMargin,
                ChessBoard.displayedDiameter - innerMargin * 2, ChessBoard.displayedDiameter - innerMargin * 2);

        // 4. 上方高光弧（玻璃质感）
        Shape oldClip = g2d.getClip();
        g2d.setClip(new Ellipse2D.Double(x, y, ChessBoard.displayedDiameter, ChessBoard.displayedDiameter));
        g2d.setPaint(new GradientPaint(
                x, y, new Color(255, 255, 255, 160),
                x, y + ChessBoard.displayedDiameter / 2f, new Color(255, 255, 255, 0)
        ));
        int highlightHeight = (int) (ChessBoard.displayedDiameter * 0.55);
        g2d.fillOval(x + ChessBoard.displayedDiameter / 8, y,
                (int) (ChessBoard.displayedDiameter * 0.75), highlightHeight);
        g2d.setClip(oldClip);

        // 5. 文字
        Font font = getFont().deriveFont(Font.BOLD, ChessBoard.displayedDiameter * 0.6f);
        g2d.setFont(font);
        FontMetrics fm = g2d.getFontMetrics();
        int textWidth = fm.stringWidth(piece.name);
        int textAscent = fm.getAscent();
        int textX = getWidth() / 2 - textWidth / 2;
        int textY = getHeight() / 2 + textAscent / 2 - 4;

        // 文字阴影
        g2d.setColor(new Color(0, 0, 0, 120));
        g2d.drawString(piece.name, textX + 1, textY + 1);

        // 颜色
        if(piece.part == Part.Red) g2d.setColor(new Color(180, 30, 30));
        else g2d.setColor(new Color(23, 22, 19));
        g2d.drawString(piece.name, textX, textY);

        // 6.悬停和选中时高光
        if(isHover || isSelected){
            g2d.setColor(new Color(255, 255, 255, 98));
            g2d.fillOval(x,y, ChessBoard.displayedDiameter, ChessBoard.displayedDiameter);
        }

        //在其他棋子的合法落子点显示黄色，在其他棋子的最近合法落子点显示绿色
        if(!green && yellow){
            g2d.setColor(new Color(255, 251, 134, 184));
            g2d.fillOval(x,y,ChessBoard.displayedDiameter,ChessBoard.displayedDiameter);
        }
        if(green){
            g2d.setColor(new Color(180, 255, 149, 184));
            g2d.fillOval(x,y,ChessBoard.displayedDiameter,ChessBoard.displayedDiameter);
        }

    }

    public static Point getDisplayPiecePoint(Point point){
        return new Point(point.x - ChessBoard.PIECE_RADIUS, point.y - ChessBoard.PIECE_RADIUS);
    }
}
