package com.rengv.cobblesync.storage;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.UUID;

public class DbGetters {
    public static boolean hasBadge(String player, int badge) {
        String sql = "SELECT 1 FROM badges WHERE user=? AND gym =? LIMIT 1";

        try (Connection c = DbManager.getConnection();
             PreparedStatement stmt = c.prepareStatement(sql)) {

            stmt.setString(1, player);
            stmt.setInt(2, badge);
            try (ResultSet rs = stmt.executeQuery()) {
                return rs.next();
            }
        } catch (Exception e) {
            e.printStackTrace();
        }

        return false;
    }
}
