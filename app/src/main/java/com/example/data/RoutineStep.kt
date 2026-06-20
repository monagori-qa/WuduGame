package com.example.data

data class RoutineStep(
    val stepIndex: Int, // 1-based index (1 to 7)
    val title: String,
    val totalTimes: Int, // How many successful swipes are needed (e.g. 3)
    val imageUrl: String,
    val tips: String,
    val promptText: String, // e.g. "SWIPE TO WASH"
    val handleIcon: String, // e.g. "back_hand", "water_drop"
    val progressLabel: String = "" // Custom label if any
)

val HERO_ROUTINE_STEPS = listOf(
    RoutineStep(
        stepIndex = 1,
        title = "Wash hands & wrists",
        totalTimes = 3,
        imageUrl = "https://lh3.googleusercontent.com/aida/AP1WRLtXaPYjNrPIACUPqtqBt-z3wD6EXOpwjvVy2CdrwoNDl-JhEU1nYKglAMWUFBxHe2yqGPg31Vj-Y87Asz24zGgGfOxyKk-sN7Hc9pN-NradijjUWHZz1vNg7joIDE92A_KuZ7m2CuQDzxe6bZFYbFQXCi2pZTHrwcqBt4PVNBVqG5Ak2wYe3oT-TfZsonaJXVXn2C90FMeuClMPDP1EFsI1Clq5MksScmeE8_Ar6SyiozH3dgQ0MHA64nw",
        tips = "Rub soap and form lots of nice, soft bubbles over your wrists and hands!",
        promptText = "WIPE TO WASH",
        handleIcon = "back_hand"
    ),
    RoutineStep(
        stepIndex = 2,
        title = "Sip, Gargle & Spit",
        totalTimes = 3,
        imageUrl = "https://lh3.googleusercontent.com/aida/AP1WRLvlcgTzI5shVfNfcWAiSWzIPgcyeH4hm1QcxXFqHI3ajREVTmZuTpD1YKt3zRlPK6MFjkp_QnDV7vIiGK-8eVT2DoiHRRem-nntckntNpZ__yizSvHqXy0DQdZc-qtLHn5tW7GYAgKGWloobBmAjzPVb8ufodhw7n7MCjk0VGRhO0d8IeAbpd_d-J3GYz9aoUCnRieHJ6gncOrIcbNNiQvZOQumFrG-f2091LJRZ0tNd-7PQ2mOPanDgA",
        tips = "Stand up on your stool, sip some warm water, tilt your head up, gargle, and spit it out!",
        promptText = "SWIPE TO GARGLE",
        handleIcon = "chevron_right"
    ),
    RoutineStep(
        stepIndex = 3,
        title = "Clean your nose",
        totalTimes = 3,
        imageUrl = "https://lh3.googleusercontent.com/aida/AP1WRLtgm2PAKWObS4Hcfav0fhK0eqwUcRSKEOr83EXA7Fwfrfp4jQmGys4Ih_XDSiO5fUlcBJePTOIVzacZdVUf6y_tHkI8GyXHA7YsO4S_u6MlBaCVFvUy7f3wJ8lVgOO-pkKw9z6MhcjC5CQNMA8Xfiozvz4nt5KU9B_wEeA2R7LG58UuEYgIpdBgs0PmwJCUMwvgm1YaAnQUIKnpD1plV0Hn1I9FZSIys1M4wa1QryK8AAMkzNJH8mqMJLI",
        tips = "Gently clean your nose. Let's do it 3 times to make it perfect and clear!",
        promptText = "SWIPE TO CLEAN",
        handleIcon = "chevron_right"
    ),
    RoutineStep(
        stepIndex = 4,
        title = "Wash your face",
        totalTimes = 3,
        imageUrl = "https://lh3.googleusercontent.com/aida/AP1WRLtgm2PAKWObS4Hcfav0fhK0eqwUcRSKEOr83EXA7Fwfrfp4jQmGys4Ih_XDSiO5fUlcBJePTOIVzacZdVUf6y_tHkI8GyXHA7YsO4S_u6MlBaCVFvUy7f3wJ8lVgOO-pkKw9z6MhcjC5CQNMA8Xfiozvz4nt5KU9B_wEeA2R7LG58UuEYgIpdBgs0PmwJCUMwvgm1YaAnQUIKnpD1plV0Hn1I9FZSIys1M4wa1QryK8AAMkzNJH8mqMJLI",
        tips = "Splash water gently on your chubby cheeks, forehead, and chin!",
        promptText = "SWIPE TO WASH",
        handleIcon = "water_drop"
    ),
    RoutineStep(
        stepIndex = 5,
        title = "Wash your arms",
        totalTimes = 3,
        imageUrl = "https://lh3.googleusercontent.com/aida/AP1WRLvNFM8NhkxkyApequWaMLPpGLSQ9hOJTl_lJYkvLP5g-1wlc_cI03PkYbudPIC37T5CPmBH4R20Ocx4QicoyVmUbCQvN8vanWg5wfJEjInNKc9oBf_n-ZItyrnsfKViIf1GJeccpbMj6SIkcMJlc5o4OdLT6GhAwJyBFVR8adWDTv2l7PCIV0MUp0l5DZOIXWgZBZ3L3K-9nnbxatc6LcB8K5RUHCp4ijNdK6XxeUIgxLiHBTornmbFng",
        tips = "Move the soap all the way to your elbows!",
        promptText = "SWIPE TO WASH",
        handleIcon = "soap"
    ),
    RoutineStep(
        stepIndex = 6,
        title = "Refresh your head",
        totalTimes = 1,
        imageUrl = "https://lh3.googleusercontent.com/aida/AP1WRLuLHjNYBiw_lkt67jD0P0Dj6aFys5oj6CTsjt9_HkThGw9QoopnnzXZYOSXemkI77K4v1dER5w7GnCc-9T1BOhoRT-XtN33eK2WqPMRRVJRiQ6mL8wOYqy4aKc6O6TE1-GJyjPqvnqj9CyTlu5hDaI6pxWm2DsLO30b8P-xoqu0Y_5tS8IgVyax3eh7xi45umnr8F7v57dKSnpaZ1HUkmrNvxldNV74Jhbtl9LhA5iFi-SDhPg9ziwnaSE",
        tips = "Dab cool water on your hair and head, feel instantly refreshed!",
        promptText = "SWIPE TO REFRESH",
        handleIcon = "keyboard_double_arrow_right"
    ),
    RoutineStep(
        stepIndex = 7,
        title = "Wash your foot",
        totalTimes = 3,
        imageUrl = "https://lh3.googleusercontent.com/aida/AP1WRLtBqdeQ_ZlsJT475I6CsN-MMJibqvMfpdPRHp_iLWJN97Jl10knWVfO26jxQP-cCmgNJxgmdUZ0RHqGBpqGiFoTfp3o8WnAu4Rqjs82P4GXSOjM2vEXqTS6kyrPVQyvx3KNdJYGif_S0GB80i86ZUD5xvf41Y99W3BzEqCYTJVvl9KyIjg69B9rWcg0O_6utfs9U2jXNX6dgyk-58PUf26Xqp-uE9U25aos9vRpWv4rbENTDYBgFoE0YdA",
        tips = "Scrub those little toes, rinse them clean, and splash the water high!",
        promptText = "WIPE TO WASH",
        handleIcon = "water_drop"
    )
)
