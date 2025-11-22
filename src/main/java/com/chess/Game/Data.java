package com.chess.Game;

import com.chess.AccountInfo.AccountInfo;
import com.chess.Game.GameRecord.GameRecord;

import java.io.Serial;
import java.io.Serializable;
import java.util.List;

/**
 * 1. 当前用户所有数据都存储在Data,
 *<p> 一个用户有且仅有一个Data对象，它是唯一存储在本地的文件
 *<p> 2. {@code Data}有且仅有{@code Info}[账户与全局设置]和
 *<p> {@code List<GameRecord>}[所有棋局的记录]
 *<p> 3. {@code Data}由DataManager来实现保存和加载
 * @author Eason
 */
public class Data implements Serializable {
    @Serial
    private static final long serialVersionUID = 1L;
    //所有棋局记录
    public List<GameRecord> listOfGameRecord;
    //账户&全局设置
    public AccountInfo accountInfo;
}
