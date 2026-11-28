package com.chess.Game;

import com.chess.Game.GameRecord.GameMode;
import com.chess.Game.GameRecord.GameRecord;
import com.chess.Game.GameRecord.GameTimeOfTwoSides;
import com.chess.Game.GameRecord.Move;
import com.chess.Game.GameRecord.State;
import com.chess.Game.Model.Part;
import com.chess.Game.Model.Piece;
import com.chess.Game.Model.Place;

import java.io.IOException;
import java.io.ObjectInputFilter;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.nio.file.Files;
import java.nio.file.InvalidPathException;
import java.nio.file.LinkOption;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.Locale;

/**
 *<p> 1. {@code DataManager}是{@code Data}类的管理器
 *<p> 负责棋局创建与初始化（创建新的{@code GameRecord}对象并存储到{@code List<GameRecord>}中）
 *<p> 棋局保存、加载、数据管理
 *<p> 2. 辨析
 *<p> {@code DataManager}是数据管家和搬运工，在内存和硬盘之间搬运各个账户的{@code Data}对象
 *<p> {@code Data}每一个账户都有且仅有一个的数据对象
 *<p> └──{@code AccountInfo}是<b>账户信息</b>与<b>全局设置</b>
 *<p> └──{@code List<GameRecord>}是所有棋局的数据集合
 *<p> <pre>    └──{@code GameRecord}是一盘棋的数据池
 *        └──{@code List<Move>}一盘棋所有走子情况的集合
 *            └──{@code Move}是一步走子的情况
 * @author Eason
 */
public class DataManager {

    private static final Path USER_DIRECTORY = userDirectory();

    private static final ObjectInputFilter SAVE_FILE_FILTER = ObjectInputFilter.Config.createFilter(String.join(";",
            "maxdepth=32", "maxarray=1000000",
            Data.class.getName(), Data.AccountInfo.class.getName(), Data.AccountInfo.User.class.getName(),
            Data.AccountInfo.Skin.class.getName(), Data.AccountInfo.LAN.class.getName(), PasswordHash.class.getName(),
            GameRecord.class.getName(), GameMode.class.getName(), GameTimeOfTwoSides.class.getName(),
            Move.class.getName(), State.class.getName(), Part.class.getName(), Piece.class.getName(), Place.class.getName(),
            "java.util.ArrayList", "java.lang.Object", "java.lang.Enum", "java.time.Ser", "java.time.LocalDateTime",
            "java.time.Duration", "!*"));

    private static Path userDirectory() {
        Path userHome = Path.of(System.getProperty("user.home"));
        String osName = System.getProperty("os.name").toLowerCase(Locale.ROOT);
        if (osName.startsWith("windows")) {
            return dataRoot("LOCALAPPDATA", userHome.resolve("AppData/Local")).resolve("RiverFrontier/user");
        }
        if (osName.startsWith("mac")) {
            return userHome.resolve("Library/Application Support/RiverFrontier/user");
        }
        return dataRoot("XDG_DATA_HOME", userHome.resolve(".local/share")).resolve("river-frontier/user");
    }

    private static Path dataRoot(String environmentVariable, Path fallback) {
        String value = System.getenv(environmentVariable);
        if (value != null && !value.isBlank()) {
            try {
                Path root = Path.of(value);
                if (root.isAbsolute()) return root;
            } catch (InvalidPathException ignored) {
                // 无效的环境变量不能让存档回到程序的工作目录。
            }
        }
        return fallback;
    }

    public static boolean isValidUserName(String userName) {
        if (userName == null || userName.isBlank() || userName.endsWith(".")
                || userName.endsWith(" ") || userName.indexOf('/') >= 0
                || userName.indexOf('\\') >= 0 || userName.indexOf(':') >= 0) {
            return false;
        }
        try {
            return Path.of(userName).getNameCount() == 1;
        } catch (InvalidPathException e) {
            return false;
        }
    }

    public static boolean accountExists(String userName) {
        return !Files.notExists(accountDirectory(userName), LinkOption.NOFOLLOW_LINKS);
    }

    private static Path accountDirectory(String userName) {
        if (!isValidUserName(userName)) throw new IllegalArgumentException("无效的用户名");
        return USER_DIRECTORY.resolve(userName);
    }

    private static Path accountFile(Path directory) throws IOException {
        Path file = directory.resolve("data");
        if (Files.isSymbolicLink(directory) || Files.isSymbolicLink(file)) {
            throw new IOException("账户存档不能使用符号链接");
        }
        return file;
    }

    public static synchronized boolean initData(String userName, String password) {
        try {
            Data newData = new Data();
            newData.accountInfo.user.userName = userName;
            newData.accountInfo.user = newData.accountInfo.user.withPassword(password);
            createAccount(newData);
            return true;
        } catch (IOException | RuntimeException e) {
            System.err.println("创建账户失败：" + e);
            return false;
        }
    }

