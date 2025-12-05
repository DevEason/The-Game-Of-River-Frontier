package com.chess.UI.service;

import com.chess.Game.Data;
import com.chess.Game.GameRecord.Move;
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

    private boolean attemptingToCreate = false;
    private boolean succeedInCreate = false;
    private boolean succeedInConnect = false;
    private boolean connectThreadRunning = false;
    private JLabel CreateRoomLabel;
    private ServerSocket serverSocket;
    private Socket socketForHost;
    private ObjectInputStream hostInputStream;
    private ObjectOutputStream hostOutputStream;
    private boolean hostMsgRcvThreadRunning = false;

    private boolean attemptingToJoin = false;
    private boolean succeedInJoin = false;
    private boolean joinThreadRunning = false;
    private JLabel JoinRoomLabel;
    private Socket socketForClient;
    private ObjectInputStream clientInputStream;
    private ObjectOutputStream clientOutputStream;
    private boolean clientMsgRcvThreadRunning = false;

    private final int port = 8088;
    private String opponentIP;
    private String opponentName;

    //创建房间
    public void createRoom(){
        if(!attemptingToCreate){
            attemptingToCreate = true;
            succeedInCreate = false;
            CreateRoomLabel.setText("成功创建房间，正在等待对手连接");
            new Thread(() -> {
                try(ServerSocket serverSocket = new ServerSocket(port)){
                    succeedInCreate = true;
                    this.serverSocket = serverSocket;
                    connectThreadRunning = true;
                    new Thread(() -> {
                        while(connectThreadRunning){
                            CreateRoomLabel.setText("成功创建房间，正在等待对手连接");
                            connectThreadWait(300);
                            CreateRoomLabel.setText("成功创建房间，正在等待对手连接.");
                            connectThreadWait(300);
                            CreateRoomLabel.setText("成功创建房间，正在等待对手连接..");
                            connectThreadWait(300);
                            CreateRoomLabel.setText("成功创建房间，正在等待对手连接...");
                            connectThreadWait(400);
                        }
                        if(!succeedInCreate) CreateRoomLabel.setText("创建房间失败");
                        else if(!succeedInConnect) CreateRoomLabel.setText("连接对手失败");
                        else CreateRoomLabel.setText(
                                "<html>成功连接对手<br>对手名字: " + opponentName +
                                        "<br>对手IP: " + opponentIP + "</html>");
                    }).start();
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
                        opponentName = (String) Objects.requireNonNull(receiveMessageFromClient()).message;
                    }catch(IOException e){
                        succeedInConnect = false;
                        System.out.println("连接对手失败");
                        e.printStackTrace();
                    }
                    //更新UI提示
                    connectThreadRunning = false;
                    synchronized (CreateRoomDialog.class){ CreateRoomDialog.class.notifyAll(); }
                    //持续向客户端发送心跳
                    new Thread(() -> {
                        while (! socketForHost.isClosed()){
                            sendHeartBeatToClient();
                            try{Thread.sleep(3000);} catch (InterruptedException e) {
                                throw new RuntimeException(e);
                            }
                        }
                    }).start();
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

    public void giveUpCreateRoom(){
        attemptingToCreate = false;
        succeedInCreate = false;
        connectThreadRunning = false;
        succeedInConnect = false;
        opponentIP = null;
        synchronized (CreateRoomDialog.class){ CreateRoomDialog.class.notifyAll(); }
        synchronized (CreateRoomDialog.class){ CreateRoomLabel.setText("取消"); }
        if(serverSocket != null && !serverSocket.isClosed()){
            try{
                serverSocket.close();
                serverSocket = null;
                System.out.println("close serverSocket Successfully");
            }catch (IOException e){
                System.out.println("fail to close serverSocket");
                e.printStackTrace();
            }
        }
        if(socketForHost != null && !socketForHost.isClosed()){
            try{
                socketForHost.close();
                socketForHost = null;
                System.out.println("close socketForHost Successfully");
            }catch (IOException e){
                System.out.println("fail to close socketForHost");
                e.printStackTrace();
            }
        }
        if(hostInputStream != null){
            try{
                hostInputStream.close();
                hostInputStream = null;
                System.out.println("close hostInputStream Successfully");
            } catch (IOException e){
                System.out.println("fail to close hostInputStream");
                e.printStackTrace();
            }
        }
        if(hostOutputStream != null){
            try{
                hostOutputStream.close();
                hostOutputStream = null;
                System.out.println("close hostOutputStream successfully");
            }catch (IOException e){
                System.out.println("fail to close hostOutputStream");
                e.printStackTrace();
            }
        }

    }

    //加入房间
    public void joinRoom(String opponentIP){
        if(!attemptingToJoin){
            new Thread(() -> {
                attemptingToJoin = true;
                succeedInJoin = false;
                joinThreadRunning = true;
                new Thread(() -> {
                    while(joinThreadRunning){
                        JoinRoomLabel.setText("正在加入房间");
                        joinThreadWait(300);
                        JoinRoomLabel.setText("正在加入房间.");
                        joinThreadWait(300);
                        JoinRoomLabel.setText("正在加入房间..");
                        joinThreadWait(300);
                        JoinRoomLabel.setText("正在加入房间...");
                        joinThreadWait(400);
                    }
                    if(succeedInJoin) JoinRoomLabel.setText(
                            "<html>成功加入房间<br>对手IP对手名字: " + opponentName +
                                    "<br>对手IP: " + opponentIP + "</html>");
                    else JoinRoomLabel.setText("加入房间失败");
                }).start();
                try(Socket socket = new Socket(opponentIP, port)){
                    //状态管理
                    succeedInJoin = true;
                    this.opponentIP = opponentIP;
                    //建立通信
                    this.socketForClient = socket;
                    clientOutputStream = new ObjectOutputStream(socketForClient.getOutputStream());
                    clientOutputStream.flush();
                    clientInputStream = new ObjectInputStream(socketForClient.getInputStream());
                    System.out.println("成功加入房间");
                    //启动通信(按照收发时序规则，客户端先收后发)
                    opponentName = (String) Objects.requireNonNull(receiveMessageFromHost()).message;
                    sendChatToHost(Data.data.accountInfo.user.userName);
                    System.out.println("成功建立通信");
                    //更新UI提示
                    joinThreadRunning = false;
                    synchronized (JoinRoomDialog.class){ JoinRoomDialog.class.notifyAll(); }
                    startHostMsgRcvThread();
                }catch (IOException e){
                    succeedInJoin = false;
                    attemptingToJoin = false;
                    System.out.println("加入房间失败");
                    e.printStackTrace();
                    //更新UI提示
                    joinThreadRunning = false;
                    synchronized (JoinRoomDialog.class){ JoinRoomDialog.class.notifyAll(); }
                }
            }).start();
        }

    }
    public void giveUpJoinRoom(){
        attemptingToJoin = false;
        succeedInJoin = false;
        joinThreadRunning = false;
        synchronized (JoinRoomDialog.class){ JoinRoomDialog.class.notifyAll(); }
        synchronized (JoinRoomDialog.class){ JoinRoomLabel.setText("取消"); }
        if(socketForClient != null && !socketForClient.isClosed()){
            try{
                socketForClient.close();
                socketForClient = null;
                System.out.println("close socketForClient for client Successfully");
            } catch (IOException e) {
                System.out.println("fail to close socketForClient");
                e.printStackTrace();
            }
        }
        if(clientInputStream != null){
            try{
                clientInputStream.close();
                clientInputStream = null;
                System.out.println("close clientInputStream Successfully");
            } catch (IOException e){
                System.out.println("fail to close clientInputStream");
                e.printStackTrace();
            }
        }
        if(clientOutputStream != null){
            try{
                clientOutputStream.close();
                clientOutputStream = null;
                System.out.println("close clientOutputStream successfully");
            }catch (IOException e){
                System.out.println("fail to close clientOutputStream");
                e.printStackTrace();
            }
        }

    }

    //通信功能
    //服务端
    private void sendChatToClient(String chat){
        if(hostOutputStream != null){
            try{
                hostOutputStream.writeObject(new Message(Message.Type.CHAT, chat));
                hostOutputStream.flush();
            }catch(IOException e){
                System.out.println("服务端发送信息失败");
                e.printStackTrace();
            }
        }
    }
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
        }
    }
    private void sendMoveToClient(Move move){
        if(hostOutputStream != null){
            try{
                hostOutputStream.writeObject(new Message(
                        Message.Type.MOVE, move));
                hostOutputStream.flush();
            }catch(IOException e){
                System.out.println("服务端移动发送失败");
                e.printStackTrace();
            }
        }
    }
    private Message receiveMessageFromClient(){
        if(hostInputStream != null){
            try{
                return (Message) hostInputStream.readObject();
            }catch(IOException | ClassNotFoundException e){
                System.out.println("从客户端接收信息失败");
                e.printStackTrace();
                return null;
            }
        }
        return null;
    }
    private void startHostMsgRcvThread(){
        hostMsgRcvThreadRunning = true;
        new Thread(() -> {
            while(hostMsgRcvThreadRunning) {
                Message message = receiveMessageFromHost();
                if (message != null) {
                    switch (message.type) {
                        case Message.Type.HEARTBEAT:

                            break;
                        case Message.Type.MOVE:

                            break;
                        case Message.Type.CHAT:

                            break;
                        default:
                            break;
                    }
                }
            }
        }).start();
    }
    //客户端
    private void sendChatToHost(String chat){
        if(clientOutputStream != null){
            try{
                clientOutputStream.writeObject(new Message(Message.Type.CHAT, chat));
                clientOutputStream.flush();
            }catch(IOException e){
                System.out.println("客户端发送信息失败");
                e.printStackTrace();
            }
        }
    }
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
        }
    }
    private void sendMoveToHost(Move move){
        if(clientOutputStream != null){
            try{
                clientOutputStream.writeObject(new Message(Message.Type.MOVE, move));
                clientOutputStream.flush();
            }catch(IOException e){
                System.out.println("客户端发送信息失败");
                e.printStackTrace();
            }
        }
    }
    private Message receiveMessageFromHost(){
        if(clientInputStream != null){
            try{
                return (Message) clientInputStream.readObject();
            }catch(IOException | ClassNotFoundException e){
                System.out.println("从服务端接收信息失败");
                e.printStackTrace();
                return null;
            }
        }
        return null;
    }

    //其他微功能
    public String getLocalIP(){
        try {
            return InetAddress.getLocalHost().getHostAddress();
        } catch (UnknownHostException e) {
            return null;
        }
    }

    private void connectThreadWait(int time){
        synchronized (CreateRoomDialog.class){
            try {CreateRoomDialog.class.wait(time);} catch (InterruptedException _) {}
        }
    }

    private void joinThreadWait(int time){
        synchronized (JoinRoomDialog.class){
            try {JoinRoomDialog.class.wait(time);} catch (InterruptedException _) {}
        }
    }

    public void initCreateRoomLabel(JLabel jLabel){
        CreateRoomLabel = jLabel;
    }

    public void initJoinRoomLabel(JLabel jLabel){
        JoinRoomLabel = jLabel;
    }

    public boolean isSucceedInConnect(){
        return succeedInConnect;
    }

    public boolean isSucceedInJoin(){
        return succeedInJoin;
    }

    //信息类型
    public static class Message implements Serializable {
        public enum Type implements Serializable{
            HEARTBEAT,     // 连接情况心跳检测
            MOVE,          // 落子/走子
            CHAT           // 文本消息
        }

        public final Type type;
        public final Object message;

        public Message(Type type, Object message) {
            this.type = type;
            this.message = message;
        }
    }
}
