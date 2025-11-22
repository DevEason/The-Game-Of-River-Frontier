package com.chess.UI.service;

import com.chess.Game.DataManager;
import com.chess.UI.dialog.AbstractDialog;
import com.chess.UI.dialog.LoginOrRegisterDialog;
import com.chess.UI.window.AbstractWindow;

import javax.swing.*;
import java.awt.*;
import java.io.File;
import java.util.Objects;

public class AccountService extends AbstractService{
    ImageIcon icon = new ImageIcon(new ImageIcon(Objects.requireNonNull(
        getClass().getResource("/image/sad.png"))).
        getImage().getScaledInstance(50,50,Image.SCALE_SMOOTH));
    public boolean loginJudge(String userName, String password, AbstractDialog<?> parent){
        if(!new File("user/"+userName).exists()) {
            showOptionDialogWhenLoginFail(userName+"不存在，请注册一个",parent);
            return false;
        }
        if(!new File("user/"+userName+"/data").exists()){
            //这一步其实就是要删除文件，但是delete方法返回的是boolean，不得不套if
            if(new File("user/"+userName).delete()) System.out.println("已成功删除"+userName+"的空目录");
            showOptionDialogWhenLoginFail(
            userName+"的data文件因未知原因被删除，导致用户数据丢失。已自动删除该用户，请重新注册",parent);
            return false;
        }
        //如果data文件被损坏，那么loadData过程中的反序列化可能会失败，通过try-catch Exception来判断
        if(!DataManager.loadData(userName)){
            //File的delete()方法只能删除文件或者空目录，所以需要用&&连接两个删除行为
            if((new File("user/"+userName+"/data").delete()) &&
                new File("user/"+userName).delete()) System.out.println("已成功删除"+userName+"的空目录");
            showOptionDialogWhenLoginFail(
            userName+"的data文件已被修改或破坏，导致用户数据丢失，已自动删除该用户，请重新注册",parent);
            return false;
        }
        if(!DataManager.data.accountInfo.user.password.equals(password)){
            int option = JOptionPane.showOptionDialog(parent,
                    "密码错误，请重新输入密码","提示", JOptionPane.YES_NO_OPTION,JOptionPane.INFORMATION_MESSAGE,             // 消息类型
                    icon,new String[]{"知道了"},"知道了");
            return false;
        }
        //选做：为了万无一失，还需要判断备份在另一个位置的data文件与读取出的data对象是否相同，
        //但是经过测试，我发现即使删除一个字符也会反序列化失败导致loadData(userName)返回false
        //所以基本不需要另外备份data文件
        return true;
    }

    private void showOptionDialogWhenLoginFail(String message, AbstractDialog<?> parent){
        int option = JOptionPane.showOptionDialog(parent,
                message,"提示", JOptionPane.YES_NO_OPTION,JOptionPane.INFORMATION_MESSAGE,             // 消息类型
                icon, new String[]{"点击注册", "取消"},"点击注册");
        if(option == JOptionPane.YES_OPTION){
            parent.closeDialog();
            new LoginOrRegisterDialog((AbstractWindow<?>) parent.getParent(),"注册").openDialog();
        }
    }

    public boolean registerJudge(String userName, String password1, String password2, AbstractDialog<?> parent){

        return true;
    }
}