    private static void createAccount(Data data) throws IOException {
        Path directory = accountDirectory(data.accountInfo.user.userName);
        Files.createDirectories(USER_DIRECTORY);
        Files.createDirectory(directory);
        try {
            writeData(accountFile(directory), data);
        } catch (IOException | RuntimeException e) {
            try {
                Files.delete(directory);
            } catch (IOException cleanupFailure) {
                e.addSuppressed(cleanupFailure);
            }
            throw e;
        }
        Data.data = data;
    }

    public static synchronized boolean login(String userName, String password) throws IOException, ClassNotFoundException {
        Path file = accountFile(accountDirectory(userName));
        Data loaded = readData(file);
        if (!loaded.accountInfo.user.matchesPassword(password)) return false;

        // 目录名是账户的用户名。改名后即使还未再次保存，也能从新目录登录。
        loaded.accountInfo.user.userName = userName;
        if (!loaded.accountInfo.user.hasHashedPassword()) {
            loaded.accountInfo.user = loaded.accountInfo.user.withPassword(password);
            writeData(file, loaded);
        }
        Data.data = loaded;
        return true;
    }

    public static synchronized boolean importAccount(Path oldFile, String userName, String password)
            throws IOException, ClassNotFoundException {
        Data imported = readData(oldFile);
        if (!imported.accountInfo.user.matchesPassword(password)) return false;

        imported.accountInfo.user.userName = userName;
        imported.accountInfo.user = imported.accountInfo.user.withPassword(password);
        createAccount(imported);
        return true;
    }

    private static Data readData(Path file) throws IOException, ClassNotFoundException {
        if (!Files.isRegularFile(file, LinkOption.NOFOLLOW_LINKS)) {
            throw new IOException("无法读取账户存档");
        }
        try (ObjectInputStream input = new ObjectInputStream(Files.newInputStream(file))) {
            input.setObjectInputFilter(SAVE_FILE_FILTER);
            if (!(input.readObject() instanceof Data loaded) || loaded.accountInfo == null
                    || loaded.accountInfo.user == null || loaded.listOfGameRecord == null) {
                throw new IOException("无效的账户存档");
            }
            return loaded;
        }
    }

    public static synchronized boolean changePassword(String newPassword) {
        Data.AccountInfo.User previous = Data.data.accountInfo.user;
        Data.data.accountInfo.user = previous.withPassword(newPassword);
        if (saveData()) return true;
        Data.data.accountInfo.user = previous;
        return false;
    }

    public static synchronized boolean saveData() {
        try {
            Path file = accountFile(accountDirectory(Data.data.accountInfo.user.userName));
            writeData(file, Data.data);
            return true;
        } catch (IOException | RuntimeException e) {
            System.err.println("保存账户数据失败：" + e);
            return false;
        }
    }

    private static void writeData(Path file, Data data) throws IOException {
        if (!data.accountInfo.user.hasHashedPassword()) throw new IOException("存档没有有效的密码哈希");
        Path temp = Files.createTempFile(file.getParent(), ".data-", ".tmp");
        try {
            try (ObjectOutputStream output = new ObjectOutputStream(Files.newOutputStream(temp))) {
                output.writeObject(data);
            }
            Files.move(temp, file, StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING);
        } catch (IOException | RuntimeException e) {
            try {
                Files.deleteIfExists(temp);
            } catch (IOException cleanupFailure) {
                e.addSuppressed(cleanupFailure);
            }
            throw e;
        }
    }

    public static synchronized boolean renameAccount(String newUserName) {
        try {
            Path oldDirectory = accountDirectory(Data.data.accountInfo.user.userName);
            Path newDirectory = accountDirectory(newUserName);
            if (accountExists(newUserName) || !saveData()) return false;
            Files.move(oldDirectory, newDirectory);
            Data.data.accountInfo.user.userName = newUserName;
            return true;
        } catch (IOException | RuntimeException e) {
            System.err.println("更改用户名失败：" + e);
            return false;
        }
    }

    public static synchronized boolean deleteAccount() {
        Path directory;
        try {
            directory = accountDirectory(Data.data.accountInfo.user.userName);
            Path file = accountFile(directory);
            if (!Files.isRegularFile(file)) return false;
            Files.delete(file);
        } catch (IOException | RuntimeException e) {
            System.err.println("删除账户存档失败：" + e);
            return false;
        }
        try {
            Files.delete(directory);
        } catch (IOException e) {
            System.err.println("账户存档已删除，但未能清理账户目录：" + e);
        }
        Data.data = new Data();
        return true;
    }
}
