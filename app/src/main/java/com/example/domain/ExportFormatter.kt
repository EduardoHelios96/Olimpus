package com.example.domain

import com.example.data.local.ProgressPhoto
import com.example.data.local.PushupSession
import com.example.data.local.RankChangeLog
import com.example.data.local.UserProfile
import org.json.JSONArray
import org.json.JSONObject
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object ExportFormatter {

    private fun isoDate(millis: Long): String {
        val fmt = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss'Z'", Locale.US)
        return fmt.format(Date(millis))
    }

    fun toJsonBackup(
        profile: UserProfile,
        sessions: List<PushupSession>,
        photos: List<ProgressPhoto>,
        logs: List<RankChangeLog>
    ): String {
        val root = JSONObject()
        root.put("app", "OLYMPOS: Ascension")
        root.put("exportedAt", isoDate(System.currentTimeMillis()))

        val profileObj = JSONObject().apply {
            put("warriorName", profile.warriorName)
            put("level", profile.level)
            put("totalXp", profile.totalXp)
            put("streakDays", profile.streakDays)
            put("baselineMaxSet", profile.baselineMaxSet)
            put("preferredVariant", profile.preferredVariant)
        }
        root.put("profile", profileObj)

        val sessionsArr = JSONArray()
        sessions.forEach { s ->
            sessionsArr.put(
                JSONObject().apply {
                    put("id", s.id)
                    put("timestamp", isoDate(s.timestamp))
                    put("reps", s.reps)
                    put("variant", s.variantId)
                    put("cadenceUsed", s.cadenceUsed)
                    put("xpEarned", s.xpEarned)
                    put("inputMode", s.inputMode)
                }
            )
        }
        root.put("sessions", sessionsArr)

        val photosArr = JSONArray()
        photos.forEach { p ->
            photosArr.put(
                JSONObject().apply {
                    put("id", p.id)
                    put("dateTimestamp", isoDate(p.dateTimestamp))
                    put("currentRankTitle", p.currentRankTitle)
                    put("level", p.level)
                    put("streakDays", p.streakDays)
                    put("totalPushupsAccumulated", p.totalPushupsAccumulated)
                    put("dailyReps", p.dailyReps)
                    put("note", p.note ?: JSONObject.NULL)
                }
            )
        }
        root.put("progressPhotos", photosArr)

        val logsArr = JSONArray()
        logs.forEach { log ->
            logsArr.put(
                JSONObject().apply {
                    put("id", log.id)
                    put("timestamp", isoDate(log.timestamp))
                    put("type", log.changeType)
                    put("oldLevel", log.oldLevel)
                    put("newLevel", log.newLevel)
                    put("reason", log.reason)
                }
            )
        }
        root.put("rankLogs", logsArr)
        return root.toString(2)
    }

    fun toCsvLedger(sessions: List<PushupSession>): String {
        val sb = StringBuilder()
        sb.appendLine("id,timestamp,reps,variant,cadence_used,xp_earned,input_mode")
        sessions.forEach { s ->
            sb.appendLine(
                listOf(
                    s.id,
                    isoDate(s.timestamp),
                    s.reps,
                    csvEscape(s.variantId),
                    s.cadenceUsed,
                    s.xpEarned,
                    csvEscape(s.inputMode)
                ).joinToString(",")
            )
        }
        return sb.toString()
    }

    private fun csvEscape(value: String): String {
        val escaped = value.replace("\"", "\"\"")
        return "\"$escaped\""
    }
}
