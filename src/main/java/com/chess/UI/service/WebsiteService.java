package com.chess.UI.service;

import com.chess.Game.Data;
import com.chess.Game.GameRecord.Move;
import com.chess.Game.GameRecord.State;
import com.chess.Game.Model.Part;
import com.chess.Game.Model.Piece;
import com.chess.UI.dialog.DialogForWebsite.CreateRoomDialog;
import com.chess.UI.dialog.DialogForWebsite.JoinRoomDialog;

import javax.swing.*;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.io.Serializable;
import java.net.InetAddress;
import java.net.ServerSocket;
import java.net.Socket;
import java.net.UnknownHostException;
import java.util.Objects;

public class WebsiteService extends AbstractService {

    private static final WebsiteService service = new WebsiteService();
    public static WebsiteService getService(){return service;}

    //服务端
    private boolean attemptingToCreate = false;
    private boolean succeedInCreate = false;
    private boolean succeedInConnect = false;
    private boolean connectThreadRunning = false;
    private JLabel CreateRoomLabel;
    private ServerSocket serverSocket;
    private Socket socketForHost;
    private ObjectInputStream hostInputStream;
    private ObjectOutputStream hostOutputStream;

    //客户端
    private boolean attemptingToJoin = false;
    private boolean succeedInJoin = false;
    private boolean joinThreadRunning = false;
    private JLabel JoinRoomLabel;
    private Socket socketForClient;
    private ObjectInputStream clientInputStream;
    private ObjectOutputStream clientOutputStream;

    //相通变量
    private final int port = 8088;
    private String opponentIP;
    private String opponentName;
    private double opponentLevel;
    private final Object heartBeatLock = new Object();
    private JLabel myPartLabel;
    private JLabel enemyPartLabel;
    private JLabel choosePartTipJLabel;
    private JLabel gameWindowHearBeatTip;
    private Part myPart;
    private Part enemyPart;
    private Side side;
    private boolean iInGame = false;
    private boolean enemyInGame = false;
    private boolean gameComeEnd = false;//特指游戏走到终局的状态

    //创建房间
    public void createRoom(){
        side = Side.HOST;
        if(!attemptingToCreate){
            attemptingToCreate = true;
            succeedInCreate = false;
            CreateRoomLabel.setText("成功创建房间，正在等待对手连接");
            new Thread(() -> {
                try(ServerSocket serverSocket = new ServerSocket(port)){
                    succeedInCreate = true;
                    this.serverSocket = serverSocket;
                    startConnectUITip();
                    try{
                        this.socketForHost = serverSocket.accept();//如果对方没有加入，我们就会一直阻塞在这一行
                        //只要上一行完成，就代表连接成功；如果连接失败，就会抛出IOException
                        System.out.println("成功连接对手");
                        //状态管理
                        succeedInConnect = true;
                        opponentIP = socketForHost.getInetAddress().getHostAddress();
                        //建立通信
                        hostOutputStream = new ObjectOutputStream(socketForHost.getOutputStream());
                        hostOutputStream.flush();
                        hostInputStream = new ObjectInputStream(socketForHost.getInputStream());
                        System.out.println("成功建立通信，对手IP：" + opponentIP);
                        //启动通信(按照收发时序规则，客户端先发后收)
                        sendChatToClient(Data.data.accountInfo.user.userName);
                        sendChatToClient(String.format("%2f",Data.data.accountInfo.level));
                        opponentName = (String) Objects.requireNonNull(receiveMessageFromClient()).message;
                        opponentLevel = Double.parseDouble((String) Objects.requireNonNull(receiveMessageFromClient()).message);
                    }catch(IOException e){
                        succeedInConnect = false;
                        System.out.println("连接对手失败");
                        e.printStackTrace();
                    }
                    //更新UI提示
                    connectThreadRunning = false;
                    synchronized (CreateRoomDialog.class){ CreateRoomDialog.class.notifyAll(); }
                    //向客户端发送第一次心跳
                    sendHeartBeatToClient();
                    //启动长期接收线程
                    startHostMsgRcvThread();
                }catch (IOException e){
                    succeedInCreate = false;
                    attemptingToCreate = false;
                    System.out.println("创建房间失败");
                    e.printStackTrace();
                    //更新UI提示
                    connectThreadRunning = false;
                    synchronized (CreateRoomDialog.class){ CreateRoomDialog.class.notifyAll(); }
                }
            }).start();
        }
    }
    //取消创建房间(复原变量，关闭服务和IO流)
    public void giveUpCreateRoom(){
        attemptingToCreate = false;
        succeedInCreate = false;
        connectThreadRunning = false;
        succeedInConnect = false;
        opponentIP = null;
        opponentName = null;
        synchronized (CreateRoomDialog.class){ CreateRoomDialog.class.notifyAll(); }
        if(serverSocket != null && !serverSocket.isClosed()){
            try{
                serverSocket.close();
                serverSocket = null;
                System.out.println("成功关闭serverSocket");
            }catch (IOException e){
                System.out.println("关闭serverSocket失败");
                e.printStackTrace();
            }
        }
        if(socketForHost != null && !socketForHost.isClosed()){
            try{
                socketForHost.close();
                socketForHost = null;
                System.out.println("成功关闭socketForHost");
            }catch (IOException e){
                System.out.println("关闭socketForHost失败");
                e.printStackTrace();
            }
        }
        if(hostInputStream != null){
            try{
                hostInputStream.close();
                hostInputStream = null;
                System.out.println("成功关闭hostInputStream");
            } catch (IOException e){
                System.out.println("关闭hostInputStream失败");
                e.printStackTrace();
            }
        }
        if(hostOutputStream != null){
            try{
                hostOutputStream.close();
                hostOutputStream = null;
                System.out.println("成功关闭hostOutputStream");
            }catch (IOException e){
                System.out.println("关闭hostOutputStream失败");
                e.printStackTrace();
            }
        }

    }

