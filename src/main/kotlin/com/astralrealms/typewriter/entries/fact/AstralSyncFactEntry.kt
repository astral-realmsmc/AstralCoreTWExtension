package com.astralrealms.typewriter.entries.fact

import com.astralrealms.typewriter.sync.SyncedFacts
import com.typewritermc.core.books.pages.Colors
import com.typewritermc.core.entries.Ref
import com.typewritermc.core.entries.emptyRef
import com.typewritermc.core.extension.annotations.Entry
import com.typewritermc.engine.paper.entry.entries.GroupEntry
import com.typewritermc.engine.paper.entry.entries.ReadableFactEntry
import com.typewritermc.engine.paper.entry.entries.WritableFactEntry
import com.typewritermc.engine.paper.facts.FactData
import com.typewritermc.engine.paper.facts.FactId
import org.bukkit.entity.Player

@Entry(
    "astral_sync_fact",
    "A fact stored in the player's AstralSync data",
    Colors.PURPLE,
    "fa6-solid:database",
)
/**
 * A [fact](/docs/creating-stories/facts) stored in the player's AstralSync data by the
 * AstralTypewriterSync plugin, so it follows the player from server to server: set it on one server,
 * read the same value on the next one. Same storage as AstralRealms' `sync_fact`.
 *
 * Needs the AstralTypewriterSync plugin. Without it the fact reads 0 and writes are dropped. Only
 * player facts are synced: leave the group empty.
 *
 * Use `on_astral_data_loaded` rather than `on_player_join` to react to these values on join: on a
 * server switch they arrive a moment after the player joined.
 *
 * ## How could this be used?
 *
 * A tutorial or a quest that starts on one server and continues on another, such as the hub and a
 * survival server.
 */
class AstralSyncFactEntry(
    override val id: String = "",
    override val name: String = "",
    override val comment: String = "",
    override val group: Ref<GroupEntry> = emptyRef(),
) : ReadableFactEntry, WritableFactEntry {

    override fun readSinglePlayer(player: Player): FactData = FactData(SyncedFacts.read(player, id))

    override fun write(player: Player, value: Int) = SyncedFacts.write(player, id, value)

    override fun write(id: FactId, value: Int) =
        throw UnsupportedOperationException("astral_sync_fact only stores player facts: leave the group empty")
}
