package com.chess.Game;

import com.chess.AccountInfo.AccountInfo;
import com.chess.AccountInfo.LAN;
import com.chess.AccountInfo.Skin;
import com.chess.AccountInfo.User;

import java.io.*;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.ArrayList;

/**
 *<p> 1. {@code DataManager}是{@code Data}类的管理器
 *<p> 负责棋局创建与初始化（创建新的{@code GameRecord}对象并存储到{@code List<GameRecord>}中）
 *<p> 棋局保存、加载、数据管理
 *<p> 2. 辨析
 *<p> {@code DataManager}是数据管家和搬运工，在内存和硬盘之间搬运各个账户的{@code Data}对象
 *<p> {@code Data}每一个账户都有且仅有一个的数据对象
 *<p> └──{@code AccountInfo}是<b>账户信息</b>与<b>全局设置</b>
 *<p> └──{@code List<GameRecord>}是所有棋局的数据集合
 *<p> <pre>    └──{@code GameRecord}是一盘棋的数据池
 *        └──{@code List<Move>}一盘棋所有走子情况的集合
 *            └──{@code Move}是一步走子的情况
 * @author Eason
 */
public class DataManager {
    //data对象是当前用户的所有数据
    //data对象设为公开且静态以后，可以在任何地方通过DataManager.data进行读写
    //相应地，listOfGameRecord和accountInfo就不需要getter和setter了
    //直接DataManager.data.listOfGameRecord读写listOfGameRecord
    //直接DataManager.Data.accountInfo读写accountInfo

    public static Data data;

    //单例模式，DataManager是工具类，一个足矣（甚至一个都不需要，后续如果真的完全不用，就直接去除下方三行代码）
//    static DataManager INSTANCE = new DataManager();
//    private DataManager(){}
//    public static DataManager getDataManager(){return INSTANCE;}

    //初始化data
    static{
        data = new Data();
        data.accountInfo = new AccountInfo();
        data.accountInfo.user = new User();
        data.accountInfo.lan = new LAN();
        /*data.accountInfo.skin是枚举类型，无需创建对象*/
        data.listOfGameRecord = new ArrayList<>();
    }

    //注册账户时，成功验证是新账户之后调用initData
    public static void initData(String userName, String password) {
        try{
            System.out.println("正在尝试新建"+userName+"的文件夹...");
            Files.createDirectories(new File("user/"+userName).toPath());
            System.out.println("成功新建"+userName+"的文件夹");
            System.out.println("正在尝试新建"+userName+"的data文件");
            Files.createFile(new File("user/"+userName+"/data").toPath());
            System.out.println("成功新建"+userName+"的Data文件");
            System.out.println("正在初始化"+userName+"数据...");
            data.accountInfo.user.userName = userName;
            data.accountInfo.user.password = password;
            saveData();
            System.out.println("初始化"+userName+"数据成功");
            System.out.println(userName+"注册成功");
        }catch(IOException e){
            System.out.println("出错，异常信息如下：");
            e.printStackTrace(System.err);
        }
    }

    public static boolean loadData(String userName) {
        try{
            System.out.println("正在尝试加载账户"+userName+"的数据...");
            ObjectInputStream objectInputStream = new ObjectInputStream(
                    Files.newInputStream(new File("user/"+userName+"/data").toPath()));
            data = (Data) objectInputStream.readObject();
            objectInputStream.close();
            System.out.println("成功从user/"+userName+"/data中加载数据");
            return true;
        }catch(Exception e){
            System.out.println("加载数据异常，"+userName+"的data文件已被修改或破坏。错误信息如下:");
            e.printStackTrace(System.err);
            System.out.println("返回false");
            return false;
        }

    }

    public static void saveData(){
        try{
            System.out.println("正在尝试保存当前账户的数据...");
            String userName = data.accountInfo.user.userName;
            ObjectOutputStream objectOutputStream = new ObjectOutputStream(
            Files.newOutputStream(new File(
                "user/"+userName+"/data").toPath()));
            objectOutputStream.writeObject(data);
            objectOutputStream.flush();
            System.out.println("成功保存数据，把"+userName+"的数据保存到了user/"+userName+"/data");
        } catch (Exception e) {
            System.out.println("保存数据异常，错误信息如下:");
            e.printStackTrace(System.err);
        }
    }

    //内部枚举类，但是可以通过类名被外部访问
    public enum DataExceptionType {
        UserNotFound,
        OnlyDataNotFound,
        DataBeDamaged
    }
}
