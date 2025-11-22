package com.chess.Game.GameRecord;

/**
 * {@code Result}枚举类合并到了{@code CurrentState}里面
 * 查看历史记录的时候，只需访问{@code CurrentState}就可以了
 * 存储于{@code GameRecord}中
 * @author LWAN
 */
public enum CurrentState {
    Red_Be_Checked,
    Red_Win,
    Red_To_Be_Continue,
    Black_Be_Checked,
    Black_Win,
    Black_To_Be_Continue,
    Draw
}
