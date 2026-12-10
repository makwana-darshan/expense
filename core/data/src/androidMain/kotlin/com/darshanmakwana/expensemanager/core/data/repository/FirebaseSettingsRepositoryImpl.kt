package com.darshanmakwana.expensemanager.core.data.repository

import com.darshanmakwana.expensemanager.core.repository.FirebaseSettingsRepository
import com.google.firebase.remoteconfig.FirebaseRemoteConfig

class FirebaseSettingsRepositoryImpl(
    private val firebaseRemoteConfig: FirebaseRemoteConfig,
) : FirebaseSettingsRepository {

    override fun getPrivacyURL(): String = value("privacy_url").ifBlank {
        DEFAULT_PRIVACY_URL
    }

    override fun getTermsURL(): String = value("terms_url").ifBlank {
        DEFAULT_TERMS_URL
    }

    override fun getAboutUsURL(): String = value("about_us_url").ifBlank {
        DEFAULT_ABOUT_US_URL
    }

    override fun getGithubURL(): String = value("github_url").ifBlank {
        DEFAULT_GITHUB_URL
    }

    override fun getLinkedInURL(): String = value("linkedin_url").ifBlank {
        DEFAULT_LINKEDIN_URL
    }

    override fun getFeedbackEmail(): String = value("feedback_email").ifBlank {
        DEFAULT_FEEDBACK_EMAIL
    }

    /** A Remote Config value, or blank (so the built-in default is used) if Firebase fails. */
    private fun value(key: String): String = runCatching { firebaseRemoteConfig.getString(key) }.getOrDefault("")

    companion object {
        private const val DEFAULT_PRIVACY_URL: String =
            "https://github.com/makwana-darshan/expensemanager#privacy"
        private const val DEFAULT_TERMS_URL: String =
            "https://github.com/makwana-darshan/expensemanager#terms"
        private const val DEFAULT_ABOUT_US_URL: String =
            "https://github.com/makwana-darshan/expensemanager"
        private const val DEFAULT_GITHUB_URL: String = "https://github.com/makwana-darshan"
        private const val DEFAULT_LINKEDIN_URL: String =
            "https://www.linkedin.com/in/darshan-makwana-dev"
        private const val DEFAULT_FEEDBACK_EMAIL: String = "makwanadarshan901@gmail.com"
    }
}
