package com.resolutionfirepro.app

import android.content.Context
import android.content.SharedPreferences
import org.json.JSONArray
import org.json.JSONObject

data class GameConfig(
    val packageName: String,
    val appName: String,
    val width: Int = 1080,
    val height: Int = 2400,
    val density: Int = 420,
    val enabled: Boolean = false,
    val fpsCounterEnabled: Boolean = false,
    val fpsCounterSize: Float = 14f
)

object AppPreferences {

    private const val PREFS_NAME = "resolution_fire_pro_prefs"
    private const val KEY_GAMES = "games_list"
    private const val KEY_DEVICE_WIDTH = "device_width"
    private const val KEY_DEVICE_HEIGHT = "device_height"
    private const val KEY_DEVICE_DENSITY = "device_density"

    private fun prefs(context: Context): SharedPreferences {
        return context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    }

    fun saveDeviceDefaults(context: Context, width: Int, height: Int, density: Int) {
        prefs(context).edit()
            .putInt(KEY_DEVICE_WIDTH, width)
            .putInt(KEY_DEVICE_HEIGHT, height)
            .putInt(KEY_DEVICE_DENSITY, density)
            .apply()
    }

    fun getDeviceWidth(context: Context): Int =
        prefs(context).getInt(KEY_DEVICE_WIDTH, 1080)

    fun getDeviceHeight(context: Context): Int =
        prefs(context).getInt(KEY_DEVICE_HEIGHT, 2400)

    fun getDeviceDensity(context: Context): Int =
        prefs(context).getInt(KEY_DEVICE_DENSITY, 420)

    fun getGames(context: Context): List<GameConfig> {
        val json = prefs(context).getString(KEY_GAMES, "[]") ?: "[]"
        val result = mutableListOf<GameConfig>()
        try {
            val array = JSONArray(json)
            for (i in 0 until array.length()) {
                val obj = array.getJSONObject(i)
                result.add(
                    GameConfig(
                        packageName = obj.optString("packageName"),
                        appName = obj.optString("appName"),
                        width = obj.optInt("width", getDeviceWidth(context)),
                        height = obj.optInt("height", getDeviceHeight(context)),
                        density = obj.optInt("density", getDeviceDensity(context)),
                        enabled = obj.optBoolean("enabled", false),
                        fpsCounterEnabled = obj.optBoolean("fpsCounterEnabled", false),
                        fpsCounterSize = obj.optDouble("fpsCounterSize", 14.0).toFloat()
                    )
                )
            }
        } catch (_: Exception) {
        }
        return result
    }

    fun saveGames(context: Context, games: List<GameConfig>) {
        val array = JSONArray()
        for (game in games) {
            val obj = JSONObject()
            obj.put("packageName", game.packageName)
            obj.put("appName", game.appName)
            obj.put("width", game.width)
            obj.put("height", game.height)
            obj.put("density", game.density)
            obj.put("enabled", game.enabled)
            obj.put("fpsCounterEnabled", game.fpsCounterEnabled)
            obj.put("fpsCounterSize", game.fpsCounterSize.toDouble())
            array.put(obj)
        }
        prefs(context).edit().putString(KEY_GAMES, array.toString()).apply()
    }

    fun addGame(context: Context, config: GameConfig) {
        val list = getGames(context).toMutableList()
        list.removeAll { it.packageName == config.packageName }
        list.add(config)
        saveGames(context, list)
    }

    fun removeGame(context: Context, packageName: String) {
        val list = getGames(context).toMutableList()
        list.removeAll { it.packageName == packageName }
        saveGames(context, list)
    }

    fun updateGame(context: Context, config: GameConfig) {
        val list = getGames(context).toMutableList()
        val index = list.indexOfFirst { it.packageName == config.packageName }
        if (index >= 0) {
            list[index] = config
        } else {
            list.add(config)
        }
        saveGames(context, list)
    }

    fun disableAllGames(context: Context) {
        val list = getGames(context).map { it.copy(enabled = false) }
        saveGames(context, list)
    }

    fun getEnabledGame(context: Context): GameConfig? {
        return getGames(context).firstOrNull { it.enabled }
    }
}
