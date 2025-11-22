package com.chess.AccountInfo;

import java.io.Serial;
import java.io.Serializable;

/**
 * Local Area Network局域网配置
 * @author LWAN
 */
public class LAN implements Serializable {
    @Serial
    private static final long serialVersionUID = 1L;

    String ip;
    String deviceName;
}
