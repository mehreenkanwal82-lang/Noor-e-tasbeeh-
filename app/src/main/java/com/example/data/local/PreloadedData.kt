package com.example.data.local

object PreloadedData {
    fun initialTasbeehat(): List<TasbeehEntity> = listOf(
        TasbeehEntity(
            name = "Astaghfirullah",
            arabicText = "أَسْتَغْفِرُ اللّٰهَ",
            urduTransliteration = "اَسْتَغْفِرُ اللّٰہَ",
            urduMeaning = "میں اللہ سے بخشش مانگتا ہوں",
            targetCount = 100L,
            category = "Istighfar",
            isCustom = false,
            sortOrder = 1
        ),
        TasbeehEntity(
            name = "SubhanAllah",
            arabicText = "سُبْحَانَ اللّٰهِ",
            urduTransliteration = "سُبْحَانَ اللّٰہِ",
            urduMeaning = "اللہ پاک ہے",
            targetCount = 33L,
            category = "Tasbeeh",
            isCustom = false,
            sortOrder = 2
        ),
        TasbeehEntity(
            name = "Alhamdulillah",
            arabicText = "الْحَمْدُ لِلّٰهِ",
            urduTransliteration = "اَلْحَمْدُ لِلّٰہِ",
            urduMeaning = "تمام تعریفیں اللہ کے لیے ہیں",
            targetCount = 33L,
            category = "Tasbeeh",
            isCustom = false,
            sortOrder = 3
        ),
        TasbeehEntity(
            name = "Allahu Akbar",
            arabicText = "اللّٰهُ أَكْبَرُ",
            urduTransliteration = "اَللّٰہُ اَکْبَرُ",
            urduMeaning = "اللہ سب سے بڑا ہے",
            targetCount = 34L,
            category = "Tasbeeh",
            isCustom = false,
            sortOrder = 4
        ),
        TasbeehEntity(
            name = "La ilaha illallah",
            arabicText = "لَا إِلٰهَ إِلَّا اللّٰهُ",
            urduTransliteration = "لَا اِلٰہَ اِلَّا اللّٰہُ",
            urduMeaning = "اللہ کے سوا کوئی معبود نہیں",
            targetCount = 100L,
            category = "Zikr",
            isCustom = false,
            sortOrder = 5
        ),
        TasbeehEntity(
            name = "Durood Ibrahim",
            arabicText = "اللّٰهُمَّ صَلِّ عَلٰى مُحَمَّدٍ وَّعَلٰى آلِ مُحَمَّدٍ كَمَا صَلَّيْتَ عَلٰى إِبْرَاهِيمَ وَعَلٰى آلِ إِبْرَاهِيمَ إِنَّكَ حَمِيدٌ مَجِيدٌ، اللّٰهُمَّ بَارِكْ عَلٰى مُحَمَّدٍ وَّعَلٰى آلِ مُحَمَّدٍ كَمَا بَارَكْتَ عَلٰى إِبْرَاهِيمَ وَعَلٰى آلِ إِبْرَاهِيمَ إِنَّكَ حَمِيدٌ مَجِيدٌ",
            urduTransliteration = "درودِ ابراہیمی",
            urduMeaning = "اے اللہ! محمد ﷺ اور آپ ﷺ کی آل پر رحمت و برکت نازل فرما جیسا کہ تو نے ابراہیم علیہ السلام اور ان کی آل پر رحمت و برکت نازل فرمائی، بے شک تو تعریف کے لائق اور بزرگی والا ہے",
            targetCount = 100L,
            category = "Durood",
            isCustom = false,
            sortOrder = 6
        ),
        TasbeehEntity(
            name = "Durood Sharif",
            arabicText = "صَلَّى اللّٰهُ عَلَيْهِ وَآلِهِ وَسَلَّمَ",
            urduTransliteration = "صَلَّی اللّٰہُ عَلَیْہِ وَاٰلِہٖ وَسَلَّمَ",
            urduMeaning = "اللہ کی رحمت اور سلامتی ہو آپ ﷺ اور آپ ﷺ کی آل پر",
            targetCount = 100L,
            category = "Durood",
            isCustom = false,
            sortOrder = 7
        ),
        TasbeehEntity(
            name = "SubhanAllahi wa bihamdihi",
            arabicText = "سُبْحَانَ اللّٰهِ وَبِحَمْدِهِ",
            urduTransliteration = "سُبْحَانَ اللّٰہِ وَبِحَمْدِہٖ",
            urduMeaning = "اللہ پاک ہے اور اپنی تعریف کے ساتھ ہے",
            targetCount = 100L,
            category = "Zikr",
            isCustom = false,
            sortOrder = 8
        ),
        TasbeehEntity(
            name = "La hawla wala quwwata illa billah",
            arabicText = "لَا حَوْلَ وَلَا قُوَّةَ إِلَّا بِاللّٰهِ",
            urduTransliteration = "لَا حَوْلَ وَلَا قُوَّۃَ اِلَّا بِاللّٰہِ",
            urduMeaning = "برائی سے بچنے کی طاقت اور نیکی کی قوت اللہ ہی کی توفیق سے ہے",
            targetCount = 100L,
            category = "Zikr",
            isCustom = false,
            sortOrder = 9
        ),
        TasbeehEntity(
            name = "HasbunAllahu wa ni'mal wakeel",
            arabicText = "حَسْبُنَا اللّٰهُ وَنِعْمَ الْوَكِيلُ",
            urduTransliteration = "حَسْبُنَا اللّٰہُ وَنِعْمَ الْوَكِیْلُ",
            urduMeaning = "ہمیں اللہ کافی ہے اور وہ بہترین کارساز ہے",
            targetCount = 100L,
            category = "Zikr",
            isCustom = false,
            sortOrder = 10
        ),
        TasbeehEntity(
            name = "Ya Allah",
            arabicText = "يَا اللّٰهُ",
            urduTransliteration = "یَا اَللّٰہُ",
            urduMeaning = "اے اللہ!",
            targetCount = 100L,
            category = "Asma-ul-Husna",
            isCustom = false,
            sortOrder = 11
        ),
        TasbeehEntity(
            name = "Ya Rahman",
            arabicText = "يَا رَحْمٰنُ",
            urduTransliteration = "یَا رَحْمٰنُ",
            urduMeaning = "اے بے حد مہربان!",
            targetCount = 100L,
            category = "Asma-ul-Husna",
            isCustom = false,
            sortOrder = 12
        ),
        TasbeehEntity(
            name = "Ya Raheem",
            arabicText = "يَا رَحِيمُ",
            urduTransliteration = "یَا رَحِیْمُ",
            urduMeaning = "اے نہایت رحم فرمانے والے!",
            targetCount = 100L,
            category = "Asma-ul-Husna",
            isCustom = false,
            sortOrder = 13
        )
    )

    fun initialReminders(): List<ReminderEntity> = listOf(
        ReminderEntity(
            id = 1,
            title = "Fajr ke baad Zikr ka waqt",
            message = "Start your morning with peaceful SubhanAllah, Alhamdulillah, and Allahu Akbar.",
            hour = 5,
            minute = 30,
            isEnabled = false
        ),
        ReminderEntity(
            id = 2,
            title = "Daily Istighfar Reminder",
            message = "Take a moment for Astaghfirullah and refresh your heart.",
            hour = 10,
            minute = 0,
            isEnabled = false
        ),
        ReminderEntity(
            id = 3,
            title = "Durood Sharif Reminder",
            message = "Send blessings with Durood Sharif today.",
            hour = 13,
            minute = 30,
            isEnabled = false
        ),
        ReminderEntity(
            id = 4,
            title = "Evening Zikr Reminder",
            message = "Complete your daily Zikr target and evening Azkar.",
            hour = 18,
            minute = 15,
            isEnabled = false
        )
    )
}
