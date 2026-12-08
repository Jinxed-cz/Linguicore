package com.example.data.seed

import com.example.data.model.CefrLevel
import com.example.data.model.LessonGrammarExample
import com.example.data.model.LessonGrammarExercise
import com.example.data.model.LessonSentence
import com.example.data.model.LessonUnit

object CurriculumUnitsMore {

    fun advancedUnitsForLanguage(languageCode: String): List<LessonUnit> = when (languageCode) {
        "DE" -> listOf(
            LessonUnit(
                id = "de_u4",
                languageCode = "DE",
                lessonNumber = 5,
                level = CefrLevel.A2,
                titleCs = "Lekce 5 (A2): Pouze minulý čas (Perfektum)",
                subtitleCs = "Teprve po zvládnutí přítomnosti probíráme samostatně minulost, aby se časy nepletly.",
                grammarRuleTitleCs = "Perfektum: haben + příčestí na konci věty",
                grammarRuleExplanationCs = "V mluvené němčině vyjadřujeme minulost pomocí 'haben' (nebo 'sein' u pohybu) na 2. místě a příčestí minulého (ge-...-t/-en) na samém konci věty: Gestern habe ich Kaffee getrunken.",
                altExplanationAnalogyCs = "Představ si německou větu jako závorku: pomocné 'habe' ji otevře na 2. místě a sloveso 'getrunken' ji zavře až na konci.",
                altExplanationContextCs = "Ich trinke Kaffee. (Teď) -> Gestern habe ich Kaffee getrunken. (Včera)",
                wordsOnly = false,
                vocabIds = listOf("de_4_gestern", "de_4_arbeit", "de_4_wurst", "de_2_trinken", "de_2_haben"),
                practiceSentences = listOf(
                    LessonSentence("Gestern habe ich Kaffee getrunken.", "Včera jsem pil kávu.", "Pomocné 'habe' stojí na 2. místě a 'getrunken' uzavírá větu až úplně na konci."),
                    LessonSentence("Gestern hatte ich Arbeit.", "Včera jsem měl práci.", "U slovesa 'haben' se v běžné řeči používá krátký minulý tvar 'hatte'.")
                ),
                grammarExamples = listOf(
                    LessonGrammarExample("Gestern habe ich Kaffee getrunken.", "Včera jsem pil kávu.", "Pomocné „habe“ stojí na 2. místě a příčestí „getrunken“ uzavírá větu na konci."),
                    LessonGrammarExample("Gestern hast du Wasser getrunken.", "Včera jsi pil vodu.", "Pro „du“ se časuje pomocné sloveso na „hast“, ale „getrunken“ na konci zůstává stejné."),
                    LessonGrammarExample("Gestern hatte ich Arbeit.", "Včera jsem měl práci.", "U slovesa „haben“ se v běžné mluvě používá krátký tvar „hatte“.")
                ),
                grammarExercises = listOf(
                    LessonGrammarExercise(
                        promptCs = "Doplň příčestí minulé na konec věty (Perfektum):",
                        sentenceWithBlank = "Gestern habe ich Tee ___.",
                        options = listOf("getrunken", "trinke", "trinkst"),
                        correctIndex = 0,
                        explanationCs = "V Perfektu stojí pomocné 'habe' na 2. místě a příčestí 'getrunken' uzavírá větu."
                    ),
                    LessonGrammarExercise(
                        promptCs = "Vyber správný minulý tvar od 'haben' pro 'ich':",
                        sentenceWithBlank = "Gestern ___ ich Arbeit.",
                        options = listOf("hatte", "bin", "trinke"),
                        correctIndex = 0,
                        explanationCs = "Sloveso 'haben' má v běžné minulosti krátký tvar 'ich hatte' (měl jsem)."
                    )
                )
            ),
            LessonUnit(
                id = "de_u4b",
                languageCode = "DE",
                lessonNumber = 6,
                level = CefrLevel.A2,
                titleCs = "Lekce 6 (A2): Pouze budoucí čas (Futur I)",
                subtitleCs = "Samostatná lekce pro budoucnost pomocí 'werden + infinitiv na konci'.",
                grammarRuleTitleCs = "Budoucí čas: werden + infinitiv na konci věty",
                grammarRuleExplanationCs = "Budoucí čas v němčině tvoříme časovaným slovesem 'werden' (ich werde, du wirst, er wird) na 2. místě a infinitivem slovesa až na konci: Morgen werde ich Tee trinken.",
                altExplanationAnalogyCs = "Stejně jako v Perfektu tvoří 'werden' závorku: 'werde' otevře budoucnost na 2. místě a čistý infinitiv na konci řekne, co se stane.",
                altExplanationContextCs = "Ich trinke Tee. (Teď) -> Morgen werde ich Tee trinken. (Zítra)",
                wordsOnly = false,
                vocabIds = listOf("de_4b_morgen", "de_4b_werden", "de_4a_tee", "de_3_fahren", "de_3_ticket"),
                practiceSentences = listOf(
                    LessonSentence("Morgen werde ich Tee trinken.", "Zítra budu pít čaj.", "Sloveso 'trinken' jde v infinitivu až na konec věty."),
                    LessonSentence("Wir werden ein Ticket haben.", "Budeme mít jízdenku.", "'Werden' na 2. místě, 'haben' uzavírá větu.")
                ),
                grammarExamples = listOf(
                    LessonGrammarExample("Morgen werde ich Tee trinken.", "Zítra budu pít čaj.", "„werde“ na 2. místě + infinitiv „trinken“ na konci."),
                    LessonGrammarExample("Morgen wirst du fahren.", "Zítra pojedeš.", "Pro „du“ má „werden“ tvar „wirst“, a „fahren“ jde v infinitivu na konec.")
                ),
                grammarExercises = listOf(
                    LessonGrammarExercise(
                        promptCs = "Vyber správný tvar 'werden' pro 'ich':",
                        sentenceWithBlank = "Morgen ___ ich Kaffee trinken.",
                        options = listOf("werde", "wirst", "werdet"),
                        correctIndex = 0,
                        explanationCs = "Pro 1. osobu 'ich' je tvar 'werde' + infinitiv na konci věty."
                    ),
                    LessonGrammarExercise(
                        promptCs = "Doplň sloveso na konec budoucí věty:",
                        sentenceWithBlank = "Morgen wirst du das Ticket ___.",
                        options = listOf("haben", "hatte", "hast"),
                        correctIndex = 0,
                        explanationCs = "Po pomocném 'werden' stojí druhé sloveso v základním infinitivu ('haben') na konci."
                    )
                )
            ),
            LessonUnit(
                id = "de_u5",
                languageCode = "DE",
                lessonNumber = 7,
                level = CefrLevel.B1,
                titleCs = "Lekce 7 (B1): Argumentace a vedlejší věty",
                subtitleCs = "Spojky 'obwohl' (ačkoli), 'trotzdem' (přesto) a pracovní vyjednávání.",
                grammarRuleTitleCs = "Slovosled po 'obwohl' vs. 'trotzdem'",
                grammarRuleExplanationCs = "Podřadicí spojka 'obwohl' posouvá určité sloveso na konec vedlejší věty (obwohl es regnet). Příslovce 'trotzdem' nechává sloveso hned na 2. místě.",
                altExplanationAnalogyCs = "'Obwohl' vyhodí sloveso na konec za všechny ostatní členy. 'Trotzdem' se chová jako běžné příslovce na začátku věty — sloveso zůstává hned za ním na 2. místě.",
                altExplanationContextCs = "Ich fahre, obwohl der Zug gut ist. × Ich habe Arbeit; trotzdem trinke ich Tee.",
                wordsOnly = false,
                vocabIds = listOf("de_5_obwohl", "de_5_entscheidung", "de_6_trotzdem", "de_6_verhandeln", "de_3_fahren"),
                practiceSentences = listOf(
                    LessonSentence("Ich fahre, obwohl es regnet.", "Jedu, ačkoli prší.", "Po spojce 'obwohl' stojí určité sloveso 'regnet' až na konci."),
                    LessonSentence("Das war eine gute Entscheidung.", "Bylo to dobré rozhodnutí.", "Před ženským rodem 'Entscheidung' má přídavné jméno po 'eine' koncovku -e.")
                ),
                grammarExamples = listOf(
                    LessonGrammarExample("Ich fahre heute, obwohl ich Arbeit habe.", "Dnes jedu, ačkoli mám práci.", "Po spojce „obwohl“ stojí určité sloveso („habe“) až úplně na konci."),
                    LessonGrammarExample("Ich habe Arbeit; trotzdem trinke ich Kaffee.", "Mám práci; přesto piju kávu.", "Po příslovci „trotzdem“ zůstává sloveso hned na 2. místě („trinke ich“).")
                ),
                grammarExercises = listOf(
                    LessonGrammarExercise(
                        promptCs = "Kam patří určité sloveso ve vedlejší větě s 'obwohl'?",
                        sentenceWithBlank = "Ich fahre heute, obwohl der Zug nicht gut ___.",
                        options = listOf("ist", "bist", "seid"),
                        correctIndex = 0,
                        explanationCs = "Po 'obwohl' jde vyčasované sloveso ('ist' pro 'der Zug') až na konec věty."
                    ),
                    LessonGrammarExercise(
                        promptCs = "Zvol správný slovosled po příslovci 'trotzdem':",
                        sentenceWithBlank = "Ich habe Arbeit; trotzdem ___ ich Tee.",
                        options = listOf("trinke", "ich trinke", "getrunken"),
                        correctIndex = 0,
                        explanationCs = "'Trotzdem' stojí na 1. místě věty, takže sloveso 'trinke' musí stát hned na 2. místě před 'ich'."
                    )
                )
            ),
            LessonUnit(
                id = "de_u6",
                languageCode = "DE",
                lessonNumber = 8,
                level = CefrLevel.B2,
                titleCs = "Lekce 8 (B2–C2): Cesta k plynulosti rodilého mluvčího",
                subtitleCs = "Vytříbené konektory, Konjunktiv I/II a idiomy pro úroveň Goethe C1/C2.",
                grammarRuleTitleCs = "Konektory vyššího stylu a idiomatika",
                grammarRuleExplanationCs = "Na úrovni B2–C2 spojujeme myšlenky přesnými výrazy jako 'allerdings' (ovšem) či 'nichtsdestoweniger' (nicméně).",
                altExplanationAnalogyCs = "Konektory vyššího stylu fungují jako diplomatické mosty: místo ostrého 'aber' jemně usměrníte výrok pomocí 'allerdings' nebo 'nichtsdestoweniger'.",
                altExplanationContextCs = "Der Kaffee ist gut; allerdings trinke ich heute Tee. • Im Großen und Ganzen war die Entscheidung gut.",
                wordsOnly = false,
                vocabIds = listOf("de_7_allerdings", "de_8_insgesamt", "de_8_salz", "de_8_nichtsdestoweniger", "de_5_nachhaltig"),
                practiceSentences = listOf(
                    LessonSentence("Im Großen und Ganzen bin ich zufrieden.", "Celkově vzato jsem spokojený.", "Ustálený obrat C2 pro vyvážené hodnocení výsledku."),
                    LessonSentence("Die Idee ist gut, allerdings teuer.", "Ten nápad je dobrý, ovšem drahý.", "'Allerdings' jemně koriguje předchozí pochvalu.")
                ),
                grammarExamples = listOf(
                    LessonGrammarExample("Der Kaffee ist gut; allerdings trinke ich heute Tee.", "Káva je dobrá; ovšem dnes piju čaj.", "„Allerdings“ jemně upravuje předchozí tvrzení na úrovni C1."),
                    LessonGrammarExample("Die Arbeit ist gut; nichtsdestoweniger verhandeln wir morgen.", "Práce je dobrá; nicméně zítra vyjednáváme.", "Formální konektor C2 pro vyzrálé vyjednávání.")
                ),
                grammarExercises = listOf(
                    LessonGrammarExercise(
                        promptCs = "Vyber vytříbený konektor pro jemné omezení významu:",
                        sentenceWithBlank = "Der Kaffee ist gut, ___ trinke ich heute Tee.",
                        options = listOf("allerdings", "obwohl", "gestern"),
                        correctIndex = 0,
                        explanationCs = "'Allerdings' (ovšem) jemně koriguje předchozí pochvalu a nechává sloveso na 2. místě."
                    ),
                    LessonGrammarExercise(
                        promptCs = "Který ustálený idiom C2 znamená 'celkově vzato'?",
                        sentenceWithBlank = "___ ist die Entscheidung gut.",
                        options = listOf("Im Großen und Ganzen", "Mit Vorsicht genießen", "Gestern"),
                        correctIndex = 0,
                        explanationCs = "'Im Großen und Ganzen' je klasický obrat C2 pro celkové zhodnocení."
                    )
                )
            )
        )

        "ES" -> listOf(
            LessonUnit(
                id = "es_u4",
                languageCode = "ES",
                lessonNumber = 5,
                level = CefrLevel.A2,
                titleCs = "Lekce 5 (A2): Pouze minulý čas (Pretérito indefinido)",
                subtitleCs = "Po zvládnutí přítomnosti se věnujeme samostatně ukončené minulosti.",
                grammarRuleTitleCs = "Ukončená minulost s 'ayer' (včera)",
                grammarRuleExplanationCs = "Pro ukončený děj v jasném minulém čase (ayer) používáme Pretérito indefinido: bebí (pil jsem), tuve (měl jsem).",
                altExplanationAnalogyCs = "Pretérito indefinido je uzavřená tečka z minulosti: včera se to stalo a skončilo ('ayer bebí').",
                altExplanationContextCs = "Hoy bebo café. (Teď) -> Ayer bebí un buen café. (Včera)",
                wordsOnly = false,
                vocabIds = listOf("es_4_ayer", "es_4_trabajo", "es_4_pelo", "es_2_beber", "es_1_cafe"),
                practiceSentences = listOf(
                    LessonSentence("Ayer bebí un buen café.", "Včera jsem pil dobrou kávu.", "Přídavné jméno 'bueno' se před podstatným jménem mužského rodu zkracuje na 'buen'."),
                    LessonSentence("Ayer tuve trabajo.", "Včera jsem měl práci.", "Minulý tvar od 'tener' je 'tuve'.")
                ),
                grammarExamples = listOf(
                    LessonGrammarExample("Ayer bebí un buen café.", "Včera jsem pil dobrou kávu.", "„Ayer“ spouští minulý čas „bebí“ a „bueno“ se před mužským rodem zkrátí na „buen“."),
                    LessonGrammarExample("Ayer tuve trabajo.", "Včera jsem měl práci.", "Nepravidelný minulý tvar od „tener“ pro „yo“ zní „tuve“.")
                ),
                grammarExercises = listOf(
                    LessonGrammarExercise(
                        promptCs = "Doplň správný minulý tvar od 'beber' pro 'yo' po slově 'ayer':",
                        sentenceWithBlank = "Ayer ___ agua.",
                        options = listOf("bebí", "bebo", "beber"),
                        correctIndex = 0,
                        explanationCs = "Slovo 'ayer' (včera) vyžaduje ukončený minulý čas: yo bebí (pil jsem)."
                    ),
                    LessonGrammarExercise(
                        promptCs = "Vyber správný zkrácený tvar před mužským rodem 'café':",
                        sentenceWithBlank = "Ayer bebí un ___ café.",
                        options = listOf("buen", "buena", "buenos"),
                        correctIndex = 0,
                        explanationCs = "Přídavné jméno 'bueno' se před podstatným jménem mužského rodu zkracuje na 'buen'."
                    )
                )
            ),
            LessonUnit(
                id = "es_u4b",
                languageCode = "ES",
                lessonNumber = 6,
                level = CefrLevel.A2,
                titleCs = "Lekce 6 (A2): Pouze budoucí čas (ir a + infinitiv)",
                subtitleCs = "Samostatné vysvětlení budoucího času, ať se neplete s minulým.",
                grammarRuleTitleCs = "Budoucnost vazbou 'voy a + infinitiv'",
                grammarRuleExplanationCs = "Nejčastější budoucnost ve španělštině tvoříme přítomným tvarem slovesa 'ir' + 'a' + infinitiv: Mañana voy a beber té (Zítra budu pít čaj).",
                altExplanationAnalogyCs = "Doslova říkáte 'jdu k tomu něco udělat': 'voy' (jdu) + 'a' (k) + 'beber' (pít) = budu pít.",
                altExplanationContextCs = "Hoy bebo té. -> Mañana voy a beber té.",
                wordsOnly = false,
                vocabIds = listOf("es_4b_manana", "es_4a_ir", "es_4a_te", "es_2_beber", "es_3_billete"),
                practiceSentences = listOf(
                    LessonSentence("Mañana voy a beber té.", "Zítra budu pít čaj.", "Vazba 'voy a + infinitiv' vyjadřuje jasný plán do budoucna."),
                    LessonSentence("Mañana vas a tener el billete.", "Zítra budeš mít tu jízdenku.", "Po 'tú' je tvar 'vas a + infinitiv'.")
                ),
                grammarExamples = listOf(
                    LessonGrammarExample("Mañana voy a beber té.", "Zítra budu pít čaj.", "Vazba „voy a + infinitiv“ vyjadřuje jasný budoucí plán."),
                    LessonGrammarExample("Mañana vas a tener el billete.", "Zítra budeš mít jízdenku.", "Pro 2. osobu „tú“ použijeme „vas a“ + infinitiv „tener“.")
                ),
                grammarExercises = listOf(
                    LessonGrammarExercise(
                        promptCs = "Doplň správnou předložku do budoucí vazby:",
                        sentenceWithBlank = "Mañana voy ___ beber agua.",
                        options = listOf("a", "de", "en"),
                        correctIndex = 0,
                        explanationCs = "Budoucí plán ve španělštině tvoříme pevně vazbou 'voy a + infinitiv'."
                    ),
                    LessonGrammarExercise(
                        promptCs = "Jaký tvar slovesa následuje po 'vas a'?",
                        sentenceWithBlank = "Mañana vas a ___ el billete.",
                        options = listOf("tener", "tuve", "tengo"),
                        correctIndex = 0,
                        explanationCs = "Za předložkou 'a' v budoucí vazbě stojí vždy základní infinitiv ('tener')."
                    )
                )
            ),
            LessonUnit(
                id = "es_u5",
                languageCode = "ES",
                lessonNumber = 7,
                level = CefrLevel.B1,
                titleCs = "Lekce 7 (B1–B2): Vyjednávání, přípustka a 'aunque'",
                subtitleCs = "Vyjádření kontrastu a pracovní debata pro úroveň DELE B1/B2.",
                grammarRuleTitleCs = "Rozdíl oznamovací vs. subjunktiv po 'aunque'",
                grammarRuleExplanationCs = "Pokud mluvíme o jistém faktu, stojí po 'aunque' oznamovací způsob. Pokud jde o hypotézu do budoucna, použijeme subjunktiv.",
                altExplanationAnalogyCs = "Oznamovací způsob = vím, že je to pravda (ačkoli má práci). Subjunktiv = jen si to představuju (i kdyby to nastalo).",
                altExplanationContextCs = "El tren es bueno; sin embargo, no voy hoy. • Quiero negociar el trabajo.",
                wordsOnly = false,
                vocabIds = listOf("es_5_aunque", "es_6_sinembargo", "es_6_negociar", "es_3_billete", "es_2_querer"),
                practiceSentences = listOf(
                    LessonSentence("Queremos negociar el contrato.", "Chceme vyjednat smlouvu.", "Po modálním slovesu 'queremos' stojí druhé sloveso v infinitivu 'negociar'."),
                    LessonSentence("Es bueno; sin embargo, es caro.", "Je to dobré; nicméně je to drahé.", "'Sin embargo' elegantně staví protiargument.")
                ),
                grammarExamples = listOf(
                    LessonGrammarExample("Hoy quiero negociar el trabajo.", "Dnes chci vyjednat tu práci.", "Po modálním „quiero“ zůstává druhé sloveso v infinitivu („negociar“)."),
                    LessonGrammarExample("El tren es bueno; sin embargo, no voy hoy.", "Vlak je dobrý; nicméně dnes nejedu.", "„Sin embargo“ elegantně odděluje opačné tvrzení.")
                ),
                grammarExercises = listOf(
                    LessonGrammarExercise(
                        promptCs = "Vyber správný tvar slovesa po 'quiero':",
                        sentenceWithBlank = "Hoy quiero ___ el trabajo.",
                        options = listOf("negociar", "negocio", "negocié"),
                        correctIndex = 0,
                        explanationCs = "Po modálním slovesu 'querer' (quiero) následuje vždy čistý infinitiv 'negociar'."
                    ),
                    LessonGrammarExercise(
                        promptCs = "Který konektor znamená 'nicméně / avšak'?",
                        sentenceWithBlank = "El café es bueno; ___, quiero té hoy.",
                        options = listOf("sin embargo", "ayer", "mañana"),
                        correctIndex = 0,
                        explanationCs = "'Sin embargo' vyjadřuje kultivovaný kontrast (nicméně / avšak)."
                    )
                )
            ),
            LessonUnit(
                id = "es_u6",
                languageCode = "ES",
                lessonNumber = 8,
                level = CefrLevel.C2,
                titleCs = "Lekce 8 (C1–C2): Rétorika a idiomy rodilého mluvčího",
                subtitleCs = "Formální styl, literární subjunktiv a přirozené obraty úrovně DELE C1/C2.",
                grammarRuleTitleCs = "Vyšší styl pro přesnou a přesvědčivou řeč",
                grammarRuleExplanationCs = "Úroveň C1–C2 využívá konektory 'no obstante' (nicméně) a ustálené formule typu 'sea como fuere'.",
                altExplanationAnalogyCs = "Místo běžného 'pero' používá úroveň C1–C2 přesné konektory ('no obstante') a ucelené idiomy ('a grandes rasgos', 'sea como fuere').",
                altExplanationContextCs = "A grandes rasgos, el trabajo es bueno. • Sea como fuere, tengo el billete.",
                wordsOnly = false,
                vocabIds = listOf("es_7_noobstante", "es_8_groso", "es_8_pinzas", "es_8_sea", "es_3_amigo"),
                practiceSentences = listOf(
                    LessonSentence("Sea como fuere, seguimos adelante.", "Ať je to jakkoli, jdeme dál.", "Ustálená formule se subjunktivem na úrovni C2."),
                    LessonSentence("A grandes rasgos, es bueno.", "V hrubých rysech je to dobré.", "Přirozený obrat pro rychlé shrnutí postoje.")
                ),
                grammarExamples = listOf(
                    LessonGrammarExample("A grandes rasgos, el trabajo es bueno.", "V hrubých rysech je ta práce dobrá.", "Ustálený obrat úrovně C2 pro rychlé a přehledné shrnutí."),
                    LessonGrammarExample("Sea como fuere, hoy quiero negociar.", "Ať je to jakkoli, dnes chci vyjednávat.", "Knižní subjunktiv „sea como fuere“ dodává projevu váhu.")
                ),
                grammarExercises = listOf(
                    LessonGrammarExercise(
                        promptCs = "Doplň formální konektor C1–C2 pro 'nicméně':",
                        sentenceWithBlank = "El trabajo es bueno; ___, quiero negociar.",
                        options = listOf("no obstante", "ayer", "por favor"),
                        correctIndex = 0,
                        explanationCs = "'No obstante' je knižnější a formálnější obdoba spojky 'nicméně'."
                    ),
                    LessonGrammarExercise(
                        promptCs = "Která fráze znamená 'ať je to jakkoli'?",
                        sentenceWithBlank = "___, tengo el billete.",
                        options = listOf("Sea como fuere", "A grandes rasgos", "Coger con pinzas"),
                        correctIndex = 0,
                        explanationCs = "'Sea como fuere' je ustálená formule C2 se subjunktivem."
                    )
                )
            )
        )

        "FR" -> listOf(
            LessonUnit(
                id = "fr_u4",
                languageCode = "FR",
                lessonNumber = 5,
                level = CefrLevel.A2,
                titleCs = "Lekce 5 (A2): Pouze minulý čas (Passé composé)",
                subtitleCs = "Po zvládnutí přítomného času se učíme minulost samostatně.",
                grammarRuleTitleCs = "Tvoření minulosti: avoir / être + příčestí",
                grammarRuleExplanationCs = "Nejčastější minulý čas ve francouzštině tvoříme pomocným slovesem 'avoir' (j'ai) nebo 'être' a příčestím minulým (např. bu = pil jsem).",
                altExplanationAnalogyCs = "Funguje to úplně jako v češtině 'já jsem pil': pomocné sloveso mít ('j'ai') + minulý tvar ('bu').",
                altExplanationContextCs = "Aujourd'hui, je bois l'eau. -> Hier, j'ai bu l'eau.",
                wordsOnly = false,
                vocabIds = listOf("fr_4_hier", "fr_4_travail", "fr_2_boire", "fr_2_avoir", "fr_1_cafe"),
                practiceSentences = listOf(
                    LessonSentence("Hier, j'ai bu un bon café.", "Včera jsem pil dobrou kávu.", "'J'ai bu' je složený minulý čas od nepravidelného slovesa 'boire'."),
                    LessonSentence("Le travail est bon.", "Práce je dobrá.", "Shoda rodu: le travail je mužského rodu -> bon.")
                ),
                grammarExamples = listOf(
                    LessonGrammarExample("Hier, j'ai bu un bon café.", "Včera jsem pil dobrou kávu.", "Pomocné „j'ai“ + nepravidelné příčestí „bu“ od „boire“."),
                    LessonGrammarExample("Hier, tu as eu le billet.", "Včera jsi měl jízdenku.", "Pomocné „tu as“ + krátké příčestí „eu“ od „avoir“.")
                ),
                grammarExercises = listOf(
                    LessonGrammarExercise(
                        promptCs = "Doplň příčestí minulé od 'boire' (pít):",
                        sentenceWithBlank = "Hier, j'ai ___ l'eau.",
                        options = listOf("bu", "bois", "boire"),
                        correctIndex = 0,
                        explanationCs = "Passé composé od nepravidelného 'boire' je 'j'ai bu'."
                    ),
                    LessonGrammarExercise(
                        promptCs = "Vyber správný rod přídavného jména po 'le travail':",
                        sentenceWithBlank = "Le travail est ___.",
                        options = listOf("bon", "bonne", "bons"),
                        correctIndex = 0,
                        explanationCs = "'Le travail' je mužského rodu v jednotném čísle, proto použijeme 'bon'."
                    )
                )
            ),
            LessonUnit(
                id = "fr_u4b",
                languageCode = "FR",
                lessonNumber = 6,
                level = CefrLevel.A2,
                titleCs = "Lekce 6 (A2): Pouze budoucí čas (Futur proche)",
                subtitleCs = "Samostatné vysvětlení blízké budoucnosti pomocí 'aller + infinitiv'.",
                grammarRuleTitleCs = "Budoucnost: je vais + infinitiv",
                grammarRuleExplanationCs = "Přirozenou budoucnost ve francouzštině tvoříme časovaným 'aller' (je vais, tu vas, il va) + infinitiv: Demain je vais boire le thé.",
                altExplanationAnalogyCs = "Stejně jako v angličtině 'going to': francouzsky doslova řeknete 'jdu pít' ('je vais boire') a vyjadřujete tím budoucnost.",
                altExplanationContextCs = "Aujourd'hui je bois le thé. -> Demain je vais boire le thé.",
                wordsOnly = false,
                vocabIds = listOf("fr_4b_demain", "fr_4a_aller", "fr_4a_the", "fr_2_boire", "fr_3_billet"),
                practiceSentences = listOf(
                    LessonSentence("Demain je vais boire le thé.", "Zítra budu pít čaj.", "Po 'je vais' následuje sloveso 'boire' v základním infinitivu."),
                    LessonSentence("Demain tu vas avoir le billet.", "Zítra budeš mít jízdenku.", "Jednoduchý způsob, jak mluvit o budoucích plánech.")
                ),
                grammarExamples = listOf(
                    LessonGrammarExample("Demain je vais boire le thé.", "Zítra budu pít čaj.", "Časované „je vais“ + základní infinitiv „boire“."),
                    LessonGrammarExample("Demain tu vas avoir le billet.", "Zítra budeš mít jízdenku.", "Pro „tu“ použijeme „vas“ + infinitiv „avoir“.")
                ),
                grammarExercises = listOf(
                    LessonGrammarExercise(
                        promptCs = "Doplň správný tvar slovesa 'aller' pro 1. osobu 'je':",
                        sentenceWithBlank = "Demain je ___ aller à la gare.",
                        options = listOf("vais", "vas", "allons"),
                        correctIndex = 0,
                        explanationCs = "Pro 'je' tvoříme blízkou budoucnost pomocí 'je vais + infinitiv'."
                    ),
                    LessonGrammarExercise(
                        promptCs = "Jaký tvar slovesa následuje po 'tu vas'?",
                        sentenceWithBlank = "Demain tu vas ___ le café.",
                        options = listOf("boire", "bu", "bois"),
                        correctIndex = 0,
                        explanationCs = "Za vazbou 'je vais / tu vas' následuje vždy základní infinitiv ('boire')."
                    )
                )
            ),
            LessonUnit(
                id = "fr_u5",
                languageCode = "FR",
                lessonNumber = 7,
                level = CefrLevel.B1,
                titleCs = "Lekce 7 (B1–B2): Subjunktiv a vyjednávání",
                subtitleCs = "Přípustkové věty s 'bien que' a argumentace pro DELF B1/B2.",
                grammarRuleTitleCs = "Kdy nastoupí francouzský Subjonctif?",
                grammarRuleExplanationCs = "Po výrazech vůle, pocitu a po spojkách jako 'bien que' (ačkoli) přepínáme sloveso do subjunktivu.",
                altExplanationAnalogyCs = "'Subjonctif' není čas, ale způsob — ukazuje přání, nejistotu nebo protiklad za spojkou 'bien que'.",
                altExplanationContextCs = "Je veux négocier aujourd'hui. • Le train est bon ; cependant, le billet est cher.",
                wordsOnly = false,
                vocabIds = listOf("fr_5_bienque", "fr_6_cependant", "fr_6_negocier", "fr_3_billet", "fr_2_vouloir"),
                practiceSentences = listOf(
                    LessonSentence("Nous devons négocier.", "Musíme vyjednávat.", "Po slovesu 'devoir' (muset) následuje čistý infinitiv."),
                    LessonSentence("Le train est rapide ; cependant, le billet est cher.", "Vlak je rychlý; přesto je jízdenka drahá.", "'Cependant' elegantně spojuje kontrastní fakta.")
                ),
                grammarExamples = listOf(
                    LessonGrammarExample("Je veux négocier aujourd'hui.", "Chci dnes vyjednávat.", "Po modálním slovesu „je veux“ stojí čistý infinitiv „négocier“."),
                    LessonGrammarExample("Le travail est bon ; cependant, je veux le thé.", "Práce je dobrá; přesto chci čaj.", "Konektor „cependant“ odděluje protikladnou myšlenku.")
                ),
                grammarExercises = listOf(
                    LessonGrammarExercise(
                        promptCs = "Vyber správný tvar slovesa po 'je veux':",
                        sentenceWithBlank = "Aujourd'hui, je veux ___.",
                        options = listOf("négocier", "négocie", "négocié"),
                        correctIndex = 0,
                        explanationCs = "Po slovesu 'vouloir' (je veux) stojí druhé sloveso v základním infinitivu ('négocier')."
                    ),
                    LessonGrammarExercise(
                        promptCs = "Který konektor znamená 'avšak / přesto'?",
                        sentenceWithBlank = "Le train est bon ; ___, je vais à la gare demain.",
                        options = listOf("cependant", "hier", "s'il vous plaît"),
                        correctIndex = 0,
                        explanationCs = "'Cependant' je spisovný konektor pro 'avšak / přesto'."
                    )
                )
            ),
            LessonUnit(
                id = "fr_u6",
                languageCode = "FR",
                lessonNumber = 8,
                level = CefrLevel.C2,
                titleCs = "Lekce 8 (C1–C2): Stylistika a idiomy rodilého mluvčího",
                subtitleCs = "Knižní konektory, 'quoi qu'il en soit' a idiomatická preciznost pro DALF C1/C2.",
                grammarRuleTitleCs = "Elegance a přesnost na úrovni C1–C2",
                grammarRuleExplanationCs = "Na nejvyšší úrovni kombinujeme spojky jako 'néanmoins' (nicméně) a ustálené obraty 'tout compte fait'.",
                altExplanationAnalogyCs = "Úroveň C1–C2 zní přesně tehdy, když spojujete věty vytříbenými výrazy ('néanmoins', 'tout compte fait') místo jednoduchého 'mais'.",
                altExplanationContextCs = "Tout compte fait, le travail est bon. • Quoi qu'il en soit, je veux négocier.",
                wordsOnly = false,
                vocabIds = listOf("fr_7_neanmoins", "fr_8_toutcompte", "fr_8_pincettes", "fr_8_quoiquil", "fr_1_bonjour"),
                practiceSentences = listOf(
                    LessonSentence("Tout compte fait, le travail est bon.", "Koneckonců, ta práce je dobrá.", "Ustálený výraz C2 pro vyvážený závěr."),
                    LessonSentence("Quoi qu'il en soit, je veux négocier.", "Ať je to jakkoli, chci vyjednávat.", "'Quoi qu'il en soit' vyžaduje pevný subjunktiv 'soit'.")
                ),
                grammarExamples = listOf(
                    LessonGrammarExample("Tout compte fait, le travail est bon.", "Koneckonců, ta práce je dobrá.", "Idiomatický obrat C2 pro vyvážené shrnutí."),
                    LessonGrammarExample("Quoi qu'il en soit, je veux négocier.", "Ať je to jakkoli, chci vyjednávat.", "Ustálená formule se subjunktivem „soit“.")
                ),
                grammarExercises = listOf(
                    LessonGrammarExercise(
                        promptCs = "Který obrat znamená 'koneckonců / po zvážení všeho'?",
                        sentenceWithBlank = "___, le billet est bon.",
                        options = listOf("Tout compte fait", "Quoi qu'il en soit", "Hier"),
                        correctIndex = 0,
                        explanationCs = "'Tout compte fait' shrnuje výsledek po zvážení okolností."
                    ),
                    LessonGrammarExercise(
                        promptCs = "Doplň knižní konektor pro 'nicméně':",
                        sentenceWithBlank = "Le café est bon ; ___, je bois l'eau.",
                        options = listOf("néanmoins", "bien que", "demain"),
                        correctIndex = 0,
                        explanationCs = "'Néanmoins' znamená 'nicméně' a zachovává plynulý slovosled."
                    )
                )
            )
        )

        "IT" -> listOf(
            LessonUnit(
                id = "it_u4",
                languageCode = "IT",
                lessonNumber = 5,
                level = CefrLevel.A2,
                titleCs = "Lekce 5 (A2): Pouze minulý čas (Passato prossimo)",
                subtitleCs = "Po přítomném čase se samostatně učíme vyprávět o tom, co bylo včera.",
                grammarRuleTitleCs = "Passato prossimo (ho bevuto)",
                grammarRuleExplanationCs = "Minulý čas pro konkrétní děje tvoříme slovesem 'avere' nebo 'essere' a příčestím: ieri ho bevuto (včera jsem pil).",
                altExplanationAnalogyCs = "Stejně jako v češtině 'já jsem pil': v italštině dáte pomocné 'avere' ('ho') a příčestí ('bevuto').",
                altExplanationContextCs = "Oggi bevo il caffè. -> Ieri ho bevuto il caffè.",
                wordsOnly = false,
                vocabIds = listOf("it_4_ieri", "it_4_lavoro", "it_2_bere", "it_2_avere", "it_1_caffe"),
                practiceSentences = listOf(
                    LessonSentence("Ieri ho bevuto il caffè.", "Včera jsem pil kávu.", "Příčestí od 'bere' je nepravidelné: 'bevuto'."),
                    LessonSentence("Ieri ho avuto il lavoro.", "Včera jsem měl práci.", "Příčestí od 'avere' je 'avuto'.")
                ),
                grammarExamples = listOf(
                    LessonGrammarExample("Ieri ho bevuto il caffè.", "Včera jsem pil kávu.", "Pomocné „ho“ + nepravidelné příčestí „bevuto“ od „bere“."),
                    LessonGrammarExample("Ieri ho avuto il lavoro.", "Včera jsem měl práci.", "Příčestí od slovesa „avere“ má pravidelný tvar „avuto“.")
                ),
                grammarExercises = listOf(
                    LessonGrammarExercise(
                        promptCs = "Doplň nepravidelné příčestí minulé od 'bere' (pít):",
                        sentenceWithBlank = "Ieri ho ___ l'acqua.",
                        options = listOf("bevuto", "bevo", "bere"),
                        correctIndex = 0,
                        explanationCs = "Sloveso 'bere' má v minulém čase Passato prossimo nepravidelný tvar 'ho bevuto'."
                    ),
                    LessonGrammarExercise(
                        promptCs = "Doplň příčestí minulé od 'avere' (mít):",
                        sentenceWithBlank = "Ieri tu hai ___ il biglietto.",
                        options = listOf("avuto", "avere", "hai"),
                        correctIndex = 0,
                        explanationCs = "Minulé příčestí od 'avere' je 'avuto'."
                    )
                )
            ),
            LessonUnit(
                id = "it_u4b",
                languageCode = "IT",
                lessonNumber = 6,
                level = CefrLevel.A2,
                titleCs = "Lekce 6 (A2): Pouze budoucí čas (Futuro semplice)",
                subtitleCs = "Oddělená lekce věnovaná budoucnosti, ať má každý čas svůj čistý základ.",
                grammarRuleTitleCs = "Koncovky budoucího času (-ò, -ai, -à)",
                grammarRuleExplanationCs = "V italštině má budoucí čas vlastní koncovky přímo na slovese: berrò (budu pít), avrò (budu mít), andrò (půjdu).",
                altExplanationAnalogyCs = "Italština nepotřebuje žádné pomocné slovo jako 'budu' — vše řekne jasná koncovka '-ò' na konci slovesa.",
                altExplanationContextCs = "Oggi bevo il tè. -> Domani berrò il tè.",
                wordsOnly = false,
                vocabIds = listOf("it_4b_domani", "it_4a_te", "it_4a_andare", "it_2_bere", "it_3_biglietto"),
                practiceSentences = listOf(
                    LessonSentence("Domani berrò il tè.", "Zítra budu pít čaj.", "Koncovka -ò jasně označuje 1. osobu v budoucím čase."),
                    LessonSentence("Domani avrò il biglietto.", "Zítra budu mít jízdenku.", "Nepravidelný kmen od 'avere' v budoucnosti: avr-.")
                ),
                grammarExamples = listOf(
                    LessonGrammarExample("Domani berrò il tè.", "Zítra budu pít čaj.", "Koncovka „-ò“ s přízvukem označuje 1. osobu v budoucím čase."),
                    LessonGrammarExample("Domani avrò il biglietto.", "Zítra budu mít jízdenku.", "Kmen od „avere“ se v budoucnosti zkracuje na „avr-“ -> „avrò“.")
                ),
                grammarExercises = listOf(
                    LessonGrammarExercise(
                        promptCs = "Vyber budoucí čas (1. os. io) od 'bere' (pít):",
                        sentenceWithBlank = "Domani ___ il caffè.",
                        options = listOf("berrò", "bevo", "ho bevuto"),
                        correctIndex = 0,
                        explanationCs = "Budoucí čas 1. osoby od 'bere' je 'berrò' (budu pít)."
                    ),
                    LessonGrammarExercise(
                        promptCs = "Vyber budoucí tvar od 'avere' pro 'io':",
                        sentenceWithBlank = "Domani ___ il lavoro.",
                        options = listOf("avrò", "ho", "avuto"),
                        correctIndex = 0,
                        explanationCs = "'Avrò' znamená 'budu mít' (budoucí čas od avere)."
                    )
                )
            ),
            LessonUnit(
                id = "it_u5",
                languageCode = "IT",
                lessonNumber = 7,
                level = CefrLevel.B1,
                titleCs = "Lekce 7 (B1–B2): Konjunktiv a vyjednávání",
                subtitleCs = "Spojky 'sebbene', 'tuttavia' a sebejistá komunikace na úrovni CILS B1/B2.",
                grammarRuleTitleCs = "Congiuntivo po 'sebbene' a 'tuttavia'",
                grammarRuleExplanationCs = "Po přípustkové spojce 'sebbene' (ačkoli) přepínáme italské sloveso do konjunktivu (sebbene piova).",
                altExplanationAnalogyCs = "Po spojce 'sebbene' používá italština konjunktiv jako signál přípustky, zatímco 'tuttavia' jednoduše uvede opačnou větu.",
                altExplanationContextCs = "Voglio negoziare oggi. • Il caffè è buono; tuttavia bevo l'acqua.",
                wordsOnly = false,
                vocabIds = listOf("it_5_sebbene", "it_6_tuttavia", "it_6_negoziare", "it_3_biglietto", "it_2_volere"),
                practiceSentences = listOf(
                    LessonSentence("Dobbiamo negoziare le condizioni.", "Musíme vyjednat podmínky.", "'Dobbiamo' znamená 'musíme' a pojí se přímo s infinitivem."),
                    LessonSentence("Il treno è caro; tuttavia è buono.", "Vlak je drahý; nicméně je dobrý.", "Konektor 'tuttavia' dodává projevu dospělou úroveň B2.")
                ),
                grammarExamples = listOf(
                    LessonGrammarExample("Oggi voglio negoziare.", "Dnes chci vyjednávat.", "Po modálním slovesu „voglio“ následuje čistý infinitiv „negoziare“."),
                    LessonGrammarExample("Il caffè è buono; tuttavia bevo l'acqua.", "Káva je dobrá; nicméně piju vodu.", "Konektor „tuttavia“ uvozuje klidný protiargument.")
                ),
                grammarExercises = listOf(
                    LessonGrammarExercise(
                        promptCs = "Jaký tvar slovesa stojí po modálním 'voglio'?",
                        sentenceWithBlank = "Oggi voglio ___.",
                        options = listOf("negoziare", "negozio", "negoziato"),
                        correctIndex = 0,
                        explanationCs = "Po modálním slovesu (voglio, devo) stojí druhé sloveso v infinitivu ('negoziare')."
                    ),
                    LessonGrammarExercise(
                        promptCs = "Který konektor znamená 'nicméně / avšak'?",
                        sentenceWithBlank = "Il treno è buono; ___, non vado oggi.",
                        options = listOf("tuttavia", "ieri", "domani"),
                        correctIndex = 0,
                        explanationCs = "'Tuttavia' je spisovný italský konektor pro kontrast ('nicméně')."
                    )
                )
            ),
            LessonUnit(
                id = "it_u6",
                languageCode = "IT",
                lessonNumber = 8,
                level = CefrLevel.C2,
                titleCs = "Lekce 8 (C1–C2): Jazyk rodilého Itala",
                subtitleCs = "Knižní spojky, absolutní příčestí a idiomy úrovně CILS C1/C2.",
                grammarRuleTitleCs = "Kultivovaný projev úrovně C1–C2",
                grammarRuleExplanationCs = "Na nejvyšší úrovni používáme obraty jako 'ciò nonostante' (přesto všechno) a 'comunque vada' s konjunktivem.",
                altExplanationAnalogyCs = "Místo prostého 'ma' (ale) volí kultivovaná italština přesnější spojení 'ciò nonostante' a idiomatické 'comunque vada'.",
                altExplanationContextCs = "Comunque vada, il lavoro è buono. • Ciò nonostante, voglio il biglietto.",
                wordsOnly = false,
                vocabIds = listOf("it_7_ciononostante", "it_8_somme", "it_8_molle", "it_8_comunque", "it_3_amico"),
                practiceSentences = listOf(
                    LessonSentence("Comunque vada, il lavoro è buono.", "Ať to dopadne jakkoli, práce je dobrá.", "Konjunktiv 'vada' po 'comunque' je typickým znakem úrovně C2."),
                    LessonSentence("Ciò nonostante, voglio il biglietto.", "Přesto všechno chci jízdenku.", "Kultivované navázání protiargumentu.")
                ),
                grammarExamples = listOf(
                    LessonGrammarExample("Comunque vada, il lavoro è buono.", "Ať to dopadne jakkoli, práce je dobrá.", "Konjunktiv „vada“ po „comunque“ vyjadřuje všeobecnou přípustku."),
                    LessonGrammarExample("Ciò nonostante, voglio il biglietto.", "Přesto všechno chci jízdenku.", "Kultivované formální navázání na úrovni C1–C2.")
                ),
                grammarExercises = listOf(
                    LessonGrammarExercise(
                        promptCs = "Který obrat znamená 'ať to dopadne jakkoli'?",
                        sentenceWithBlank = "___, ho l'amico.",
                        options = listOf("Comunque vada", "Tirare le somme", "Ieri"),
                        correctIndex = 0,
                        explanationCs = "'Comunque vada' využívá konjunktiv 'vada' ve významu 'ať to dopadne jakkoli'."
                    ),
                    LessonGrammarExercise(
                        promptCs = "Který výraz znamená 'přesto všechno'?",
                        sentenceWithBlank = "___, voglio il tè oggi.",
                        options = listOf("Ciò nonostante", "Prendere con le molle", "Per favore"),
                        correctIndex = 0,
                        explanationCs = "'Ciò nonostante' je formální konektor pro 'přesto všechno'."
                    )
                )
            )
        )

        else -> listOf(
            LessonUnit(
                id = "en_u4",
                languageCode = "EN",
                lessonNumber = 6,
                level = CefrLevel.A2,
                titleCs = "Lekce 6 (A2): Pouze minulý čas prostý (Past Simple)",
                subtitleCs = "Po zvládnutí celého přítomného času otevíráme první nový čas — výhradně minulost.",
                grammarRuleTitleCs = "Kdy a jak použijeme Past Simple?",
                grammarRuleExplanationCs = "Jakmile mluvíme o uzavřeném čase v minulosti (yesterday, last week, in 2022), použijeme 2. tvar slovesa. Dobrá zpráva: je STEJNÝ pro všechny osoby (I worked, he worked, we bought, they bought)! Pravidelná slovesa končí na -ed (worked, wanted), nepravidelná mají svůj tvar (drank, bought, saw).",
                altExplanationAnalogyCs = "Představ si minulý čas prostý jako starou fotku s datem v rohu ('včera'). A je dokonce snazší než přítomnost: žádná koncovka -s ve 3. osobě, pro všechny osoby platí úplně stejný minulý tvar!",
                altExplanationContextCs = "Yesterday I worked. • Yesterday he bought a ticket. • Yesterday we drank good coffee.",
                wordsOnly = false,
                vocabIds = listOf("en_4_yesterday", "en_4_work", "en_4_buy", "en_4_see", "en_5_cake"),
                practiceSentences = listOf(
                    LessonSentence("Yesterday I drank good coffee.", "Včera jsem pil dobrou kávu.", "Slovo 'yesterday' vyžaduje 2. tvar slovesa 'drink' -> 'drank' pro všechny osoby."),
                    LessonSentence("Yesterday I bought a ticket.", "Včera jsem koupil jízdenku.", "Nepravidelné sloveso 'buy' má v minulosti tvar 'bought'."),
                    LessonSentence("Yesterday I saw a friend.", "Včera jsem viděl kamaráda.", "Nepravidelné sloveso 'see' -> 'saw'.")
                ),
                grammarExamples = listOf(
                    LessonGrammarExample("Yesterday I drank good coffee.", "Včera jsem pil dobrou kávu.", "Nepravidelný 2. tvar „drank“ platí pro všechny osoby stejně."),
                    LessonGrammarExample("Yesterday he worked.", "Včera pracoval.", "Pravidelné „worked“ končí na „-ed“ — ve 3. osobě se už žádné „-s“ nepřidává!"),
                    LessonGrammarExample("Yesterday I bought a ticket.", "Včera jsem koupil jízdenku.", "Nepravidelné „buy“ se mění na „bought“.")
                ),
                grammarExercises = listOf(
                    LessonGrammarExercise(
                        promptCs = "Vyber správný minulý tvar od 'drink' po slově 'yesterday':",
                        sentenceWithBlank = "Yesterday she ___ tea.",
                        options = listOf("drank", "drinks", "drinked"),
                        correctIndex = 0,
                        explanationCs = "Ukončená minulost ('yesterday') bere 2. tvar 'drank' bez jakékoli koncovky -s."
                    ),
                    LessonGrammarExercise(
                        promptCs = "Jaký je správný minulý tvar nepravidelného slovesa 'buy'?",
                        sentenceWithBlank = "Yesterday I ___ a ticket.",
                        options = listOf("bought", "buyed", "buys"),
                        correctIndex = 0,
                        explanationCs = "'Buy' je nepravidelné sloveso — v minulém čase má pro všechny osoby tvar 'bought'."
                    )
                )
            ),
            LessonUnit(
                id = "en_u4b",
                languageCode = "EN",
                lessonNumber = 7,
                level = CefrLevel.A2,
                titleCs = "Lekce 7 (A2): Pouze budoucí čas (will vs. going to)",
                subtitleCs = "Samostatná lekce jen pro budoucnost, aby se nepletla s minulostí ani předpřítomností.",
                grammarRuleTitleCs = "Rozdíl mezi 'will' a 'be going to'",
                grammarRuleExplanationCs = "'Will' (stejný tvar pro všechny osoby) použijeme pro rychlé rozhodnutí v okamžiku řeči nebo předpověď (I will drink tea). Vazbu 'am / is / are going to' použijeme pro předem vymyšlený plán (Tomorrow I am going to buy a ticket).",
                altExplanationAnalogyCs = "Když si u stolu spontánně řekneš 'Dám si čaj', je to 'I will drink tea'. Když máš od včerejška v diáři zapsáno 'Zítra si koupím letenku', je to plán -> 'I am going to buy a ticket'.",
                altExplanationContextCs = "I will drink tea. (nápad teď) × Tomorrow I am going to work. (pevný plán)",
                wordsOnly = false,
                vocabIds = listOf("en_4b_tomorrow", "en_4b_will", "en_4b_going_to", "en_4b_soon", "en_4b_plan"),
                practiceSentences = listOf(
                    LessonSentence("I will drink tea.", "Budu pít čaj.", "Po 'will' následuje základní tvar slovesa bez koncovky."),
                    LessonSentence("Tomorrow I will buy a ticket.", "Zítra koupím jízdenku.", "Slovo 'tomorrow' jasně ukazuje do budoucnosti."),
                    LessonSentence("We have a good plan.", "Máme dobrý plán.", "Jednoduché spojení s již osvojenými slovy.")
                ),
                grammarExamples = listOf(
                    LessonGrammarExample("I will drink tea.", "Dám si (budu pít) čaj.", "Rychlé rozhodnutí právě teď -> „will“ + základní sloveso."),
                    LessonGrammarExample("Tomorrow I am going to buy a ticket.", "Zítra se chystám koupit jízdenku.", "Předem připravený plán -> „am / is / are going to“ + sloveso.")
                ),
                grammarExercises = listOf(
                    LessonGrammarExercise(
                        promptCs = "Vyjádři spontánní rozhodnutí právě teď u stolu:",
                        sentenceWithBlank = "I ___ drink coffee, please.",
                        options = listOf("will", "going to", "did"),
                        correctIndex = 0,
                        explanationCs = "Okamžité rozhodnutí v přítomném okamžiku vyjadřujeme pomocí 'will' + základní sloveso."
                    ),
                    LessonGrammarExercise(
                        promptCs = "Doplň správný tvar slovesa 'be' do plánu s 'going to':",
                        sentenceWithBlank = "Tomorrow he ___ going to work.",
                        options = listOf("is", "am", "are"),
                        correctIndex = 0,
                        explanationCs = "Pro 'he / she / it' používáme vazbu 'is going to'."
                    )
                )
            ),
            LessonUnit(
                id = "en_u5",
                languageCode = "EN",
                lessonNumber = 8,
                level = CefrLevel.B1,
                titleCs = "Lekce 8 (B1): Pouze předpřítomný čas (Present Perfect)",
                subtitleCs = "Jak spojit minulost s přítomností pomocí 'since' a 'have/has + 3. tvar' (PET).",
                grammarRuleTitleCs = "Předpřítomný čas (Present Perfect) vs. Past Simple",
                grammarRuleExplanationCs = "Předpřítomný čas (have/has + 3. tvar) používáme, když děj začal v minulosti a stále trvá (s 'since' od roku 2021 nebo 'for' po dobu 3 let), případně když je důležitý jeho výsledek teď.",
                altExplanationAnalogyCs = "Past Simple je uzavřená fotka s datem. Present Perfect je most z minulosti přímo do dneška (začalo to tehdy a platí to dodnes).",
                altExplanationContextCs = "I worked there in 2020. (Už ne.) × I have worked here since 2021. (Pořád tu pracuju.)",
                wordsOnly = false,
                vocabIds = listOf("en_5_meeting", "en_5_because", "en_5_since", "en_5_decision", "en_5_improve"),
                practiceSentences = listOf(
                    LessonSentence("We have a meeting because of the decision.", "Máme poradu kvůli tomu rozhodnutí.", "'Because of + podstatné jméno' (kvůli něčemu), zatímco samotné 'because' uvádí celou větu."),
                    LessonSentence("I have worked since 2021.", "Pracuju od roku 2021.", "'Since' (od určitého bodu) se pojí s předpřítomným časem 'have worked'."),
                    LessonSentence("You improve every day.", "Zlepšuješ se každý den.", "Krátké povzbuzení s pravidelným slovesem.")
                ),
                grammarExamples = listOf(
                    LessonGrammarExample("I have worked since 2021.", "Pracuju od roku 2021.", "„Since“ spojuje začátek v minulosti se současností pomocí „have + 3. tvar“."),
                    LessonGrammarExample("She has improved today.", "Dnes se zlepšila.", "Pro „he / she“ tvoříme předpřítomný čas pomocí „has + 3. tvar“.")
                ),
                grammarExercises = listOf(
                    LessonGrammarExercise(
                        promptCs = "Vyber správné pomocné sloveso ve větě se 'since 2021':",
                        sentenceWithBlank = "I ___ worked since 2021.",
                        options = listOf("have", "has", "did"),
                        correctIndex = 0,
                        explanationCs = "Předpřítomný čas pro 'I / you / we / they' tvoříme pomocí 'have + 3. tvar'."
                    ),
                    LessonGrammarExercise(
                        promptCs = "Které slovo vyjadřuje 'od' určitého bodu v minulosti až dodnes?",
                        sentenceWithBlank = "We have worked ___ 2021.",
                        options = listOf("since", "because", "tomorrow"),
                        correctIndex = 0,
                        explanationCs = "'Since' označuje konkrétní bod začátku děje, který stále trvá."
                    )
                )
            ),
            LessonUnit(
                id = "en_u6",
                languageCode = "EN",
                lessonNumber = 9,
                level = CefrLevel.B2,
                titleCs = "Lekce 9 (B2): Předminulý čas (Past Perfect) a vyjednávání",
                subtitleCs = "Klíčová gramatika pro reálnou zkoušku Cambridge B2 First (FCE).",
                grammarRuleTitleCs = "Předminulý čas (Past Perfect) + Despite vs. Although",
                grammarRuleExplanationCs = "Předminulý čas (had + 3. tvar) označuje děj, který proběhl JEŠTĚ DŘÍVE než jiný minulý děj. A předložka 'despite' bere jen podstatné jméno či -ing, nikdy celou větu se slovesem.",
                altExplanationAnalogyCs = "Past Perfect je 'minulost v minulosti': když jsi přišel na bránu (minulost č. 1), letadlo už předtím odletělo (had already left = minulost č. 2 ještě hlouběji v čase).",
                altExplanationContextCs = "I had already bought a ticket when the train arrived. • Despite the delay, the meeting improved.",
                wordsOnly = false,
                vocabIds = listOf("en_4_already", "en_6_despite", "en_6_however", "en_6_negotiate", "en_6_postpone"),
                practiceSentences = listOf(
                    LessonSentence("I had already bought a ticket.", "Už jsem si předtím koupil jízdenku.", "Předminulý čas (had + bought) ukazuje děj, který proběhl před dalším minulým dějem."),
                    LessonSentence("We need to negotiate better terms.", "Musíme vyjednat lepší podmínky.", "Klíčová profesní vazba pro úroveň B2.")
                ),
                grammarExamples = listOf(
                    LessonGrammarExample("I had already bought a ticket.", "Už jsem si předtím koupil jízdenku.", "„had + bought“ vyjadřuje děj, který nastal před dalším minulým dějem."),
                    LessonGrammarExample("Despite the decision, we negotiate today.", "Navzdory tomu rozhodnutí dnes vyjednáváme.", "Za „despite“ stojí jen podstatné jméno („the decision“), nikoli celá věta.")
                ),
                grammarExercises = listOf(
                    LessonGrammarExercise(
                        promptCs = "Doplň pomocné sloveso do předminulého času (minulost v minulosti):",
                        sentenceWithBlank = "I ___ already seen my friend.",
                        options = listOf("had", "have", "will"),
                        correctIndex = 0,
                        explanationCs = "Předminulý čas (Past Perfect) tvoříme jednotně 'had + 3. tvar' pro všechny osoby."
                    ),
                    LessonGrammarExercise(
                        promptCs = "Který výraz se pojí přímo s podstatným jménem 'the decision'?",
                        sentenceWithBlank = "___ the decision, we improved the plan.",
                        options = listOf("Despite", "Because", "However"),
                        correctIndex = 0,
                        explanationCs = "'Despite' je předložka ('navzdory něčemu') a následuje po ní podstatné jméno nebo -ing."
                    )
                )
            ),
            LessonUnit(
                id = "en_u7",
                languageCode = "EN",
                lessonNumber = 10,
                level = CefrLevel.C1,
                titleCs = "Lekce 10 (C1): Inverze a formální přesnost (CAE)",
                subtitleCs = "Pokročilý styl pro Cambridge C1 Advanced: inverze, zmírnění rizik a nuance.",
                grammarRuleTitleCs = "Inverze slovosledu po záporném výrazu na začátku",
                grammarRuleExplanationCs = "Když začneš větu důrazným záporným výrazem (On no account, Never, Seldom), přehodíš pomocné sloveso před podmět přesně jako v otázce: 'On no account should you...'",
                altExplanationAnalogyCs = "Chová se to jako výstražný vykřičník na začátku věty: jakmile řekneš 'V žádném případě...' (On no account), angličtina otočí slovosled ('should you'), aby věta zněla naléhavě.",
                altExplanationContextCs = "You should never sign blindly. -> Never should you sign blindly. • On no account should you put off this decision.",
                wordsOnly = false,
                vocabIds = listOf("en_7_nevertheless", "en_7_mitigate", "en_7_ubiquitous", "en_7_account", "en_7_nuance"),
                practiceSentences = listOf(
                    LessonSentence("We must mitigate every nuance.", "Musíme ošetřit každou jemnou nuanci.", "Slovní zásoba vyššího profesního rejstříku."),
                    LessonSentence("Risks remain; nevertheless, we negotiate.", "Rizika trvají; přesto vyjednáváme.", "'Nevertheless' přirozeně váže argument proti překážkám.")
                ),
                grammarExamples = listOf(
                    LessonGrammarExample("On no account will I put off this meeting.", "V žádném případě tuto poradu neodložím.", "Po důrazném „On no account“ na začátku otočíme slovosled jako v otázce („will I“)."),
                    LessonGrammarExample("We have a meeting; nevertheless, we negotiate.", "Máme poradu; nicméně vyjednáváme.", "Konektor „nevertheless“ dodává projevu úroveň C1.")
                ),
                grammarExercises = listOf(
                    LessonGrammarExercise(
                        promptCs = "Zvol správnou inverzi po záporném výrazu na začátku věty:",
                        sentenceWithBlank = "On no account ___ put off the decision.",
                        options = listOf("will we", "we will", "we do"),
                        correctIndex = 0,
                        explanationCs = "Když stojí 'On no account' na začátku, přesouvá se pomocné sloveso před podmět ('will we')."
                    ),
                    LessonGrammarExercise(
                        promptCs = "Doplň formální konektor C1 pro 'nicméně / přesto':",
                        sentenceWithBlank = "The plan has a nuance; ___, it is good.",
                        options = listOf("nevertheless", "since", "already"),
                        correctIndex = 0,
                        explanationCs = "'Nevertheless' znamená 'nicméně / přesto' na úrovni C1."
                    )
                )
            ),
            LessonUnit(
                id = "en_u8",
                languageCode = "EN",
                lessonNumber = 11,
                level = CefrLevel.C2,
                titleCs = "Lekce 11 (C2): Úroveň rodilého mluvčího (CPE)",
                subtitleCs = "Zkrácené přípustky ('albeit'), rétorika, nuance a idiomy pro Cambridge C2.",
                grammarRuleTitleCs = "Rétorická úspornost a idiomy úrovně rodilého mluvčího",
                grammarRuleExplanationCs = "Na úrovni C2 vynecháváme zbytečná slova ('albeit slow' místo 'although it was slow'), ovládáme bezspojkové podmínky ('Were it not for...') a přesné idiomy ('by and large', 'with a pinch of salt').",
                altExplanationAnalogyCs = "Rodilý mluvčí na úrovni C2 šetří slovy a trefí přesný tón: místo dlouhého souvětí řekne 'Steady, albeit slow' a každý cítí jistotu i eleganci.",
                altExplanationContextCs = "The progress was steady, albeit slow. • By and large, the decision improved our work.",
                wordsOnly = false,
                vocabIds = listOf("en_8_albeit", "en_8_salt", "en_8_large", "en_8_be_that", "en_8_boot"),
                practiceSentences = listOf(
                    LessonSentence("The progress was good, albeit slow.", "Pokrok byl dobrý, byť pomalý.", "'Albeit' spojuje hlavní větu se stručným přípustkovým přívlastkem bez slovesa."),
                    LessonSentence("By and large, I had reliable coffee.", "Celkově vzato jsem měl spolehlivou kávu.", "Spojení C2 konektoru 'By and large' s osvojenou slovní zásobou.")
                ),
                grammarExamples = listOf(
                    LessonGrammarExample("By and large, I had reliable coffee.", "Celkově vzato jsem měl spolehlivou kávu.", "Obrat „By and large“ elegantně shrnuje celkový výsledek."),
                    LessonGrammarExample("Be that as it may, we have a good plan to boot.", "Ať je to jakkoli, máme k tomu navíc dobrý plán.", "„Be that as it may“ + „to boot“ na konci věty zní zcela přirozeně na úrovni C2.")
                ),
                grammarExercises = listOf(
                    LessonGrammarExercise(
                        promptCs = "Který idiom C2 znamená 'celkově vzato / vcelku'?",
                        sentenceWithBlank = "___, the decision was good.",
                        options = listOf("By and large", "To boot", "On no account"),
                        correctIndex = 0,
                        explanationCs = "'By and large' znamená 'celkově vzato'."
                    ),
                    LessonGrammarExercise(
                        promptCs = "Která ustálená fráze znamená 'ať už je to jakkoli'?",
                        sentenceWithBlank = "___, we will buy a ticket today.",
                        options = listOf("Be that as it may", "Albeit", "Nevertheless"),
                        correctIndex = 0,
                        explanationCs = "'Be that as it may' znamená 'ať je to jakkoli' a stojí v úvodu věty."
                    )
                )
            )
        )
    }
}
