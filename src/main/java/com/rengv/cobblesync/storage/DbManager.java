package com.rengv.cobblesync.storage;

import com.cobblemon.mod.common.api.storage.party.PlayerPartyStore;
import com.cobblemon.mod.common.pokemon.Pokemon;
import com.rengv.cobblesync.CobbleSync;
import com.rengv.cobblesync.config.ModConfig;
import com.zaxxer.hikari.HikariDataSource;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.sql.Statement;

public class DbManager {
    private static HikariDataSource ds;

    public static void init() {
        stop();
        ds = new HikariDataSource(ModConfig.createHikariConfig());
        createStorageTable();
    }

    public static void createStorageTable() {
        try (Connection con = getConnection(); Statement stmt = con.createStatement()) {
            stmt.execute("CREATE TABLE IF NOT EXISTS party (user VARCHAR(36) NOT NULL, slot INT NOT NULL, dex INT NOT NULL, species VARCHAR(50) NOT NULL, level INT NOT NULL, shiny BOOLEAN NOT NULL, PRIMARY KEY (user, slot) ) ENGINE=InnoDB;");
            stmt.execute("CREATE TABLE IF NOT EXISTS player (user VARCHAR(36) NOT NULL, pokemon INT NOT NULL, shiny INT NOT NULL, legendary INT NOT NULL, pokedex FLOAT NOT NULL, PRIMARY KEY (user) ) ENGINE=InnoDB;");
            stmt.execute("CREATE TABLE IF NOT EXISTS badges (user VARCHAR(36) NOT NULL, gym INT NOT NULL, PRIMARY KEY (user, gym) ) ENGINE=InnoDB;");
            CobbleSync.LOGGER.info("Tables created successfully");
        } catch (SQLException e){
            CobbleSync.LOGGER.error("Error while creating table", e);
        }
    }

    public static Connection getConnection() throws SQLException {
        if(ds == null) {
            init();
        }
        return ds.getConnection();
    }

    public static void stop() {
        if(ds != null){
            try {
                ds.close();
                CobbleSync.LOGGER.info("Connection closed successfully");
            } catch (Exception e){
                CobbleSync.LOGGER.error("Error while closing connection", e);
            }
        }
    }

    public static boolean saveParty(String user, PlayerPartyStore party) {
        boolean result = false;

        String deleteSQL = "DELETE FROM party WHERE user = ?";
        String insertSQL = "INSERT INTO party (user, slot, dex, species, level, shiny) VALUES (?, ?, ?, ?, ?, ?)";
        try (Connection c = ds.getConnection()) {
            c.setAutoCommit(false);
            try (PreparedStatement del = c.prepareStatement(deleteSQL)) {
                del.setString(1, user);
                del.execute();
            }
            try (PreparedStatement ins = c.prepareStatement(insertSQL)) {
                for (int slot = 0; slot < 6; slot++) {
                    Pokemon pokemon = party.get(slot);

                    if(pokemon != null) {
                        ins.setString(1, user);
                        ins.setInt(2, slot);
                        ins.setInt(3, pokemon.getSpecies().getNationalPokedexNumber());
                        ins.setString(4, pokemon.getSpecies().getName());
                        ins.setInt(5, pokemon.getLevel());
                        ins.setBoolean(6, pokemon.getShiny());
                        ins.addBatch();
                    }

                    result = true;
                }

                ins.executeBatch();
            }
            c.commit();
        } catch (Exception e) {
            e.printStackTrace();
        }

        return result;
    }

    public static boolean savePlayerInfo (String user, int pokemon, int shiny, int legendary, float pokedex) {
        boolean result = false;

        String deleteSQL = "DELETE FROM player WHERE user = ?";
        String insertSQL = "INSERT INTO player (user, pokemon, shiny, legendary, pokedex) VALUES (?, ?, ?, ?, ?)";
        try (Connection c = ds.getConnection()) {
            c.setAutoCommit(false);
            try (PreparedStatement del = c.prepareStatement(deleteSQL)) {
                del.setString(1, user);
                del.execute();
            }
            try (PreparedStatement ins = c.prepareStatement(insertSQL)) {
                ins.setString(1, user);
                ins.setInt(2, pokemon);
                ins.setInt(3, shiny);
                ins.setInt(4, legendary);
                ins.setFloat(5, pokedex);
                ins.execute();

                result = true;
            }
            c.commit();
        } catch (Exception e) {
            e.printStackTrace();
        }

        return result;
    }

    public static boolean saveBadge (String user, int gym) {
        boolean result = false;

        String insertSQL = "INSERT INTO badges (user, gym) VALUES (?, ?)";
        try (Connection c = ds.getConnection()) {
            c.setAutoCommit(false);
            try (PreparedStatement ins = c.prepareStatement(insertSQL)) {
                ins.setString(1, user);
                ins.setInt(2, gym);
                ins.execute();
                result = true;
            }
            c.commit();
        } catch (Exception e) {
            e.printStackTrace();
        }

        return result;
    }

    public static boolean removeBadge (String user, int gym) {
        boolean result = false;

        String removeSQL = "DELETE FROM badges WHERE user = ? AND gym = ?";
        try (Connection c = ds.getConnection()) {
            c.setAutoCommit(false);
            try (PreparedStatement ins = c.prepareStatement(removeSQL)) {
                ins.setString(1, user);
                ins.setInt(2, gym);
                ins.execute();
                result = true;
            }
            c.commit();
        } catch (Exception e) {
            e.printStackTrace();
        }

        return result;
    }

    public static boolean resetBadge() {
        boolean result = false;

        String deleteSQL = "DELETE FROM badges";
        try (Connection c = ds.getConnection()) {
            c.setAutoCommit(false);
            try (PreparedStatement ins = c.prepareStatement(deleteSQL)) {
                ins.execute();
                result = true;
            }
            c.commit();
        } catch (Exception e) {
            e.printStackTrace();
        }

        return result;
    }

    public static boolean resetBadge(String user) {
        boolean result = false;

        String deleteSQL = "DELETE FROM badges WHERE user = ?";
        try (Connection c = ds.getConnection()) {
            c.setAutoCommit(false);
            try (PreparedStatement ps = c.prepareStatement(deleteSQL)) {
                ps.setString(1, user);
                ps.execute();
                result = true;
            }catch (Exception e) {
                e.printStackTrace();
            }
            c.commit();
        } catch (Exception e) {
            e.printStackTrace();
        }

        return result;
    }
}