    //加入房间
    public void joinRoom(String opponentIP){
        side = Side.CLIENT;
        if(!attemptingToJoin){
            new Thread(() -> {
                attemptingToJoin = true;
                succeedInJoin = false;
                startJoinUITip();
                try{
                    Socket socket = new Socket(opponentIP, port);
                    //状态管理
                    succeedInJoin = true;
                    this.socketForClient = socket;
                    this.opponentIP = socketForClient.getInetAddress().getHostAddress();
                    //建立通信
                    clientOutputStream = new ObjectOutputStream(socketForClient.getOutputStream());
                    clientOutputStream.flush();
                    clientInputStream = new ObjectInputStream(socketForClient.getInputStream());
                    System.out.println("成功加入房间");
                    //启动通信(按照收发时序规则，客户端先收后发)
                    opponentName = (String) Objects.requireNonNull(receiveMessageFromHost()).message;
                    opponentLevel = Double.parseDouble((String) Objects.requireNonNull(receiveMessageFromHost()).message);
                    sendChatToHost(Data.data.accountInfo.user.userName);
                    sendChatToHost(String.format("%2f",Data.data.accountInfo.level));
                    System.out.println("成功建立通信");
                    //更新UI提示
                    joinThreadRunning = false;
                    synchronized (JoinRoomDialog.class){ JoinRoomDialog.class.notifyAll(); }
                    //启动长期接收线程
                    startClientMsgRcvThread();
                }catch (IOException e){
                    succeedInJoin = false;
                    attemptingToJoin = false;
                    System.out.println("加入房间失败");
                    //e.printStackTrace();
                    //更新UI提示
                    joinThreadRunning = false;
                    synchronized (JoinRoomDialog.class){ JoinRoomDialog.class.notifyAll(); }
                }
            }).start();
        }

    }
    //取消加入房间(复原变量，关闭服务和IO流)
    public void giveUpJoinRoom(){
        attemptingToJoin = false;
        succeedInJoin = false;
        joinThreadRunning = false;
        opponentIP = null;
        opponentName = null;
        synchronized (JoinRoomDialog.class){ JoinRoomDialog.class.notifyAll(); }
        if(socketForClient != null && !socketForClient.isClosed()){
            try{
                socketForClient.close();
                socketForClient = null;
                System.out.println("成功关闭socketForClient");
            } catch (IOException e) {
                System.out.println("关闭socketForClient失败");
                e.printStackTrace();
            }
        }
        if(clientInputStream != null){
            try{
                clientInputStream.close();
                clientInputStream = null;
                System.out.println("成功关闭clientInputStream");
            } catch (IOException e){
                System.out.println("关闭clientInputStream失败");
                e.printStackTrace();
            }
        }
        if(clientOutputStream != null){
            try{
                clientOutputStream.close();
                clientOutputStream = null;
                System.out.println("成功关闭clientOutputStream");
            }catch (IOException e){
                System.out.println("关闭clientOutputStream失败");
                e.printStackTrace();
            }
        }

    }

