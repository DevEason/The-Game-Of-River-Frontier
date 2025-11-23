package com.chess.UI.service;

import com.chess.Game.Data;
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
        System.out.println("------对"+userName+"进行登录验证------");
        if(userName == null || userName.isEmpty()){
            System.out.println("用户名为空，登录失败");
            showTipDialog("用户名不能为空，请重新登录",new String[]{"知道了"},parent);
            return false;
        }
        System.out.println("确认用户名非空");
        if(!new File("user/"+userName).exists()) {
            System.out.println(userName+"用户不存在");
            showTipDialog(userName+"不存在，请注册一个",new String[]{"注册","取消"},parent);
            return false;
        }
        System.out.println(userName+"的文件夹存在");
        if(!new File("user/"+userName+"/data").exists()){
            //这一步其实就是要删除文件，但是delete方法返回的是boolean，不得不套if
            if(new File("user/"+userName).delete()) System.out.println("已成功删除"+userName+"的空目录");
            showTipDialog(
            userName+"的data文件因未知原因被删除，导致用户数据丢失。已自动删除该用户，请重新注册",new String[]{"注册","取消"},parent);
            return false;
        }
        System.out.println(userName+"的data文件存在");
        //如果data文件被损坏，那么loadData过程中的反序列化可能会失败，通过try-catch Exception来判断
        if(!DataManager.loadData(userName)){
            System.out.println(userName+"的data被修改或破坏，正在删除该账户");
            //File的delete()方法只能删除文件或者空目录，所以需要用&&连接两个删除行为
            if((new File("user/"+userName+"/data").delete()) &&
                new File("user/"+userName).delete()) System.out.println("已成功删除"+userName+"的data文件和账户文件夹");
            showTipDialog(
            userName+"的data文件已被修改或破坏，导致用户数据丢失，已自动删除该用户，请重新注册",new String[]{"注册","取消"},parent);
            return false;
        }
        System.out.println(userName+"的data文件未被破坏");
        if(!Data.data.accountInfo.user.password.equals(password)){
            System.out.println("密码错误，登录失败");
            showTipDialog("密码错误，请重新输入密码",new String[]{"知道了"},parent);
            return false;
        }
        System.out.println(userName+"验证通过，成功登录");
        //选做：为了万无一失，还需要判断备份在另一个位置的data文件与读取出的data对象是否相同，
        //但是经过测试，我发现即使删除一个字符也会反序列化失败导致loadData(userName)返回false
        //所以基本不需要另外备份data文件
        return true;
    }

    public boolean registerJudge(String userName, String password1, String password2, AbstractDialog<?> parent){
        System.out.println("------对"+userName+"进行注册验证------");
        if(userName == null || userName.isEmpty()){
            System.out.println("用户名为空，注册失败");
            showTipDialog("用户名不能为空，请重新注册",new String[]{"知道了"},parent);
            return false;
        }
        System.out.println("确认用户名非空");
        if(new File("user/"+userName).exists()) {
            System.out.println(userName+"用户已存在，注册失败");
            showTipDialog(userName+"已存在，请直接登录", new String[]{"登录","取消"},parent);
            return false;
        }
        System.out.println("确认"+userName+"的文件夹不存在");
        if(!password1.equals(password2)) {
            System.out.println("两次输入的密码不同，注册失败");
            showTipDialog("两次密码必须相同，请重新注册",new String[]{"知道了"},parent);
            return false;
        }
        System.out.println("确认两次输入的密码相同");
        if(password1.isEmpty()){
            System.out.println("密码为空，正在让用户确认是否设置密码...");
            int option = JOptionPane.showOptionDialog(parent,
                    "密码为空，意味着任何人都能轻易登录你的账号，是否设置密码？","提示",
                    JOptionPane.YES_NO_OPTION,JOptionPane.INFORMATION_MESSAGE,
                    icon, new String[]{"设置密码","就不设置密码"},"设置密码");
            if(option == JOptionPane.YES_OPTION) {
                System.out.println("用户选择了设置密码，本次注册取消");
                return false;
            }
            System.out.println("用户很有勇气，选择了不设置密码。。。");
        }
        System.out.println("确认"+userName+"符合注册条件，开始创建"+userName+"的data文件...");
        return true;
    }

    private void showTipDialog(String message, String[] optionList, AbstractDialog<?> parent){
        int option = JOptionPane.showOptionDialog(parent,
                message,"提示", JOptionPane.YES_NO_OPTION,JOptionPane.INFORMATION_MESSAGE,
                icon, optionList,optionList[0]);
        if((optionList[0].equals("登录") || optionList[0].equals("注册"))&& option == JOptionPane.YES_OPTION){
            parent.closeDialog();
            new LoginOrRegisterDialog((AbstractWindow<?>) parent.getParent(),optionList[0]).openDialog();
        }
    }

}