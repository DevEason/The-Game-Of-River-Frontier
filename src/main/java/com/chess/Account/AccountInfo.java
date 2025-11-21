package com.chess.Account;

/**
 * {@code AccountInfo}是当前Account软件包所有类的集中。
 * {@code AccountInfo}与{@code GameRecord}平级，
 * 这两个被包含在{@code Data}里面，
 * 一个用户存储一个Data对象
 * @author Eason
 */
public record AccountInfo(
        User user,
        Skin skin,
        LAN lan
) {
}