    //通信功能
    //服务端发Chat给客户端
    private void sendChatToClient(String chat){
        if(socketForHost != null && !socketForHost.isClosed()){
            if(hostOutputStream != null){
                try{
                    hostOutputStream.writeObject(new Message(Message.Type.CHAT, chat));
                    hostOutputStream.flush();
                }catch(IOException e){
                    System.out.println("服务端发送对话失败");
                    e.printStackTrace();
                }
            }else{
                System.out.println("服务端输出流被关闭，发送对话失败");
            }
        }else{
            System.out.println("Exception: 客户端已关闭，服务端发送对话失败");
            choosePartTipJLabel.setText("客户端已关闭，服务端发送失败");
        }
    }
    //服务端发心跳给客户端
    private void sendHeartBeatToClient(){
        if(hostOutputStream != null){
            try{
                hostOutputStream.writeObject(new Message(
                        Message.Type.HEARTBEAT, "HostAlive"));
                hostOutputStream.flush();
            }catch(IOException e){
                System.out.println("服务端心跳发送失败");
                e.printStackTrace();
            }
        }else{
            System.out.println("服务端输出流被关闭，发送心跳失败");
        }
    }
    //服务端发Move给客户端
    private void sendMoveToClient(Move move){
        if(socketForHost != null && !socketForHost.isClosed()) {
            if (hostOutputStream != null) {
                try {
                    hostOutputStream.writeObject(new Message(
                            Message.Type.MOVE, move));
                    hostOutputStream.flush();
                } catch (IOException e) {
                    System.out.println("服务端移动发送失败");
                    e.printStackTrace();
                }
            } else {
                System.out.println("服务端输出流被关闭，发送移动失败");
            }
        }else{
            System.out.println("Exception: 客户端已关闭，服务端发送移动失败");
            choosePartTipJLabel.setText("客户端已关闭，服务端发送失败");//此处应替换为GameWindow里的JLabel
        }
    }
    //服务端接收消息(只接收一次)
    private Message receiveMessageFromClient(){
        if(hostInputStream != null){
            try{
                return (Message) hostInputStream.readObject();
            }catch(IOException | ClassNotFoundException e){
                System.out.println("Error: 从客户端接收信息失败");
                return null;
            }
        }
        return null;
    }
    //服务端持续接收消息
    private void startHostMsgRcvThread(){
        new Thread(() -> {
            System.out.println("服务端开启心跳检测");
            int beatCount = 0;
            while(socketForHost != null && !socketForHost.isClosed()) {
                Message msg = receiveMessageFromClient();
                if (msg != null) {
                    switch (msg.type) {
                        case HEARTBEAT:  //从客户端接收心跳并在一秒后发送心跳
                            System.out.print("\rreceive ClientAlive " + beatCount++ + "  ");
                            if(CreateRoomLabel != null) CreateRoomLabel.setText(
                                    "<html>成功连接对手<br>对手名字: " + opponentName +
                                            "<br>对手IP: " + this.opponentIP +
                                            "<br>对手等级：" + opponentLevel +
                                            "<br>对方心跳：" + beatCount + "</html>");
                            if(gameWindowHearBeatTip != null) gameWindowHearBeatTip.setText("<html>" +
                                    (enemyInGame ? "对方已进入游戏" : "对方未在游戏中") +
                                    "<br>对方心跳：" + beatCount + "</html>");
                            new Thread(() -> {
                                synchronized (heartBeatLock) {
                                    try {heartBeatLock.wait(1000);} catch (InterruptedException e) {throw new RuntimeException(e);}
                                }
                                sendHeartBeatToClient();
                            }).start();
                            break;
                        case CHAT:  //消息
                            handleChatMsg(msg);
                            break;
                        case MOVE:  //走子
                            GameService.updatePieceAndRecord((Move)msg.message);
                            GameService.highlightMove((Move)msg.message);
                            break;
                    }
                }else{
                    if(CreateRoomLabel != null) CreateRoomLabel.setText("对方已中断连接，已自动关闭房间");
                    if(choosePartTipJLabel != null) choosePartTipJLabel.setText("对方已中断连接，已自动退出房间");
                    if(gameWindowHearBeatTip != null) gameWindowHearBeatTip.setText("对方已中断连接");
                    System.out.println("客户端已中断连接，即将自动关闭房间");
                    giveUpCreateRoom();
                    break;
                }
            }
        }).start();
    }
    //客户端通信
    //发送Chat给服务端
    private void sendChatToHost(String chat){
        if(socketForClient != null && !socketForClient.isClosed()){
            if(clientOutputStream != null){
                try{
                    clientOutputStream.writeObject(new Message(Message.Type.CHAT, chat));
                    clientOutputStream.flush();
                }catch(IOException e){
                    System.out.println("客户端发送对话失败");
                    e.printStackTrace();
                }
            }else{
                System.out.println("客户端输出流被关闭，发送对话失败");
            }
        }else{
            System.out.println("Exception: 服务端已关闭，客户端发送对话失败");
            choosePartTipJLabel.setText("<html><font color='red'>服务端已关闭，客户端发送失败</font>");
        }
    }
    //发送心跳给服务端
    private void sendHeartBeatToHost(){
        if(clientOutputStream != null){
            try{
                clientOutputStream.writeObject(new Message(
                        Message.Type.HEARTBEAT, "ClientAlive"));
                clientOutputStream.flush();
            }catch(IOException e){
                System.out.println("客户端发送信息失败");
                e.printStackTrace();
            }
        }else{
            System.out.println("客户端输出流被关闭，发送心跳失败");
        }
    }
    //发送Move给服务端
    private void sendMoveToHost(Move move){
        if(socketForClient != null && !socketForClient.isClosed()) {
            if (clientOutputStream != null) {
                try {
                    clientOutputStream.writeObject(new Message(Message.Type.MOVE, move));
                    clientOutputStream.flush();
                } catch (IOException e) {
                    System.out.println("客户端发送信息失败");
                    e.printStackTrace();
                }
            } else {
                System.out.println("客户端输出流被关闭，发送移动失败");
            }
        }else{
            System.out.println("Exception: 服务端已关闭，客户端发送移动失败");
            choosePartTipJLabel.setText("服务端已关闭，客户端发送失败");//此处应替换为GameWindow里的JLabel
        }
    }
    //从服务端接收消息(只接收一次)
    private Message receiveMessageFromHost(){
        if(clientInputStream != null){
            try{
                return (Message) clientInputStream.readObject();
            }catch(IOException | ClassNotFoundException e){
                System.out.println("Error: 从服务端接收信息失败");
                return null;
            }
        }
        return null;
    }
    //从服务端持续接收消息
    private void startClientMsgRcvThread(){
        new Thread(() -> {
            System.out.println("客户端开启心跳检测");
            int beatCount = 0;
            while(socketForClient != null && !socketForClient.isClosed()){
                Message msg =  receiveMessageFromHost();
                if(msg != null){
                    switch (msg.type) {
                        case HEARTBEAT : //从服务端接收心跳，在一秒后向服务端发送心跳
                            System.out.print("\rreceive HostAlive " + beatCount++ + "  ");
                            if(JoinRoomLabel != null) JoinRoomLabel.setText(
                                    "<html>成功加入房间<br>对手名字: " + opponentName +
                                            "<br>对手IP: " + this.opponentIP +
                                            "<br>对手等级：" + opponentLevel +
                                            "<br>对方心跳：" + beatCount + "</html>");
                            if(gameWindowHearBeatTip != null) gameWindowHearBeatTip.setText("<html>" +
                                    (enemyInGame ? "对方已进入游戏" : "对方未在游戏中") +
                                    "<br>对方心跳：" + beatCount + "</html>");
                            new Thread(() -> {
                                synchronized (heartBeatLock) {
                                    try {
                                        heartBeatLock.wait(1000);} catch (InterruptedException e) {throw new RuntimeException(e);}
                                }
                                sendHeartBeatToHost();
                            }).start();
                            break;
                        case CHAT:
                            handleChatMsg(msg);
                            break;
                        case MOVE:
                            GameService.updatePieceAndRecord((Move)msg.message);
                            GameService.highlightMove((Move)msg.message);
                            break;
                    }
                }else{
                    if(JoinRoomLabel != null) JoinRoomLabel.setText("对方已中断连接，已自动退出房间");
                    if(choosePartTipJLabel != null) choosePartTipJLabel.setText("对方已中断连接，已自动退出房间");
                    if(gameWindowHearBeatTip != null) gameWindowHearBeatTip.setText("对方已中断连接");
                    System.out.println("服务端已中断连接，即将自动退出房间");
                    giveUpJoinRoom();
                    break;
                }
            }
        }).start();
    }

