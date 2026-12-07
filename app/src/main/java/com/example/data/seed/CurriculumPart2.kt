package com.example.data.seed

import com.example.data.model.CefrLevel
import com.example.data.model.DialogueLine
import com.example.data.model.DialogueScene
import com.example.data.model.GrammarQuestion
import com.example.data.model.GrammarTopic

object CurriculumPart2 {

    private val englishQuestions: List<GrammarQuestion> = listOf(
        // ==================== ENGLISH A1 (12 distinct questions) ====================
        GrammarQuestion("en_a1_1", "EN", CefrLevel.A1, GrammarTopic.ARTICLES, "Vyber správný neurčitý člen:", "I bought ___ electric guitar yesterday.", listOf("a", "an", "the"), 1, "Před slovem začínajícím na vyslovenou samohlásku (electric) se vždy píše 'an' místo 'a', aby se oba zvuky plynule spojily."),
        GrammarQuestion("en_a1_2", "EN", CefrLevel.A1, GrammarTopic.ARTICLES, "Neurčitý člen před souhláskou:", "I want ___ coffee, please.", listOf("a", "an", "are"), 0, "Slovo 'coffee' začíná souhláskou /k/, proto použijeme neurčitý člen 'a' (a coffee)."),
        GrammarQuestion("en_a1_3", "EN", CefrLevel.A1, GrammarTopic.TENSES, "Sloveso 'to be' (1. osoba):", "Hello, I ___ from Prague.", listOf("am", "is", "are"), 0, "Se zájmenem 'I' (já) se sloveso být pojí vždy ve tvaru 'am'."),
        GrammarQuestion("en_a1_4", "EN", CefrLevel.A1, GrammarTopic.TENSES, "Sloveso 'to be' (3. osoba):", "The coffee ___ very good.", listOf("am", "is", "are"), 1, "Pro jednotné číslo ve 3. osobě (the coffee = it) používáme 'is'."),
        GrammarQuestion("en_a1_5", "EN", CefrLevel.A1, GrammarTopic.TENSES, "Přítomný prostý čas:", "She ___ water every morning.", listOf("drink", "drinks", "drinking"), 1, "V 3. osobě jednotného čísla (he / she / it) přidáváme v přítomném prostém čase koncovku -s: she drinks."),
        GrammarQuestion("en_a1_6", "EN", CefrLevel.A1, GrammarTopic.TENSES, "Zápor v přítomném čase:", "I ___ want cold tea.", listOf("don't", "doesn't", "not"), 0, "V 1. osobě jednotného čísla tvoříme zápor pomocným slovesem 'do + not = don't'."),
        GrammarQuestion("en_a1_7", "EN", CefrLevel.A1, GrammarTopic.PREPOSITIONS, "Místní předložka:", "I am ___ the airport now.", listOf("at", "on", "into"), 0, "Pro bod na mapě nebo veřejné místo (airport, station, school) používáme 'at'."),
        GrammarQuestion("en_a1_8", "EN", CefrLevel.A1, GrammarTopic.PREPOSITIONS, "Dny v týdnu:", "We have a lesson ___ Monday.", listOf("in", "on", "at"), 1, "Před dny v týdnu stojí v angličtině vždy předložka 'on' (on Monday)."),
        GrammarQuestion("en_a1_9", "EN", CefrLevel.A1, GrammarTopic.ARTICLES, "Určitý člen konkrétní věci:", "Where is ___ departure gate for Prague?", listOf("a", "an", "the"), 2, "Jde o konkrétní odletovou bránu pro náš let do Prahy, proto použijeme určitý člen 'the'."),
        GrammarQuestion("en_a1_10", "EN", CefrLevel.A1, GrammarTopic.TENSES, "Množné číslo:", "I have two train ___.", listOf("ticket", "tickets", "ticketes"), 1, "Pravidelné množné číslo v angličtině tvoříme přidáním koncovky -s: two tickets."),
        GrammarQuestion("en_a1_11", "EN", CefrLevel.A1, GrammarTopic.PREPOSITIONS, "Přesný čas:", "The train leaves ___ eight o'clock.", listOf("at", "on", "in"), 0, "Před konkrétní hodinou (8:00) se vždy používá předložka 'at'."),
        GrammarQuestion("en_a1_12", "EN", CefrLevel.A1, GrammarTopic.TENSES, "Otázka s 'do':", "___ you have a ticket?", listOf("Do", "Does", "Are"), 0, "Otázku s významovým slovesem 'have' pro osobu 'you' tvoříme pomocným 'Do'."),

        // ==================== ENGLISH A2 (12 distinct questions) ====================
        GrammarQuestion("en_a2_1", "EN", CefrLevel.A2, GrammarTopic.TENSES, "Minulý čas prostý (Past Simple):", "Yesterday I ___ a good coffee at the station.", listOf("drink", "drank", "have drank"), 1, "Časový údaj 'yesterday' (ukončená minulost) vyžaduje minulý čas prostý. Nepravidelné sloveso 'drink' má tvar 'drank'."),
        GrammarQuestion("en_a2_2", "EN", CefrLevel.A2, GrammarTopic.TENSES, "Předpřítomný čas (zkušenost):", "We ___ to London twice this year.", listOf("have been", "was", "are go"), 0, "Pro životní zkušenost nebo nedokončené období (this year) se používá předpřítomný čas 'have been'."),
        GrammarQuestion("en_a2_3", "EN", CefrLevel.A2, GrammarTopic.TENSES, "Minulý průběhový čas:", "I ___ waiting at the gate when you called.", listOf("am", "was", "were"), 1, "Děj, který v minulosti probíhal v okamžiku jiného děje, vyjadřujeme minulým průběhovým časem: 'was waiting'."),
        GrammarQuestion("en_a2_4", "EN", CefrLevel.A2, GrammarTopic.ARTICLES, "Počitatelnost (much / many):", "How ___ water do you drink a day?", listOf("many", "much", "few"), 1, "'Water' je nepočitatelné podstatné jméno, proto se ptáme pomocí 'How much'."),
        GrammarQuestion("en_a2_5", "EN", CefrLevel.A2, GrammarTopic.PREPOSITIONS, "Dopravní prostředek:", "We travelled to Vienna ___ train.", listOf("by", "with", "on"), 0, "Způsob cestování bez členu se vyjadřuje předložkou 'by' (by train, by plane, by car)."),
        GrammarQuestion("en_a2_6", "EN", CefrLevel.A2, GrammarTopic.TENSES, "Stupňování přídavných jmen:", "This train is ___ than the old bus.", listOf("fast", "faster", "fastest"), 1, "Při srovnávání dvou věcí (than) tvoříme 2. stupeň krátkých přídavných jmen příponou -er (faster)."),
        GrammarQuestion("en_a2_7", "EN", CefrLevel.A2, GrammarTopic.TENSES, "Budoucnost 'going to':", "Look at the clouds! It is ___ to rain.", listOf("going", "will", "go"), 0, "Zjevný záměr nebo předpověď z viditelných znaků v přítomnosti se vyjadřuje vazbou 'be going to'."),
        GrammarQuestion("en_a2_8", "EN", CefrLevel.A2, GrammarTopic.PREPOSITIONS, "Měsíce a roky:", "I started learning English ___ 2024.", listOf("at", "on", "in"), 2, "Před roky, měsíci a ročními obdobími stojí předložka 'in'."),
        GrammarQuestion("en_a2_9", "EN", CefrLevel.A2, GrammarTopic.PHRASALS, "Běžná fráze na cestách:", "What time does the plane take ___?", listOf("off", "on", "up"), 0, "Frázové sloveso 'take off' znamená vzlétnout (u letadla)."),
        GrammarQuestion("en_a2_10", "EN", CefrLevel.A2, GrammarTopic.TENSES, "Otázka v minulosti:", "Did you ___ the boarding pass?", listOf("find", "found", "finding"), 0, "Po pomocném slovese 'Did' už zůstává významové sloveso v základním tvaru (infinitivu 'find')."),
        GrammarQuestion("en_a2_11", "EN", CefrLevel.A2, GrammarTopic.ARTICLES, "Vlastnost předmětu (some / any):", "Do you have ___ questions about the ticket?", listOf("some", "any", "a"), 1, "V otázkách a záporech u množného čísla obvykle používáme 'any'."),
        GrammarQuestion("en_a2_12", "EN", CefrLevel.A2, GrammarTopic.CONDITIONALS, "První podmínka (reálná):", "If the train arrives on time, I ___ call you.", listOf("will", "would", "am"), 0, "V 1. kondicionálu je po 'if' přítomný čas a v hlavní větě budoucí 'will'."),

        // ==================== ENGLISH B1 (12 distinct questions) ====================
        GrammarQuestion("en_b1_1", "EN", CefrLevel.B1, GrammarTopic.PREPOSITIONS, "Vazba přídavného jména:", "I'm really keen ___ classic motorcycles.", listOf("in", "at", "on"), 2, "Přídavné jméno 'keen' se pojí výhradně s předložkou 'on' (keen on = nadšený pro něco)."),
        GrammarQuestion("en_b1_2", "EN", CefrLevel.B1, GrammarTopic.TENSES, "Used to (minulý zvyk):", "I ___ to live in Brno, but now I live in Prague.", listOf("use", "used", "using"), 1, "Vazba 'used to + infinitiv' vyjadřuje pravidelný zvyk nebo stav v minulosti, který už neplatí."),
        GrammarQuestion("en_b1_3", "EN", CefrLevel.B1, GrammarTopic.TENSES, "Předpřítomný vs. minulý čas:", "She has worked here ___ five years.", listOf("since", "for", "during"), 1, "Před dobou trvání (five years, two hours) stojí 'for', před počátečním bodem v čase (2020) stojí 'since'."),
        GrammarQuestion("en_b1_4", "EN", CefrLevel.B1, GrammarTopic.TENSES, "Trpný rod v přítomnosti:", "Good coffee ___ grown in Colombia.", listOf("is", "are", "has"), 0, "Trpný rod tvoříme slovesem 'be' a 3. tvarem slovesa: 'coffee is grown'."),
        GrammarQuestion("en_b1_5", "EN", CefrLevel.B1, GrammarTopic.CONDITIONALS, "Vztažná věta (who / which):", "The mechanic ___ fixed my bike was super friendly.", listOf("which", "who", "what"), 1, "Pro osoby používáme ve vztažných větách zájmeno 'who' (nebo 'that')."),
        GrammarQuestion("en_b1_6", "EN", CefrLevel.B1, GrammarTopic.PHRASALS, "Frázové sloveso s cestováním:", "Let's check ___ at the hotel before dinner.", listOf("in", "out", "up"), 0, "'Check in' znamená ubytovat se v hotelu nebo odbavit se na letišti."),
        GrammarQuestion("en_b1_7", "EN", CefrLevel.B1, GrammarTopic.PREPOSITIONS, "Rozdíl since / for:", "We haven't seen each other ___ last summer.", listOf("for", "since", "from"), 1, "'Last summer' je konkrétní bod v minulosti, od kdy děj trvá -> používáme 'since'."),
        GrammarQuestion("en_b1_8", "EN", CefrLevel.B1, GrammarTopic.TENSES, "Modální sloveso povinnosti:", "You ___ show your passport at gate 4.", listOf("must", "must to", "can to"), 0, "Modální slovesa (must, can, should) se pojí přímo s infinitivem bez částice 'to'."),
        GrammarQuestion("en_b1_9", "EN", CefrLevel.B1, GrammarTopic.PHRASALS, "Sloveso + -ing:", "I really enjoy ___ to podcasts on the train.", listOf("listen", "to listen", "listening"), 2, "Po slovese 'enjoy' následuje vždy gerundium (-ing): enjoy listening."),
        GrammarQuestion("en_b1_10", "EN", CefrLevel.B1, GrammarTopic.PREPOSITIONS, "Příčina nebo účel:", "Thank you ___ helping me with the luggage.", listOf("for", "to", "about"), 0, "Po předložce (např. thank you for) stojí sloveso vždy ve tvaru s -ing."),
        GrammarQuestion("en_b1_11", "EN", CefrLevel.B1, GrammarTopic.ARTICLES, "Země s množným číslem / královstvím:", "She flies to ___ United States tomorrow.", listOf("-", "a", "the"), 2, "Názvy států obsahující slova States, Kingdom, Republic nebo množné číslo mají určitý člen 'the'."),
        GrammarQuestion("en_b1_12", "EN", CefrLevel.B1, GrammarTopic.CONDITIONALS, "Časová spojka v budoucnosti:", "I will call you as soon as I ___ home.", listOf("get", "will get", "got"), 0, "Po časových spojkách (when, as soon as, until) nepoužíváme v angličtině budoucí 'will', ale přítomný čas!"),

        // ==================== ENGLISH B2 (12 distinct questions) ====================
        GrammarQuestion("en_b2_1", "EN", CefrLevel.B2, GrammarTopic.TENSES, "Předminulý čas (Past Perfect):", "When I reached the gate, the plane ___ already taken off.", listOf("has", "had", "was"), 1, "Předminulý čas (had + 3. tvar) vyjadřuje děj, který proběhl ještě dříve než jiný děj v minulosti (když jsem dorazil, letadlo už bylo pryč)."),
        GrammarQuestion("en_b2_2", "EN", CefrLevel.B2, GrammarTopic.CONDITIONALS, "Druhý kondicionál (nereálný):", "If I ___ faster, I would win the race.", listOf("drive", "drove", "will drive"), 1, "Druhý kondicionál popisuje nereálnou nebo nepravděpodobnou situaci v přítomnosti: If + Past Simple ('drove'), ... would + sloveso."),
        GrammarQuestion("en_b2_3", "EN", CefrLevel.B2, GrammarTopic.CONDITIONALS, "Třetí kondicionál (minulá podmínka):", "If we ___ left earlier, we wouldn't have missed the train.", listOf("have", "had", "would"), 1, "Třetí kondicionál hodnotí nezměnitelnou minulost: If + Past Perfect ('had left'), ... would have + 3. tvar."),
        GrammarQuestion("en_b2_4", "EN", CefrLevel.B2, GrammarTopic.TENSES, "Modální dedukce v minulosti:", "He isn't answering; he ___ have fallen asleep.", listOf("must", "should", "can"), 0, "'Must have + 3. tvar' vyjadřuje téměř jistý logický závěr o tom, co se stalo v minulosti."),
        GrammarQuestion("en_b2_5", "EN", CefrLevel.B2, GrammarTopic.TENSES, "Nepřímá řeč (posun časů):", "She told me she ___ never seen that city before.", listOf("has", "had", "was"), 1, "V nepřímé řeči po minulém uvozovacím slovese ('told') se předpřítomný čas posouvá do předminulého ('had seen')."),
        GrammarQuestion("en_b2_6", "EN", CefrLevel.B2, GrammarTopic.PHRASALS, "Vyjádření přání 'I wish':", "I wish I ___ speak five languages fluently.", listOf("can", "could", "will"), 1, "Po 'I wish' pro přání do přítomnosti posouváme čas o stupeň zpět: can -> could."),
        GrammarQuestion("en_b2_7", "EN", CefrLevel.B2, GrammarTopic.PREPOSITIONS, "Rozdíl despite / although:", "___ the heavy rain, the outdoor concert went ahead.", listOf("Although", "Despite", "However"), 1, "Po předložce 'Despite' stojí podstatné jméno nebo -ing fráze; po 'Although' musí následovat celá věta se slovesem."),
        GrammarQuestion("en_b2_8", "EN", CefrLevel.B2, GrammarTopic.TENSES, "Trpný rod v minulosti s průběhem:", "My bike ___ being repaired when I arrived.", listOf("is", "was", "has"), 1, "Minulý průběhový trpný rod má tvar 'was/were being + 3. tvar'."),
        GrammarQuestion("en_b2_9", "EN", CefrLevel.B2, GrammarTopic.PHRASALS, "Rozdíl used to / be used to:", "After a year in London, I am used to ___ on the left.", listOf("drive", "driving", "drove"), 1, "Vazba 'be used to' (být na něco zvyklý) obsahuje předložku 'to', proto po ní následuje -ing tvar ('driving')."),
        GrammarQuestion("en_b2_10", "EN", CefrLevel.B2, GrammarTopic.CONDITIONALS, "Smíšená podmínka:", "If I had studied medicine, I ___ a doctor now.", listOf("would be", "would have been", "am"), 0, "Minulá příčina (had studied) s přítomným následkem ('now') spojuje 3. a 2. kondicionál: would be now."),
        GrammarQuestion("en_b2_11", "EN", CefrLevel.B2, GrammarTopic.ARTICLES, "Nepřítomnost členu u abstrakt:", "___ patience is essential when learning a language.", listOf("The", "A", "-"), 2, "Obecné nepočitatelné pojmy a abstraktní vlastnosti (patience, life, music) stojí bez členu."),
        GrammarQuestion("en_b2_12", "EN", CefrLevel.B2, GrammarTopic.PHRASALS, "Frázové sloveso pro odložení:", "We had to put ___ the meeting until Friday.", listOf("off", "out", "away"), 0, "'Put off' znamená odložit něco na pozdější dobu."),

        // ==================== ENGLISH C1 (12 distinct questions) ====================
        GrammarQuestion("en_c1_1", "EN", CefrLevel.C1, GrammarTopic.TENSES, "Inverze po záporném příslovci:", "Never ___ such a breathtaking mountain road.", listOf("I have seen", "have I seen", "did I saw"), 1, "Stojí-li na začátku věty omezující nebo záporný výraz (Never, Seldom, Not only), obrací se slovosled jako v otázce: pomocné sloveso + podmět."),
        GrammarQuestion("en_c1_2", "EN", CefrLevel.C1, GrammarTopic.CONDITIONALS, "Formální inverze 3. kondicionálu:", "___ we known about the strike, we would have taken a bus.", listOf("Had", "If", "Were"), 0, "Ve formálním stylu lze vynechat 'If' a přesunout pomocné 'Had' před podmět: 'Had we known...'."),
        GrammarQuestion("en_c1_3", "EN", CefrLevel.C1, GrammarTopic.PHRASALS, "Idiom na úrovni C1:", "The outdoor concert was ___ due to severe storms.", listOf("called off", "put on", "turned up"), 0, "'Call off' znamená oficiálně zrušit plánovanou událost."),
        GrammarQuestion("en_c1_4", "EN", CefrLevel.C1, GrammarTopic.PREPOSITIONS, "Pokročilá předložková vazba:", "___ no account should passengers cross the yellow line.", listOf("On", "By", "In"), 0, "Ustálená vazba 'On no account' znamená 'v žádném případě' a rovněž spouští inverzi ('should passengers')."),
        GrammarQuestion("en_c1_5", "EN", CefrLevel.C1, GrammarTopic.TENSES, "Subjunktiv po 'suggest / insist':", "The director insisted that the report ___ submitted by noon.", listOf("be", "is", "was"), 0, "Po slovesech požadavku a doporučení (insist, recommend, suggest) se ve formální angličtině používá holý infinitiv 'be'."),
        GrammarQuestion("en_c1_6", "EN", CefrLevel.C1, GrammarTopic.TENSES, "Budoucí předbudoucí čas:", "By next June, she ___ completed her thesis.", listOf("will have", "would", "has"), 0, "Předbudoucí čas (will have + 3. tvar) vyjadřuje děj, který bude završen před určitým momentem v budoucnosti ('by next June')."),
        GrammarQuestion("en_c1_7", "EN", CefrLevel.C1, GrammarTopic.CONDITIONALS, "Formální 'Were to':", "___ the company to relocate, many employees would resign.", listOf("Were", "Should", "Had"), 0, "'Were + podmět + to + infinitiv' vyjadřuje velmi zdvořilou či formální hypotetickou podmínku."),
        GrammarQuestion("en_c1_8", "EN", CefrLevel.C1, GrammarTopic.PHRASALS, "Vazba 'It's high time':", "It is high time we ___ tackling the bottleneck.", listOf("started", "start", "will start"), 0, "Po výrazu 'It's (high) time' stojí minulý tvar slovesa (started), ačkoli se vztahuje k přítomnosti či bezprostřední budoucnosti."),
        GrammarQuestion("en_c1_9", "EN", CefrLevel.C1, GrammarTopic.PREPOSITIONS, "Formální vztažná konstrukce:", "The colleague to ___ I forwarded the contract is away.", listOf("whom", "who", "which"), 0, "Bezprostředně po předložce ('to') musí pro osobu stát předmětný tvar 'whom'."),
        GrammarQuestion("en_c1_10", "EN", CefrLevel.C1, GrammarTopic.PHRASALS, "Vytýkací věta (Cleft sentence):", "___ impressed the committee was her clarity of argument.", listOf("What", "That", "Which"), 0, "Vytýkací konstrukce 'What impressed ... was ...' zdůrazňuje hlavní myšlenku věty."),
        GrammarQuestion("en_c1_11", "EN", CefrLevel.C1, GrammarTopic.TENSES, "Časová souvislost s příčestím:", "___ finished the audit, the team presented its findings.", listOf("Having", "Have", "Had"), 0, "Dokončené minulé příčestí 'Having + 3. tvar' stručně vyjadřuje děj, který předcházel hlavní větě."),
        GrammarQuestion("en_c1_12", "EN", CefrLevel.C1, GrammarTopic.ARTICLES, "Vazba 'the + komparativ':", "The harder you practice, ___ more natural your accent becomes.", listOf("the", "a", "-"), 0, "Dvojité srovnání 'čím..., tím...' tvoří oba členy pomocí 'the + 2. stupeň': The harder..., the more natural...")
    )

