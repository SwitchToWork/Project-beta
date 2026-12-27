package com.pebblify.music.data.engagement

import com.pebblify.music.data.local.VideoHistoryEntry
import com.pebblify.music.data.local.entity.PlaylistVideoCrossRef
import com.pebblify.music.data.model.Video
import com.pebblify.music.data.recommendation.BrainRevision
import com.pebblify.music.data.stats.LedgerAction

/**
 * Everything one piece of feedback on [video] changed, kept so Undo can put it back: what it taught
 * the engine, the recap count, the history row as it was, the Watch later entry it took out, and
 * whether feeds dropped the video.
 */
class FeedbackUndo internal constructor(
    val video: Video,
    internal val brain: BrainRevision? = null,
    internal val ledger: LedgerAction? = null,
    internal val history: HistoryBefore? = null,
    internal val watchLater: List<PlaylistVideoCrossRef> = emptyList(),
    internal val returnsToFeeds: Boolean = false,
)

/** The video's history row before the feedback; a null [entry] means it had none. */
internal class HistoryBefore(
    val entry: VideoHistoryEntry?,
)