    //向另一方发送Chat
    public void sendChatToOtherSide(String chat){
        if(side == Side.HOST) sendChatToClient(chat);
        else sendChatToHost(chat);
    }
    //向另一方发送Move
    public void sendMoveToOtherSide(Move move){
        if(side == Side.HOST) sendMoveToClient(move);
        else sendMoveToHost(move);
    }

    //选择己方势力
    public void choosePart(Side side, Part part){
        myPart = part;
        this.side = side;
        if(myPart == Part.Red) myPartLabel.setText("<html>我方：<font color='red'>红方</font></html>");
        else myPartLabel.setText("<html>我方：<font color='black'>黑方</font></html>");
        if(side == Side.HOST)sendChatToClient("choose " + part);
        else sendChatToHost("choose " + part);
    }

    //随机选择势力
    public void randomPart(Side side){
        myPart = Part.values()[(int)(Math.random() * 2)];
        enemyPart = Part.getOpposite(myPart);
        this.side = side;
        if(myPart == Part.Red) {
            myPartLabel.setText("<html>我方：<font color='red'>红方</font></html>");
            enemyPartLabel.setText("<html>对方：<font color='black'>黑方</font></html>");
        }else {
            myPartLabel.setText("<html>我方：<font color='black'>黑方</font></html>");
            enemyPartLabel.setText("<html>对方：<font color='red'>红方</font></html>");
        }
        if(side == Side.HOST) sendChatToClient("random choose " + myPart);
        else sendChatToHost("random choose " + myPart);
    }

