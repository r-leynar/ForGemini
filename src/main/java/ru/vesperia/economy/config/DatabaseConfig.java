package ru.vesperia.economy.config;

import ru.vesperia.economy.VesperiaEconomy;

public class DatabaseConfig {
    
    public enum DatabaseType {
        SQLITE,
        MYSQL
    }

    private final DatabaseType type;
    private final String host;
    private final int port;
    private final String database;
    private final String username;
    private final String password;
    private final String tablePrefix;

    public DatabaseConfig(DatabaseType type, String host, int port, String database, 
                         String username, String password, String tablePrefix) {
        this.type = type;
        this.host = host;
        this.port = port;
        this.database = database;
        this.username = username;
        this.password = password;
        this.tablePrefix = tablePrefix;
    }

    public DatabaseType getType() {
        return type;
    }

    public String getHost() {
        return host;
    }

    public int getPort() {
        return port;
    }

    public String getDatabase() {
        return database;
    }

    public String getUsername() {
        return username;
    }

    public String getPassword() {
        return password;
    }

    public String getTablePrefix() {
        return tablePrefix;
    }

    public String getJdbcUrl(VesperiaEconomy plugin) {
        if (type == DatabaseType.SQLITE) {
            // Путь к файлу БД в папке плагина
            return "jdbc:sqlite:" + plugin.getDataFolder().getAbsolutePath() + "/" + database + ".db";
        } else {
            return "jdbc:mysql://" + host + ":" + port + "/" + database + "?useSSL=false&allowPublicKeyRetrieval=true";
        }
    }
}

