package com.chess.AccountInfo;

import java.io.Serial;
import java.io.Serializable;

/**
 *<p> 1. {@code AccountInfo}是当前Account软件包所有类的集中，
 *<p> 内容是<b>账户信息</b>与<b>全局设置</b>
 *<p> 2. {@code AccountInfo}与{@code List<GameRecord>}平级，
 *<p> 二者被包含在{@code Data}里面。
 *<p> 3. {@code Data}由{@code DataManager}管理
 *<p> 一个用户存储一个Data对象
 * @author Eason
 */
public class AccountInfo implements Serializable {
    @Serial
    private static final long serialVersionUID = 1L;

    public User user;
    public Skin skin;
    public LAN lan;
}