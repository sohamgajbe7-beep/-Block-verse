package com.example.data

import android.content.Context
import android.content.SharedPreferences
import org.json.JSONArray
import org.json.JSONObject
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * Backend-ready leaderboard interface so Firebase Firestore can replace
 * LocalLeaderboardRepository later without refactoring UI or ViewModels.
 */
interface LeaderboardRepository {
    val isOnline: Boolean
    fun getEntries(player: PlayerProfile): List<LeaderboardEntry>
}

class LocalLeaderboardRepository : LeaderboardRepository {
    override val isOnline: Boolean = false

    override fun getEntries(player: PlayerProfile): List<LeaderboardEntry> {
        val playerBest = maxOf(player.bestClassicScore, player.bestTimeAttackScore, player.totalScore / 3)
        val combined = CatalogData.botLeaderboard + LeaderboardEntry(
            id = "current_player",
            name = player.name.ifBlank { "You" },
            avatarId = player.avatarId,
            score = playerBest,
            level = player.level,
            isBot = false,
            isCurrentPlayer = true
        )
        return combined.sortedByDescending { it.score }
    }
}

/**
 * Local persistent storage (SharedPreferences + org.json) serving as
 * the native Android equivalent of LocalStorage.
 */
class LocalGameStore(context: Context) {
    private val prefs: SharedPreferences =
        context.getSharedPreferences("blockverse_2026_store", Context.MODE_PRIVATE)

