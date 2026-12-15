package com.example.data

object ScriptureRepository {

    val passages: List<ScripturePassage> = listOf(
        // BIBLE PASSAGES (Public Domain KJV)
        ScripturePassage(
            id = "bible_1cor_10_13",
            source = ScriptureSource.BIBLE,
            reference = "1 Corinthians 10:13",
            title = "A Way to Escape Temptation",
            topic = ScriptureTopic.OVERCOMING_TEMPTATION,
            verseText = "There hath no temptation taken you but such as is common to man: but God is faithful, who will not suffer you to be tempted above that ye are able; but will with the temptation also make a way to escape, that ye may be able to bear it.",
            childReflection = "Everyone feels pulled to make wrong choices sometimes. God always gives you a safe door out—you can ask a parent or step away from the screen.",
            teenReflection = "You are not alone in this battle. Temptation feels intense for a few minutes, but there is always an exit—close the app, move rooms, and breathe.",
            adultReflection = "Urges are temporary neurochemical waves, not commands. God promises an exit ramp in every moment of struggle—use the SOS pause and leave the trigger environment.",
            actionStep = "Put your phone down for 5 minutes and walk to a shared space or take ten slow breaths."
        ),
        ScripturePassage(
            id = "bible_proverbs_4_23",
            source = ScriptureSource.BIBLE,
            reference = "Proverbs 4:23",
            title = "Guard Your Heart Above All",
            topic = ScriptureTopic.GUARDING_HEART_EYES,
            verseText = "Keep thy heart with all diligence; for out of it are the issues of life.",
            childReflection = "Your heart and mind are like a precious garden. Choose good, kind things to watch so your thoughts stay bright and peaceful.",
            teenReflection = "What you feed your eyes shapes your peace and confidence. Protecting your feeds and search habits protects your future self.",
            adultReflection = "Sobriety begins long before a moment of crisis—it starts with guarding what enters your mind, late-night scrolling habits, and unguarded solitude.",
            actionStep = "Review your locked apps and turn on Safe DNS before late-evening hours."
        ),
        ScripturePassage(
            id = "bible_psalm_51_10",
            source = ScriptureSource.BIBLE,
            reference = "Psalm 51:10",
            title = "Create in Me a Clean Heart",
            topic = ScriptureTopic.MERCY_AND_RENEWAL,
            verseText = "Create in me a clean heart, O God; and renew a right spirit within me.",
            childReflection = "Whenever you make a mistake, you can always ask God for a fresh, clean start and try again today.",
            teenReflection = "Shame keeps people stuck, but honest renewal moves you forward. A slip does not erase your worth—ask for a steady spirit and restart right now.",
            adultReflection = "Recovery is not built on self-hatred; it is built on grace, honesty, and daily renewal. Release guilt and recommit to your next right choice.",
            actionStep = "Log an honest check-in today and write one healthy routine to replace your main trigger."
        ),
        ScripturePassage(
            id = "bible_job_31_1",
            source = ScriptureSource.BIBLE,
            reference = "Job 31:1",
            title = "A Covenant with My Eyes",
            topic = ScriptureTopic.GUARDING_HEART_EYES,
            verseText = "I made a covenant with mine eyes; why then should I think upon a maid?",
            childReflection = "Practice looking away quickly if you ever see something uncomfortable or inappropriate on a screen.",
            teenReflection = "Make a clear decision before the scroll starts: the first glance is not your fault, the second choice is yours. Turn away immediately.",
            adultReflection = "Boundaries decided in calm moments protect you in weak moments. Keep explicit filters active so your eyes are never ambushed.",
            actionStep = "Enable keyword blocking and lock tempting social or video apps during trigger hours."
        ),
        ScripturePassage(
            id = "bible_phil_4_8",
            source = ScriptureSource.BIBLE,
            reference = "Philippians 4:8",
            title = "Dwell on What Is Pure",
            topic = ScriptureTopic.PEACE_AND_STRENGTH,
            verseText = "Whatsoever things are true, whatsoever things are honest, whatsoever things are just, whatsoever things are pure, whatsoever things are lovely, whatsoever things are of good report; if there be any virtue, and if there be any praise, think on these things.",
            childReflection = "Fill your mind with true, kind, and uplifting stories, music, and hobbies you enjoy.",
            teenReflection = "You cannot just fight bad habits with willpower—you replace them with better focus, friendships, sports, learning, and peace.",
            adultReflection = "Lasting freedom replaces compulsive distraction with meaningful purpose. Redirect restless energy toward creative work, prayer, or rest.",
            actionStep = "Choose one uplifting activity for the next 20 minutes instead of aimless scrolling."
        ),
        ScripturePassage(
            id = "bible_2tim_2_22",
            source = ScriptureSource.BIBLE,
            reference = "2 Timothy 2:22",
            title = "Flee Youthful Lusts",
            topic = ScriptureTopic.OVERCOMING_TEMPTATION,
            verseText = "Flee also youthful lusts: but follow righteousness, faith, charity, peace, with them that call on the Lord out of a pure heart.",
            childReflection = "When something feels wrong or unsafe online, run toward what is good and tell a trusted adult.",
            teenReflection = "You don't win against lust by arguing with it—you win by fleeing fast and staying connected with healthy people.",
            adultReflection = "Don't negotiate with an urge. Step physically away from the device, reach out to a trusted friend or mentor, and protect your peace.",
            actionStep = "Leave your phone charging outside the bedroom tonight."
        ),

        // QURAN PASSAGES (Public Domain Abdullah Yusuf Ali / Pickthall style)
        ScripturePassage(
            id = "quran_nur_24_30",
            source = ScriptureSource.QURAN,
            reference = "Surah An-Nur 24:30",
            title = "Lower the Gaze & Guard Modesty",
            topic = ScriptureTopic.GUARDING_HEART_EYES,
            verseText = "Say to the believing men that they should lower their gaze and guard their modesty: that will make for greater purity for them: and Allah is well acquainted with all that they do.",
            childReflection = "Keeping our eyes kind and modest helps our hearts stay calm, respectful, and pure.",
            teenReflection = "Lowering your gaze in the digital age means scrolling past harmful images and protecting your eyes from what steals your focus and dignity.",
            adultReflection = "Purity of heart grows from discipline of the eyes. Guarding your gaze online brings immediate inner clarity, humility, and spiritual peace.",
            actionStep = "Turn on strict DNS filtering and unfollow accounts that trigger unwanted desires."
        ),
        ScripturePassage(
            id = "quran_isra_17_32",
            source = ScriptureSource.QURAN,
            reference = "Surah Al-Isra 17:32",
            title = "Do Not Come Near Indecency",
            topic = ScriptureTopic.OVERCOMING_TEMPTATION,
            verseText = "Nor come nigh to adultery: for it is a shameful deed and an evil, opening the road to other evils.",
            childReflection = "Stay far away from unsafe websites and keep healthy boundaries on your phone.",
            teenReflection = "Notice the phrase: do not even come near it. Most falls happen in small steps—curiosity, boredom, and late-night browsing. Cut off the first step.",
            adultReflection = "Prevention is far stronger than resistance at the edge. By locking triggering apps and blocking adult domains early, you close the doorway before temptation escalates.",
            actionStep = "Identify your earliest trigger step today and add a block or curfew around it."
        ),
        ScripturePassage(
            id = "quran_zumar_39_53",
            source = ScriptureSource.QURAN,
            reference = "Surah Az-Zumar 39:53",
            title = "Never Despair of Mercy",
            topic = ScriptureTopic.MERCY_AND_RENEWAL,
            verseText = "Say: O my Servants who have transgressed against their souls! Despair not of the Mercy of Allah: for Allah forgives all sins: for He is Oft-Forgiving, Most Merciful.",
            childReflection = "God is always merciful and loving when you say sorry and try your best to do good.",
            teenReflection = "Never let guilt convince you to give up. Allah's mercy is larger than any mistake—wash your face, renew your intention, and keep going.",
            adultReflection = "Despair is the enemy of recovery. Sincere repentance (tawbah) transforms regret into steady resolve and compassionate self-discipline.",
            actionStep = "Offer a quiet prayer of renewal and restart your daily streak with hope."
        ),
        ScripturePassage(
            id = "quran_sharh_94_5",
            source = ScriptureSource.QURAN,
            reference = "Surah Ash-Sharh 94:5–6",
            title = "With Hardship Comes Ease",
            topic = ScriptureTopic.PEACE_AND_STRENGTH,
            verseText = "So, verily, with every difficulty, there is relief: Verily, with every difficulty there is relief.",
            childReflection = "Hard moments do not last forever. Patience and kindness always bring calm again.",
            teenReflection = "Fighting an urge feels uncomfortable for a few minutes, but relief and strength are right on the other side of waiting it out.",
            adultReflection = "Every resisted urge rewires your mind toward freedom. Ease is already woven inside this struggle—hold steady for the next five minutes.",
            actionStep = "Use the 60-second Urge SOS breathing timer until the craving passes."
        ),
        ScripturePassage(
            id = "quran_ankabut_29_45",
            source = ScriptureSource.QURAN,
            reference = "Surah Al-Ankabut 29:45",
            title = "Prayer Shields from Indecency",
            topic = ScriptureTopic.OVERCOMING_TEMPTATION,
            verseText = "Recite what is sent of the Book by inspiration to thee, and establish regular Prayer: for Prayer restrains from shameful and unjust deeds.",
            childReflection = "Daily prayer and remembering God helps us stay strong, honest, and gentle every day.",
            teenReflection = "A consistent spiritual routine anchors your day so stress and loneliness don't push you toward unhealthy screens.",
            adultReflection = "Regular prayer and remembrance guard the heart from emptiness—the root behind many compulsive urges.",
            actionStep = "Schedule your morning and evening Steadfast spiritual reminders."
        ),
        ScripturePassage(
            id = "quran_muminun_23_1",
            source = ScriptureSource.QURAN,
            reference = "Surah Al-Mu'minun 23:1–5",
            title = "Success of the Self-Controlled",
            topic = ScriptureTopic.PEACE_AND_STRENGTH,
            verseText = "The believers must eventually win through—those who humble themselves in their prayers; who avoid vain talk; who are active in deeds of charity; who abstain from sex, except with those joined to them in the marriage bond.",
            childReflection = "True strength is being humble, kind, truthful, and using our time for good deeds.",
            teenReflection = "Real confidence comes from self-mastery—avoiding empty time-wasters and treating yourself and others with dignity.",
            adultReflection = "Modesty, humility, and purposeful generosity build an unshakeable foundation for lifelong purity and peace.",
            actionStep = "Replace 15 minutes of screen time today with an act of kindness or reflection."
        )
    )

