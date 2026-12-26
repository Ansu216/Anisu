package com.ansu.anime.core.util

import android.content.res.Resources

/** String resources for code that is not composable. MainActivity sets [res], so it follows the app language. */
object AppStrings {
    lateinit var res: Resources
}

fun tx(id: Int, vararg args: Any?): String =
    if (args.isEmpty()) AppStrings.res.getString(id) else AppStrings.res.getString(id, *args)
