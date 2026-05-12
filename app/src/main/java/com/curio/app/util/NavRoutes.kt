package com.curio.app.util

object NavRoutes {
    const val HOME = "home"
    const val SUBJECT_SELECTION = "subject_selection"
    const val CHAT = "chat/{subject}"
    const val ADMIN_LOGIN = "admin_login"
    const val ADMIN_DASHBOARD = "admin_dashboard"
    const val ADMIN_PROVIDER_CONFIG = "admin_provider_config"
    const val ADMIN_SAFETY_CONFIG = "admin_safety_config"
    const val ADMIN_USAGE_CONFIG = "admin_usage_config"
    const val ADMIN_VOICE_CONFIG = "admin_voice_config"
    const val ADMIN_CONVERSATION_LOG = "admin_conversation_log"
    const val ADMIN_CHANGE_PIN = "admin_change_pin"
    const val ADMIN_CHILD_PROFILE = "admin_child_profile"

    fun chatRoute(subject: String) = "chat/$subject"
}