    val grammarQuestions: List<GrammarQuestion> =
        englishQuestions +
            CurriculumQuestionsDeEs.questions +
            CurriculumQuestionsFrIt.questions +
            CurriculumQuestionsC2.questions

    val dialogueScenes: List<DialogueScene> = listOf(
        DialogueScene(
            id = "d_en_1",
            languageCode = "EN",
            level = CefrLevel.A1,
            titleCs = "Ranní káva na nádraží",
            settingCs = "Kavárna před odjezdem vlaku",
            category = "Cestování",
            lines = listOf(
                DialogueLine("Barista", "Hello! Good morning. What would you like?", "Ahoj! Dobré ráno. Co si dáte?"),
                DialogueLine("Alex", "Hello! I want a coffee and water, please.", "Dobrý den! Chci kávu a vodu, prosím."),
                DialogueLine("Barista", "Here you go. Have a good trip!", "Tady to máte. Šťastnou cestu!")
            ),
            questionCs = "Co si Alex objednal?",
            answerOptions = listOf("Kávu a vodu", "Čaj a džus", "Sendvič"),
            correctAnswerIndex = 0
        ),
        DialogueScene(
            id = "d_en_2",
            languageCode = "EN",
            level = CefrLevel.A2,
            titleCs = "Zpožděný let na letišti",
            settingCs = "Odletová brána na letišti Heathrow",
            category = "Cestování",
            lines = listOf(
                DialogueLine("Agent", "Good afternoon! May I see your ticket and passport?", "Dobré odpoledne! Mohu vidět vaši letenku a pas?"),
                DialogueLine("Alex", "Here they are. Is the departure gate still B12?", "Tady jsou. Je odletová brána stále B12?"),
                DialogueLine("Agent", "Yes, B12. Your flight was delayed, so coffee is on the house.", "Ano, B12. Váš let měl zpoždění, takže káva je na účet podniku.")
            ),
            questionCs = "Co znamená výraz 'on the house'?",
            answerOptions = listOf("Zdarma / na účet podniku", "Na střeše budovy", "S extra mlékem"),
            correctAnswerIndex = 0
        ),
        DialogueScene(
            id = "d_de_1",
            languageCode = "DE",
            level = CefrLevel.A2,
            titleCs = "V servisu před jízdou",
            settingCs = "Motorkářská dílna v Mnichově",
            category = "Motorsport",
            lines = listOf(
                DialogueLine("Marek", "Hallo! Kannst du kurz die Bremsen checken?", "Ahoj! Mrkneš mi prosím krátce na brzdy?"),
                DialogueLine("Mechanik", "Klar, kein Problem. Aber der Hinterreifen ist fast durch.", "Jasně, žádný problém. Ale zadní guma je skoro sjetá."),
                DialogueLine("Marek", "Echt? Dann wechseln wir ihn sofort.", "Vážně? Tak ji hned vyměníme.")
            ),
            questionCs = "Co je potřeba na motorce vyměnit?",
            answerOptions = listOf("Zadní pneumatiku", "Přední světlo", "Řetěz"),
            correctAnswerIndex = 0
        ),
        DialogueScene(
            id = "d_es_1",
            languageCode = "ES",
            level = CefrLevel.A2,
            titleCs = "Káva a tapas v Barceloně",
            settingCs = "Malý bar v centru",
            category = "Nápoje",
            lines = listOf(
                DialogueLine("Camarero", "¡Hola! ¿Qué quieres tomar hoy?", "Ahoj! Co si dnes dáš?"),
                DialogueLine("Lucía", "Quiero un café y agua fría, por favor.", "Chci kávu a studenou vodu, prosím."),
                DialogueLine("Camarero", "¡Perfecto! Ahora mismo te lo traigo.", "Skvěle! Hned ti to přinesu.")
            ),
            questionCs = "Jakou vodu si Lucía objednala?",
            answerOptions = listOf("Studenou vodu", "Perlivou s citronem", "Teplý čaj"),
            correctAnswerIndex = 0
        ),
        DialogueScene(
            id = "d_fr_1",
            languageCode = "FR",
            level = CefrLevel.B1,
            titleCs = "Po koncertě v Paříži",
            settingCs = "Malý hudební klub",
            category = "Hudba",
            lines = listOf(
                DialogueLine("Claire", "Tu as trouvé comment le concert ?", "Jak se ti líbil ten koncert?"),
                DialogueLine("Thomas", "Franchement, le guitariste a mis le feu à la salle !", "Upřímně, ten kytarista úplně rozpálil sál!"),
                DialogueLine("Claire", "C'est clair, c'était inoubliable.", "Rozhodně, bylo to nezapomenutelné.")
            ),
            questionCs = "Co znamená 'mettre le feu à la salle'?",
            answerOptions = listOf("Udělat skvělou atmosféru / rozpálit publikum", "Zapálit pódium", "Odejít před koncem"),
            correctAnswerIndex = 0
        ),
        DialogueScene(
            id = "d_it_1",
            languageCode = "IT",
            level = CefrLevel.A2,
            titleCs = "Před zkouškou u kávy",
            settingCs = "Kavárna v Římě",
            category = "Každodenní život",
            lines = listOf(
                DialogueLine("Giulia", "Sei pronto per la presentazione?", "Jsi připravený na prezentaci?"),
                DialogueLine("Marco", "Sì, ma ho un po' d'ansia. In bocca al lupo anche a te!", "Jo, ale mám trochu trému. Hodně štěstí i tobě!"),
                DialogueLine("Giulia", "Crepi il lupo! Andrà tutto benissimo.", "Díky (ať pojde vlk)! Všechno půjde skvěle.")
            ),
            questionCs = "Jak se tradičně odpovídá na italské 'In bocca al lupo'?",
            answerOptions = listOf("Crepi il lupo!", "Grazie mille!", "Buon appetito!"),
            correctAnswerIndex = 0
        ),
        DialogueScene(
            id = "d_en_b2",
            languageCode = "EN",
            level = CefrLevel.B2,
            titleCs = "Vyjednávání podmínek smlouvy (B2/C1)",
            settingCs = "Pracovní porada s klientem",
            category = "Byznys",
            lines = listOf(
                DialogueLine("Client", "Despite our strong partnership, your timeline seems tight.", "Navzdory našemu dobrému partnerství se zdá váš harmonogram napjatý."),
                DialogueLine("Alex", "Had we received the brief earlier, we would have started last week.", "Kdybychom zadání dostali dříve, začali bychom už minulý týden."),
                DialogueLine("Client", "Fair point. Let's negotiate a realistic milestone, albeit slightly later.", "Rozumný argument. Vyjednejme reálný milník, byť o něco později.")
            ),
            questionCs = "Proč Alex nemohl začít pracovat už minulý týden?",
            answerOptions = listOf("Protože nedostal zadání (brief) dostatečně včas", "Protože zapomněl heslo", "Protože odjel na dovolenou"),
            correctAnswerIndex = 0
        ),
        DialogueScene(
            id = "d_en_c2",
            languageCode = "EN",
            level = CefrLevel.C2,
            titleCs = "Strategické zhodnocení na poradě (C2)",
            settingCs = "Kruhový stůl vedení projektu",
            category = "Komunikace C2",
            lines = listOf(
                DialogueLine("Elena", "By and large, the Q3 transition outperformed expectations.", "Celkově vzato přechod ve 3. čtvrtletí překonal očekávání."),
                DialogueLine("Mark", "Be that as it may, take the press headlines with a pinch of salt.", "Ať je to jakkoli, ber ty novinové titulky s rezervou."),
                DialogueLine("Elena", "Agreed — we still need to mitigate any hidden operational risks.", "Souhlasím — stále musíme zmírnit skrytá provozní rizika.")
            ),
            questionCs = "Co Mark radí ohledně novinových titulků?",
            answerOptions = listOf("Brát je s rezervou a nepřeceňovat je", "Okamžitě je přeposlat investorům", "Úplně je ignorovat navzdory ztrátám"),
            correctAnswerIndex = 0
        )
    )

    fun questionsForLanguageAndLevel(languageCode: String, level: CefrLevel): List<GrammarQuestion> {
        val exact = grammarQuestions.filter { it.languageCode == languageCode && it.level == level }
        return if (exact.isNotEmpty()) {
            exact
        } else {
            grammarQuestions.filter { it.languageCode == languageCode }
        }
    }
}
