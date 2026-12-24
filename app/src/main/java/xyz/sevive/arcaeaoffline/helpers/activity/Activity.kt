package xyz.sevive.arcaeaoffline.helpers.activity

import android.app.Activity

fun Activity.getSourcePackageName(): String? = intent.`package` ?: referrer?.toString()?.replace("android-app://", "")
