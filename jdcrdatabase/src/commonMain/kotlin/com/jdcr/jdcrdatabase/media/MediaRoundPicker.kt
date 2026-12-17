package com.jdcr.jdcrdatabase.media

import com.jdcr.jdcrdatabase.JdcrStore
import com.jdcr.jdcrdatabase.media.JdcrDBFeatMedia.RoundMode
import com.jdcr.jdcrdatabase.media.JdcrDBFeatMedia.RoundPickResult
import com.jdcr.jdcrdatabase.nowMillis
import kotlin.concurrent.Volatile

internal class MediaRoundPicker(private val store: JdcrStore) {
    @Volatile
    var mode = RoundMode.ACCUMULATE_TARGET

    suspend fun pick(roundTarget: Long): Result<RoundPickResult> {
        if (roundTarget < 1L) {
            return Result.failure(IllegalArgumentException("roundTarget 必须 >= 1"))
        }
        val modeSnapshot = mode
        return store.result {
            store.withWriteTransaction {
                val queries = store.db.mediaListQueries
                val firstPick = queries.selectRandomByRoundTarget(roundTarget).executeAsOneOrNull()
                if (firstPick != null) {
                    return@withWriteTransaction RoundPickResult(
                        item = firstPick,
                        usedRoundTarget = roundTarget,
                        nextRoundTarget = roundTarget,
                        strategyApplied = "use_current_round"
                    )
                }

                when (modeSnapshot) {
                    RoundMode.RESET_PLAY_COUNT -> {
                        val now = nowMillis()
                        // 当前轮次播完：重置所有有效媒体计数，重新从第一轮开始
                        queries.resetPlayCountForAllValid(updateTime = now)
                        store.db.mediaUserStateQueries.resetPlayCountForValidMedia(
                            updateTime = now,
                            userScope = JdcrMediaUserScope.LOCAL,
                        )
                        val resetPick =
                            queries.selectRandomByRoundTarget(roundTarget = 1L).executeAsOneOrNull()
                        RoundPickResult(
                            item = resetPick,
                            usedRoundTarget = 1L,
                            nextRoundTarget = 1L,
                            strategyApplied = "reset_all_play_count"
                        )
                    }

                    RoundMode.ACCUMULATE_TARGET -> {
                        val nextRoundTarget = roundTarget + 1L
                        val nextRoundPick =
                            queries.selectRandomByRoundTarget(roundTarget = nextRoundTarget)
                                .executeAsOneOrNull()
                                ?: queries.selectRandomLeastPlayed().executeAsOneOrNull()
                        RoundPickResult(
                            item = nextRoundPick,
                            usedRoundTarget = nextRoundTarget,
                            nextRoundTarget = nextRoundTarget,
                            strategyApplied = "increase_round_target"
                        )
                    }
                }
            }
        }
    }
}
