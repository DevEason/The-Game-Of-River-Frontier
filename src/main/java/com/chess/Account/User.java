package com.chess.Account;
/**
 * @author Eason
 */
public record User(
        String name,
        String password,
        int level
) {
}
