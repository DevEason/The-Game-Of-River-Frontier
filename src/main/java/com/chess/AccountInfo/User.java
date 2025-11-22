package com.chess.AccountInfo;

import java.io.Serial;
import java.io.Serializable;

/**
 * @author Eason
 */
public class User implements Serializable {
    @Serial
    private static final long serialVersionUID = 1L;
    public String userName;
    public String password;
    public int level;
}
