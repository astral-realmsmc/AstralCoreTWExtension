package com.astralrealms.typewriter.sync

import com.astralrealms.sync.SyncAPI
import com.astralrealms.twsync.sync.storage.FactPlayerData
import com.astralrealms.typewriter.internal.AstralCoreAccess
import org.bukkit.Bukkit
import org.bukkit.entity.Player

/**
 * `astral_sync_fact` values, kept in the player's [FactPlayerData]: the AstralSync data that the
 * AstralTypewriterSync plugin registers (key `astraltwr:sync_facts`).
 *
 * Only touches AstralTypewriterSync classes once that plugin is enabled, so servers without it never
 * load one.
 */
object SyncedFacts {

    const val PLUGIN_NAME: String = "AstralTypewriterSync"

    /** The fact's value, 0 before the player's data is loaded or without AstralTypewriterSync. */
    fun read(player: Player, id: String): Int {
        if (!available())
            return 0
        return SyncAPI.findData(player.uniqueId, FactPlayerData::class.java).map { it.get(id) }.orElse(0)
    }

    fun write(player: Player, id: String, value: Int) {
        if (!available()) {
            AstralCoreAccess.logger.warning("$PLUGIN_NAME is not enabled: astral_sync_fact $id not saved for ${player.name}.")
            return
        }
        val data = SyncAPI.findData(player.uniqueId, FactPlayerData::class.java)
        if (data.isEmpty) {
            AstralCoreAccess.logger.warning("${player.name}'s AstralSync data is not loaded: astral_sync_fact $id = $value dropped.")
            return
        }
        data.get().set(id, value)
    }

    private fun available(): Boolean = Bukkit.getPluginManager().isPluginEnabled(PLUGIN_NAME)
}
