package com.revertron.mimir.ui

import android.content.Context
import androidx.preference.PreferenceManager
import com.revertron.mimir.R

object SettingsData {

    const val KEY_AUTO_UPDATES = "auto-updates"
    const val KEY_IMAGES_FORMAT = "images-format"
    const val KEY_IMAGES_QUALITY = "images-quality"
    const val KEY_MESSAGE_FONT_SIZE = "message-font-size"
    const val KEY_CONTACT_REQUESTS_FROM = "contact-requests-from"
    const val KEY_AUTO_DOWNLOAD_CONTACTS = "auto-download-contacts"
    const val KEY_AUTO_DOWNLOAD_OTHERS = "auto-download-others"
    const val KEY_AUTO_DOWNLOAD_GROUPS = "auto-download-groups"
    const val KEY_VOICE_QUALITY = "voice-quality"
    const val KEY_FILE_SERVER_PUBKEY = "file-server-pubkey"
    const val KEY_CALL_MEDIATOR_PUBKEY = "call-mediator-pubkey"
    const val KEY_CLIENT_PRIORITY = "client-priority"
    const val DEFAULT_CLIENT_PRIORITY = 1

    const val DEFAULT_AUTO_DOWNLOAD_CONTACTS = "10485760"
    const val DEFAULT_AUTO_DOWNLOAD_OTHERS = "0"
    const val DEFAULT_AUTO_DOWNLOAD_GROUPS = "10485760"

    fun autoDownloadCaps(context: Context): Triple<Long, Long, Long> {
        val sp = PreferenceManager.getDefaultSharedPreferences(context)
        fun cap(key: String, default: String) =
            (sp.getString(key, default) ?: default).toLongOrNull() ?: default.toLong()
        return Triple(
            cap(KEY_AUTO_DOWNLOAD_CONTACTS, DEFAULT_AUTO_DOWNLOAD_CONTACTS),
            cap(KEY_AUTO_DOWNLOAD_OTHERS, DEFAULT_AUTO_DOWNLOAD_OTHERS),
            cap(KEY_AUTO_DOWNLOAD_GROUPS, DEFAULT_AUTO_DOWNLOAD_GROUPS),
        )
    }

    fun create(context: Context): List<SettingsAdapter.Item> {
        val sp = PreferenceManager.getDefaultSharedPreferences(context)
        return listOf(
            SettingsAdapter.Item(R.string.ygg_language, R.string.ygg_language, R.string.ygg_language_desc, false, iconRes = R.drawable.ic_settings),
            SettingsAdapter.Item(R.string.ygg_wallpaper, R.string.ygg_wallpaper, R.string.ygg_wallpaper_desc, false, iconRes = R.drawable.ic_file_image_outline),
            SettingsAdapter.Item(R.string.ygg_theme_mode, R.string.ygg_theme_mode, R.string.ygg_theme_mode_desc, false, iconRes = R.drawable.ic_theme_moon),
            SettingsAdapter.Item(R.string.receive_settings, R.string.receive_settings, R.string.receive_settings_desc, false, iconRes = R.drawable.ic_arrow_up_right),
            SettingsAdapter.Item(R.string.resize_big_pics, R.string.resize_big_pics, R.string.resize_big_pics_desc, false, iconRes = R.drawable.ic_file_image_outline),
            SettingsAdapter.Item(R.string.client_priority, R.string.client_priority, R.string.client_priority_desc, false, iconRes = R.drawable.ic_plus_network_outline),
            SettingsAdapter.Item(R.string.voice_message_quality, R.string.voice_message_quality, R.string.voice_message_quality_desc, false, iconRes = R.drawable.ic_microphone_outline),
            SettingsAdapter.Item(R.string.message_font_size, R.string.message_font_size, R.string.message_font_size_desc, false, iconRes = R.drawable.ic_book_edit_outline),
            SettingsAdapter.Item(R.string.backup_and_restore, R.string.backup_and_restore, R.string.backup_and_restore_desc, false, iconRes = R.drawable.ic_folder_download_outline),
            SettingsAdapter.Item(R.string.manage_files, R.string.manage_files, R.string.manage_files_desc, false, iconRes = R.drawable.ic_file_document_outline),
            SettingsAdapter.Item(R.string.automatic_updates_checking, R.string.automatic_updates_checking, R.string.automatic_updates_checking_desc, true, sp.getBoolean(KEY_AUTO_UPDATES, true), iconRes = R.drawable.ic_alert_circle),
            SettingsAdapter.Item(R.string.check_for_updates, R.string.check_for_updates, R.string.check_for_updates_desc, false, iconRes = R.drawable.ic_plus_network_outline),
            SettingsAdapter.Item(R.string.advanced, R.string.advanced, R.string.advanced_desc, false, iconRes = R.drawable.ic_settings),
            SettingsAdapter.Item(R.string.action_about, R.string.action_about, R.string.action_about_desc, false, iconRes = R.drawable.ic_info_outline)
        )
    }

    fun createReceiveSettings(context: Context): List<SettingsAdapter.Item> {
        return listOf(
            SettingsAdapter.Item(R.string.contact_requests_from, R.string.contact_requests_from, R.string.contact_requests_from_desc, false, iconRes = R.drawable.ic_account_question_outline),
            SettingsAdapter.Item(R.string.auto_download_contacts, R.string.auto_download_contacts, R.string.auto_download_contacts_desc, false, iconRes = R.drawable.ic_folder_download_outline),
            SettingsAdapter.Item(R.string.auto_download_others, R.string.auto_download_others, R.string.auto_download_others_desc, false, iconRes = R.drawable.ic_contact_add),
            SettingsAdapter.Item(R.string.auto_download_groups, R.string.auto_download_groups, R.string.auto_download_groups_desc, false, iconRes = R.drawable.ic_account_multiple_outline),
        )
    }
}
