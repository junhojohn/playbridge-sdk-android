package kr.co.playbridge.commonsdk.internal.interfaces

import android.content.Context
import kr.co.playbridge.commonsdk.api.utils.AdPrivacyUtils

interface IAdPrivacyAdapter {

    fun applyPrivacySettings(context: Context, adPrivacyUtils: AdPrivacyUtils)
}