package com.example.data.seed

import com.example.data.model.CefrLevel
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
                wordsOnly = false,
                vocabIds = listOf("de_4b_morgen", "de_4b_werden", "de_4a_tee", "de_3_fahren", "de_3_ticket"),
                practiceSentences = listOf(
                    LessonSentence("Morgen werde ich Tee trinken.", "Zítra budu pít čaj.", "Sloveso 'trinken' jde v infinitivu až na konec věty."),
                    LessonSentence("Wir werden ein Ticket haben.", "Budeme mít jízdenku.", "'Werden' na 2. místě, 'haben' uzavírá větu.")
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
                wordsOnly = false,
                vocabIds = listOf("de_5_obwohl", "de_5_entscheidung", "de_6_trotzdem", "de_6_verhandeln", "de_3_fahren"),
                practiceSentences = listOf(
                    LessonSentence("Ich fahre, obwohl es regnet.", "Jedu, ačkoli prší.", "Po spojce 'obwohl' stojí určité sloveso 'regnet' až na konci."),
                    LessonSentence("Das war eine gute Entscheidung.", "Bylo to dobré rozhodnutí.", "Před ženským rodem 'Entscheidung' má přídavné jméno po 'eine' koncovku -e.")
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
                wordsOnly = false,
                vocabIds = listOf("de_7_allerdings", "de_8_insgesamt", "de_8_salz", "de_8_nichtsdestoweniger", "de_5_nachhaltig"),
                practiceSentences = listOf(
                    LessonSentence("Im Großen und Ganzen bin ich zufrieden.", "Celkově vzato jsem spokojený.", "Ustálený obrat C2 pro vyvážené hodnocení výsledku."),
                    LessonSentence("Die Idee ist gut, allerdings teuer.", "Ten nápad je dobrý, ovšem drahý.", "'Allerdings' jemně koriguje předchozí pochvalu.")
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
                wordsOnly = false,
                vocabIds = listOf("es_4_ayer", "es_4_trabajo", "es_4_pelo", "es_2_beber", "es_1_cafe"),
                practiceSentences = listOf(
                    LessonSentence("Ayer bebí un buen café.", "Včera jsem pil dobrou kávu.", "Přídavné jméno 'bueno' se před podstatným jménem mužského rodu zkracuje na 'buen'."),
                    LessonSentence("Ayer tuve trabajo.", "Včera jsem měl práci.", "Minulý tvar od 'tener' je 'tuve'.")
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
                wordsOnly = false,
                vocabIds = listOf("es_4b_manana", "es_4a_ir", "es_4a_te", "es_2_beber", "es_3_billete"),
                practiceSentences = listOf(
                    LessonSentence("Mañana voy a beber té.", "Zítra budu pít čaj.", "Vazba 'voy a + infinitiv' vyjadřuje jasný plán do budoucna."),
                    LessonSentence("Mañana vas a tener el billete.", "Zítra budeš mít tu jízdenku.", "Po 'tú' je tvar 'vas a + infinitiv'.")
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
                wordsOnly = false,
                vocabIds = listOf("es_5_aunque", "es_6_sinembargo", "es_6_negociar", "es_3_billete", "es_2_querer"),
                practiceSentences = listOf(
                    LessonSentence("Queremos negociar el contrato.", "Chceme vyjednat smlouvu.", "Po modálním slovesu 'queremos' stojí druhé sloveso v infinitivu 'negociar'."),
                    LessonSentence("Es bueno; sin embargo, es caro.", "Je to dobré; nicméně je to drahé.", "'Sin embargo' elegantně staví protiargument.")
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
                wordsOnly = false,
                vocabIds = listOf("es_7_noobstante", "es_8_groso", "es_8_pinzas", "es_8_sea", "es_3_amigo"),
                practiceSentences = listOf(
                    LessonSentence("Sea como fuere, seguimos adelante.", "Ať je to jakkoli, jdeme dál.", "Ustálená formule se subjunktivem na úrovni C2."),
                    LessonSentence("A grandes rasgos, es bueno.", "V hrubých rysech je to dobré.", "Přirozený obrat pro rychlé shrnutí postoje.")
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
                wordsOnly = false,
                vocabIds = listOf("fr_4_hier", "fr_4_travail", "fr_2_boire", "fr_2_avoir", "fr_1_cafe"),
                practiceSentences = listOf(
                    LessonSentence("Hier, j'ai bu un bon café.", "Včera jsem pil dobrou kávu.", "'J'ai bu' je složený minulý čas od nepravidelného slovesa 'boire'."),
                    LessonSentence("Le travail est bon.", "Práce je dobrá.", "Shoda rodu: le travail je mužského rodu -> bon.")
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
                wordsOnly = false,
                vocabIds = listOf("fr_4b_demain", "fr_4a_aller", "fr_4a_the", "fr_2_boire", "fr_3_billet"),
                practiceSentences = listOf(
                    LessonSentence("Demain je vais boire le thé.", "Zítra budu pít čaj.", "Po 'je vais' následuje sloveso 'boire' v základním infinitivu."),
                    LessonSentence("Demain tu vas avoir le billet.", "Zítra budeš mít jízdenku.", "Jednoduchý způsob, jak mluvit o budoucích plánech.")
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
                wordsOnly = false,
                vocabIds = listOf("fr_5_bienque", "fr_6_cependant", "fr_6_negocier", "fr_3_billet", "fr_2_vouloir"),
                practiceSentences = listOf(
                    LessonSentence("Nous devons négocier.", "Musíme vyjednávat.", "Po slovesu 'devoir' (muset) následuje čistý infinitiv."),
                    LessonSentence("Le train est rapide ; cependant, le billet est cher.", "Vlak je rychlý; přesto je jízdenka drahá.", "'Cependant' elegantně spojuje kontrastní fakta.")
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
                wordsOnly = false,
                vocabIds = listOf("fr_7_neanmoins", "fr_8_toutcompte", "fr_8_pincettes", "fr_8_quoiquil", "fr_1_bonjour"),
                practiceSentences = listOf(
                    LessonSentence("Tout compte fait, le travail est bon.", "Koneckonců, ta práce je dobrá.", "Ustálený výraz C2 pro vyvážený závěr."),
                    LessonSentence("Quoi qu'il en soit, je veux négocier.", "Ať je to jakkoli, chci vyjednávat.", "'Quoi qu'il en soit' vyžaduje pevný subjunktiv 'soit'.")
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
                wordsOnly = false,
                vocabIds = listOf("it_4_ieri", "it_4_lavoro", "it_2_bere", "it_2_avere", "it_1_caffe"),
                practiceSentences = listOf(
                    LessonSentence("Ieri ho bevuto il caffè.", "Včera jsem pil kávu.", "Příčestí od 'bere' je nepravidelné: 'bevuto'."),
                    LessonSentence("Ieri ho avuto il lavoro.", "Včera jsem měl práci.", "Příčestí od 'avere' je 'avuto'.")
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
                wordsOnly = false,
                vocabIds = listOf("it_4b_domani", "it_4a_te", "it_4a_andare", "it_2_bere", "it_3_biglietto"),
                practiceSentences = listOf(
                    LessonSentence("Domani berrò il tè.", "Zítra budu pít čaj.", "Koncovka -ò jasně označuje 1. osobu v budoucím čase."),
                    LessonSentence("Domani avrò il biglietto.", "Zítra budu mít jízdenku.", "Nepravidelný kmen od 'avere' v budoucnosti: avr-.")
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
                wordsOnly = false,
                vocabIds = listOf("it_5_sebbene", "it_6_tuttavia", "it_6_negoziare", "it_3_biglietto", "it_2_volere"),
                practiceSentences = listOf(
                    LessonSentence("Dobbiamo negoziare le condizioni.", "Musíme vyjednat podmínky.", "'Dobbiamo' znamená 'musíme' a pojí se přímo s infinitivem."),
                    LessonSentence("Il treno è caro; tuttavia è buono.", "Vlak je drahý; nicméně je dobrý.", "Konektor 'tuttavia' dodává projevu dospělou úroveň B2.")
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
                wordsOnly = false,
                vocabIds = listOf("it_7_ciononostante", "it_8_somme", "it_8_molle", "it_8_comunque", "it_3_amico"),
                practiceSentences = listOf(
                    LessonSentence("Comunque vada, il lavoro è buono.", "Ať to dopadne jakkoli, práce je dobrá.", "Konjunktiv 'vada' po 'comunque' je typickým znakem úrovně C2."),
                    LessonSentence("Ciò nonostante, voglio il biglietto.", "Přesto všechno chci jízdenku.", "Kultivované navázání protiargumentu.")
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
                )
            )
        )
    }
}
