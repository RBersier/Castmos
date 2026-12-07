package com.example.castmos.data

import androidx.compose.ui.graphics.Color
import com.example.castmos.ui.icons.CastmosIcons

/**
 * Contenu de démonstration repris du prototype : podcasts, épisodes, catégories et chaînes.
 */
object Catalog {

    private fun cover(top: Long, bottom: Long, glyph: androidx.compose.ui.graphics.vector.ImageVector, tint: Long) =
        CoverArt(Color(top), Color(bottom), glyph, Color(tint))

    val shows: List<Show> = listOf(
        Show(
            "orbital-notes", "Orbital Notes", "Astronomy", "Far Reach Audio",
            "Stories about the night sky, the people who study it, and our place in the universe.",
            cover(0xFF503172, 0xFF25193D, CastmosIcons.CoverOrbitalNotes, 0xFFE7D1FC),
            keywords = listOf("space", "moon", "stars"),
        ),
        Show(
            "signal-theory", "Signal Theory", "Technology", "Pylon Audio",
            "Investigations into the networks, signals, and machines behind ordinary life.",
            cover(0xFF2C4968, 0xFF1B293E, CastmosIcons.CoverSignalTheory, 0xFFBBDCFF),
        ),
        Show(
            "night-archive", "Night Archive", "True Crime", "Night Desk",
            "Reported stories from missing records, unsolved cases, and overlooked archives.",
            cover(0xFF63334E, 0xFF311A31, CastmosIcons.CoverNightArchive, 0xFFFFD2E5),
        ),
        Show(
            "fieldwork", "Fieldwork", "Science", "Field House Audio",
            "Take the long way to the answer with scientists working outside the lab.",
            cover(0xFF43615E, 0xFF1F3138, CastmosIcons.CoverFieldwork, 0xFFC8E5D5),
        ),
        Show(
            "deep-signal", "Deep Signal", "Astronomy", "Far Reach Audio",
            "A close listen to the quietest clues astronomers have found in deep space.",
            cover(0xFF54395F, 0xFF251B37, CastmosIcons.CoverDeepSignal, 0xFFF8D56F),
        ),
        Show(
            "futureproof", "Futureproof", "Technology", "Pylon Audio",
            "Careful reporting on new tools and the futures they might make possible.",
            cover(0xFF364675, 0xFF222747, CastmosIcons.CoverFutureproof, 0xFFB9CDFB),
        ),
        Show(
            "past-tense", "Past Tense", "History", "Night Desk",
            "History told through the diaries, maps, and artifacts people left behind.",
            cover(0xFF715551, 0xFF382832, CastmosIcons.CoverPastTense, 0xFFF5CCC0),
        ),
        Show(
            "open-circuit", "Open Circuit", "Technology", "Pylon Audio",
            "A practical tour through the technology we rely on and rarely get to see.",
            cover(0xFF395266, 0xFF1C293F, CastmosIcons.CoverOpenCircuit, 0xFFA9E1ED),
        ),
        Show(
            "the-long-view", "The Long View", "News", "Common Journal",
            "Context and conversation for people who want to understand the week’s big stories.",
            cover(0xFF2B5A64, 0xFF1A313A, CastmosIcons.CoverLongView, 0xFFC8EAF3),
        ),
        Show(
            "studio-north", "Studio North", "Culture", "Common Journal",
            "Conversations with the artists, communities, and critics shaping culture today.",
            cover(0xFF5F3D6A, 0xFF33223D, CastmosIcons.CoverStudioNorth, 0xFFE7C6F9),
        ),
        Show(
            "side-quest", "Side Quest", "Video Games", "Pylon Audio",
            "Explore game systems and the creative decisions behind the worlds we play.",
            cover(0xFF594B77, 0xFF2B294A, CastmosIcons.CoverSideQuest, 0xFFDCD0FE),
        ),
        Show(
            "small-steps", "Small Steps", "Personal Growth", "Field House Audio",
            "Approachable conversations about habits, attention, and making time for change.",
            cover(0xFF436857, 0xFF233E37, CastmosIcons.CoverSmallSteps, 0xFFBFEDD2),
        ),
        Show(
            "hidden-systems", "Hidden Systems", "Technology", "Pylon Audio",
            "An infrastructure series about the invisible networks we rely on every day.",
            cover(0xFF58528B, 0xFF202747, CastmosIcons.CoverHiddenSystems, 0xFFC6CDF8),
        ),
        Show(
            "the-long-nowhere", "The Long Nowhere", "Science", "Field House Audio",
            "Slow journeys through big questions in physics, nature and the way we see the world.",
            cover(0xFF6B4436, 0xFF332121, CastmosIcons.CoverLongNowhere, 0xFFF1C8AC),
        ),
        Show(
            "the-map-room", "The Map Room", "History", "Night Desk",
            "An atlas of hidden histories told through the places we pass every day.",
            cover(0xFF65506A, 0xFF29182D, CastmosIcons.CoverMapRoom, 0xFFF1D0A4),
        ),
        Show(
            "deep-signal-dispatch", "Deep Signal Dispatch", "Science", "Far Reach Audio",
            "Short dispatches from researchers translating unusual discoveries into everyday language.",
            cover(0xFF35556D, 0xFF1C2B38, CastmosIcons.AudioSignal, 0xFFBFE3EE),
        ),
        Show(
            "deadpan-radio", "Deadpan Radio", "Comedy", "Common Journal",
            "Comedians turn ordinary mishaps and strange conversations into sharply observed stories.",
            cover(0xFF6B4A58, 0xFF33222C, CastmosIcons.CategoryComedy, 0xFFF6CFE0),
        ),
        Show(
            "in-on-the-joke", "In on the Joke", "Comedy", "Common Journal",
            "Working comics break down one joke and the real story behind it in every episode.",
            cover(0xFF5B4D68, 0xFF2C2536, CastmosIcons.CategoryComedy, 0xFFE5D4F7),
        ),
    )

