package com.chess.UI.service;

import com.chess.Game.Data;
import com.chess.Game.DataManager;
import com.chess.UI.dialog.AbstractDialog;
import com.chess.UI.dialog.DialogForAccount.LoginOrRegisterDialog;
import com.chess.UI.window.AbstractWindow;

import javax.swing.*;
import java.awt.*;
import java.io.IOException;
import java.nio.file.FileAlreadyExistsException;
import java.nio.file.Path;

public class AccountService extends AbstractService{
    public static ImageIcon icon = new ImageIcon(Toolkit.getDefaultToolkit().
            getImage(AccountService.class.getClassLoader().
                    getResource("image/sad.png")).
            getScaledInstance(50,50,Image.SCALE_SMOOTH));

    //登录
    public boolean loginJudge(String userName, String password, AbstractDialog<?> parent){
        if (!DataManager.isValidUserName(userName)) {
            showTipDialog("请输入有效的用户名", new String[]{"知道了"}, parent);
            return false;
        }
        if (!DataManager.accountExists(userName)) {
            showTipDialog("找不到账号。已有旧版账号可使用「导入旧存档」。", new String[]{"注册", "取消"}, parent, userName);
            return false;
        }
        try {
            if (!DataManager.login(userName, password)) {
                showTipDialog("密码错误，请重新输入密码", new String[]{"知道了"}, parent);
                return false;
            }
            return true;
        } catch (IOException | ClassNotFoundException | RuntimeException e) {
            System.err.println("读取账户存档失败：" + e);
            showTipDialog("无法读取账号存档。原有文件已保留，请检查文件或从备份恢复。", new String[]{"知道了"}, parent);
            return false;
        }
    }

    public boolean importAccount(Path oldFile, String userName, String password, AbstractDialog<?> parent) {
        if (DataManager.accountExists(userName)) {
            showTipDialog("此用户名已存在。请登录该账号，或填写其他用户名后再导入。", new String[]{"知道了"}, parent);
            return false;
        }
        try {
            if (DataManager.importAccount(oldFile, userName, password)) return true;
            showTipDialog("旧账号密码错误，请填写旧版账号使用的密码。", new String[]{"知道了"}, parent);
        } catch (FileAlreadyExistsException e) {
            showTipDialog("此用户名已存在，现有存档已保留。", new String[]{"知道了"}, parent);
        } catch (IOException | ClassNotFoundException | RuntimeException e) {
            System.err.println("导入旧存档失败：" + e);
            showTipDialog("导入失败，请检查旧存档是否有效，以及是否有写入权限。", new String[]{"知道了"}, parent);
        }
        return false;
    }

    //注册
    public boolean registerJudge(String userName, String password1, String password2, AbstractDialog<?> parent){
        System.out.println("------对"+userName+"进行注册验证------");
        if(!DataManager.isValidUserName(userName)){
            System.out.println("用户名为空，注册失败");
            showTipDialog("请输入有效的用户名",new String[]{"知道了"},parent);
            return false;
        }
        System.out.println("确认用户名非空");
        if(DataManager.accountExists(userName)) {
            System.out.println(userName+"用户已存在，注册失败");
            showTipDialog(userName+"已存在，请直接登录", new String[]{"登录","取消"},parent,userName);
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
            UIManager.put("OptionPane.messageFont", new Font("微软雅黑", Font.PLAIN, 18));
            UIManager.put("OptionPane.buttonFont", new Font("黑体", Font.BOLD,16));
            int option = JOptionPane.showOptionDialog(parent,
                    "密码为空，意味着任何人都能轻易登录你的账号，是否设置密码？","提示",
                    JOptionPane.YES_NO_OPTION,JOptionPane.INFORMATION_MESSAGE,
                    icon, new String[]{"设置密码","就不设置密码"},"设置密码");
            if(option != JOptionPane.NO_OPTION) {
                System.out.println("用户选择了设置密码，本次注册取消");
                return false;
            }
            System.out.println("用户很有勇气，选择了不设置密码。。。");
        }
        System.out.println("确认"+userName+"符合注册条件，开始创建"+userName+"的data文件...");
        if (!DataManager.initData(userName, password1)) {
            showTipDialog("创建账户存档失败，请检查磁盘空间和写入权限后重试。", new String[]{"知道了"}, parent);
            return false;
        }
        return true;
    }

    //改名字
    public boolean judgeNameChange(AbstractDialog<?> parent, String inputPassword, String inputNewUserName){
        String currentUserName = Data.data.accountInfo.user.userName;
        if (!DataManager.isValidUserName(inputNewUserName)) {
            showTipDialog("请输入有效的新用户名", new String[]{"知道了"}, parent);
            return false;
        }
        if (currentUserName.equals(inputNewUserName) || DataManager.accountExists(inputNewUserName)) {
            showTipDialog("新用户名已存在，请使用其他用户名", new String[]{"知道了"}, parent);
            return false;
        }
        if (!Data.data.accountInfo.user.matchesPassword(inputPassword)) {
            showTipDialog("密码错误", new String[]{"知道了"}, parent);
            return false;
        }
        if (!DataManager.renameAccount(inputNewUserName)) {
            showTipDialog("更改用户名失败，当前用户名和存档已保留。", new String[]{"知道了"}, parent);
            return false;
        }
        ((JLabel) parent.getComponent("entryWindow.accountDialog.JLabel.userName")).setText("用户名：" + inputNewUserName);
        showTipDialog("成功更改用户名", new String[]{"知道了"}, parent);
        return true;
    }