    //启动游戏之前检查双方势力
    public boolean checkPart(){
        if(myPart == null || enemyPart == null){
            choosePartTipJLabel.setText("双方都必须选择势力");
            return false;
        }else if(myPart == enemyPart){
            choosePartTipJLabel.setText("双方选择的势力不能相同");
            return false;
        }else if(gameComeEnd && enemyInGame){
            choosePartTipJLabel.setText("<html>对方还没退出游戏<br>暂时不能发起对战</html>");
            return false;
        }else{
            choosePartTipJLabel.setText("");
            iInGame = true;
            gameComeEnd = false;
            sendChatToOtherSide("hasEnteredGame");
            return true;
        }
    }

    //处理Chat消息
    private void handleChatMsg(Message msg) {
        switch ((String)msg.message) {
            case "choose Red" -> {
                if(enemyPartLabel != null) enemyPartLabel.setText("<html>对方：<font color='red'>红方</font></html>");
                enemyPart = Part.Red;
            }
            case "choose Black" -> {
                if(enemyPartLabel != null) enemyPartLabel.setText("<html>对方：<font color='black'>黑方</font></html>");
                enemyPart = Part.Black;
            }
            case "random choose Red" -> {
                enemyPart = Part.Red;
                myPart = Part.Black;
                if(enemyPartLabel != null) enemyPartLabel.setText("<html>对方：<font color='red'>红方</font></html>");
                if(myPartLabel != null) myPartLabel.setText("<html>我方：<font color='black'>黑方</font></html>");
            }
            case "random choose Black" -> {
                enemyPart = Part.Black;
                myPart = Part.Red;
                if(enemyPartLabel != null) enemyPartLabel.setText("<html>对方：<font color='black'>黑方</font></html>");
                if(myPartLabel != null) myPartLabel.setText("<html>我方：<font color='red'>红方</font></html>");
            }
            case "surrender" -> {
                gameComeEnd = true;
                if(enemyPart == Part.Red) GameService.gameRecord.listOfState.add(State.Red_Surrender);
                else GameService.gameRecord.listOfState.add(State.Black_Surrender);
                GameService.gameContentPaneListener.update();
                GameService.listeners.forEach(GameService.PieceInnerListener::toInActivateAll);
            }
            case "hasEnteredGame" -> {
                gameComeEnd = false;
                enemyInGame = true;
                if(!iInGame && choosePartTipJLabel != null) choosePartTipJLabel.setText("对方已开始游戏，请尽快进入游戏");
                if(iInGame && !State.isOver(GameService.gameRecord.listOfState.getLast())) {
                    for(Piece piece : Piece.pieceList){
                        if(piece != Piece.Null_Piece) piece.pieceComponent.setActive(myPart == Part.Red && piece.part == Part.Red);
                    }
                }
            }
            case "hasExistedGame" -> {
                enemyInGame = false;
                gameComeEnd = iInGame;
            }
        }
    }
    //建立连接过程中的UI提示(服务端)
    private void startConnectUITip(){
        connectThreadRunning = true;
        new Thread(() -> {
            while(true){
                if(!connectThreadRunning) break;
                CreateRoomLabel.setText("成功创建房间，正在等待对手连接");
                connectThreadWait(300);
                if(!connectThreadRunning) break;
                CreateRoomLabel.setText("成功创建房间，正在等待对手连接.");
                connectThreadWait(300);
                if(!connectThreadRunning) break;
                CreateRoomLabel.setText("成功创建房间，正在等待对手连接..");
                connectThreadWait(300);
                if(!connectThreadRunning) break;
                CreateRoomLabel.setText("成功创建房间，正在等待对手连接...");
                connectThreadWait(400);
            }
            if(!succeedInCreate) CreateRoomLabel.setText("创建房间失败");
            else if(!succeedInConnect) CreateRoomLabel.setText("连接对手失败");
            else CreateRoomLabel.setText(
                        "<html>成功连接对手<br>对手名字: " + opponentName +
                                "<br>对手IP: " + opponentIP +
                                "<br>对手等级：" + opponentLevel +
                                "<br>对方心跳：</html>");
        }).start();
    }
    //建立连接过程中的UI提示(客户端)
    private void startJoinUITip(){
        joinThreadRunning = true;
        new Thread(() -> {
            while(true){
                if(!joinThreadRunning) break;
                JoinRoomLabel.setText("正在加入房间");
                joinThreadWait(300);
                if(!joinThreadRunning) break;
                JoinRoomLabel.setText("正在加入房间.");
                joinThreadWait(300);
                if(!joinThreadRunning) break;
                JoinRoomLabel.setText("正在加入房间..");
                joinThreadWait(300);
                if(!joinThreadRunning) break;
                JoinRoomLabel.setText("正在加入房间...");
                joinThreadWait(400);
            }
            if(succeedInJoin) JoinRoomLabel.setText(
                    "<html>成功加入房间<br>对手名字: " + opponentName +
                            "<br>对手IP: " + this.opponentIP +
                            "<br>对手等级：" + opponentLevel +
                            "<br>对方心跳：</html>");
            else JoinRoomLabel.setText("加入房间失败");
        }).start();
    }
    //其他微功能
    //获取本机IP
    public String getLocalIP(){
        try {
            return InetAddress.getLocalHost().getHostAddress();
        } catch (UnknownHostException e) {
            return null;
        }
    }
    //服务端等待
    private void connectThreadWait(int time){
        synchronized (CreateRoomDialog.class){
            try {CreateRoomDialog.class.wait(time);} catch (InterruptedException _) {}
        }
    }
    //客户端等待
    private void joinThreadWait(int time){
        synchronized (JoinRoomDialog.class){
            try {JoinRoomDialog.class.wait(time);} catch (InterruptedException _) {}
        }
    }
    //注册JLabel
    public void initCreateRoomLabel(JLabel jLabel){
        CreateRoomLabel = jLabel;
    }
    public void initJoinRoomLabel(JLabel jLabel){
        JoinRoomLabel = jLabel;
    }
    public void initMyPartLabel(JLabel jLabel){
        myPartLabel = jLabel;
    }
    public void initEnemyPartLabel(JLabel jLabel){
        enemyPartLabel = jLabel;
    }
    public void initChoosePartTipLabel(JLabel jLabel){
        choosePartTipJLabel = jLabel;
    }
    public void initGammeWindowHeartBeatTip(JLabel jLabel){
        gameWindowHearBeatTip = jLabel;
    }
    //是否成功连接客户端
    public boolean isSucceedInConnect(){
        return succeedInConnect;
    }
    //是否成功加入房间
    public boolean isSucceedInJoin(){
        return succeedInJoin;
    }
    public Part getMyPart(){
        return myPart;
    }
    public Part getEnemyPart(){
        return enemyPart;
    }
    public boolean isEnemyInGame(){
        return enemyInGame;
    }
    //退出游戏
    public void existGame(){
        sendChatToOtherSide("hasExistedGame");
        iInGame = false;
    }
    public String getOpponentName(){
        return opponentName;
    }
    public double getOpponentLevel(){
        return opponentLevel;
    }
    public boolean isGameComeEnd(){
        return gameComeEnd;
    }
    public void setGameComeEnd(boolean gameComeEnd){
        this.gameComeEnd = gameComeEnd;
    }

    //信息类型
    public record Message(Type type, Object message) implements Serializable {
        public enum Type implements Serializable {
            HEARTBEAT,     // 连接情况心跳检测
            MOVE,          // 落子/走子
            CHAT           // 文本消息
        }
    }

    public enum Side{
        HOST,
        CLIENT
    }
}