    private val showsById = shows.associateBy { it.id }

    fun show(id: String): Show = showsById.getValue(id)

    /** Catalogue d'épisodes : l'indice reprend l'ordre de la file du prototype. */
    val episodes: List<Episode> = listOf(
        Episode(0, "The Quiet Side of the Moon", "orbital-notes", 48, "Explore the Moon’s far side and the observations that changed how we understand it."),
        Episode(1, "The Lighthouse Logbook", "night-archive", 51),
        Episode(2, "A Year Without GPS", "signal-theory", 42),
        Episode(3, "The Internet of Fungi", "fieldwork", 36),
        Episode(4, "The Internet Beneath Us", "hidden-systems", 44),
        Episode(5, "The Shape of Empty Space", "the-long-nowhere", 51),
        Episode(6, "Echoes from Europa", "deep-signal", 33),
        Episode(7, "The Cities Under Our Feet", "the-map-room", 39),
        Episode(8, "Repairing the Future", "futureproof", 38),
        Episode(9, "The Observatory Tapes", "night-archive", 46),
        Episode(10, "The Last Broadcast", "signal-theory", 31),
        Episode(11, "The Coldest Field Lab", "fieldwork", 38),
        Episode(12, "Inside the Power Grid", "hidden-systems", 38),
        Episode(13, "The Weight of a Shadow", "the-long-nowhere", 46),
        Episode(14, "The Silence Between Stars", "deep-signal", 44),
        Episode(15, "A Border Drawn in Ink", "the-map-room", 41),
        Episode(16, "The Patient Machine", "futureproof", 34),
        Episode(17, "Midnight Signals", "night-archive", 25),
        Episode(18, "When GPS Falls Silent", "signal-theory", 38),
        Episode(19, "Where Rivers Change Course", "fieldwork", 42),
        Episode(20, "Why Clocks Agree", "hidden-systems", 31),
        Episode(21, "A Place for Silence", "the-long-nowhere", 43),
        Episode(22, "Listening for a Pulse", "deep-signal", 37),
        Episode(23, "The Road to Samarkand", "the-map-room", 48),
        Episode(24, "After the Password", "futureproof", 35),
        Episode(25, "The Archive Beneath the Ice", "deep-signal-dispatch", 26),
        Episode(26, "What a Sample Leaves Behind", "deep-signal-dispatch", 25),
        Episode(27, "A Map of Starlight", "orbital-notes", 38),
        Episode(28, "A Week of Solar Storms", "the-long-view", 31),
        Episode(29, "The Cost of Cooling", "the-long-view", 29),
        Episode(30, "A City Under the City", "past-tense", 41),
        Episode(31, "A Map Without Borders", "past-tense", 39),
        Episode(32, "Making Room to Listen", "studio-north", 36),
        Episode(33, "An Atlas of Local Sound", "studio-north", 33),
        Episode(34, "An Unhelpful Map", "deadpan-radio", 29),
        Episode(35, "Please Hold", "deadpan-radio", 24),
        Episode(36, "Building a Believable World", "side-quest", 39),
        Episode(37, "The Sound of a Level", "side-quest", 35),
        Episode(38, "A Slower Morning", "small-steps", 25),
        Episode(39, "Attention on Purpose", "small-steps", 32),
        Episode(40, "The Perfect Pause", "in-on-the-joke", 33),
        Episode(41, "A Very Small Disaster", "in-on-the-joke", 28),
        Episode(42, "The Cable Under the Ocean", "open-circuit", 45),
        Episode(43, "Why Computers Keep Time", "open-circuit", 34),
    )

    fun episode(id: Int): Episode = episodes[id]

    fun episodesOf(showId: String): List<Episode> = episodes.filter { it.showId == showId }

    /** Ordre de lecture aléatoire fixe utilisé par le prototype quand « Shuffle » est actif. */
    val shuffleOrder: List<Int> = listOf(
        1, 5, 14, 27, 29, 22, 20, 30, 40, 23, 13, 28, 9, 42, 6, 17, 25, 31, 26, 16, 3, 37,
        10, 43, 7, 33, 32, 38, 15, 39, 41, 35, 21, 18, 11, 0, 2, 4, 12, 24, 19, 34, 36, 8,
    )

