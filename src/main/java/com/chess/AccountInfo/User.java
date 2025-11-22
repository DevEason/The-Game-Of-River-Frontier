package com.chess.AccountInfo;
/**
 * @author Eason
 */
public record User(
        String userName,
        String password,
        int level
) {
}
