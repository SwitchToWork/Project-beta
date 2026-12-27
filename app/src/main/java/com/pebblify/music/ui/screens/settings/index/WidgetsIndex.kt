package com.pebblify.music.ui.screens.settings.index

import com.pebblify.music.R
import com.pebblify.music.ui.components.settings.SettingEntry
import com.pebblify.music.ui.components.settings.SettingsDestination
import com.pebblify.music.widget.core.PebbleWidgetEntry
import com.pebblify.music.widget.core.PebbleWidgets

internal object WidgetsIndex {
    fun entryFor(widget: PebbleWidgetEntry) =
        SettingEntry(
            key = "widgets.${widget.id}",
            title = widget.label,
            summary = widget.description,
            section = R.string.settings_widgets_add_header,
            keywords = R.string.settings_keywords_widgets,
            destination = SettingsDestination.WIDGETS,
        )

    val all = PebbleWidgets.catalog.map(::entryFor)
}
