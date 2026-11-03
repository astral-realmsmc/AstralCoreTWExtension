package com.astralrealms.typewriter.entries.event

import com.typewritermc.core.books.pages.Colors
import com.typewritermc.core.entries.Ref
import com.typewritermc.core.extension.annotations.Entry
import com.typewritermc.engine.paper.entry.TriggerableEntry
import com.typewritermc.engine.paper.entry.entries.EventEntry

@Entry(
    "on_astral_data_loaded",
    "When AstralSync has loaded the player's data",
    Colors.YELLOW,
    "fluent:person-add-20-filled",
)
/**
 * Fires once AstralSync has loaded and applied a joining player's data, `astral_synced_fact` values
 * included, so criteria on those facts see this player's real values. It fires for new players too.
 *
 * Without AstralSync on the server it never fires: use `on_player_join` there.
 *
 * ## How could this be used?
 *
 * Resume a cross-server tutorial or quest where the player left it on another server.
 */
class AstralDataLoadedEventEntry(
    override val id: String = "",
    override val name: String = "",
    override val triggers: List<Ref<TriggerableEntry>> = emptyList(),
) : EventEntry
