package com.example.ads

import android.app.Activity
import com.google.android.ump.ConsentInformation
import com.google.android.ump.ConsentRequestParameters
import com.google.android.ump.UserMessagingPlatform

/**
 * Handles Google User Messaging Platform (UMP) privacy consent before loading ads.
 */
object ConsentManager {
    fun requestConsent(
        activity: Activity,
        onConsentComplete: (canRequestAds: Boolean, privacyOptionsRequired: Boolean) -> Unit
    ) {
        if (activity.isFinishing || activity.isDestroyed) {
            onConsentComplete(false, false)
            return
        }
        runCatching {
            val consentInfo = UserMessagingPlatform.getConsentInformation(activity)
            val params = ConsentRequestParameters.Builder()
                .setTagForUnderAgeOfConsent(false)
                .build()

            consentInfo.requestConsentInfoUpdate(
                activity,
                params,
                {
                    if (activity.isFinishing || activity.isDestroyed) {
                        onConsentComplete(consentInfo.canRequestAds(), false)
                        return@requestConsentInfoUpdate
                    }
                    UserMessagingPlatform.loadAndShowConsentFormIfRequired(activity) {
                        val privacyRequired =
                            consentInfo.privacyOptionsRequirementStatus ==
                                ConsentInformation.PrivacyOptionsRequirementStatus.REQUIRED
                        onConsentComplete(consentInfo.canRequestAds(), privacyRequired)
                    }
                },
                {
                    val privacyRequired =
                        consentInfo.privacyOptionsRequirementStatus ==
                            ConsentInformation.PrivacyOptionsRequirementStatus.REQUIRED
                    onConsentComplete(consentInfo.canRequestAds(), privacyRequired)
                }
            )
        }.onFailure {
            onConsentComplete(false, false)
        }
    }

    fun showPrivacyOptionsForm(activity: Activity, onDismissed: () -> Unit = {}) {
        if (activity.isFinishing || activity.isDestroyed) {
            onDismissed()
            return
        }
        runCatching {
            UserMessagingPlatform.showPrivacyOptionsForm(activity) {
                onDismissed()
            }
        }.onFailure {
            onDismissed()
        }
    }
}
