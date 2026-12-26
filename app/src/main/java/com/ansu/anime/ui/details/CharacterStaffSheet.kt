@file:OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)

package com.ansu.anime.ui.details

import com.ansu.anime.core.util.tx
import com.ansu.anime.R
import com.ansu.anime.anilist.AniListCharacter
import com.ansu.anime.anilist.AniListStaffMember

/** What CharacterStaffSheet renders - either kind of person, normalized to the same shape. */
sealed class PersonDetail {
    abstract val name: String
    abstract val imageUrl: String?
    abstract val subtitle: String
    abstract val bio: String?

    data class Character(val source: AniListCharacter) : PersonDetail() {
        override val name get() = source.name
        override val imageUrl get() = source.imageUrl
        override val subtitle get() = listOfNotNull(source.role.lowercase().replaceFirstChar { it.uppercase() }, source.voiceActorName?.let { tx(R.string.ui_b_236, it) })
            .joinToString(" · ")
        override val bio get() = source.description
    }

    data class Staff(val source: AniListStaffMember) : PersonDetail() {
        override val name get() = source.name
        override val imageUrl get() = source.imageUrl
        override val subtitle get() = source.role
        override val bio get() = source.description
    }
}
