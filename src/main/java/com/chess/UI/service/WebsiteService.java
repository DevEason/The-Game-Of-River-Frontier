package com.chess.UI.service;

import com.chess.UI.dialog.DialogForWebsite.CreateRoomDialog;
import com.chess.UI.dialog.DialogForWebsite.JoinRoomDialog;

import javax.swing.*;
import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;

public class WebsiteService extends AbstractService {

    private boolean attemptingToCreate = false;
    private boolean succeedInCreate = false;
    private boolean succeedInConnect = false;
    private boolean connectThreadRunning = false;
    private JLabel CreateRoomLabel;
    private ServerSocket serverSocket;
    private Socket socketForHost;

    private boolean attemptingToJoin = false;
    private boolean succeedInJoin = false;
    private boolean joinThreadRunning = false;
    private JLabel JoinRoomLabel;
    private Socket socketForClient;

    private final int port = 8088;

    //创建房间
    public String getIP(){
        try {
            java.net.InetAddress inetAddress = java.net.InetAddress.getLocalHost();
            return inetAddress.getHostAddress();
        } catch (java.net.UnknownHostException e) {
            return null;
        }
    }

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
                            CreateRoomLabel.setText("成功创建房间，正在等待对手连接..");
                            connectThreadWait(400);
                        }
                    }).start();
                    this.socketForHost = serverSocket.accept();
                    connectThreadRunning = false;
                    synchronized (CreateRoomDialog.class){ CreateRoomDialog.class.notifyAll(); }
                    System.out.println("成功连接对手：" + socketForHost.getInetAddress());
                    synchronized (CreateRoomDialog.class){ CreateRoomLabel.setText(
                            "<html>成功连接对手：<br>" + socketForHost.getInetAddress() + "</html>"); }
                    succeedInConnect = true;
                }catch (IOException e){
                    succeedInCreate = false;
                    connectThreadRunning = false;
                    synchronized (CreateRoomDialog.class){ CreateRoomDialog.class.notifyAll(); }
                    System.out.println("创建房间失败");
                    //synchronized (CreateRoomDialog.class){ CreateRoomLabel.setText("创建房间失败"); }
                    e.printStackTrace();
                }
            }).start();
        }
    }

    public void giveUpCreateRoom(){
        attemptingToCreate = false;
        succeedInCreate = false;
        connectThreadRunning = false;
        succeedInConnect = false;
        synchronized (CreateRoomDialog.class){ CreateRoomDialog.class.notifyAll(); }
        synchronized (CreateRoomDialog.class){ CreateRoomLabel.setText("取消"); }
        if(socketForHost != null && !socketForHost.isClosed()){
            try{
                socketForHost.close();
                System.out.println("close socketForHost Successfully");
            }catch (IOException e){
                e.printStackTrace();
            }
        }
        if(serverSocket != null && !serverSocket.isClosed()){
            try{
                serverSocket.close();
                System.out.println("close serverSocket Successfully");
            }catch (IOException e){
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
                }).start();
                try(Socket socket = new Socket(opponentIP, port)){
                    joinThreadRunning = false;
                    synchronized (JoinRoomDialog.class){ JoinRoomDialog.class.notifyAll(); }
                    System.out.println("成功加入房间");
                    synchronized (JoinRoomDialog.class){ JoinRoomLabel.setText("成功加入房间"); }
                    this.socketForClient = socket;
                    succeedInJoin = true;
                }catch (IOException e){
                    succeedInJoin = false;
                    joinThreadRunning = false;
                    synchronized (JoinRoomDialog.class){ JoinRoomDialog.class.notifyAll(); }
                    System.out.println("加入房间失败");
                    synchronized (JoinRoomDialog.class){ JoinRoomLabel.setText("加入失败"); }
                    e.printStackTrace();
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
                System.out.println("close socketForClient for client Successfully");
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
    }


    //其他微功能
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

    public boolean isSucceedInCreate(){
        return succeedInCreate;
    }

    public boolean isSucceedInConnect(){
        return succeedInConnect;
    }

    public boolean isSucceedInJoin(){
        return succeedInJoin;
    }

    public ServerSocket getServerSocket() {
        return serverSocket;
    }

    public Socket getSocketForHost(){
        return socketForHost;
    }

    public Socket getSocketForClient() {
        return socketForClient;
    }
}
