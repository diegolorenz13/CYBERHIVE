package com.example.util

import android.content.Context
import org.json.JSONObject

data class InspectionDraft(
    val temperament: String,
    val strength: String,
    val queenSeen: Boolean,
    val eggsPresent: Boolean,
    val broodState: String,
    val queenCellsCount: Int,
    val queenCellsType: String,
    val varroaCount: Int,
    val diseaseFoulbrood: Boolean,
    val diseaseSacBrood: Boolean,
    val diseaseDeformedWing: Boolean,
    val diseaseNosema: Boolean,
    val pestWaxMoth: Boolean,
    val pestAnts: Boolean,
    val pestWasps: Boolean,
    val honeyStoresPercent: Int,
    val pollenStoresPercent: Int,
    val spaceAvailablePercent: Int,
    val feedingNeeded: Boolean,
    val notes: String,
    val nextCheckPlan: String
)

/**
 * Persistenza automatica leggera su SharedPreferences per impostazioni utente,
 * stato dell'ultimo salvataggio e bozze automatiche delle ispezioni.
 */
object AppPrefs {
    private const val PREFS_NAME = "cyberhive_prefs"
    private const val KEY_TEXT_ENLARGED = "is_text_enlarged"
    private const val KEY_ONBOARDING_DONE = "is_onboarding_done"
    private const val KEY_USER_PROFILE = "user_profile"
    private const val KEY_LAST_SAVED_AT = "last_saved_at"
    private const val KEY_LAST_SAVED_ACTION = "last_saved_action"
    private const val KEY_DRAFT_PREFIX = "inspection_draft_"

    private fun prefs(context: Context) =
        context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    fun isTextEnlarged(context: Context): Boolean =
        prefs(context).getBoolean(KEY_TEXT_ENLARGED, false)

    fun setTextEnlarged(context: Context, value: Boolean) {
        prefs(context).edit().putBoolean(KEY_TEXT_ENLARGED, value).apply()
    }

    fun isOnboardingCompleted(context: Context): Boolean =
        prefs(context).getBoolean(KEY_ONBOARDING_DONE, true)

    fun setOnboardingCompleted(context: Context, value: Boolean) {
        prefs(context).edit().putBoolean(KEY_ONBOARDING_DONE, value).apply()
    }

    fun getUserProfile(context: Context): String =
        prefs(context).getString(KEY_USER_PROFILE, "Apicoltore") ?: "Apicoltore"

    fun setUserProfile(context: Context, name: String) {
        prefs(context).edit().putString(KEY_USER_PROFILE, name).apply()
        recordAutoSave(context, "Profilo aggiornato")
    }

    fun recordAutoSave(context: Context, action: String) {
        prefs(context).edit()
            .putLong(KEY_LAST_SAVED_AT, System.currentTimeMillis())
            .putString(KEY_LAST_SAVED_ACTION, action)
            .apply()
    }

    fun getLastSavedAt(context: Context): Long =
        prefs(context).getLong(KEY_LAST_SAVED_AT, 0L)

    fun getLastSavedAction(context: Context): String =
        prefs(context).getString(KEY_LAST_SAVED_ACTION, "") ?: ""

    fun saveInspectionDraft(context: Context, hiveId: Long, draft: InspectionDraft) {
        val json = JSONObject().apply {
            put("temperament", draft.temperament)
            put("strength", draft.strength)
            put("queenSeen", draft.queenSeen)
            put("eggsPresent", draft.eggsPresent)
            put("broodState", draft.broodState)
            put("queenCellsCount", draft.queenCellsCount)
            put("queenCellsType", draft.queenCellsType)
            put("varroaCount", draft.varroaCount)
            put("diseaseFoulbrood", draft.diseaseFoulbrood)
            put("diseaseSacBrood", draft.diseaseSacBrood)
            put("diseaseDeformedWing", draft.diseaseDeformedWing)
            put("diseaseNosema", draft.diseaseNosema)
            put("pestWaxMoth", draft.pestWaxMoth)
            put("pestAnts", draft.pestAnts)
            put("pestWasps", draft.pestWasps)
            put("honeyStoresPercent", draft.honeyStoresPercent)
            put("pollenStoresPercent", draft.pollenStoresPercent)
            put("spaceAvailablePercent", draft.spaceAvailablePercent)
            put("feedingNeeded", draft.feedingNeeded)
            put("notes", draft.notes)
            put("nextCheckPlan", draft.nextCheckPlan)
        }
        prefs(context).edit().putString("$KEY_DRAFT_PREFIX$hiveId", json.toString()).apply()
    }

    fun loadInspectionDraft(context: Context, hiveId: Long): InspectionDraft? {
        val raw = prefs(context).getString("$KEY_DRAFT_PREFIX$hiveId", null) ?: return null
        return try {
            val j = JSONObject(raw)
            InspectionDraft(
                temperament = j.optString("temperament", "Docile"),
                strength = j.optString("strength", "Media"),
                queenSeen = j.optBoolean("queenSeen", false),
                eggsPresent = j.optBoolean("eggsPresent", true),
                broodState = j.optString("broodState", "Buona"),
                queenCellsCount = j.optInt("queenCellsCount", 0),
                queenCellsType = j.optString("queenCellsType", "Nessuna"),
                varroaCount = j.optInt("varroaCount", 0),
                diseaseFoulbrood = j.optBoolean("diseaseFoulbrood", false),
                diseaseSacBrood = j.optBoolean("diseaseSacBrood", false),
                diseaseDeformedWing = j.optBoolean("diseaseDeformedWing", false),
                diseaseNosema = j.optBoolean("diseaseNosema", false),
                pestWaxMoth = j.optBoolean("pestWaxMoth", false),
                pestAnts = j.optBoolean("pestAnts", false),
                pestWasps = j.optBoolean("pestWasps", false),
                honeyStoresPercent = j.optInt("honeyStoresPercent", 60),
                pollenStoresPercent = j.optInt("pollenStoresPercent", 50),
                spaceAvailablePercent = j.optInt("spaceAvailablePercent", 40),
                feedingNeeded = j.optBoolean("feedingNeeded", false),
                notes = j.optString("notes", ""),
                nextCheckPlan = j.optString("nextCheckPlan", "")
            )
        } catch (_: Exception) {
            null
        }
    }

    fun clearInspectionDraft(context: Context, hiveId: Long) {
        prefs(context).edit().remove("$KEY_DRAFT_PREFIX$hiveId").apply()
    }
}
