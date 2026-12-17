package kr.co.playbridge.admob.adapter.api

import kr.co.playbridge.admob.adapter.internal.AdmobAdInspectorImpl
import kr.co.playbridge.commonsdk.internal.interfaces.IAdInspector

class AdmobAdInspector: IAdInspector by AdmobAdInspectorImpl()