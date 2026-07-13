package com.frostmind

import androidx.annotation.DrawableRes

data class AvatarOption(
    val id: String,
    val label: String,
    @DrawableRes val drawableRes: Int? = null
)

const val DEFAULT_AVATAR_ID = "default_avatar"

val avatarOptions = listOf(
    AvatarOption("default_avatar", "Default", null),
    AvatarOption("avatar_grin", "Classic", R.drawable.avatar_grin),
    AvatarOption("avatar_hug", "Hug", R.drawable.avatar_hug),
    AvatarOption("avatar_wink", "Wink", R.drawable.avatar_wink),
    AvatarOption("avatar_smirk", "Smirk", R.drawable.avatar_smirk),
    AvatarOption("avatar_love", "Love", R.drawable.avatar_love)
)

fun avatarDrawableResForId(avatarId: String): Int? {
    return avatarOptions.firstOrNull { it.id == avatarId }?.drawableRes
}
