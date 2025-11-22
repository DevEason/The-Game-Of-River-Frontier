package com.chess.UI.service;

import java.io.File;

public class LoginService extends AbstractService{
    public boolean loginJudge(String userName, String password){
        File dir = new File("/user/"+userName);
        File configPath = new File(dir.getParent() + "config");
        if(dir.exists() && dir.isDirectory()){

        }
        //这个方法还没写完，暂且认为验证成功，可以启动

        return true;
    }
    public boolean registerJudge(String userName, String password1, String password2){

        return true;
    }
}
