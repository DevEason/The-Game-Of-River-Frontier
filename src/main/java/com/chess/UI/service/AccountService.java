package com.chess.UI.service;

import com.chess.Game.Data;
import com.chess.Game.DataManager;
import com.chess.UI.dialog.AbstractDialog;
import com.chess.UI.dialog.DialogForAccount.LoginOrRegisterDialog;
import com.chess.UI.window.AbstractWindow;

import javax.swing.*;
import java.awt.*;
import java.io.File;

public class AccountService extends AbstractService{
    public static ImageIcon icon = new ImageIcon(Toolkit.getDefaultToolkit().
            getImage(AccountService.class.getClassLoader().
                    getResource("image/sad.png")).
            getScaledInstance(50,50,Image.SCALE_SMOOTH));

    //登录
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
            showTipDialog(userName+"不存在，请注册一个",new String[]{"注册","取消"},parent,userName);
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

    //注册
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
            if(option == JOptionPane.YES_OPTION) {
                System.out.println("用户选择了设置密码，本次注册取消");
                return false;
            }
            System.out.println("用户很有勇气，选择了不设置密码。。。");
        }
        System.out.println("确认"+userName+"符合注册条件，开始创建"+userName+"的data文件...");
        return true;
    }

    //改名字
    public boolean judgeNameChange(AbstractDialog<?> parent, String inputPassword, String inputNewUserName){
        String currentUserName = Data.data.accountInfo.user.userName;
        System.out.println("------"+ currentUserName +"尝试更改用户名为"+inputNewUserName+"，正在验证------");
        System.out.println("正在判断新用户名是否为空...");
        if(inputNewUserName == null || inputNewUserName.isEmpty()){
            System.out.println("新用户名为空，修改失败");
            showTipDialog("新用户名为空，请重新输入",new String[]{"知道了"},parent);
        }else{
            System.out.println("新用户名非空");
            System.out.println("正在判断新用户名是否与当前用户名相同...");
            if(currentUserName.equals(inputNewUserName)){
                System.out.println("新用户名与当前用户名相同，验证失败");
                showTipDialog("新用户名不能与当前用户名相同，请重新输入",new String[]{"知道了"},parent);
            }else {
                System.out.println("新用户名与当前用户名不相同");
                System.out.println("正在判断新用户名是否与已有用户名重合...");
                File[] subDirs = new File("user/").listFiles();
                if (subDirs != null) {
                    boolean alreadyHas = false;
                    for(File subDir : subDirs) {
                        if(subDir.getName().equals(inputNewUserName)){
                            alreadyHas = true; break;
                        }
                    }
                    if(alreadyHas){
                        System.out.println("用户"+inputNewUserName+"已存在，用户名必须唯一，修改失败");
                        showTipDialog("用户"+inputNewUserName+"已存在，用户名必须唯一，请重新输入",new String[]{"知道了"},parent);
                    }else{
                        System.out.println("新用户名"+inputNewUserName+"不与已有用户名重合，是全新的");
                        System.out.println("正在验证密码...");
                        if(Data.data.accountInfo.user.password.equals(inputPassword)){
                            System.out.println("密码验证成功，正在更改用户名...");
                            Data.data.accountInfo.user.userName = inputNewUserName;
                            if(new File("user/"+currentUserName).
                                    renameTo(new File("user/"+inputNewUserName))){
                                ((JLabel)parent.getComponent(
                            "entryWindow.accountDialog.JLabel.userName")).setText("用户名："+inputNewUserName);
                                System.out.println("文件夹改名成功");
                            }
                            showTipDialog("成功更改用户名",new String[]{"知道了"},parent);
                            return true;
                        }else{
                            System.out.println("密码错误，修改失败");
                            showTipDialog("密码错误",new String[]{"知道了"},parent);
                        }
                    }
                }

            }
        }
        return false;
    }

    //更改密码
    public boolean judgePasswordChange(AbstractDialog<?> parent, String inputCurrentPassword, String inputNewPassword,String inputNewPasswordAgain){
        String currentPassword = Data.data.accountInfo.user.password;
        System.out.println("------尝试更改密码为，正在验证------");
        if(!inputCurrentPassword.equals(currentPassword)){
            System.out.println("原密码错误，验证失败");
            showTipDialog("原密码错误，请重新输入",new String[]{"知道了"},parent);
        }else{
            System.out.println("原密码正确，验证两次新密码是否相同...");
            if(inputNewPassword.equals(inputNewPasswordAgain)){
                System.out.println("两次新密码相同，正在验证新旧密码是否相同...");
                if(!inputNewPassword.equals(inputCurrentPassword)){
                    System.out.println("新旧密码不同，正在验证新密码是否为空...");
                    if(inputNewPassword.isEmpty()){
                        System.out.println("密码为空，正在让用户确认是否设置密码...");
                        UIManager.put("OptionPane.messageFont", new Font("微软雅黑", Font.PLAIN, 18));
                        UIManager.put("OptionPane.buttonFont", new Font("黑体", Font.BOLD,16));
                        int option = JOptionPane.showOptionDialog(parent,
                                "新密码为空，意味着任何人都能轻易登录你的账号，是否设置密码？","提示",
                                JOptionPane.YES_NO_OPTION,JOptionPane.INFORMATION_MESSAGE,
                                icon, new String[]{"设置密码","就不设置密码"},"设置密码");
                        if(option == JOptionPane.YES_OPTION) {
                            System.out.println("用户选择了设置密码，本次更改取消");
                        }else{
                            System.out.println("用户很有勇气，选择了不设置密码。。。");
                            showTipDialog("更改密码成功，新密码为空",new String[]{"知道了"},parent);
                            Data.data.accountInfo.user.password = inputNewPassword;
                            return true;
                        }
                    }else{
                        System.out.println("新密码非空，修改密码成功");
                        showTipDialog("修改密码成功",new String[]{"知道了"},parent);
                        Data.data.accountInfo.user.password = inputNewPassword;
                        return true;
                    }
                }else{
                    System.out.println("新旧密码相同，修改失败");
                    showTipDialog("新旧密码相同，修改失败，请重新输入新密码",new String[]{"知道了"},parent);
                }
            }else{
                System.out.println("两次输入的新密码不同，修改失败");
                showTipDialog("两次输入的新密码不相同，请重新输入", new String[]{"知道了"},parent);
            }
        }
        return false;
    }

    //删除账户
    public boolean judgeAccountDelete(AbstractDialog<?> parent, String inputPassword){
        String userName = Data.data.accountInfo.user.userName;
        System.out.println("----用户"+userName+"选择注销账户，正在验证密码----");
        if(inputPassword.equals(Data.data.accountInfo.user.password)){
            System.out.println("密码正确，正在让用户确认是否真的注销...");
            UIManager.put("OptionPane.messageFont", new Font("微软雅黑", Font.PLAIN, 18));
            UIManager.put("OptionPane.buttonFont", new Font("黑体", Font.BOLD,16));
            int option = JOptionPane.showOptionDialog(parent,
                    "注销后包括对战记录、棋力值在内的所有数据将被清除。是否真的要注销当前"+userName+"账户？","警告",
                    JOptionPane.YES_NO_OPTION,JOptionPane.INFORMATION_MESSAGE,
                    icon, new String[]{"取消","就是要注销"},"取消");
            if(option == JOptionPane.YES_OPTION) {
                System.out.println("用户选择了取消，本次注销取消");
                parent.closeDialog();
            }else{
                System.out.println("用户坚持注销，正在删除用户data...");
                if(new File("user/"+userName+"/data").delete() &&
                   new File("user/"+userName).delete()){
                    System.out.println("用户"+userName+"数据删除成功");
                }else{
                    System.out.println("用户"+userName+"数据删除失败");
                }
                Data.data = new Data();
                return true;
            }
        }else{
            System.out.println("密码错误，注销失败");
            showTipDialog("密码错误，注销失败",new String[]{"知道了"},parent);
        }
        return false;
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