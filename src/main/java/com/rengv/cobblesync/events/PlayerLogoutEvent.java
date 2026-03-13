package com.rengv.cobblesync.events;

import com.cobblemon.mod.common.Cobblemon;
import com.cobblemon.mod.common.api.pokemon.PokemonSpecies;
import com.cobblemon.mod.common.pokemon.Pokemon;
import com.rengv.cobblesync.CobbleSync;
import com.rengv.cobblesync.storage.DbManager;
import com.rengv.cobblesync.utils.ThreadUtil;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.minecraft.server.network.ServerPlayerEntity;

import com.cobblemon.mod.common.api.storage.party.PlayerPartyStore;
import com.cobblemon.mod.common.api.storage.pc.PCStore;

public final class PlayerLogoutEvent {
    public PlayerLogoutEvent() {}

    public static void register() {
        ServerPlayConnectionEvents.DISCONNECT.register((handler, server) -> {
            if(CobbleSync.SHUTTING_DOWN) return;

            ServerPlayerEntity player = handler.getPlayer();

            server.execute(() -> {
                PlayerPartyStore partyStore = Cobblemon.INSTANCE.getStorage().getParty(player);
                PCStore pcStore = Cobblemon.INSTANCE.getStorage().getPC(player);

                int totalCaught = 0;
                int totalShiny = 0;
                int totalLegendary = 0;

                for (Pokemon pokemon : partyStore) {
                    if(pokemon != null) {
                        totalCaught++;
                        if(pokemon.getShiny()) totalShiny++;
                        if(pokemon.isLegendary()) totalLegendary++;
                    }
                }

                for (Pokemon pokemon : pcStore) {
                    if(pokemon != null) {
                        totalCaught++;
                        if(pokemon.getShiny()) totalShiny++;
                        if(pokemon.isLegendary()) totalLegendary++;
                    }
                }

                var playerData = Cobblemon.INSTANCE.getPlayerDataManager().getPokedexData(player);
                int speciesCaught = playerData.getSpeciesRecords().size();
                int totalSpecies = PokemonSpecies.getImplemented().size();

                float pokedexPercentage = (float) speciesCaught / totalSpecies * 100f;


                int finalTotalCaught = totalCaught;
                int finalTotalShiny = totalShiny;
                int finalTotalLegendary = totalLegendary;

                ThreadUtil.runAsync(() -> {
                    boolean res = DbManager.savePlayerInfo(player.getName().getString(), finalTotalCaught, finalTotalShiny, finalTotalLegendary, pokedexPercentage);
                    boolean res2 = DbManager.saveParty(player.getName().getString(), partyStore);

                    if(res && res2) CobbleSync.LOGGER.info("Player Data saved in MySQL DataBase for " + player.getName().getString());
                });
            });
        });
    }

}
