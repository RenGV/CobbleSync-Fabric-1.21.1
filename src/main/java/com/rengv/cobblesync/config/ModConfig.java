package com.rengv.cobblesync.config;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.rengv.cobblesync.CobbleSync;
import com.zaxxer.hikari.HikariConfig;
import net.fabricmc.loader.api.FabricLoader;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.concurrent.TimeUnit;

public final class ModConfig {

    private ModConfig() {}

    /* =========================
       GSON / PATH
       ========================= */

    private static final Gson GSON = new GsonBuilder().disableHtmlEscaping().setPrettyPrinting().create();

    private static final Path CONFIG_PATH =
            FabricLoader.getInstance()
                    .getConfigDir()
                    .resolve("CobbleSync.json");

    /* =========================
       STATIC CONFIG VALUES
       ========================= */

    public static boolean debug = false;

    public static String mysqlHost = "localhost";
    public static int mysqlPort = 3306;
    public static String mysqlDatabase = "minecraft";
    public static String mysqlUsername = "root";
    public static String mysqlPassword = "password";
    public static boolean useSSL = false;

    public static int maxPoolSize = 10;
    public static int maxLifeTimeSeconds = 1800;
    public static int maxIdleTimeSeconds = 600;
    public static int connectionTimeoutSeconds = 30;

    public static String driverClassName = "com.mysql.cj.jdbc.Driver";
    public static String jdbcUrl = "jdbc:mysql://<host>:<port>/<database>?autoReconnect=true&useSSL=false";

    /* =========================
       DTO (SERIALIZABLE)
       ========================= */

    private static class ConfigData {
        boolean debug;

        String mysqlHost;
        int mysqlPort;
        String mysqlDatabase;
        String mysqlUsername;
        String mysqlPassword;
        boolean useSSL;

        int maxPoolSize;
        int maxLifeTimeSeconds;
        int maxIdleTimeSeconds;
        int connectionTimeoutSeconds;

        String driverClassName;
        String jdbcUrl;
    }

    /* =========================
       LOAD / SAVE
       ========================= */

    public static void load() {
        try {
            if (!Files.exists(CONFIG_PATH)) {
                save(); // crea archivo con defaults
                CobbleSync.LOGGER.info(
                        "Config created: {}", CONFIG_PATH
                );
                return;
            }

            ConfigData data = GSON.fromJson(
                    Files.readString(CONFIG_PATH),
                    ConfigData.class
            );

            if (data != null) {
                apply(data);
            }

        } catch (Exception e) {
            CobbleSync.LOGGER.error(
                    "Failed to load config, using defaults",
                    e
            );
        }
    }

    public static void save() {
        try {
            Files.createDirectories(CONFIG_PATH.getParent());
            Files.writeString(
                    CONFIG_PATH,
                    GSON.toJson(toData())
            );
        } catch (Exception e) {
            CobbleSync.LOGGER.error("Failed to save config", e);
        }
    }

    public static void reload() {
        load();
        CobbleSync.LOGGER.info("Config reloaded");
    }

    /* =========================
       COPY METHODS
       ========================= */

    private static void apply(ConfigData d) {
        debug = d.debug;

        mysqlHost = d.mysqlHost;
        mysqlPort = d.mysqlPort;
        mysqlDatabase = d.mysqlDatabase;
        mysqlUsername = d.mysqlUsername;
        mysqlPassword = d.mysqlPassword;
        useSSL = d.useSSL;

        maxPoolSize = d.maxPoolSize;
        maxLifeTimeSeconds = d.maxLifeTimeSeconds;
        maxIdleTimeSeconds = d.maxIdleTimeSeconds;
        connectionTimeoutSeconds = d.connectionTimeoutSeconds;

        driverClassName = d.driverClassName;
        jdbcUrl = d.jdbcUrl;
    }

    private static ConfigData toData() {
        ConfigData d = new ConfigData();

        d.debug = debug;

        d.mysqlHost = mysqlHost;
        d.mysqlPort = mysqlPort;
        d.mysqlDatabase = mysqlDatabase;
        d.mysqlUsername = mysqlUsername;
        d.mysqlPassword = mysqlPassword;
        d.useSSL = useSSL;

        d.maxPoolSize = maxPoolSize;
        d.maxLifeTimeSeconds = maxLifeTimeSeconds;
        d.maxIdleTimeSeconds = maxIdleTimeSeconds;
        d.connectionTimeoutSeconds = connectionTimeoutSeconds;

        d.driverClassName = driverClassName;
        d.jdbcUrl = jdbcUrl;

        return d;
    }

    /* =========================
       HIKARI
       ========================= */

    public static HikariConfig createHikariConfig() {

        HikariConfig hikari = new HikariConfig();

        hikari.setPoolName(CobbleSync.MOD_NAME + "-Pool");
        hikari.setJdbcUrl(getJdbcUrl());
        hikari.setUsername(mysqlUsername);
        hikari.setPassword(mysqlPassword);
        hikari.setDriverClassName(driverClassName);

        hikari.setMaximumPoolSize(Math.max(1, maxPoolSize));
        hikari.setMaxLifetime(
                TimeUnit.SECONDS.toMillis(maxLifeTimeSeconds)
        );
        hikari.setIdleTimeout(
                TimeUnit.SECONDS.toMillis(maxIdleTimeSeconds)
        );
        hikari.setConnectionTimeout(
                TimeUnit.SECONDS.toMillis(connectionTimeoutSeconds)
        );

        hikari.setConnectionTestQuery("/* Ping */ SELECT 1");

        return hikari;
    }

    private static String getJdbcUrl() {
        return jdbcUrl
                .replace("<host>", mysqlHost)
                .replace("<port>", String.valueOf(mysqlPort))
                .replace("<database>", mysqlDatabase);
    }

    public static boolean isDebug() {
        return debug;
    }
}