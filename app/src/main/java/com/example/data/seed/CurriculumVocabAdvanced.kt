package com.example.data.seed

import com.example.data.model.CefrLevel
import com.example.data.model.VocabItem

object CurriculumVocabAdvanced {

    val vocab: List<VocabItem> = listOf(
        // ==================== ENGLISH A2 -> C2 ====================
        VocabItem("en_4_work", "EN", "to work", "pracovat", "/wɜːk/", "Yesterday I worked.", "Včera jsem pracoval.", CefrLevel.A2, "Práce", lessonOrder = 6,
            grammarForms = listOf("minulý čas: worked (všechny osoby stejně)")),
        VocabItem("en_4_buy", "EN", "to buy", "koupit", "/baɪ/", "Yesterday I bought a ticket.", "Včera jsem koupil jízdenku.", CefrLevel.A2, "Slovesa", lessonOrder = 6,
            grammarForms = listOf("nepravidelný minulý čas: bought (všechny osoby)")),
        VocabItem("en_4_see", "EN", "to see", "vidět", "/siː/", "Yesterday I saw a friend.", "Včera jsem viděl kamaráda.", CefrLevel.A2, "Slovesa", lessonOrder = 6,
            grammarForms = listOf("nepravidelný minulý čas: saw (všechny osoby)")),

        // Lekce 7 EN: Budoucí čas zvlášť (will vs. going to)
        VocabItem("en_4b_tomorrow", "EN", "tomorrow", "zítra", "/təˈmɒrəʊ/", "Tomorrow I will buy a ticket.", "Zítra koupím jízdenku.", CefrLevel.A2, "Čas", lessonOrder = 7),
        VocabItem("en_4b_will", "EN", "will", "budu / bude (budoucnost)", "/wɪl/", "I will drink tea.", "Dám si čaj.", CefrLevel.A2, "Slovesa", lessonOrder = 7,
            grammarForms = listOf(
                "I will / I'll (já budu)",
                "you will (ty budeš)",
                "he / she will (on/ona bude)",
                "we will (my budeme)",
                "they will (oni budou)"
            ),
            grammarNoteCs = "'Will' má ve všech osobách stejný tvar a používá se pro sliby, předpovědi a okamžité rozhodnutí."),
        VocabItem("en_4b_going_to", "EN", "going to", "chystat se (plán do budoucna)", "/ˈɡəʊɪŋ tuː/", "I am going to work tomorrow.", "Zítra se chystám pracovat.", CefrLevel.A2, "Slovesa", lessonOrder = 7,
            grammarForms = listOf(
                "I am going to (chystám se)",
                "you are going to (chystáš se)",
                "he / she is going to (chystá se)",
                "we are going to (chystáme se)",
                "they are going to (chystají se)"
            )),
        VocabItem("en_4b_soon", "EN", "soon", "brzy", "/suːn/", "The train will arrive soon.", "Vlak brzy přijede.", CefrLevel.A2, "Čas", lessonOrder = 7),
        VocabItem("en_4b_plan", "EN", "plan", "plán / plánovat", "/plæn/", "We have a good plan.", "Máme dobrý plán.", CefrLevel.A2, "Práce", lessonOrder = 7),

        VocabItem("en_5_meeting", "EN", "meeting", "schůzka / porada", "/ˈmiːtɪŋ/", "We have a morning meeting.", "Máme ranní poradu.", CefrLevel.B1, "Práce", lessonOrder = 8),
        VocabItem("en_5_because", "EN", "because", "protože", "/bɪˈkɒz/", "I stayed because it rained.", "Zůstal jsem, protože pršelo.", CefrLevel.B1, "Spojky", lessonOrder = 8),
        VocabItem("en_5_since", "EN", "since", "od (doby) / jelikož", "/sɪns/", "We have lived here since 2021.", "Žijeme tu od roku 2021.", CefrLevel.B1, "Čas", lessonOrder = 8,
            grammarNoteCs = "'Since' označuje konkrétní začátek děje v minulosti (since Monday, since 2020) a pojí se s předpřítomným časem."),
        VocabItem("en_5_decision", "EN", "decision", "rozhodnutí", "/dɪˈsɪʒən/", "It was a tough decision.", "Bylo to těžké rozhodnutí.", CefrLevel.B1, "Práce", lessonOrder = 8),
        VocabItem("en_5_improve", "EN", "to improve", "zlepšit (se)", "/ɪmˈpruːv/", "Daily practice improves fluency.", "Denní trénink zlepšuje plynulost.", CefrLevel.B1, "Vzdělání", lessonOrder = 8,
            grammarForms = listOf("základ: improve", "minulý čas: improved", "3. tvar (předpřít.): have improved")),

        VocabItem("en_6_despite", "EN", "despite", "navzdory / i přes", "/dɪˈspaɪt/", "Despite the delay, we arrived on time.", "Navzdory zpoždění jsme dorazili včas.", CefrLevel.B2, "Spojky", lessonOrder = 9,
            grammarNoteCs = "Po 'despite' následuje podstatné jméno nebo -ing tvar (nikoli celá věta se slovesem jako po 'although')."),
        VocabItem("en_6_however", "EN", "however", "avšak / nicméně", "/haʊˈevər/", "The plan worked; however, costs rose.", "Plán vyšel; náklady však vzrostly.", CefrLevel.B2, "Argumentace", lessonOrder = 9),
        VocabItem("en_6_negotiate", "EN", "to negotiate", "vyjednávat", "/nɪˈɡəʊʃieɪt/", "We need to negotiate better terms.", "Musíme vyjednat lepší podmínky.", CefrLevel.B2, "Byznys", lessonOrder = 9),
        VocabItem("en_6_postpone", "EN", "to put off", "odložit (na později)", "/pʊt ɒf/", "They put off the flight until Monday.", "Odložili let až na pondělí.", CefrLevel.B2, "Frázová slovesa", colloquial = true, lessonOrder = 9),
        VocabItem("en_6_reliable", "EN", "reliable", "spolehlivý", "/rɪˈlaɪəbəl/", "This electric train is very reliable.", "Tento elektrický vlak je velmi spolehlivý.", CefrLevel.B2, "Vlastnosti", lessonOrder = 9),

        VocabItem("en_7_nevertheless", "EN", "nevertheless", "nicméně / přesto", "/ˌnevəðəˈles/", "Risks remain; nevertheless, we proceed.", "Rizika trvají; přesto pokračujeme.", CefrLevel.C1, "Akademický styl", lessonOrder = 10),
        VocabItem("en_7_mitigate", "EN", "to mitigate", "zmírnit (dopad)", "/ˈmɪtɪɡeɪt/", "We must mitigate financial risks.", "Musíme zmírnit finanční rizika.", CefrLevel.C1, "Byznys", lessonOrder = 10),
        VocabItem("en_7_ubiquitous", "EN", "ubiquitous", "všudypřítomný", "/juːˈbɪkwɪtəs/", "Smartphones have become ubiquitous.", "Chytré telefony se staly všudypřítomnými.", CefrLevel.C1, "Společnost", lessonOrder = 10),
        VocabItem("en_7_account", "EN", "on no account", "v žádném případě", "/ɒn nəʊ əˈkaʊnt/", "On no account should you sign blindly.", "V žádném případě nepodepisuj naslepo.", CefrLevel.C1, "Inverze", lessonOrder = 10,
            grammarNoteCs = "Stojí-li 'on no account' na začátku věty, nastává inverze slovosledu jako v otázce (should you...)."),
        VocabItem("en_7_nuance", "EN", "nuance", "jemný odstín významu", "/ˈnjuːɑːns/", "She captures every cultural nuance.", "Vystihne každý kulturní detail.", CefrLevel.C1, "Komunikace", lessonOrder = 10),

        VocabItem("en_8_albeit", "EN", "albeit", "ačkoli / byť", "/ɔːlˈbiːɪt/", "The progress was steady, albeit slow.", "Pokrok byl stabilní, byť pomalý.", CefrLevel.C2, "Stylistika", lessonOrder = 11,
            grammarNoteCs = "'Albeit' uvozuje zkrácený přípustkový přívlastek bez určitého slovesa (albeit slow = i když pomalý)."),
        VocabItem("en_8_salt", "EN", "take with a pinch of salt", "brát s rezervou", "/teɪk wɪð ə pɪntʃ əv sɔːlt/", "Take sensational headlines with a pinch of salt.", "Ber senzační titulky s rezervou.", CefrLevel.C2, "Idiomy C2", colloquial = true,
            literalMeaningNote = "Doslova 'vzít se špetkou soli' — tedy nepřikládat tvrzení absolutní váhu.", lessonOrder = 11),
        VocabItem("en_8_large", "EN", "by and large", "celkově vzato / vcelku", "/baɪ ænd lɑːdʒ/", "By and large, the reform succeeded.", "Celkově vzato se reforma povedla.", CefrLevel.C2, "Rétorika", lessonOrder = 11),
        VocabItem("en_8_be_that", "EN", "be that as it may", "ať už je to jakkoli", "/biː ðæt æz ɪt meɪ/", "Be that as it may, the deadline holds.", "Ať je to jakkoli, termín platí.", CefrLevel.C2, "Formální projev", lessonOrder = 11),
        VocabItem("en_8_boot", "EN", "to boot", "a k tomu navíc", "/tuː buːt/", "The hotel was affordable, and quiet to boot.", "Hotel byl dostupný a k tomu navíc klidný.", CefrLevel.C2, "Stylistika", colloquial = true, lessonOrder = 11),

        // ==================== GERMAN A2 -> C2 ====================
        VocabItem("de_4_gestern", "DE", "gestern", "včera", "/ˈɡɛstɐn/", "Gestern habe ich Kaffee getrunken.", "Včera jsem pil kávu.", CefrLevel.A2, "Čas", lessonOrder = 5),
        VocabItem("de_4_arbeit", "DE", "die Arbeit", "práce", "/diː ˈaʁbaɪ̯t/", "Die Arbeit beginnt um acht.", "Práce začíná v osm.", CefrLevel.A2, "Práce", lessonOrder = 5),
        VocabItem("de_4b_morgen", "DE", "morgen", "zítra", "/ˈmɔʁɡn̩/", "Morgen werde ich fahren.", "Zítra pojedu.", CefrLevel.A2, "Čas", lessonOrder = 6),
        VocabItem("de_4b_werden", "DE", "werden", "budu / stát se (budoucnost)", "/ˈveːɐ̯dn̩/", "Ich werde Tee trinken.", "Budu pít čaj.", CefrLevel.A2, "Slovesa", lessonOrder = 6,
            grammarForms = listOf("ich werde (budu)", "du wirst (budeš)", "er/sie wird (bude)", "wir werden (budeme)", "ihr werdet (budete)", "sie werden (budou)")),
        VocabItem("de_5_obwohl", "DE", "obwohl", "ačkoli / přestože", "/ɔpˈvoːl/", "Ich komme, obwohl es regnet.", "Přijdu, ačkoli prší.", CefrLevel.B1, "Spojky", lessonOrder = 7,
            grammarNoteCs = "Spojka 'obwohl' odsouvá určité sloveso až na samý konec vedlejší věty."),
        VocabItem("de_5_entscheidung", "DE", "die Entscheidung", "rozhodnutí", "/ɛntˈʃaɪ̯dʊŋ/", "Das war eine gute Entscheidung.", "Bylo to dobré rozhodnutí.", CefrLevel.B1, "Práce", lessonOrder = 7),
        VocabItem("de_6_trotzdem", "DE", "trotzdem", "přesto / nicméně", "/ˈtʁɔt͡sdeːm/", "Es regnet; trotzdem fahren wir.", "Prší; přesto jedeme.", CefrLevel.B2, "Argumentace", lessonOrder = 8),
        VocabItem("de_6_verhandeln", "DE", "verhandeln", "vyjednávat", "/fɛɐ̯ˈhandl̩n/", "Wir müssen den Vertrag verhandeln.", "Musíme vyjednat smlouvu.", CefrLevel.B2, "Byznys", lessonOrder = 8),
        VocabItem("de_7_allerdings", "DE", "allerdings", "ovšem / pravdaže", "/ˈalɐdɪŋs/", "Die Idee ist gut, allerdings teuer.", "Nápad je dobrý, ovšem drahý.", CefrLevel.C1, "Stylistika", lessonOrder = 9),
        VocabItem("de_8_insgesamt", "DE", "im Großen und Ganzen", "celkově vzato", "/ɪm ˈɡʁoːsn̩ ʊnt ˈɡant͡sn̩/", "Im Großen und Ganzen bin ich zufrieden.", "Celkově vzato jsem spokojený.", CefrLevel.C2, "Rétorika C2", lessonOrder = 9),
        VocabItem("de_8_salz", "DE", "mit Vorsicht genießen", "brát s rezervou", "/mɪt ˈfoːɐ̯zɪçt ɡəˈniːsn̩/", "Man sollte Gerüchte mit Vorsicht genießen.", "Pověsti je třeba brát s rezervou.", CefrLevel.C2, "Idiomy C2", lessonOrder = 9),
        VocabItem("de_8_nichtsdestoweniger", "DE", "nichtsdestoweniger", "nicméně / přesto všechno", "/ˌnɪçt͡sdɛstoˈveːnɪɡɐ/", "Nichtsdestoweniger bleibt das Risiko bestehen.", "Nicméně riziko přetrvává.", CefrLevel.C2, "Formální projev", lessonOrder = 9),

        // ==================== SPANISH A2 -> C2 ====================
        VocabItem("es_4_ayer", "ES", "ayer", "včera", "/aˈʝeɾ/", "Ayer bebí un buen café.", "Včera jsem pil dobrou kávu.", CefrLevel.A2, "Čas", lessonOrder = 5),
        VocabItem("es_4_trabajo", "ES", "el trabajo", "práce", "/el tɾaˈβaxo/", "Mi trabajo es interesante.", "Moje práce je zajímavá.", CefrLevel.A2, "Práce", lessonOrder = 5),
        VocabItem("es_4b_manana", "ES", "mañana", "zítra", "/maˈɲana/", "Mañana voy a beber té.", "Zítra budu pít čaj.", CefrLevel.A2, "Čas", lessonOrder = 6),
        VocabItem("es_5_aunque", "ES", "aunque", "ačkoli / i když", "/ˈauŋke/", "Salgo aunque llueva.", "Vyjdu ven, i kdyby pršelo.", CefrLevel.B1, "Spojky", lessonOrder = 7),
        VocabItem("es_6_sinembargo", "ES", "sin embargo", "avšak / nicméně", "/sin emˈbaɾɣo/", "Es caro; sin embargo, vale la pena.", "Je to drahé; avšak stojí to za to.", CefrLevel.B2, "Argumentace", lessonOrder = 8),
        VocabItem("es_6_negociar", "ES", "negociar", "vyjednávat", "/neɣoˈθjaɾ/", "Queremos negociar el contrato.", "Chceme vyjednat smlouvu.", CefrLevel.B2, "Byznys", lessonOrder = 8),
        VocabItem("es_7_noobstante", "ES", "no obstante", "přesto / nicméně", "/no oβsˈtante/", "El informe es breve; no obstante, es preciso.", "Zpráva je stručná; přesto je přesná.", CefrLevel.C1, "Akademický styl", lessonOrder = 9),
        VocabItem("es_8_groso", "ES", "a grandes rasgos", "v hrubých rysech / celkově", "/a ˈɣɾandes ˈrasɣos/", "A grandes rasgos, estoy de acuerdo.", "V hrubých rysech souhlasím.", CefrLevel.C2, "Rétorika C2", lessonOrder = 9),
        VocabItem("es_8_pinzas", "ES", "coger con pinzas", "brát s velkou rezervou", "/koˈxeɾ kom ˈpinθas/", "Hay que coger esa noticia con pinzas.", "Tu zprávu je nutné brát s rezervou.", CefrLevel.C2, "Idiomy C2", colloquial = true, lessonOrder = 9),
        VocabItem("es_8_sea", "ES", "sea como fuere", "ať je to jakkoli", "/ˈsea ˈkomo ˈfweɾe/", "Sea como fuere, seguimos adelante.", "Ať je to jakkoli, pokračujeme dál.", CefrLevel.C2, "Literární styl", lessonOrder = 9),

        // ==================== FRENCH A2 -> C2 ====================
        VocabItem("fr_4_hier", "FR", "hier", "včera", "/jɛʁ/", "Hier, j'ai bu un bon café.", "Včera jsem pil dobrou kávu.", CefrLevel.A2, "Čas", lessonOrder = 5),
        VocabItem("fr_4_travail", "FR", "le travail", "práce", "/lə tʁa.vaj/", "Le travail commence tôt.", "Práce začíná brzy.", CefrLevel.A2, "Práce", lessonOrder = 5),
        VocabItem("fr_4b_demain", "FR", "demain", "zítra", "/də.mɛ̃/", "Demain je vais boire le thé.", "Zítra budu pít čaj.", CefrLevel.A2, "Čas", lessonOrder = 6),
        VocabItem("fr_5_bienque", "FR", "bien que", "ačkoli (se subjunktivem)", "/bjɛ̃ kə/", "Il travaille bien qu'il soit fatigué.", "Pracuje, ačkoli je unavený.", CefrLevel.B1, "Spojky", lessonOrder = 7),
        VocabItem("fr_6_cependant", "FR", "cependant", "avšak / přesto", "/sə.pɑ̃.dɑ̃/", "Le billet est cher ; cependant, le train est rapide.", "Lístek je drahý; přesto je vlak rychlý.", CefrLevel.B2, "Argumentace", lessonOrder = 8),
        VocabItem("fr_6_negocier", "FR", "négocier", "vyjednávat", "/ne.ɡɔ.sje/", "Nous devons négocier les délais.", "Musíme vyjednat termíny.", CefrLevel.B2, "Byznys", lessonOrder = 8),
        VocabItem("fr_7_neanmoins", "FR", "néanmoins", "nicméně", "/ne.ɑ̃.mwɛ̃/", "L'offre est solide ; néanmoins, restons prudents.", "Nabídka je pevná; nicméně zůstaňme opatrní.", CefrLevel.C1, "Akademický styl", lessonOrder = 9),
        VocabItem("fr_8_toutcompte", "FR", "tout compte fait", "koneckonců / po zvážení", "/tu kɔ̃t fɛ/", "Tout compte fait, la décision était juste.", "Po zvážení všeho bylo rozhodnutí správné.", CefrLevel.C2, "Rétorika C2", lessonOrder = 9),
        VocabItem("fr_8_pincettes", "FR", "prendre avec des pincettes", "brát s rezervou", "/pʁɑ̃dʁ avɛk de pɛ̃.sɛt/", "Il faut prendre cette rumeur avec des pincettes.", "Tuto fámu je třeba brát s rezervou.", CefrLevel.C2, "Idiomy C2", colloquial = true, lessonOrder = 9),
        VocabItem("fr_8_quoiquil", "FR", "quoi qu'il en soit", "ať už je to jakkoli", "/kwa kil ɑ̃ swa/", "Quoi qu'il en soit, nous tenons nos engagements.", "Ať je to jakkoli, držíme své závazky.", CefrLevel.C2, "Formální projev", lessonOrder = 9),

        // ==================== ITALIAN A2 -> C2 ====================
        VocabItem("it_4_ieri", "IT", "ieri", "včera", "/ˈjɛːri/", "Ieri ho bevuto un buon caffè.", "Včera jsem pil dobrou kávu.", CefrLevel.A2, "Čas", lessonOrder = 5),
        VocabItem("it_4_lavoro", "IT", "il lavoro", "práce", "/il laˈvoːro/", "Il lavoro è interessante.", "Práce je zajímavá.", CefrLevel.A2, "Práce", lessonOrder = 5),
        VocabItem("it_4b_domani", "IT", "domani", "zítra", "/doˈmaːni/", "Domani berrò il tè.", "Zítra budu pít čaj.", CefrLevel.A2, "Čas", lessonOrder = 6),
        VocabItem("it_5_sebbene", "IT", "sebbene", "ačkoli (+ konjunktiv)", "/sebˈbɛːne/", "Vengo sebbene piova.", "Přijdu, ačkoli prší.", CefrLevel.B1, "Spojky", lessonOrder = 7),
        VocabItem("it_6_tuttavia", "IT", "tuttavia", "nicméně / avšak", "/tuttaˈviːa/", "Il progetto è ambizioso; tuttavia è fattibile.", "Projekt je ambiciózní; nicméně uskutečnitelný.", CefrLevel.B2, "Argumentace", lessonOrder = 8),
        VocabItem("it_6_negoziare", "IT", "negoziare", "vyjednávat", "/neɡotˈtsjaːre/", "Dobbiamo negoziare le condizioni.", "Musíme vyjednat podmínky.", CefrLevel.B2, "Byznys", lessonOrder = 8),
        VocabItem("it_7_ciononostante", "IT", "ciò nonostante", "přesto všechno", "/ˈtʃɔ nonosˈtante/", "Ciò nonostante, abbiamo raggiunto l'accordo.", "Přesto všechno jsme dosáhli dohody.", CefrLevel.C1, "Akademický styl", lessonOrder = 9),
        VocabItem("it_8_somme", "IT", "tirare le somme", "shrnout výsledky / sečíst vše", "/tiˈraːre le ˈsomme/", "È ora di tirare le somme del trimestre.", "Je čas shrnout výsledky čtvrtletí.", CefrLevel.C2, "Idiomy C2", lessonOrder = 9),
        VocabItem("it_8_molle", "IT", "prendere con le molle", "brát s rezervou", "/ˈprɛndere kon le ˈmɔlle/", "Prendi quel commento con le molle.", "Ber ten komentář s rezervou.", CefrLevel.C2, "Idiomy C2", colloquial = true, lessonOrder = 9),
        VocabItem("it_8_comunque", "IT", "comunque vada", "ať to dopadne jakkoli", "/koˈmuŋkwe ˈvaːda/", "Comunque vada, avremo imparato molto.", "Ať to dopadne jakkoli, hodně jsme se naučili.", CefrLevel.C2, "Stylistika C2", lessonOrder = 9)
    )
}