    fun todayKey(): String =
        SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())

    fun loadProfile(): PlayerProfile {
        val raw = prefs.getString(KEY_PROFILE, null) ?: return PlayerProfile()
        return runCatching {
            val j = JSONObject(raw)
            val starsMap = mutableMapOf<Int, Int>()
            j.optJSONObject("levelStars")?.let { sObj ->
                sObj.keys().forEach { k -> k.toIntOrNull()?.let { starsMap[it] = sObj.optInt(k, 0) } }
            }
            val invMap = mutableMapOf<PowerUpType, Int>()
            PowerUpType.entries.forEach { invMap[it] = 1 }
            j.optJSONObject("powerUpInventory")?.let { pObj ->
                PowerUpType.entries.forEach { type ->
                    if (pObj.has(type.name)) invMap[type] = pObj.optInt(type.name, 0)
                }
            }
            PlayerProfile(
                name = j.optString("name", "BlockMaster"),
                avatarId = j.optString("avatarId", PlayerAvatar.BLOCKY_FAN.id),
                coins = j.optInt("coins", 350),
                xp = j.optInt("xp", 120),
                level = j.optInt("level", 1),
                totalScore = j.optInt("totalScore", 0),
                bestClassicScore = j.optInt("bestClassicScore", 0),
                bestTimeAttackScore = j.optInt("bestTimeAttackScore", 0),
                highestCombo = j.optInt("highestCombo", 0),
                totalLinesCleared = j.optInt("totalLinesCleared", 0),
                totalBlocksPlaced = j.optInt("totalBlocksPlaced", 0),
                totalStarsCollected = j.optInt("totalStarsCollected", 0),
                totalSpecialsCleared = j.optInt("totalSpecialsCleared", 0),
                totalPerfectClears = j.optInt("totalPerfectClears", 0),
                dailyChallengesWon = j.optInt("dailyChallengesWon", 0),
                photoPuzzlesSolved = j.optInt("photoPuzzlesSolved", 0),
                fastestLevelSeconds = j.optInt("fastestLevelSeconds", 0),
                dailyStreak = j.optInt("dailyStreak", 1),
                lastLoginDay = j.optString("lastLoginDay", ""),
                lastDailyClaimDay = j.optString("lastDailyClaimDay", ""),
                highestUnlockedAdventureLevel = j.optInt("highestUnlockedAdventureLevel", 1),
                levelStars = starsMap,
                selectedThemeId = j.optString("selectedThemeId", VisualTheme.ELECTRIC_NEON.id),
                selectedSkinId = j.optString("selectedSkinId", SkinStyle.GLOSSY_3D.id),
                selectedOutfitId = j.optString("selectedOutfitId", MascotOutfit.CYBER_VISOR.id),
                unlockedThemeIds = jsonArrayToSet(j.optJSONArray("unlockedThemeIds"), VisualTheme.ELECTRIC_NEON.id),
                unlockedSkinIds = jsonArrayToSet(j.optJSONArray("unlockedSkinIds"), SkinStyle.GLOSSY_3D.id),
                unlockedOutfitIds = jsonArrayToSet(j.optJSONArray("unlockedOutfitIds"), MascotOutfit.CYBER_VISOR.id),
                unlockedAvatarIds = jsonArrayToSet(j.optJSONArray("unlockedAvatarIds"), PlayerAvatar.BLOCKY_FAN.id) + PlayerAvatar.NEON_CUBE.id,
                powerUpInventory = invMap,
                brainCompletedIds = jsonArrayToSet(j.optJSONArray("brainCompletedIds"), null),
                weeklyEventBest = j.optInt("weeklyEventBest", 0),
                recentGamesScores = jsonArrayToIntList(j.optJSONArray("recentGamesScores"))
            )
        }.getOrDefault(PlayerProfile())
    }

    fun saveProfile(profile: PlayerProfile) {
        val j = JSONObject().apply {
            put("name", profile.name)
            put("avatarId", profile.avatarId)
            put("coins", profile.coins)
            put("xp", profile.xp)
            put("level", profile.level)
            put("totalScore", profile.totalScore)
            put("bestClassicScore", profile.bestClassicScore)
            put("bestTimeAttackScore", profile.bestTimeAttackScore)
            put("highestCombo", profile.highestCombo)
            put("totalLinesCleared", profile.totalLinesCleared)
            put("totalBlocksPlaced", profile.totalBlocksPlaced)
            put("totalStarsCollected", profile.totalStarsCollected)
            put("totalSpecialsCleared", profile.totalSpecialsCleared)
            put("totalPerfectClears", profile.totalPerfectClears)
            put("dailyChallengesWon", profile.dailyChallengesWon)
            put("photoPuzzlesSolved", profile.photoPuzzlesSolved)
            put("fastestLevelSeconds", profile.fastestLevelSeconds)
            put("dailyStreak", profile.dailyStreak)
            put("lastLoginDay", profile.lastLoginDay)
            put("lastDailyClaimDay", profile.lastDailyClaimDay)
            put("highestUnlockedAdventureLevel", profile.highestUnlockedAdventureLevel)
            put("selectedThemeId", profile.selectedThemeId)
            put("selectedSkinId", profile.selectedSkinId)
            put("selectedOutfitId", profile.selectedOutfitId)
            put("weeklyEventBest", profile.weeklyEventBest)
            put("unlockedThemeIds", JSONArray(profile.unlockedThemeIds.toList()))
            put("unlockedSkinIds", JSONArray(profile.unlockedSkinIds.toList()))
            put("unlockedOutfitIds", JSONArray(profile.unlockedOutfitIds.toList()))
            put("unlockedAvatarIds", JSONArray(profile.unlockedAvatarIds.toList()))
            put("brainCompletedIds", JSONArray(profile.brainCompletedIds.toList()))
            put("recentGamesScores", JSONArray(profile.recentGamesScores.takeLast(12)))
            put("levelStars", JSONObject().apply {
                profile.levelStars.forEach { (k, v) -> put(k.toString(), v) }
            })
            put("powerUpInventory", JSONObject().apply {
                profile.powerUpInventory.forEach { (k, v) -> put(k.name, v) }
            })
        }
        prefs.edit().putString(KEY_PROFILE, j.toString()).apply()
    }

    fun loadSettings(): GameSettings {
        val raw = prefs.getString(KEY_SETTINGS, null) ?: return GameSettings()
        return runCatching {
            val j = JSONObject(raw)
            GameSettings(
                darkMode = j.optBoolean("darkMode", true),
                colorBlindMode = j.optBoolean("colorBlindMode", false),
                reducedMotion = j.optBoolean("reducedMotion", false),
                musicVolume = j.optDouble("musicVolume", 0.55).toFloat(),
                sfxVolume = j.optDouble("sfxVolume", 0.85).toFloat(),
                muted = j.optBoolean("muted", false),
                vibrationEnabled = j.optBoolean("vibrationEnabled", true),
                defaultGridSize = if (j.optInt("defaultGridSize", 8) == 10) 10 else 8,
                showHintsButton = j.optBoolean("showHintsButton", true)
            )
        }.getOrDefault(GameSettings())
    }

    fun saveSettings(s: GameSettings) {
        val j = JSONObject().apply {
            put("darkMode", s.darkMode)
            put("colorBlindMode", s.colorBlindMode)
            put("reducedMotion", s.reducedMotion)
            put("musicVolume", s.musicVolume.toDouble())
            put("sfxVolume", s.sfxVolume.toDouble())
            put("muted", s.muted)
            put("vibrationEnabled", s.vibrationEnabled)
            put("defaultGridSize", s.defaultGridSize)
            put("showHintsButton", s.showHintsButton)
        }
        prefs.edit().putString(KEY_SETTINGS, j.toString()).apply()
    }

    fun loadDailyQuests(): List<DailyQuest> {
        val savedDay = prefs.getString(KEY_QUEST_DAY, "")
        val today = todayKey()
        if (savedDay != today) {
            val fresh = CatalogData.defaultDailyQuests()
            saveDailyQuests(fresh)
            return fresh
        }
        val raw = prefs.getString(KEY_QUESTS, null) ?: return CatalogData.defaultDailyQuests()
        return runCatching {
            val arr = JSONArray(raw)
            (0 until arr.length()).map { i ->
                val o = arr.getJSONObject(i)
                DailyQuest(
                    id = o.getString("id"),
                    title = o.getString("title"),
                    target = o.getInt("target"),
                    progress = o.getInt("progress"),
                    rewardCoins = o.getInt("rewardCoins"),
                    rewardXp = o.getInt("rewardXp"),
                    claimed = o.getBoolean("claimed")
                )
            }
        }.getOrDefault(CatalogData.defaultDailyQuests())
    }

    fun saveDailyQuests(quests: List<DailyQuest>) {
        val arr = JSONArray()
        quests.forEach { q ->
            arr.put(JSONObject().apply {
                put("id", q.id)
                put("title", q.title)
                put("target", q.target)
                put("progress", q.progress)
                put("rewardCoins", q.rewardCoins)
                put("rewardXp", q.rewardXp)
                put("claimed", q.claimed)
            })
        }
        prefs.edit()
            .putString(KEY_QUEST_DAY, todayKey())
            .putString(KEY_QUESTS, arr.toString())
            .apply()
    }

    fun loadAchievements(): List<Achievement> {
        val defs = CatalogData.achievementDefinitions()
        val raw = prefs.getString(KEY_ACHIEVEMENTS, null) ?: return defs
        return runCatching {
            val map = JSONObject(raw)
            defs.map { d ->
                val o = map.optJSONObject(d.id)
                if (o != null) d.copy(
                    progress = o.optInt("progress", 0),
                    unlocked = o.optBoolean("unlocked", false)
                ) else d
            }
        }.getOrDefault(defs)
    }

    fun saveAchievements(list: List<Achievement>) {
        val obj = JSONObject()
        list.forEach { a ->
            obj.put(a.id, JSONObject().apply {
                put("progress", a.progress)
                put("unlocked", a.unlocked)
            })
        }
        prefs.edit().putString(KEY_ACHIEVEMENTS, obj.toString()).apply()
    }

    fun saveActiveSession(session: SavedSession?) {
        if (session == null) {
            prefs.edit().remove(KEY_SESSION).apply()
            return
        }
        val j = JSONObject().apply {
            put("mode", session.mode.name)
            put("gridSize", session.gridSize)
            put("adventureLevel", session.adventureLevel)
            put("score", session.score)
            put("linesCleared", session.linesCleared)
            put("combo", session.combo)
            put("movesUsed", session.movesUsed)
            put("multiplierActive", session.multiplierActive)
            put("elapsedSeconds", session.elapsedSeconds)
            put("dailySeed", session.dailySeed ?: "")
            put("cells", JSONArray().apply {
                session.cells.forEach { row ->
                    put(JSONArray().apply {
                        row.forEach { cell ->
                            if (cell == null) put(JSONObject.NULL)
                            else put(JSONObject().apply {
                                put("c", cell.color.name)
                                put("s", cell.special.name)
                                put("i", cell.iceLayers)
                            })
                        }
                    })
                }
            })
            put("tray", JSONArray().apply {
                session.tray.forEach { p ->
                    if (p == null) put(JSONObject.NULL)
                    else put(JSONObject().apply {
                        put("id", p.id)
                        put("n", p.name)
                        put("c", p.color.name)
                        put("s", p.special.name)
                        put("cells", JSONArray().apply {
                            p.cells.forEach { pt -> put("${pt.row},${pt.col}") }
                        })
                    })
                }
            })
            put("objectives", JSONArray().apply {
                session.objectives.forEach { o ->
                    put(JSONObject().apply {
                        put("t", o.type.name)
                        put("tgt", o.target)
                        put("cur", o.current)
                    })
                }
            })
        }
        prefs.edit().putString(KEY_SESSION, j.toString()).apply()
    }

    fun loadActiveSession(): SavedSession? {
        val raw = prefs.getString(KEY_SESSION, null) ?: return null
        return runCatching {
            val j = JSONObject(raw)
            val mode = GameMode.valueOf(j.getString("mode"))
            val cellsArr = j.getJSONArray("cells")
            val cells = (0 until cellsArr.length()).map { r ->
                val rowArr = cellsArr.getJSONArray(r)
                (0 until rowArr.length()).map { c ->
                    if (rowArr.isNull(c)) null
                    else {
                        val o = rowArr.getJSONObject(c)
                        BoardCell(
                            color = BlockColor.valueOf(o.getString("c")),
                            special = SpecialBlockType.valueOf(o.getString("s")),
                            iceLayers = o.optInt("i", 0)
                        )
                    }
                }
            }
            val trayArr = j.getJSONArray("tray")
            val tray = (0 until trayArr.length()).map { idx ->
                if (trayArr.isNull(idx)) null
                else {
                    val o = trayArr.getJSONObject(idx)
                    val pts = o.getJSONArray("cells")
                    val coords = (0 until pts.length()).map { k ->
                        val parts = pts.getString(k).split(",")
                        GridCoord(parts[0].toInt(), parts[1].toInt())
                    }
                    PieceShape(
                        id = o.getString("id"),
                        name = o.getString("n"),
                        cells = coords,
                        color = BlockColor.valueOf(o.getString("c")),
                        special = SpecialBlockType.valueOf(o.getString("s"))
                    )
                }
            }
            val objArr = j.optJSONArray("objectives") ?: JSONArray()
            val objectives = (0 until objArr.length()).map { k ->
                val o = objArr.getJSONObject(k)
                ObjectiveProgress(
                    type = ObjectiveType.valueOf(o.getString("t")),
                    target = o.getInt("tgt"),
                    current = o.getInt("cur")
                )
            }
            SavedSession(
                mode = mode,
                gridSize = j.optInt("gridSize", 8),
                adventureLevel = j.optInt("adventureLevel", 1),
                score = j.optInt("score", 0),
                linesCleared = j.optInt("linesCleared", 0),
                combo = j.optInt("combo", 0),
                movesUsed = j.optInt("movesUsed", 0),
                multiplierActive = j.optInt("multiplierActive", 1),
                elapsedSeconds = j.optInt("elapsedSeconds", 0),
                cells = cells,
                tray = tray,
                objectives = objectives,
                dailySeed = j.optString("dailySeed").takeIf { it.isNotBlank() }
            )
        }.getOrNull()
    }

    fun clearAll() {
        prefs.edit().clear().apply()
    }

    private fun jsonArrayToSet(arr: JSONArray?, fallback: String?): Set<String> {
        val out = mutableSetOf<String>()
        if (fallback != null) out.add(fallback)
        if (arr != null) {
            for (i in 0 until arr.length()) out.add(arr.optString(i))
        }
        return out
    }

    private fun jsonArrayToIntList(arr: JSONArray?): List<Int> {
        if (arr == null) return emptyList()
        return (0 until arr.length()).map { arr.optInt(it, 0) }
    }

    companion object {
        private const val KEY_PROFILE = "profile_v1"
        private const val KEY_SETTINGS = "settings_v1"
        private const val KEY_QUESTS = "quests_v1"
        private const val KEY_QUEST_DAY = "quests_day_v1"
        private const val KEY_ACHIEVEMENTS = "achievements_v1"
        private const val KEY_SESSION = "active_session_v1"
    }
}
