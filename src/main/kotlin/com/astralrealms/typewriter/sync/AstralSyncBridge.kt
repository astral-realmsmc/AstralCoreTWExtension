package com.astralrealms.typewriter.sync

import com.astralrealms.core.packet.binary.BinaryMessage
import com.astralrealms.sync.SyncAPI
import com.astralrealms.sync.adapter.SnapshotAdapter
import com.astralrealms.sync.event.PlayerDataLoadedEvent
import com.astralrealms.typewriter.entries.event.AstralDataLoadedEventEntry
import com.astralrealms.typewriter.entries.fact.AstralSyncedFactEntry
import com.astralrealms.typewriter.internal.AstralCoreAccess
import com.typewritermc.core.entries.Query
import com.typewritermc.core.interaction.context
import com.typewritermc.engine.paper.entry.triggerAllFor
import com.typewritermc.engine.paper.facts.FactDatabase
import com.typewritermc.engine.paper.plugin
import net.kyori.adventure.key.Key
import org.bukkit.Bukkit
import org.bukkit.entity.Player
import org.bukkit.event.EventPriority
import org.bukkit.event.HandlerList
import org.bukkit.event.Listener
import org.koin.java.KoinJavaComponent
import java.lang.reflect.InvocationHandler
import java.lang.reflect.Method
import java.lang.reflect.Proxy

/**
 * Carries `astral_synced_fact` values with the player's AstralSync snapshot and fires
 * `on_astral_data_loaded` once that snapshot is applied.
 *
 * Only touched when AstralSync is enabled, so servers without it never load an AstralSync class.
 */
object AstralSyncBridge {

    const val PLUGIN_NAME: String = "AstralSync"

    private val KEY: Key = Key.key("astraltypewriter", "synced_facts")

    private var listener: Listener? = null

    fun register() {
        // AstralSync files an adapter under the plugin whose classloader defined its class, which
        // an extension class is not: the adapter is a proxy defined by AstralSync's own classloader.
        val syncLoader = SnapshotAdapter::class.java.classLoader
        val adapter = Proxy.newProxyInstance(syncLoader, arrayOf(SnapshotAdapter::class.java), Handler) as SnapshotAdapter<*>
        SyncAPI.registerAdapter(adapter)

        // An explicit executor: Paper's generated ones reflect over the listener class, which lives in
        // Typewriter's extension classloader.
        val loaded = object : Listener {}
        Bukkit.getPluginManager().registerEvent(PlayerDataLoadedEvent::class.java, loaded, EventPriority.MONITOR, { _, event ->
            if (event is PlayerDataLoadedEvent) onMain { fireLoaded(event.player()) }
        }, plugin)
        listener = loaded
        AstralCoreAccess.logger.info("AstralSync found: astral_synced_fact values follow players across servers.")
    }

    fun unregister() {
        listener?.let { HandlerList.unregisterAll(it) }
        listener = null
        SyncAPI.unregisterAdapter(KEY)
    }

    private fun fireLoaded(player: Player) {
        if (!player.isOnline)
            return
        Query.find<AstralDataLoadedEventEntry>().triggerAllFor(player, context())
    }

    private fun syncedFacts(): List<AstralSyncedFactEntry> =
        Query.find<AstralSyncedFactEntry>().filter { it.group.id.isEmpty() }.toList()

    /** The player's synced facts, without the zeros (a missing fact reads as 0). */
    private fun snapshot(player: Player): Map<String, Int> =
        syncedFacts().associate { it.id to it.readForPlayersGroup(player).value }.filterValues { it != 0 }

    /** Every synced fact takes the snapshot's value, 0 when absent, so stale local values never survive. */
    private fun apply(player: Player, values: Map<String, Int>) {
        val database = KoinJavaComponent.get<FactDatabase>(FactDatabase::class.java)
        database.modify(player, syncedFacts().associate { it.id to (values[it.id] ?: 0) })
    }

    private fun onMain(block: () -> Unit) {
        if (Bukkit.isPrimaryThread()) block() else Bukkit.getScheduler().runTask(plugin, Runnable(block))
    }

    /** The adapter's methods, see [SnapshotAdapter]. The data is a `Map<String, Int>` of fact id to value. */
    private object Handler : InvocationHandler {
        @Suppress("UNCHECKED_CAST")
        override fun invoke(proxy: Any, method: Method, args: Array<out Any?>?): Any? = when (method.name) {
            "key" -> KEY
            "create", "update" -> snapshot(args!![0] as Player)
            "apply" -> apply(args!![0] as Player, args[1] as Map<String, Int>)
            "deserialize" -> (args!![1] as BinaryMessage).readMap({ it.readString() }, { it.readInt() })
            "serialize" -> (args!![2] as BinaryMessage).writeMap(
                args[1] as Map<String, Int>, { buffer, id -> buffer.writeString(id) }, { buffer, value -> buffer.writeInt(value) })
            "hashCode" -> System.identityHashCode(proxy)
            "equals" -> proxy === args?.get(0)
            "toString" -> "AstralTypewriter synced facts adapter"
            else -> throw UnsupportedOperationException(method.name)
        }
    }
}