    val dailyInspirations: List<DailyInspirationItem> = listOf(
        // Bible items
        DailyInspirationItem(
            id = "insp_b1",
            preference = FaithPreference.BIBLE,
            reference = "Proverbs 4:23",
            quoteText = "Keep thy heart with all diligence; for out of it are the issues of life.",
            recoveryReflection = "Protect your peace today by choosing what enters your eyes and thoughts.",
            goal = RecoveryGoal.GUARDING_EYES
        ),
        DailyInspirationItem(
            id = "insp_b2",
            preference = FaithPreference.BIBLE,
            reference = "1 Corinthians 10:13",
            quoteText = "God is faithful... and will with the temptation also make a way to escape.",
            recoveryReflection = "When an urge rises, pause for 60 seconds and take the exit waiting for you.",
            goal = RecoveryGoal.OVERCOMING_LUST
        ),
        DailyInspirationItem(
            id = "insp_b3",
            preference = FaithPreference.BIBLE,
            reference = "Psalm 51:10",
            quoteText = "Create in me a clean heart, O God; and renew a right spirit within me.",
            recoveryReflection = "Every sunrise is a clean page. Walk forward today with mercy and strength.",
            goal = RecoveryGoal.MERCY_RENEWAL
        ),
        DailyInspirationItem(
            id = "insp_b4",
            preference = FaithPreference.BIBLE,
            reference = "Philippians 4:8",
            quoteText = "Whatsoever things are true, honest, just, and pure... think on these things.",
            recoveryReflection = "Fill your day with uplifting habits so temptation has no room to settle.",
            goal = RecoveryGoal.PEACE_SELF_CONTROL
        ),
        DailyInspirationItem(
            id = "insp_b5",
            preference = FaithPreference.BIBLE,
            reference = "Proverbs 22:6",
            quoteText = "Train up a child in the way he should go: and when he is old, he will not depart from it.",
            recoveryReflection = "Consistent, loving digital boundaries today build lifelong wisdom.",
            goal = RecoveryGoal.FAMILY_GUIDANCE
        ),
        // Quran items
        DailyInspirationItem(
            id = "insp_q1",
            preference = FaithPreference.QURAN,
            reference = "Surah An-Nur 24:30",
            quoteText = "Lower their gaze and guard their modesty: that will make for greater purity for them.",
            recoveryReflection = "Every moment you turn your eyes away from harm strengthens your inner peace.",
            goal = RecoveryGoal.GUARDING_EYES
        ),
        DailyInspirationItem(
            id = "insp_q2",
            preference = FaithPreference.QURAN,
            reference = "Surah Ash-Sharh 94:5–6",
            quoteText = "Verily, with every difficulty, there is relief.",
            recoveryReflection = "Cravings fade quickly when you wait calmly. Relief and clarity are right ahead.",
            goal = RecoveryGoal.OVERCOMING_LUST
        ),
        DailyInspirationItem(
            id = "insp_q3",
            preference = FaithPreference.QURAN,
            reference = "Surah Az-Zumar 39:53",
            quoteText = "Despair not of the Mercy of Allah: for Allah forgives all sins.",
            recoveryReflection = "Never give up on yourself. Sincere renewal turns any setback into wisdom.",
            goal = RecoveryGoal.MERCY_RENEWAL
        ),
        DailyInspirationItem(
            id = "insp_q4",
            preference = FaithPreference.QURAN,
            reference = "Surah Al-Ankabut 29:45",
            quoteText = "Establish regular Prayer: for Prayer restrains from shameful and unjust deeds.",
            recoveryReflection = "Anchor your morning and evening with mindfulness and steady devotion.",
            goal = RecoveryGoal.PEACE_SELF_CONTROL
        ),
        DailyInspirationItem(
            id = "insp_q5",
            preference = FaithPreference.QURAN,
            reference = "Surah Al-Furqan 25:74",
            quoteText = "Our Lord! Grant unto us wives and offspring who will be the comfort of our eyes.",
            recoveryReflection = "Guarding your home's screens is an act of care and stewardship.",
            goal = RecoveryGoal.FAMILY_GUIDANCE
        ),
        // Universal items
        DailyInspirationItem(
            id = "insp_u1",
            preference = FaithPreference.UNIVERSAL,
            reference = "Daily Steadfastness",
            quoteText = "Self-mastery is built one honest moment at a time, never in isolation.",
            recoveryReflection = "Your urge is temporary; your character and peace are lasting.",
            goal = RecoveryGoal.OVERCOMING_LUST
        ),
        DailyInspirationItem(
            id = "insp_u2",
            preference = FaithPreference.UNIVERSAL,
            reference = "Morning Clarity",
            quoteText = "Protect the first and last 30 minutes of your day from aimless screens.",
            recoveryReflection = "Healthy boundaries create calm focus before temptation even knocks.",
            goal = RecoveryGoal.GUARDING_EYES
        ),
        DailyInspirationItem(
            id = "insp_u3",
            preference = FaithPreference.UNIVERSAL,
            reference = "Compassionate Growth",
            quoteText = "Progress is measured by how quickly you return to your values, not perfection.",
            recoveryReflection = "Be patient and firm with yourself—every sober hour renews your strength.",
            goal = RecoveryGoal.MERCY_RENEWAL
        )
    )

    fun selectInspirationForDay(
        dayIndex: Int,
        preference: FaithPreference,
        goal: RecoveryGoal
    ): DailyInspirationItem {
        val pool = when (preference) {
            FaithPreference.BIBLE -> dailyInspirations.filter { it.preference == FaithPreference.BIBLE }
            FaithPreference.QURAN -> dailyInspirations.filter { it.preference == FaithPreference.QURAN }
            FaithPreference.BOTH -> dailyInspirations.filter {
                it.preference == FaithPreference.BIBLE || it.preference == FaithPreference.QURAN
            }
            FaithPreference.UNIVERSAL -> dailyInspirations.filter { it.preference == FaithPreference.UNIVERSAL }
        }.ifEmpty { dailyInspirations }

        // Prefer items matching the user's chosen recovery goal when available, cycling cleanly by day
        val goalMatches = pool.filter { it.goal == goal }
        val activePool = if (goalMatches.isNotEmpty() && dayIndex % 2 == 0) goalMatches else pool
        val safeIndex = ((dayIndex % activePool.size) + activePool.size) % activePool.size
        return activePool[safeIndex]
    }
}
