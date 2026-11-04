package com.astralrealms.typewriter.sync

import com.astralrealms.sync.event.PlayerDataLoadedEvent
import com.astralrealms.typewriter.entries.event.AstralDataLoadedEventEntry
import com.astralrealms.typewriter.internal.AstralCoreAccess
import com.typewritermc.core.entries.Query
import com.typewritermc.core.interaction.context
import com.typewritermc.engine.paper.entry.triggerAllFor
import com.typewritermc.engine.paper.plugin
import org.bukkit.Bukkit
import org.bukkit.entity.Player
import org.bukkit.event.EventPriority
import org.bukkit.event.HandlerList
import org.bukkit.event.Listener

/**
 * Fires `on_astral_data_loaded` once AstralSync has applied a joining player's data, so
 * `astral_sync_fact` values are in.
 *
 * Only touched when AstralSync is enabled, so servers without it never load an AstralSync class.
 */
object AstralSyncBridge {

    const val PLUGIN_NAME: String = "AstralSync"

    private var listener: Listener? = null

    fun register() {
        // An explicit executor: Paper's generated ones reflect over the listener class, which lives in
        // Typewriter's extension classloader.
        val loaded = object : Listener {}
        Bukkit.getPluginManager().registerEvent(PlayerDataLoadedEvent::class.java, loaded, EventPriority.MONITOR, { _, event ->
            if (event is PlayerDataLoadedEvent) onMain { fireLoaded(event.player()) }
        }, plugin)
        listener = loaded

        if (Bukkit.getPluginManager().isPluginEnabled(SyncedFacts.PLUGIN_NAME))
            AstralCoreAccess.logger.info("AstralSync found: astral_sync_fact values follow players across servers.")
        else
            AstralCoreAccess.logger.warning("${SyncedFacts.PLUGIN_NAME} is not enabled: astral_sync_fact values read 0 and are not saved.")
    }

    fun unregister() {
        listener?.let { HandlerList.unregisterAll(it) }
        listener = null
    }

    private fun fireLoaded(player: Player) {
        if (!player.isOnline)
            return
        Query.find<AstralDataLoadedEventEntry>().triggerAllFor(player, context())
    }

    private fun onMain(block: () -> Unit) {
        if (Bukkit.isPrimaryThread()) block() else Bukkit.getScheduler().runTask(plugin, Runnable(block))
    }
}
