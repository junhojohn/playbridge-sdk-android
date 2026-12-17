package kr.co.playbridge.admob.adapter.api

import kr.co.playbridge.admob.adapter.internal.AdmobAdPrivacyAdapterImpl
import kr.co.playbridge.commonsdk.internal.interfaces.IAdPrivacyAdapter

class AdmobAdPrivacyAdapter : IAdPrivacyAdapter by AdmobAdPrivacyAdapterImpl()