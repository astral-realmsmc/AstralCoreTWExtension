package com.astralrealms.typewriter.entries.fact

import com.typewritermc.core.books.pages.Colors
import com.typewritermc.core.entries.Ref
import com.typewritermc.core.entries.emptyRef
import com.typewritermc.core.extension.annotations.Entry
import com.typewritermc.engine.paper.entry.entries.GroupEntry
import com.typewritermc.engine.paper.entry.entries.PersistableFactEntry

@Entry(
    "astral_synced_fact",
    "A permanent fact that follows the player across servers",
    Colors.PURPLE,
    "fa6-solid:database",
)
/**
 * A permanent [fact](/docs/creating-stories/facts) that AstralSync carries from server to server with
 * the rest of the player's data: set it on one server, read the same value on the next one.
 *
 * Without AstralSync on the server it behaves exactly like a `permanent_fact`, saved by Typewriter on
 * that server only. Only player facts are synced: leave the group empty.
 *
 * Use `on_astral_data_loaded` rather than `on_player_join` to react to these values on join: on a
 * server switch they arrive a moment after the player joined.
 *
 * ## How could this be used?
 *
 * A tutorial or a quest that starts on one server and continues on another, such as the hub and a
 * survival server.
 */
class AstralSyncedFactEntry(
    override val id: String = "",
    override val name: String = "",
    override val comment: String = "",
    override val group: Ref<GroupEntry> = emptyRef(),
) : PersistableFactEntry