    val categories: List<Category> = listOf(
        Category("Astronomy", "Explore the science and stories behind the sky.", CastmosIcons.CategoryAstronomy, Color(0xFF23182F), Color(0xFF3E2B50), Color(0xFF302140), Color(0xFFE3C7FF)),
        Category("Technology", "Follow the ideas, networks, and people behind our tools.", CastmosIcons.CategoryTechnology, Color(0xFF161E30), Color(0xFF2B3A55), Color(0xFF1D2941), Color(0xFFB2CEF7)),
        Category("True Crime", "Hear reported investigations and stories from the record.", CastmosIcons.CategoryTrueCrime, Color(0xFF291B28), Color(0xFF493143), Color(0xFF3C2736), Color(0xFFF4B9CF)),
        Category("Science", "Listen to evidence, discovery, and research in practice.", CastmosIcons.CategoryScience, Color(0xFF21182F), Color(0xFF3B2A4E), Color(0xFF2A1E3A), Color(0xFFD4B9FA)),
        Category("News", "Go beyond the headlines with reporting and context.", CastmosIcons.CategoryNews, Color(0xFF17222A), Color(0xFF2B4047), Color(0xFF20313B), Color(0xFFB0DFDF)),
        Category("History", "Explore the past through records, places, and personal stories.", CastmosIcons.CategoryHistory, Color(0xFF28202B), Color(0xFF483443), Color(0xFF352737), Color(0xFFF0C5DB)),
        Category("Culture", "Meet creators and listen to ideas shaping culture.", CastmosIcons.CategoryCulture, Color(0xFF231A32), Color(0xFF412F50), Color(0xFF302341), Color(0xFFF3BCE9)),
        Category("Comedy", "Find comic stories and close looks at how jokes work.", CastmosIcons.CategoryComedy, Color(0xFF2A2130), Color(0xFF4A3648), Color(0xFF3D2F42), Color(0xFFF9D69B)),
        Category("Video Games", "Listen to conversations about game worlds, design, and play.", CastmosIcons.CategoryVideoGames, Color(0xFF191D31), Color(0xFF303852), Color(0xFF232A41), Color(0xFFBDD5FC)),
        Category("Personal Growth", "Explore small changes in habits, focus, and everyday life.", CastmosIcons.CategoryPersonalGrowth, Color(0xFF1C232C), Color(0xFF33424B), Color(0xFF28383F), Color(0xFFBDDED2)),
    )

    val channels: List<Channel> = listOf(
        Channel("Far Reach Audio", "An independent audio network for stories about space and discovery."),
        Channel("Night Desk", "An audio studio exploring the historical record and the stories it leaves open."),
        Channel("Pylon Audio", "Original podcasts about how technology shapes the way we live."),
        Channel("Field House Audio", "An independent podcast studio exploring science and everyday curiosity."),
        Channel("Common Journal", "A newsroom and studio for culture, comedy and the week’s conversations."),
    )

    fun showsInCategory(name: String): List<Show> = shows.filter { it.category == name }

    fun showsOfChannel(name: String): List<Show> = shows.filter { it.channel == name }

    /** Podcasts mis en avant dans « Trending » (aperçu = 6 premiers, page complète = 12). */
    val trending: List<Show> = listOf(
        "orbital-notes", "signal-theory", "night-archive", "fieldwork", "deep-signal", "futureproof",
        "past-tense", "open-circuit", "the-long-view", "studio-north", "side-quest", "small-steps",
    ).map(::show)

    /** Recommandations du fil d'accueil. */
    val feed: List<Show> = listOf("hidden-systems", "the-long-nowhere", "deep-signal", "the-map-room").map(::show)

    /** Épisodes « Resume Listening » (le premier est mis en avant). */
    val resumeListening: List<Int> = listOf(0, 1, 9, 17)

    /** Positions de lecture initiales (en secondes) des épisodes commencés. */
    val initialProgress: Map<Int, Int> = mapOf(
        0 to 30 * 60,   // 18 min left
        1 to 24 * 60,   // 27 min left
        9 to 24 * 60,   // 22 min left
        17 to 9 * 60,   // 16 min left
    )

    val dailyCast: List<DailyCastEntry> = listOf(
        DailyCastEntry(2, "Today"),
        DailyCastEntry(3, "Yesterday"),
        DailyCastEntry(10, "2 days ago"),
        DailyCastEntry(18, "3 days ago"),
    )

    /** Episodes aimés au démarrage (24 épisodes, comme dans le prototype). */
    val initialLikedEpisodes: Set<Int> = (1..24).toSet()

    /** Podcasts aimés au démarrage (8 podcasts). */
    val initialLikedShows: Set<String> = setOf(
        "night-archive", "signal-theory", "fieldwork", "hidden-systems",
        "the-long-nowhere", "deep-signal", "the-map-room", "futureproof",
    )

    val identities: List<ProfileIdentity> = listOf(
        ProfileIdentity("Nova Reyes", "@novareyes"),
        ProfileIdentity("Avery Chen", "@averychen"),
        ProfileIdentity("Maya Laurent", "@mayalaurent"),
    )

    /** Recherches récentes proposées au démarrage. */
    val initialRecentSearches: List<String> = listOf("Deep Signal", "Astronomy")
}