    //更改密码
    public boolean judgePasswordChange(AbstractDialog<?> parent, String inputCurrentPassword, String inputNewPassword, String inputNewPasswordAgain){
        Data.AccountInfo.User user = Data.data.accountInfo.user;
        if (!user.matchesPassword(inputCurrentPassword)) {
            showTipDialog("原密码错误，请重新输入", new String[]{"知道了"}, parent);
            return false;
        }
        if (!inputNewPassword.equals(inputNewPasswordAgain)) {
            showTipDialog("两次输入的新密码不相同，请重新输入", new String[]{"知道了"}, parent);
            return false;
        }
        if (inputNewPassword.equals(inputCurrentPassword)) {
            showTipDialog("新旧密码相同，修改失败，请重新输入新密码", new String[]{"知道了"}, parent);
            return false;
        }
        if (inputNewPassword.isEmpty()) {
            UIManager.put("OptionPane.messageFont", new Font("微软雅黑", Font.PLAIN, 18));
            UIManager.put("OptionPane.buttonFont", new Font("黑体", Font.BOLD, 16));
            int option = JOptionPane.showOptionDialog(parent,
                    "密码为空，意味着任何人都能轻易登录你的账号，是否设置密码？", "提示",
                    JOptionPane.YES_NO_OPTION, JOptionPane.INFORMATION_MESSAGE,
                    icon, new String[]{"设置密码", "就不设置密码"}, "设置密码");
            if (option != JOptionPane.NO_OPTION) return false;
        }
        if (!DataManager.changePassword(inputNewPassword)) {
            showTipDialog("密码保存失败，原密码仍然有效。", new String[]{"知道了"}, parent);
            return false;
        }
        showTipDialog("修改密码成功", new String[]{"知道了"}, parent);
        return true;
    }

    //删除账户
    public boolean judgeAccountDelete(AbstractDialog<?> parent, String inputPassword){
        String userName = Data.data.accountInfo.user.userName;
        if (!Data.data.accountInfo.user.matchesPassword(inputPassword)) {
            showTipDialog("密码错误，注销失败", new String[]{"知道了"}, parent);
            return false;
        }
        UIManager.put("OptionPane.messageFont", new Font("微软雅黑", Font.PLAIN, 18));
        UIManager.put("OptionPane.buttonFont", new Font("黑体", Font.BOLD, 16));
        int option = JOptionPane.showOptionDialog(parent,
                "注销后包括对战记录、棋力值在内的所有数据将被清除。是否注销当前账户 " + userName + "？", "警告",
                JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE,
                icon, new String[]{"取消", "就是要注销"}, "取消");
        if (option != JOptionPane.NO_OPTION) return false;
        if (!DataManager.deleteAccount()) {
            showTipDialog("未能删除账户存档，请检查文件权限后重试。", new String[]{"知道了"}, parent);
            return false;
        }
        return true;
    }

    //提示框
    private static void showTipDialog(String message, String[] optionList, AbstractDialog<?> parent){
        UIManager.put("OptionPane.messageFont", new Font("微软雅黑", Font.PLAIN, 18));
        UIManager.put("OptionPane.buttonFont", new Font("黑体", Font.BOLD,16));
        int option = JOptionPane.showOptionDialog(parent,
                message,"提示", JOptionPane.YES_NO_OPTION,JOptionPane.INFORMATION_MESSAGE,
                icon, optionList,optionList[0]);
        if((optionList[0].equals("登录") || optionList[0].equals("注册"))&& option == JOptionPane.YES_OPTION){
            parent.closeDialog();
            new LoginOrRegisterDialog((AbstractWindow<?>) parent.getParent(),optionList[0]).openDialog();
        }
    }

    //提示框
    private static void showTipDialog(String message, String[] optionList, AbstractDialog<?> parent, String nameToRegisterOrLogin){
        UIManager.put("OptionPane.messageFont", new Font("微软雅黑", Font.PLAIN, 18));
        UIManager.put("OptionPane.buttonFont", new Font("黑体", Font.BOLD,16));
        int option = JOptionPane.showOptionDialog(parent,
                message,"提示", JOptionPane.YES_NO_OPTION,JOptionPane.INFORMATION_MESSAGE,
                icon, optionList,optionList[0]);
        if((optionList[0].equals("登录") || optionList[0].equals("注册")) && option == JOptionPane.YES_OPTION){
            parent.closeDialog();
            new LoginOrRegisterDialog((AbstractWindow<?>) parent.getParent(),optionList[0], nameToRegisterOrLogin).openDialog();
        }
    }

}
