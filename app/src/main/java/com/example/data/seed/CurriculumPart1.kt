package com.example.data.seed

import com.example.data.model.CefrLevel
import com.example.data.model.LessonGrammarExample
import com.example.data.model.LessonGrammarExercise
import com.example.data.model.LessonSentence
import com.example.data.model.LessonUnit
import com.example.data.model.VocabItem

object CurriculumPart1 {

    private val baseVocabulary: List<VocabItem> = listOf(
        // ==================== ENGLISH ====================
        // Lekce 1 (A1 Základy - pouze základní slovíčka, žádné věty)
        VocabItem("en_1_i", "EN", "I", "já", "/aɪ/", "", "", CefrLevel.A1, "Základy", lessonOrder = 1,
            grammarNoteCs = "V angličtině se zájmeno 'I' (já) píše vždy s velkým písmenem, i uprostřed věty."),
        VocabItem("en_1_hello", "EN", "hello", "ahoj / dobrý den", "/həˈləʊ/", "", "", CefrLevel.A1, "Základy", lessonOrder = 1),
        VocabItem("en_1_good", "EN", "good", "dobrý / dobrá", "/ɡʊd/", "", "", CefrLevel.A1, "Základy", lessonOrder = 1),
        VocabItem("en_1_water", "EN", "water", "voda", "/ˈwɔːtər/", "", "", CefrLevel.A1, "Nápoje", lessonOrder = 1),
        VocabItem("en_1_coffee", "EN", "coffee", "káva", "/ˈkɒfi/", "", "", CefrLevel.A1, "Nápoje", lessonOrder = 1,
            grammarForms = listOf("a coffee (jedna káva)", "two coffees (dvě kávy)")),

        // Lekce 2 (A1 První slovesa - výhradně přítomný čas a tvary podle osob)
        VocabItem("en_2_you", "EN", "you", "ty / vy", "/juː/", "Hello, you have water.", "Ahoj, ty máš vodu.", CefrLevel.A1, "Základy", lessonOrder = 2),
        VocabItem("en_2_want", "EN", "to want", "chtít", "/wɒnt/", "I want coffee.", "Chci kávu.", CefrLevel.A1, "Slovesa", lessonOrder = 2,
            grammarForms = listOf(
                "I want (já chci)",
                "you want (ty chceš)",
                "he / she / it wants (on/ona chce)",
                "we want (my chceme)",
                "they want (oni chtějí)"
            )),
        VocabItem("en_2_drink", "EN", "to drink", "pít", "/drɪŋk/", "I drink water.", "Piju vodu.", CefrLevel.A1, "Slovesa", lessonOrder = 2,
            grammarForms = listOf(
                "I drink (já piju)",
                "you drink (ty piješ)",
                "he / she / it drinks (on/ona pije)",
                "we drink (my pijeme)",
                "they drink (oni pijí)"
            )),
        VocabItem("en_2_have", "EN", "to have", "mít", "/hæv/", "You have good coffee.", "Máš dobrou kávu.", CefrLevel.A1, "Slovesa", lessonOrder = 2,
            grammarForms = listOf(
                "I have (já mám)",
                "you have (ty máš)",
                "he / she / it has (on/ona má)",
                "we have (my máme)",
                "they have (oni mají)"
            )),
        VocabItem("en_2_please", "EN", "please", "prosím", "/pliːz/", "Water, please.", "Vodu, prosím.", CefrLevel.A1, "Základy", lessonOrder = 2),

        // Lekce 3 (A1 Cestování a neurčité členy a / an - stále jen přítomný čas)
        VocabItem("en_3_train", "EN", "train", "vlak", "/treɪn/", "I have a train ticket.", "Mám jízdenku na vlak.", CefrLevel.A1, "Cestování", lessonOrder = 3),
        VocabItem("en_3_ticket", "EN", "ticket", "jízdenka / letenka", "/ˈtɪkɪt/", "I want a ticket, please.", "Chci jízdenku, prosím.", CefrLevel.A1, "Cestování", lessonOrder = 3),
        VocabItem("en_3_airport", "EN", "airport", "letiště", "/ˈeəpɔːt/", "I want an airport ticket.", "Chci lístek na letiště.", CefrLevel.A1, "Cestování", lessonOrder = 3,
            grammarNoteCs = "Před 'airport' se dává člen 'an', protože slovo začíná samohláskovou výslovností."),
        VocabItem("en_3_gate", "EN", "departure gate", "odletová brána", "/dɪˈpɑːtʃər ɡeɪt/", "You have a departure gate.", "Máš odletovou bránu.", CefrLevel.A1, "Cestování", lessonOrder = 3),
        VocabItem("en_3_electric", "EN", "electric", "elektrický", "/ɪˈlektrɪk/", "I have an electric train.", "Mám elektrický vlak.", CefrLevel.A1, "Technika", lessonOrder = 3,
            grammarNoteCs = "'an electric' — před slovem začínajícím na vyslovenou samohlásku (e) přidáváme 'an' pro plynulou výslovnost."),

        // Lekce 4 (A1 Lidé, bytí a pohyb - upevnění přítomného času a 3. osoby -s)
        VocabItem("en_4a_he_she", "EN", "he / she / they", "on / ona / oni", "/hiː ʃiː ðeɪ/", "He drinks water.", "On pije vodu.", CefrLevel.A1, "Základy", lessonOrder = 4,
            grammarNoteCs = "Po 'he' a 'she' (3. osoba j. č.) má sloveso v přítomném čase koncovku -s (drinks, wants, likes)."),
        VocabItem("en_4a_be", "EN", "to be", "být", "/biː/", "He is a good friend.", "On je dobrý kamarád.", CefrLevel.A1, "Slovesa", lessonOrder = 4,
            grammarForms = listOf(
                "I am (já jsem)",
                "you are (ty jsi)",
                "he / she / it is (on/ona je)",
                "we are (my jsme)",
                "they are (oni jsou)"
            )),
        VocabItem("en_4a_go", "EN", "to go", "jít / jet", "/ɡəʊ/", "We go home.", "Jdeme domů.", CefrLevel.A1, "Slovesa", lessonOrder = 4,
            grammarForms = listOf(
                "I go (já jdu)",
                "you go (ty jdeš)",
                "he / she / it goes (on/ona jde)",
                "we go (my jdeme)",
                "they go (oni jdou)"
            )),
        VocabItem("en_4a_like", "EN", "to like", "mít rád", "/laɪk/", "She likes coffee.", "Ona má ráda kávu.", CefrLevel.A1, "Slovesa", lessonOrder = 4,
            grammarForms = listOf(
                "I like (mám rád)",
                "you like (máš rád)",
                "he / she / it likes (má rád)",
                "we like (máme rádi)",
                "they like (mají rádi)"
            )),
        VocabItem("en_4_friend", "EN", "friend", "kamarád / přítel", "/frend/", "He is a good friend.", "On je dobrý kamarád.", CefrLevel.A1, "Každodenní život", lessonOrder = 4,
            grammarForms = listOf("j. č.: friend (kamarád)", "mn. č.: friends (kamarádi)")),

        // Lekce 5 (A1 Konec 1. části: Otázky a zápor v přítomném čase)
        VocabItem("en_5a_tea", "EN", "tea", "čaj", "/tiː/", "Do you want tea?", "Chceš čaj?", CefrLevel.A1, "Nápoje", lessonOrder = 5),
        VocabItem("en_5a_home", "EN", "home", "domů / domov", "/həʊm/", "I go home today.", "Dnes jdu domů.", CefrLevel.A1, "Každodenní život", lessonOrder = 5,
            grammarNoteCs = "Vazba 'go home' (jít domů) se používá bez předložky 'to'."),
        VocabItem("en_5a_today", "EN", "today", "dnes", "/təˈdeɪ/", "We have good coffee today.", "Dnes máme dobrou kávu.", CefrLevel.A1, "Čas", lessonOrder = 5),
        VocabItem("en_5a_dont", "EN", "don't / doesn't", "ne- (zápor v přítomném čase)", "/dəʊnt/", "I don't drink coffee today.", "Dnes nepiju kávu.", CefrLevel.A1, "Slovesa", lessonOrder = 5,
            grammarForms = listOf(
                "I don't (já ne-)",
                "you don't (ty ne-)",
                "he / she / it doesn't (on/ona ne-)",
                "we don't (my ne-)",
                "they don't (oni ne-)"
            ),
            grammarNoteCs = "Po 'doesn't' už významové sloveso NEMÁ koncovku -s (She doesn't drink, nikoli drinks)."),
        VocabItem("en_5a_do", "EN", "do / does", "otázka v přítomném čase", "/duː/", "Does he want water?", "Chce on vodu?", CefrLevel.A1, "Slovesa", lessonOrder = 5,
            grammarForms = listOf(
                "Do I...? (Já...?)",
                "Do you...? (Ty...?)",
                "Does he / she...? (On/ona...?)",
                "Do we...? (My...?)",
                "Do they...? (Oni...?)"
            )),

        // ==================== GERMAN ====================
        VocabItem("de_1_ich", "DE", "ich", "já", "/ɪç/", "", "", CefrLevel.A1, "Základy", lessonOrder = 1),
        VocabItem("de_1_hallo", "DE", "hallo", "ahoj", "/ˈhalo/", "", "", CefrLevel.A1, "Základy", lessonOrder = 1),
        VocabItem("de_1_gut", "DE", "gut", "dobrý / dobře", "/ɡuːt/", "", "", CefrLevel.A1, "Základy", lessonOrder = 1),
        VocabItem("de_1_wasser", "DE", "das Wasser", "voda", "/das ˈvasɐ/", "", "", CefrLevel.A1, "Nápoje", lessonOrder = 1,
            grammarNoteCs = "Podstatná jména v němčině se vždy píší s velkým počátečním písmenem. 'das' označuje střední rod."),
        VocabItem("de_1_kaffee", "DE", "der Kaffee", "káva", "/deːɐ̯ ˈkafe/", "", "", CefrLevel.A1, "Nápoje", lessonOrder = 1,
            grammarForms = listOf("1. pád: der Kaffee", "4. pád: den Kaffee")),

        VocabItem("de_2_du", "DE", "du", "ty", "/duː/", "Hallo, du bist gut!", "Ahoj, jsi dobrý!", CefrLevel.A1, "Základy", lessonOrder = 2),
        VocabItem("de_2_trinken", "DE", "trinken", "pít", "/ˈtʁɪŋkn̩/", "Ich trinke Wasser.", "Piju vodu.", CefrLevel.A1, "Slovesa", lessonOrder = 2,
            grammarForms = listOf(
                "ich trinke (já piju)",
                "du trinkst (ty piješ)",
                "er / sie trinkt (on/ona pije)",
                "wir trinken (my pijeme)",
                "ihr trinkt (vy pijete)",
                "sie trinken (oni pijí)"
            )),
        VocabItem("de_2_moechte", "DE", "möchten", "chtít (zdvořile)", "/ˈmœçtn̩/", "Ich möchte Kaffee, bitte.", "Chtěl bych kávu, prosím.", CefrLevel.A1, "Slovesa", lessonOrder = 2,
            grammarForms = listOf(
                "ich möchte (chtěl bych)",
                "du möchtest (chtěl bys)",
                "er / sie möchte (chtěl/a by)",
                "wir möchten (chtěli bychom)",
                "ihr möchtet (chtěli byste)",
                "sie möchten (chtěli by)"
            )),
        VocabItem("de_2_haben", "DE", "haben", "mít", "/ˈhaːbn̩/", "Du hast Wasser.", "Máš vodu.", CefrLevel.A1, "Slovesa", lessonOrder = 2,
            grammarForms = listOf(
                "ich habe (mám)",
                "du hast (máš)",
                "er / sie hat (má)",
                "wir haben (máme)",
                "ihr habt (máte)",
                "sie haben (mají)"
            )),
        VocabItem("de_2_bitte", "DE", "bitte", "prosím", "/ˈbɪtə/", "Wasser, bitte.", "Vodu, prosím.", CefrLevel.A1, "Základy", lessonOrder = 2),

        VocabItem("de_3_zug", "DE", "der Zug", "vlak", "/deːɐ̯ t͡suːk/", "Ich habe ein Ticket.", "Mám jízdenku.", CefrLevel.A1, "Cestování", lessonOrder = 3),
        VocabItem("de_3_ticket", "DE", "das Ticket", "jízdenka", "/das ˈtɪkət/", "Ich möchte das Ticket, bitte.", "Chtěl bych tu jízdenku, prosím.", CefrLevel.A1, "Cestování", lessonOrder = 3),
        VocabItem("de_3_bahnhof", "DE", "der Bahnhof", "nádraží", "/deːɐ̯ ˈbaːnhoːf/", "Der Zug ist gut.", "Ten vlak je dobrý.", CefrLevel.A1, "Cestování", lessonOrder = 3),
        VocabItem("de_3_gate", "DE", "das Gate", "odletová brána", "/das ɡeɪt/", "Du hast das Gate.", "Máš tu odletovou bránu.", CefrLevel.A1, "Cestování", lessonOrder = 3),
        VocabItem("de_3_fahren", "DE", "fahren", "jet (vozidlem)", "/ˈfaːʁən/", "Ich fahre.", "Jedu.", CefrLevel.A1, "Slovesa", lessonOrder = 3,
            grammarForms = listOf(
                "ich fahre (jedu)",
                "du fährst (jedeš)",
                "er / sie fährt (jede)",
                "wir fahren (jedeme)",
                "ihr fahrt (jedete)",
                "sie fahren (jedou)"
            )),

        VocabItem("de_4a_sein", "DE", "sein", "být", "/zaɪ̯n/", "Ich bin gut.", "Jsem v pořádku.", CefrLevel.A1, "Slovesa", lessonOrder = 4,
            grammarForms = listOf(
                "ich bin (jsem)",
                "du bist (jsi)",
                "er / sie ist (je)",
                "wir sind (jsme)",
                "ihr seid (jste)",
                "sie sind (jsou)"
            )),
        VocabItem("de_4a_tee", "DE", "der Tee", "čaj", "/deːɐ̯ teː/", "Ich trinke Tee.", "Piju čaj.", CefrLevel.A1, "Nápoje", lessonOrder = 4),
        VocabItem("de_4a_heute", "DE", "heute", "dnes", "/ˈhɔɪ̯tə/", "Heute fahre ich.", "Dnes jedu.", CefrLevel.A1, "Čas", lessonOrder = 4),
        VocabItem("de_4a_nicht", "DE", "nicht", "ne / nikoli", "/nɪçt/", "Ich trinke heute nicht.", "Dnes nepiju.", CefrLevel.A1, "Základy", lessonOrder = 4),
        VocabItem("de_4a_freund", "DE", "der Freund", "kamarád", "/deːɐ̯ fʁɔɪ̯nt/", "Du bist mein Freund.", "Jsi můj kamarád.", CefrLevel.A1, "Každodenní život", lessonOrder = 4),

        // ==================== SPANISH ====================
        VocabItem("es_1_yo", "ES", "yo", "já", "/ʝo/", "", "", CefrLevel.A1, "Základy", lessonOrder = 1),
        VocabItem("es_1_hola", "ES", "hola", "ahoj", "/ˈola/", "", "", CefrLevel.A1, "Základy", lessonOrder = 1),
        VocabItem("es_1_bueno", "ES", "bueno", "dobrý", "/ˈbweno/", "", "", CefrLevel.A1, "Základy", lessonOrder = 1),
        VocabItem("es_1_agua", "ES", "el agua", "voda", "/el ˈaɣwa/", "", "", CefrLevel.A1, "Nápoje", lessonOrder = 1,
            grammarNoteCs = "'agua' je ženského rodu, ale v jednotném čísle má člen 'el' kvůli přízvučnému 'a-' na začátku (pro lepší výslovnost)."),
        VocabItem("es_1_cafe", "ES", "el café", "káva", "/el kaˈfe/", "", "", CefrLevel.A1, "Nápoje", lessonOrder = 1),

        VocabItem("es_2_tu", "ES", "tú", "ty", "/tu/", "Hola, tú tienes agua.", "Ahoj, ty máš vodu.", CefrLevel.A1, "Základy", lessonOrder = 2),
        VocabItem("es_2_querer", "ES", "querer", "chtít", "/keˈɾeɾ/", "Yo quiero café.", "Já chci kávu.", CefrLevel.A1, "Slovesa", lessonOrder = 2,
            grammarForms = listOf(
                "yo quiero (já chci)",
                "tú quieres (ty chceš)",
                "él / ella quiere (on/ona chce)",
                "nosotros queremos (my chceme)",
                "ellos quieren (oni chtějí)"
            )),
        VocabItem("es_2_beber", "ES", "beber", "pít", "/beˈβeɾ/", "Yo bebo agua.", "Piju vodu.", CefrLevel.A1, "Slovesa", lessonOrder = 2,
            grammarForms = listOf(
                "yo bebo (já piju)",
                "tú bebes (ty piješ)",
                "él / ella bebe (on/ona pije)",
                "nosotros bebemos (my pijeme)",
                "ellos beben (oni pijí)"
            )),
        VocabItem("es_2_tener", "ES", "tener", "mít", "/teˈneɾ/", "Tú tienes café.", "Máš kávu.", CefrLevel.A1, "Slovesa", lessonOrder = 2,
            grammarForms = listOf(
                "yo tengo (já mám)",
                "tú tienes (ty máš)",
                "él / ella tiene (on/ona má)",
                "nosotros tenemos (my máme)",
                "ellos tienen (oni mají)"
            )),
        VocabItem("es_2_porfavor", "ES", "por favor", "prosím", "/poɾ faˈβoɾ/", "Agua, por favor.", "Vodu, prosím.", CefrLevel.A1, "Základy", lessonOrder = 2),

        VocabItem("es_3_tren", "ES", "el tren", "vlak", "/el tɾen/", "Yo tengo un billete.", "Mám jízdenku.", CefrLevel.A1, "Cestování", lessonOrder = 3),
        VocabItem("es_3_billete", "ES", "el billete", "jízdenka", "/el biˈʎete/", "Quiero el billete, por favor.", "Chci tu jízdenku, prosím.", CefrLevel.A1, "Cestování", lessonOrder = 3),
        VocabItem("es_3_aeropuerto", "ES", "el aeropuerto", "letiště", "/el aeɾoˈpweɾto/", "El aeropuerto es bueno.", "Letiště je dobré.", CefrLevel.A1, "Cestování", lessonOrder = 3),
        VocabItem("es_3_puerta", "ES", "la puerta de embarque", "odletová brána", "/la ˈpweɾta/", "Tú tienes la puerta.", "Máš bránu.", CefrLevel.A1, "Cestování", lessonOrder = 3),
        VocabItem("es_3_amigo", "ES", "el amigo", "kamarád", "/el aˈmiɣo/", "Hola, amigo.", "Ahoj, kamaráde.", CefrLevel.A1, "Každodenní život", lessonOrder = 3),

        VocabItem("es_4a_ser", "ES", "ser", "být (trvale)", "/seɾ/", "Él es mi amigo.", "On je můj kamarád.", CefrLevel.A1, "Slovesa", lessonOrder = 4,
            grammarForms = listOf(
                "yo soy (jsem)",
                "tú eres (jsi)",
                "él / ella es (je)",
                "nosotros somos (jsme)",
                "ellos son (jsou)"
            )),
        VocabItem("es_4a_ir", "ES", "ir", "jít / jet", "/iɾ/", "Yo voy hoy.", "Dnes jedu.", CefrLevel.A1, "Slovesa", lessonOrder = 4,
            grammarForms = listOf(
                "yo voy (jdu)",
                "tú vas (jdeš)",
                "él / ella va (jde)",
                "nosotros vamos (jdeme)",
                "ellos van (jdou)"
            )),
        VocabItem("es_4a_te", "ES", "el té", "čaj", "/el te/", "Quiero té, por favor.", "Chci čaj, prosím.", CefrLevel.A1, "Nápoje", lessonOrder = 4),
        VocabItem("es_4a_hoy", "ES", "hoy", "dnes", "/oj/", "Hoy bebo agua.", "Dnes piju vodu.", CefrLevel.A1, "Čas", lessonOrder = 4),
        VocabItem("es_4a_no", "ES", "no", "ne (zápor před slovesem)", "/no/", "No bebo café hoy.", "Dnes nepiju kávu.", CefrLevel.A1, "Základy", lessonOrder = 4),

        // ==================== FRENCH ====================
        VocabItem("fr_1_je", "FR", "je", "já", "/ʒə/", "", "", CefrLevel.A1, "Základy", lessonOrder = 1),
        VocabItem("fr_1_bonjour", "FR", "bonjour", "dobrý den / ahoj", "/bɔ̃.ʒuʁ/", "", "", CefrLevel.A1, "Základy", lessonOrder = 1),
        VocabItem("fr_1_bon", "FR", "bon", "dobrý", "/bɔ̃/", "", "", CefrLevel.A1, "Základy", lessonOrder = 1),
        VocabItem("fr_1_eau", "FR", "l'eau", "voda", "/lo/", "", "", CefrLevel.A1, "Nápoje", lessonOrder = 1,
            grammarNoteCs = "Před samohláskou se člen 'la' zkracuje s apostrofem na 'l'' -> l'eau."),
        VocabItem("fr_1_cafe", "FR", "le café", "káva", "/lə ka.fe/", "", "", CefrLevel.A1, "Nápoje", lessonOrder = 1),

        VocabItem("fr_2_tu", "FR", "tu", "ty", "/ty/", "Bonjour, tu as l'eau.", "Ahoj, ty máš vodu.", CefrLevel.A1, "Základy", lessonOrder = 2),
        VocabItem("fr_2_vouloir", "FR", "vouloir", "chtít", "/vu.lwaʁ/", "Je veux le café.", "Chci kávu.", CefrLevel.A1, "Slovesa", lessonOrder = 2,
            grammarForms = listOf(
                "je veux (chci)",
                "tu veux (chceš)",
                "il / elle veut (chce)",
                "nous voulons (chceme)",
                "vous voulez (chcete)",
                "ils veulent (chtějí)"
            )),
        VocabItem("fr_2_boire", "FR", "boire", "pít", "/bwaʁ/", "Je bois l'eau.", "Piju vodu.", CefrLevel.A1, "Slovesa", lessonOrder = 2,
            grammarForms = listOf(
                "je bois (piju)",
                "tu bois (piješ)",
                "il / elle boit (pije)",
                "nous buvons (pijeme)",
                "vous buvez (pijete)",
                "ils boivent (pijí)"
            )),
        VocabItem("fr_2_avoir", "FR", "avoir", "mít", "/a.vwaʁ/", "Tu as bon café.", "Máš dobrou kávu.", CefrLevel.A1, "Slovesa", lessonOrder = 2,
            grammarForms = listOf(
                "j'ai (mám)",
                "tu as (máš)",
                "il / elle a (má)",
                "nous avons (máme)",
                "vous avez (máte)",
                "ils ont (mají)"
            )),
        VocabItem("fr_2_svp", "FR", "s'il vous plaît", "prosím", "/sil vu plɛ/", "Le café, s'il vous plaît.", "Kávu, prosím.", CefrLevel.A1, "Základy", lessonOrder = 2),

        VocabItem("fr_3_train", "FR", "le train", "vlak", "/lə tʁɛ̃/", "J'ai le billet.", "Mám jízdenku.", CefrLevel.A1, "Cestování", lessonOrder = 3),
        VocabItem("fr_3_billet", "FR", "le billet", "jízdenka", "/lə bi.jɛ/", "Je veux le billet.", "Chci jízdenku.", CefrLevel.A1, "Cestování", lessonOrder = 3),
        VocabItem("fr_3_gare", "FR", "la gare", "nádraží", "/la ɡaʁ/", "Le train est bon.", "Vlak je dobrý.", CefrLevel.A1, "Cestování", lessonOrder = 3),
        VocabItem("fr_3_porte", "FR", "la porte d'embarquement", "odletová brána", "/la pɔʁt/", "Tu as la porte.", "Máš bránu.", CefrLevel.A1, "Cestování", lessonOrder = 3),
        VocabItem("fr_3_ami", "FR", "l'ami", "kamarád", "/lami/", "Bonjour, l'ami!", "Ahoj, kamaráde!", CefrLevel.A1, "Každodenní život", lessonOrder = 3),

        VocabItem("fr_4a_etre", "FR", "être", "být", "/ɛtʁ/", "Il est l'ami.", "On je kamarád.", CefrLevel.A1, "Slovesa", lessonOrder = 4,
            grammarForms = listOf(
                "je suis (jsem)",
                "tu es (jsi)",
                "il / elle est (je)",
                "nous sommes (jsme)",
                "vous êtes (jste)",
                "ils sont (jsou)"
            )),
        VocabItem("fr_4a_aller", "FR", "aller", "jít / jet", "/a.le/", "Je vais à la gare.", "Jdu na nádraží.", CefrLevel.A1, "Slovesa", lessonOrder = 4,
            grammarForms = listOf(
                "je vais (jdu)",
                "tu vas (jdeš)",
                "il / elle va (jde)",
                "nous allons (jdeme)",
                "vous allez (jdete)",
                "ils vont (jdou)"
            )),
        VocabItem("fr_4a_the", "FR", "le thé", "čaj", "/lə te/", "Je veux le thé.", "Chci čaj.", CefrLevel.A1, "Nápoje", lessonOrder = 4),
        VocabItem("fr_4a_aujourdhui", "FR", "aujourd'hui", "dnes", "/o.ʒuʁ.dɥi/", "Aujourd'hui je bois l'eau.", "Dnes piju vodu.", CefrLevel.A1, "Čas", lessonOrder = 4),
        VocabItem("fr_4a_nepas", "FR", "ne ... pas", "ne- (zápor kolem slovesa)", "/nə pa/", "Je ne bois pas.", "Nepiju.", CefrLevel.A1, "Základy", lessonOrder = 4),

        // ==================== ITALIAN ====================
        VocabItem("it_1_io", "IT", "io", "já", "/ˈiːo/", "", "", CefrLevel.A1, "Základy", lessonOrder = 1),
        VocabItem("it_1_ciao", "IT", "ciao", "ahoj", "/ˈtʃaːo/", "", "", CefrLevel.A1, "Základy", lessonOrder = 1),
        VocabItem("it_1_buono", "IT", "buono", "dobrý", "/ˈbwɔːno/", "", "", CefrLevel.A1, "Základy", lessonOrder = 1),
        VocabItem("it_1_acqua", "IT", "l'acqua", "voda", "/ˈlakkwa/", "", "", CefrLevel.A1, "Nápoje", lessonOrder = 1,
            grammarNoteCs = "Před samohláskou se určitý člen zkracuje na 'l'' -> l'acqua."),
        VocabItem("it_1_caffe", "IT", "il caffè", "káva", "/il kafˈfɛ/", "", "", CefrLevel.A1, "Nápoje", lessonOrder = 1),

        VocabItem("it_2_tu", "IT", "tu", "ty", "/tu/", "Ciao, tu hai l'acqua.", "Ahoj, ty máš vodu.", CefrLevel.A1, "Základy", lessonOrder = 2),
        VocabItem("it_2_volere", "IT", "volere", "chtít", "/voˈleːre/", "Io voglio il caffè.", "Já chci kávu.", CefrLevel.A1, "Slovesa", lessonOrder = 2,
            grammarForms = listOf(
                "io voglio (chci)",
                "tu vuoi (chceš)",
                "lui / lei vuole (chce)",
                "noi vogliamo (chceme)",
                "voi volete (chcete)",
                "loro vogliono (chtějí)"
            )),
        VocabItem("it_2_bere", "IT", "bere", "pít", "/ˈbeːre/", "Io bevo l'acqua.", "Piju vodu.", CefrLevel.A1, "Slovesa", lessonOrder = 2,
            grammarForms = listOf(
                "io bevo (piju)",
                "tu bevi (piješ)",
                "lui / lei beve (pije)",
                "noi beviamo (pijeme)",
                "voi bevete (pijete)",
                "loro bevono (pijí)"
            )),
        VocabItem("it_2_avere", "IT", "avere", "mít", "/aˈveːre/", "Tu hai il caffè.", "Máš kávu.", CefrLevel.A1, "Slovesa", lessonOrder = 2,
            grammarForms = listOf(
                "io ho (mám)",
                "tu hai (máš)",
                "lui / lei ha (má)",
                "noi abbiamo (máme)",
                "voi avete (máte)",
                "loro hanno (mají)"
            )),
        VocabItem("it_2_perfavore", "IT", "per favore", "prosím", "/per faˈvoːre/", "Il caffè, per favore.", "Kávu, prosím.", CefrLevel.A1, "Základy", lessonOrder = 2),

        VocabItem("it_3_treno", "IT", "il treno", "vlak", "/il ˈtrɛːno/", "Io ho il biglietto.", "Mám jízdenku.", CefrLevel.A1, "Cestování", lessonOrder = 3),
        VocabItem("it_3_biglietto", "IT", "il biglietto", "jízdenka", "/il biʎˈʎetto/", "Voglio il biglietto, per favore.", "Chci jízdenku, prosím.", CefrLevel.A1, "Cestování", lessonOrder = 3),
        VocabItem("it_3_binario", "IT", "il binario", "nástupiště", "/il biˈnaːrjo/", "Il treno è buono.", "Vlak je dobrý.", CefrLevel.A1, "Cestování", lessonOrder = 3),
        VocabItem("it_3_gate", "IT", "il gate", "odletová brána", "/il ɡeɪt/", "Tu hai il gate.", "Máš odletovou bránu.", CefrLevel.A1, "Cestování", lessonOrder = 3),
        VocabItem("it_3_amico", "IT", "l'amico", "kamarád", "/laˈmiːko/", "Ciao, amico!", "Ahoj, kamaráde!", CefrLevel.A1, "Každodenní život", lessonOrder = 3),

        VocabItem("it_4a_essere", "IT", "essere", "být", "/ˈɛssere/", "Lui è amico.", "On je kamarád.", CefrLevel.A1, "Slovesa", lessonOrder = 4,
            grammarForms = listOf(
                "io sono (jsem)",
                "tu sei (jsi)",
                "lui / lei è (je)",
                "noi siamo (jsme)",
                "voi siete (jste)",
                "loro sono (jsou)"
            )),
        VocabItem("it_4a_andare", "IT", "andare", "jít / jet", "/anˈdaːre/", "Io vado oggi.", "Dnes jedu.", CefrLevel.A1, "Slovesa", lessonOrder = 4,
            grammarForms = listOf(
                "io vado (jdu)",
                "tu vai (jdeš)",
                "lui / lei va (jde)",
                "noi andiamo (jdeme)",
                "voi andate (jdete)",
                "loro vanno (jdou)"
            )),
        VocabItem("it_4a_te", "IT", "il tè", "čaj", "/il tɛ/", "Voglio il tè, per favore.", "Chci čaj, prosím.", CefrLevel.A1, "Nápoje", lessonOrder = 4),
        VocabItem("it_4a_oggi", "IT", "oggi", "dnes", "/ˈɔddʒi/", "Oggi bevo l'acqua.", "Dnes piju vodu.", CefrLevel.A1, "Čas", lessonOrder = 4),
        VocabItem("it_4a_non", "IT", "non", "ne- (zápor před slovesem)", "/non/", "Non bevo il caffè oggi.", "Dnes nepiju kávu.", CefrLevel.A1, "Základy", lessonOrder = 4)
    )

    val seedVocabulary: List<VocabItem> =
        baseVocabulary + CurriculumVocabAdvanced.vocab + CurriculumVocabExpanded.vocab

    fun lessonUnitsForLanguage(languageCode: String): List<LessonUnit> {
        val a1Units = when (languageCode) {
            "DE" -> listOf(
                LessonUnit(
                    id = "de_u1",
                    languageCode = "DE",
                    lessonNumber = 1,
                    level = CefrLevel.A1,
                    titleCs = "Lekce 1 (A1): Úplné základy",
                    subtitleCs = "Nejprve se nauč 5 základních slov, pak si v samostatné části projdi pravidlo velkých písmen a členů.",
                    grammarRuleTitleCs = "Velká písmena a členy der / das",
                    grammarRuleExplanationCs = "Všechna podstatná jména (např. das Wasser, der Kaffee) se v němčině píší vždy s velkým počátečním písmenem. Člen před slovem určuje rod: der (mužský), die (ženský), das (střední).",
                    altExplanationAnalogyCs = "V češtině píšeme velkým jen jména lidí a měst. V němčině dostane 'královské velké písmeno' úplně každá věc i nápoj (Wasser, Kaffee), abys je na první pohled poznal od sloves.",
                    altExplanationContextCs = "ich (malé i — zájmeno) × der Kaffee (velké K — věc) • hallo (malé h) × das Wasser (velké W — věc).",
                    wordsOnly = true,
                    vocabIds = listOf("de_1_ich", "de_1_hallo", "de_1_gut", "de_1_wasser", "de_1_kaffee"),
                    grammarExamples = listOf(
                        LessonGrammarExample("der Kaffee", "káva (mužský rod)", "Podstatné jméno s velkým K a členem 'der'."),
                        LessonGrammarExample("das Wasser", "voda (střední rod)", "Podstatné jméno s velkým W a členem 'das'."),
                        LessonGrammarExample("ich • gut", "já • dobrý", "Zájmena a přídavná jména píšeme s malým písmenem.")
                    ),
                    grammarExercises = listOf(
                        LessonGrammarExercise("Doplň správný člen pro slovo 'Kaffee':", "___ Kaffee", listOf("der", "das"), 0, "Slovo 'Kaffee' má v němčině mužský rod, proto používáme člen 'der'."),
                        LessonGrammarExercise("Doplň správný člen pro slovo 'Wasser':", "___ Wasser", listOf("der", "das"), 1, "Slovo 'Wasser' má v němčině střední rod, proto k němu patří člen 'das'.")
                    )
                ),
                LessonUnit(
                    id = "de_u2",
                    languageCode = "DE",
                    lessonNumber = 2,
                    level = CefrLevel.A1,
                    titleCs = "Lekce 2 (A1): První slovesa — přítomný čas",
                    subtitleCs = "Nejprve nová slovesa a spojovačka, poté oddělená gramatika časování v přítomném čase.",
                    grammarRuleTitleCs = "Časování sloves v přítomném čase",
                    grammarRuleExplanationCs = "Po 'ich' končí sloveso obvykle na -e (ich trinke, ich habe), po 'du' na -st (du trinkst). U 'haben' se 2. osoba zkracuje na 'du hast'. Ve větě stojí sloveso vždy na 2. místě.",
                    wordsOnly = false,
                    vocabIds = listOf("de_2_du", "de_2_trinken", "de_2_moechte", "de_2_haben", "de_2_bitte"),
                    grammarExamples = listOf(
                        LessonGrammarExample("Ich trinke Wasser.", "Piju vodu.", "Po 'ich' končí sloveso koncovkou -e."),
                        LessonGrammarExample("Du trinkst Kaffee.", "Ty piješ kávu.", "Po 'du' dostává sloveso koncovku -st."),
                        LessonGrammarExample("Du hast Wasser, bitte.", "Máš vodu, prosím.", "Sloveso 'haben' má pro 'du' tvar 'hast'.")
                    ),
                    grammarExercises = listOf(
                        LessonGrammarExercise("Doplň správný tvar slovesa 'trinken':", "Ich ___ Wasser.", listOf("trinke", "trinkst"), 0, "V 1. osobě ('ich') má sloveso koncovku -e: ich trinke."),
                        LessonGrammarExercise("Doplň správný tvar pro osobu 'du':", "Du ___ Kaffee.", listOf("trinke", "trinkst"), 1, "Ve 2. osobě ('du') končí sloveso na -st: du trinkst."),
                        LessonGrammarExercise("Doplň sloveso 'haben' pro osobu 'du':", "Du ___ Wasser.", listOf("habe", "hast"), 1, "U nepravidelného slovesa 'haben' je ve 2. osobě tvar 'hast'.")
                    ),
                    practiceSentences = listOf(
                        LessonSentence("Ich trinke Wasser.", "Piju vodu.", "Sloveso 'trinken' má po 'ich' koncovku -e: ich trinke."),
                        LessonSentence("Ich möchte Kaffee, bitte.", "Chtěl bych kávu, prosím.", "Zdvořilé 'möchte' se pojí přímo s předmětem bez dalšího slovesa."),
                        LessonSentence("Du hast Wasser.", "Máš vodu.", "Nepravidelné sloveso 'haben' má ve 2. osobě tvar 'du hast'.")
                    )
                ),
                LessonUnit(
                    id = "de_u3",
                    languageCode = "DE",
                    lessonNumber = 3,
                    level = CefrLevel.A1,
                    titleCs = "Lekce 3 (A1): Cestování a členy",
                    subtitleCs = "Slovíčka na cesty, pak procvičení určitého (der/das) a neurčitého (ein) členu.",
                    grammarRuleTitleCs = "Určitý člen (der/das) vs. neurčitý (ein)",
                    grammarRuleExplanationCs = "O konkrétním vlaku říkáme 'der Zug' (nebo 'das Ticket'), o nějakém obecném nebo jednom lístku 'ein Ticket'.",
                    wordsOnly = false,
                    vocabIds = listOf("de_3_zug", "de_3_ticket", "de_3_bahnhof", "de_3_gate", "de_3_fahren"),
                    grammarExamples = listOf(
                        LessonGrammarExample("Ich habe ein Ticket.", "Mám (jednu) jízdenku.", "Neurčitý člen 'ein' pro střední rod."),
                        LessonGrammarExample("Ich möchte das Ticket, bitte.", "Chtěl bych tu jízdenku, prosím.", "Konkrétní jízdenka nese určitý člen 'das'."),
                        LessonGrammarExample("Du fährst.", "Ty jedeš.", "Sloveso 'fahren' dostává u 'du' přehlásku: fährst.")
                    ),
                    grammarExercises = listOf(
                        LessonGrammarExercise("Doplň neurčitý člen (nějaká jízdenka):", "Ich habe ___ Ticket.", listOf("ein", "der"), 0, "Neznámou nebo jednu jízdenku vyjádříme neurčitým členem 'ein'."),
                        LessonGrammarExercise("Doplň správný určitý člen:", "___ Zug ist gut.", listOf("Der", "Das"), 0, "Slovo 'Zug' (vlak) je mužského rodu -> 'Der Zug'."),
                        LessonGrammarExercise("Doplň tvar slovesa 'fahren' pro osobu 'du':", "Du ___.", listOf("fahre", "fährst"), 1, "Po 'du' se u 'fahren' mění 'a' na 'ä' a přidává se -st: du fährst.")
                    ),
                    practiceSentences = listOf(
                        LessonSentence("Ich habe ein Ticket.", "Mám jízdenku.", "Po 'haben' stojí 4. pád; pro střední rod (das Ticket) je neurčitý člen 'ein'."),
                        LessonSentence("Ich fahre.", "Jedu.", "Sloveso 'fahren' znamená jet dopravním prostředkem."),
                        LessonSentence("Der Zug ist gut.", "Ten vlak je dobrý.", "Podstatné jméno 'der Zug' píšeme vždy s velkým Z.")
                    )
                ),
                LessonUnit(
                    id = "de_u3b",
                    languageCode = "DE",
                    lessonNumber = 4,
                    level = CefrLevel.A1,
                    titleCs = "Lekce 4 (A1): Sloveso být a zápor",
                    subtitleCs = "Dokončení přítomného času se slovesem 'sein' a záporem 'nicht'.",
                    grammarRuleTitleCs = "Sloveso 'sein' (být) a zápor 'nicht'",
                    grammarRuleExplanationCs = "Sloveso 'sein' je zcela nepravidelné (ich bin, du bist, er ist, wir sind). Zápor 'nicht' stojí až za slovesem a časovým údajem (Ich trinke heute nicht).",
                    wordsOnly = false,
                    vocabIds = listOf("de_4a_sein", "de_4a_tee", "de_4a_heute", "de_4a_nicht", "de_4a_freund"),
                    grammarExamples = listOf(
                        LessonGrammarExample("Ich bin gut.", "Jsem v pořádku.", "1. osoba od 'sein' je vždy 'bin'."),
                        LessonGrammarExample("Du bist der Freund.", "Jsi ten kamarád.", "2. osoba od 'sein' je 'bist'."),
                        LessonGrammarExample("Ich trinke heute nicht.", "Dnes nepiju.", "Slůvko 'nicht' stojí v oznamovací větě až za slovesem.")
                    ),
                    grammarExercises = listOf(
                        LessonGrammarExercise("Doplň správný tvar od 'sein':", "Du ___ gut.", listOf("bin", "bist", "ist"), 1, "Pro osobu 'du' používáme tvar 'bist'."),
                        LessonGrammarExercise("Kde stojí určité sloveso po slově 'Heute'?", "Heute ___ ich Tee.", listOf("trinke", "trinkst"), 0, "Sloveso v oznamovací větě zůstává vždy na 2. místě (Heute trinke ich...)."),
                        LessonGrammarExercise("Vyber správný zápor věty 'Dnes nepiju':", "Překlad:", listOf("Ich trinke heute nicht.", "Ich nicht trinke heute."), 0, "Zápor 'nicht' nestojí před slovesem, ale až za ním.")
                    ),
                    practiceSentences = listOf(
                        LessonSentence("Du bist gut.", "Jsi dobrý.", "Ve 2. osobě používáme tvar 'bist'."),
                        LessonSentence("Heute trinke ich Tee.", "Dnes piju čaj.", "Když větu začneš slovem 'Heute', sloveso 'trinke' zůstává na 2. místě před 'ich'!")
                    )
                )
            )

            "ES" -> listOf(
                LessonUnit(
                    id = "es_u1",
                    languageCode = "ES",
                    lessonNumber = 1,
                    level = CefrLevel.A1,
                    titleCs = "Lekce 1 (A1): Úplné základy",
                    subtitleCs = "Nejprve 5 základních slov a spojovačka, pak oddělené pravidlo pro členy.",
                    grammarRuleTitleCs = "Proč říkáme 'el agua' místo 'la agua'?",
                    grammarRuleExplanationCs = "Slovo 'agua' je sice ženského rodu, ale začíná na přízvučné a-. Aby se dvě 'a' neslévala ('la agua'), používá se v jednotném čísle člen 'el' -> el agua.",
                    wordsOnly = true,
                    vocabIds = listOf("es_1_yo", "es_1_hola", "es_1_bueno", "es_1_agua", "es_1_cafe"),
                    grammarExamples = listOf(
                        LessonGrammarExample("el agua", "voda", "Člen 'el' zabrání nepříjemnému spojení 'la agua'."),
                        LessonGrammarExample("el café", "káva", "Podstatné jméno mužského rodu se členem 'el'.")
                    ),
                    grammarExercises = listOf(
                        LessonGrammarExercise("Který člen stojí před 'agua' v jednotném čísle?", "___ agua", listOf("el", "la"), 0, "Kvůli přízvučnému 'a-' na začátku dáváme v jednotném čísle člen 'el' (el agua)."),
                        LessonGrammarExercise("Doplň člen pro slovo 'café':", "___ café", listOf("el", "la"), 0, "Slovo 'café' je mužského rodu, nese tedy člen 'el'.")
                    )
                ),
                LessonUnit(
                    id = "es_u2",
                    languageCode = "ES",
                    lessonNumber = 2,
                    level = CefrLevel.A1,
                    titleCs = "Lekce 2 (A1): První slovesa — přítomný čas",
                    subtitleCs = "Slovesa podle osob a následně samostatné procvičení koncovek.",
                    grammarRuleTitleCs = "Koncovky sloves podle osoby (přítomný čas)",
                    grammarRuleExplanationCs = "V 1. osobě (yo) končí slovesa v přítomném čase na -o (yo bebo, yo quiero), ve 2. osobě (tú) na -es (tú bebes, tú quieres, tú tienes).",
                    wordsOnly = false,
                    vocabIds = listOf("es_2_tu", "es_2_querer", "es_2_beber", "es_2_tener", "es_2_porfavor"),
                    grammarExamples = listOf(
                        LessonGrammarExample("Yo bebo agua.", "Já piju vodu.", "Koncovka -o označuje 1. osobu (yo)."),
                        LessonGrammarExample("Tú bebes café.", "Ty piješ kávu.", "Koncovka -es označuje 2. osobu (tú)."),
                        LessonGrammarExample("Yo quiero café, por favor.", "Chci kávu, prosím.", "1. osoba od 'querer' je 'quiero'.")
                    ),
                    grammarExercises = listOf(
                        LessonGrammarExercise("Doplň tvar pro osobu 'yo':", "Yo ___ agua.", listOf("bebo", "bebes"), 0, "V 1. osobě končí sloveso koncovkou -o: yo bebo."),
                        LessonGrammarExercise("Doplň tvar pro osobu 'tú':", "Tú ___ agua.", listOf("tengo", "tienes"), 1, "Ve 2. osobě od 'tener' používáme tvar 'tienes'."),
                        LessonGrammarExercise("Vyber 1. osobu slovesa 'querer':", "Yo ___ café, por favor.", listOf("quiero", "quieres"), 0, "Po 'yo' končí sloveso na -o: quiero.")
                    ),
                    practiceSentences = listOf(
                        LessonSentence("Yo bebo agua.", "Já piju vodu.", "Koncovka -o u 'bebo' jasně určuje 1. osobu jednotného čísla."),
                        LessonSentence("Yo quiero café, por favor.", "Chci kávu, prosím.", "Sloveso 'querer' mění v přítomném čase kmen na 'quier-'."),
                        LessonSentence("Tú tienes agua.", "Ty máš vodu.", "Zájmeno 'tú' s čárkou znamená 'ty' (bez čárky je 'tvůj').")
                    )
                ),
                LessonUnit(
                    id = "es_u3",
                    languageCode = "ES",
                    lessonNumber = 3,
                    level = CefrLevel.A1,
                    titleCs = "Lekce 3 (A1): Na cestách — rody a členy",
                    subtitleCs = "Cestovní slovíčka, spojovačka s dřívějšími slovy a cvičení na členy el / la.",
                    grammarRuleTitleCs = "Mužský rod (el) a ženský rod (la)",
                    grammarRuleExplanationCs = "Slova končící na -o nebo souhlásku jsou obvykle mužská se členem 'el' (el aeropuerto, el tren, el billete, el amigo), slova na -a jsou ženská se členem 'la' (la puerta).",
                    wordsOnly = false,
                    vocabIds = listOf("es_3_tren", "es_3_billete", "es_3_aeropuerto", "es_3_puerta", "es_3_amigo"),
                    grammarExamples = listOf(
                        LessonGrammarExample("Yo tengo el billete.", "Mám tu jízdenku.", "'el billete' má mužský člen 'el'."),
                        LessonGrammarExample("Tú tienes la puerta.", "Máš bránu.", "Slovo 'puerta' končí na -a -> člen 'la'."),
                        LessonGrammarExample("El aeropuerto es bueno.", "Letiště je dobré.", "Přídavné jméno 'bueno' se shoduje s mužským rodem.")
                    ),
                    grammarExercises = listOf(
                        LessonGrammarExercise("Doplň správný člen pro 'billete':", "Yo tengo ___ billete.", listOf("el", "la"), 0, "'Billete' má mužský rod -> 'el billete'."),
                        LessonGrammarExercise("Doplň správný člen pro 'puerta':", "Tú tienes ___ puerta.", listOf("el", "la"), 1, "'Puerta' končí na -a a má ženský rod -> 'la puerta'."),
                        LessonGrammarExercise("Doplň člen před 'tren':", "___ tren es bueno.", listOf("El", "La"), 0, "Slovo 'tren' (vlak) je mužského rodu -> 'El tren'.")
                    ),
                    practiceSentences = listOf(
                        LessonSentence("Yo tengo el billete.", "Mám tu jízdenku.", "Používáme pouze sloveso 'tener' z 2. lekce a 'el billete' z 3. lekce."),
                        LessonSentence("Hola, amigo.", "Ahoj, kamaráde.", "Jednoduché oslovení bez členu."),
                        LessonSentence("Tú tienes la puerta.", "Máš bránu.", "Ženský rod 'la puerta' nese ženský člen 'la'.")
                    )
                ),
                LessonUnit(
                    id = "es_u3b",
                    languageCode = "ES",
                    lessonNumber = 4,
                    level = CefrLevel.A1,
                    titleCs = "Lekce 4 (A1): Být, jít a zápor",
                    subtitleCs = "Slovesa 'ser', 'ir' a tvoření záporu se slůvkem 'no'.",
                    grammarRuleTitleCs = "Slovesa 'ser', 'ir' a snadný zápor 'no'",
                    grammarRuleExplanationCs = "Ve španělštině tvoříme zápor jednoduše vložením 'no' přímo PŘED sloveso: No bebo café. Zároveň můžeme zájmeno 'yo' vynechat, protože koncovka -o už osobu prozradí.",
                    wordsOnly = false,
                    vocabIds = listOf("es_4a_ser", "es_4a_ir", "es_4a_te", "es_4a_hoy", "es_4a_no"),
                    grammarExamples = listOf(
                        LessonGrammarExample("Hoy voy.", "Dnes jedu.", "1. osoba od 'ir' je 'voy'."),
                        LessonGrammarExample("No bebo café hoy.", "Dnes nepiju kávu.", "Zápor 'no' stojí vždy přímo PŘED slovesem."),
                        LessonGrammarExample("El té es bueno.", "Čaj je dobrý.", "3. osoba od 'ser' je 'es'.")
                    ),
                    grammarExercises = listOf(
                        LessonGrammarExercise("Kam patří zápor 'no'?", "Dnes nepiju vodu:", listOf("Hoy no bebo agua.", "Hoy bebo no agua."), 0, "Španělské 'no' stojí vždy přímo PŘED časovaným slovesem."),
                        LessonGrammarExercise("Doplň 1. osobu slovesa 'ir':", "Yo ___ hoy.", listOf("voy", "vas"), 0, "Pro osobu 'yo' má nepravidelné sloveso 'ir' tvar 'voy'.")
                    ),
                    practiceSentences = listOf(
                        LessonSentence("Hoy bebo agua.", "Dnes piju vodu.", "Přítomný čas bez zájmena 'yo', protože koncovka -o už osobu určuje."),
                        LessonSentence("No quiero té hoy.", "Dnes nechci čaj.", "'No' stojí vždy přímo před určitým slovesem.")
                    )
                )
            )

            "FR" -> listOf(
                LessonUnit(
                    id = "fr_u1",
                    languageCode = "FR",
                    lessonNumber = 1,
                    level = CefrLevel.A1,
                    titleCs = "Lekce 1 (A1): Úplné základy",
                    subtitleCs = "Nejprve 5 základních slov, poté oddělené vysvětlení zkracování členu.",
                    grammarRuleTitleCs = "Zkracování členu l' před samohláskou",
                    grammarRuleExplanationCs = "Ve francouzštině se člen 'le' nebo 'la' před samohláskou a němým h zkracuje s apostrofem na l' (např. l'eau místo la eau), aby řeč plynula.",
                    wordsOnly = true,
                    vocabIds = listOf("fr_1_je", "fr_1_bonjour", "fr_1_bon", "fr_1_eau", "fr_1_cafe"),
                    grammarExamples = listOf(
                        LessonGrammarExample("l'eau", "voda", "Člen 'la' se před samohláskou e zkrátí na l'."),
                        LessonGrammarExample("le café", "káva", "Před souhláskou c zůstává celý mužský člen 'le'.")
                    ),
                    grammarExercises = listOf(
                        LessonGrammarExercise("Který člen patří před slovo 'eau'?", "___ eau", listOf("l'", "le"), 0, "Slovo 'eau' začíná samohláskovým zvukem -> člen se zkracuje na l'."),
                        LessonGrammarExercise("Doplň člen před slovo 'café':", "___ café", listOf("le", "l'"), 0, "Před souhláskou zůstává plný člen 'le'.")
                    )
                ),
                LessonUnit(
                    id = "fr_u2",
                    languageCode = "FR",
                    lessonNumber = 2,
                    level = CefrLevel.A1,
                    titleCs = "Lekce 2 (A1): První slovesa — přítomný čas",
                    subtitleCs = "Nová slovesa, spojovačka s dřívějšími slovy a cvičení na tvary podle osob.",
                    grammarRuleTitleCs = "Osobní zájmena a tvary sloves",
                    grammarRuleExplanationCs = "Na rozdíl od češtiny francouzština nevynechává podmět ('je', 'tu'): vždy říkáme 'je veux' (chci), 'tu as' (máš). Před 'ai' se 'je' spojuje na 'j'ai'.",
                    wordsOnly = false,
                    vocabIds = listOf("fr_2_tu", "fr_2_vouloir", "fr_2_boire", "fr_2_avoir", "fr_2_svp"),
                    grammarExamples = listOf(
                        LessonGrammarExample("Je bois l'eau.", "Piju vodu.", "Podmět 'je' je povinný."),
                        LessonGrammarExample("Je veux le café, s'il vous plaît.", "Chci kávu, prosím.", "1. osoba od 'vouloir' je 'veux'."),
                        LessonGrammarExample("Tu as le café.", "Máš kávu.", "Po 'tu' má 'avoir' tvar 'as'.")
                    ),
                    grammarExercises = listOf(
                        LessonGrammarExercise("Doplň tvar od 'boire' pro osobu 'je':", "Je ___ l'eau.", listOf("bois", "boit"), 0, "Pro 'je' a 'tu' používáme tvar 'bois' (koncové s se nečte)."),
                        LessonGrammarExercise("Doplň tvar od 'avoir' pro osobu 'tu':", "Tu ___ le café.", listOf("as", "avez"), 0, "Pro osobu 'tu' má sloveso 'avoir' tvar 'as'."),
                        LessonGrammarExercise("Doplň tvar slovesa 'vouloir':", "Je ___ le café.", listOf("veux", "voulons"), 0, "Po zájmenu 'je' stojí tvar 'veux'.")
                    ),
                    practiceSentences = listOf(
                        LessonSentence("Je bois l'eau.", "Piju vodu.", "Podmět 'je' je ve francouzštině povinný."),
                        LessonSentence("Je veux le café.", "Chci kávu.", "Sloveso 'vouloir' má v 1. osobě tvar 'veux' (koncové x se nečte)."),
                        LessonSentence("Tu as le café.", "Máš kávu.", "Nepravidelné sloveso 'avoir' má po 'tu' tvar 'as'.")
                    )
                ),
                LessonUnit(
                    id = "fr_u3",
                    languageCode = "FR",
                    lessonNumber = 3,
                    level = CefrLevel.A1,
                    titleCs = "Lekce 3 (A1): Nádraží a vlak — členy",
                    subtitleCs = "Slova z cestování, pak samostatný trénink členů le / la / l'.",
                    grammarRuleTitleCs = "Členy le / la / l' v praxi",
                    grammarRuleExplanationCs = "Mužský rod má člen 'le' (le train, le billet), ženský rod 'la' (la gare, la porte). Před samohláskou (l'ami) se opět oba krátí na l'.",
                    wordsOnly = false,
                    vocabIds = listOf("fr_3_train", "fr_3_billet", "fr_3_gare", "fr_3_porte", "fr_3_ami"),
                    grammarExamples = listOf(
                        LessonGrammarExample("J'ai le billet.", "Mám jízdenku.", "Mužský člen 'le' před 'billet'."),
                        LessonGrammarExample("Tu as la gare.", "Máš nádraží.", "Ženský člen 'la' před 'gare'."),
                        LessonGrammarExample("Bonjour, l'ami !", "Dobrý den, kamaráde!", "Zkrácení na l' před samohláskou 'a'.")
                    ),
                    grammarExercises = listOf(
                        LessonGrammarExercise("Doplň správný člen:", "Je veux ___ billet.", listOf("le", "la"), 0, "Slovo 'billet' je mužského rodu -> 'le billet'."),
                        LessonGrammarExercise("Doplň člen před 'ami':", "Bonjour, ___ ami !", listOf("l'", "le"), 0, "Před samohláskou u 'ami' zkracujeme člen na 'l''.")
                    ),
                    practiceSentences = listOf(
                        LessonSentence("J'ai le billet.", "Mám jízdenku.", "'Je + ai' se před samohláskou spojuje na 'J'ai'."),
                        LessonSentence("Je veux le billet.", "Chci tu jízdenku.", "Skládáš větu čistě ze známých prvků."),
                        LessonSentence("Bonjour, l'ami!", "Dobrý den, kamaráde!", "I před slovem 'ami' se člen zkracuje na l'.")
                    )
                ),
                LessonUnit(
                    id = "fr_u3b",
                    languageCode = "FR",
                    lessonNumber = 4,
                    level = CefrLevel.A1,
                    titleCs = "Lekce 4 (A1): Být, jít a zápor",
                    subtitleCs = "Slovesa 'être', 'aller' a tvoření dvojdílného záporu.",
                    grammarRuleTitleCs = "Dvojdílný zápor 'ne ... pas'",
                    grammarRuleExplanationCs = "Francouzský zápor obklopuje určité sloveso ze dvou stran: 'ne' před slovesem a 'pas' hned za ním (Je ne bois pas = Nepiju).",
                    wordsOnly = false,
                    vocabIds = listOf("fr_4a_etre", "fr_4a_aller", "fr_4a_the", "fr_4a_aujourdhui", "fr_4a_nepas"),
                    grammarExamples = listOf(
                        LessonGrammarExample("Je ne bois pas.", "Nepiju.", "Sloveso 'bois' je sevřené mezi 'ne' a 'pas'."),
                        LessonGrammarExample("Tu vas à la gare.", "Jdeš na nádraží.", "2. osoba od 'aller' je 'tu vas'.")
                    ),
                    grammarExercises = listOf(
                        LessonGrammarExercise("Doplň správné pořadí záporu:", "Nepiju kávu:", listOf("Je ne bois pas le café.", "Je pas ne bois le café."), 0, "Částice 'ne' stojí vždy před slovesem a 'pas' hned za ním."),
                        LessonGrammarExercise("Doplň tvar slovesa 'aller':", "Aujourd'hui je ___ à la gare.", listOf("vais", "vas"), 0, "V 1. osobě ('je') má 'aller' tvar 'vais'.")
                    ),
                    practiceSentences = listOf(
                        LessonSentence("Je ne bois pas.", "Nepiju.", "Zápor obklopuje určité sloveso: ne + bois + pas."),
                        LessonSentence("Aujourd'hui je veux le thé.", "Dnes chci čaj.", "Opakujeme sloveso vouloir a nové slovo le thé.")
                    )
                )
            )

            "IT" -> listOf(
                LessonUnit(
                    id = "it_u1",
                    languageCode = "IT",
                    lessonNumber = 1,
                    level = CefrLevel.A1,
                    titleCs = "Lekce 1 (A1): Úplné základy",
                    subtitleCs = "Nejprve 5 základních slov a spojovačka, pak oddělená gramatika členu.",
                    grammarRuleTitleCs = "Člen l' před samohláskou vs. il",
                    grammarRuleExplanationCs = "Stejně jako u slova l'acqua se člen la před samohláskou zkracuje na l', aby přechod zněl měkce. Před většinou mužských slov začínajících souhláskou stojí 'il'.",
                    wordsOnly = true,
                    vocabIds = listOf("it_1_io", "it_1_ciao", "it_1_buono", "it_1_acqua", "it_1_caffe"),
                    grammarExamples = listOf(
                        LessonGrammarExample("l'acqua", "voda", "Před samohláskou a zkracujeme člen na l'."),
                        LessonGrammarExample("il caffè", "káva", "Před souhláskou c stojí mužský člen 'il'.")
                    ),
                    grammarExercises = listOf(
                        LessonGrammarExercise("Vyber člen před slovo 'acqua':", "___ acqua", listOf("l'", "il"), 0, "Před samohláskou se člen zkracuje s apostrofem na 'l''."),
                        LessonGrammarExercise("Vyber člen před slovo 'caffè':", "___ caffè", listOf("il", "l'"), 0, "Před souhláskou c používáme mužský člen 'il'.")
                    )
                ),
                LessonUnit(
                    id = "it_u2",
                    languageCode = "IT",
                    lessonNumber = 2,
                    level = CefrLevel.A1,
                    titleCs = "Lekce 2 (A1): První slovesa — přítomný čas",
                    subtitleCs = "Slovesa podle osob a následné cvičení koncovek.",
                    grammarRuleTitleCs = "Časování v přítomném čase",
                    grammarRuleExplanationCs = "1. osoba (io) končí na -o (io bevo, io voglio), 2. osoba (tu) na -i (tu bevi, tu vuoi), 3. osoba na -e/-a. U 'avere' máme tvary io ho, tu hai.",
                    wordsOnly = false,
                    vocabIds = listOf("it_2_tu", "it_2_volere", "it_2_bere", "it_2_avere", "it_2_perfavore"),
                    grammarExamples = listOf(
                        LessonGrammarExample("Io bevo l'acqua.", "Piju vodu.", "Koncovka -o patří k 1. osobě (io)."),
                        LessonGrammarExample("Tu bevi il caffè.", "Ty piješ kávu.", "Koncovka -i patří k 2. osobě (tu)."),
                        LessonGrammarExample("Tu hai il caffè.", "Ty máš kávu.", "2. osoba od 'avere' je 'hai' (h se nečte).")
                    ),
                    grammarExercises = listOf(
                        LessonGrammarExercise("Doplň tvar od 'bere' pro 'io':", "Io ___ l'acqua.", listOf("bevo", "bevi"), 0, "1. osoba končí na -o: bevo."),
                        LessonGrammarExercise("Doplň tvar od 'avere' pro 'tu':", "Tu ___ il caffè.", listOf("ho", "hai"), 1, "Pro 2. osobu ('tu') má 'avere' tvar 'hai'."),
                        LessonGrammarExercise("Doplň tvar slovesa 'volere':", "Io ___ il caffè, per favore.", listOf("voglio", "vuoi"), 0, "1. osoba od 'volere' je 'voglio'.")
                    ),
                    practiceSentences = listOf(
                        LessonSentence("Io bevo l'acqua.", "Piju vodu.", "Po 'io' končí sloveso koncovkou -o: bevo."),
                        LessonSentence("Voglio il caffè, per favore.", "Chci kávu, prosím.", "V italštině lze zájmeno 'io' vynechat, protože koncovka -o ho už vyjadřuje."),
                        LessonSentence("Tu hai il caffè.", "Ty máš kávu.", "Sloveso 'avere' má v 2. osobě tvar 'hai' (němé h se nevyslovuje).")
                    )
                ),
                LessonUnit(
                    id = "it_u3",
                    languageCode = "IT",
                    lessonNumber = 3,
                    level = CefrLevel.A1,
                    titleCs = "Lekce 3 (A1): Vlak a nástupiště",
                    subtitleCs = "Cestovní slovíčka, spojovačka s dřívějšími slovy a cvičení na členy.",
                    grammarRuleTitleCs = "Mužský člen 'il' vs. zkrácené 'l''",
                    grammarRuleExplanationCs = "Většina mužských slov začínajících souhláskou používá 'il' (il treno, il biglietto, il binario), před samohláskou se člen krátí na 'l'' (l'amico).",
                    wordsOnly = false,
                    vocabIds = listOf("it_3_treno", "it_3_biglietto", "it_3_binario", "it_3_gate", "it_3_amico"),
                    grammarExamples = listOf(
                        LessonGrammarExample("Io ho il biglietto.", "Mám jízdenku.", "Před souhláskou b stojí člen 'il'."),
                        LessonGrammarExample("Ciao, l'amico!", "Ahoj, kamaráde!", "Před samohláskou a u 'amico' stojí l'.")
                    ),
                    grammarExercises = listOf(
                        LessonGrammarExercise("Vyber správný člen před 'biglietto':", "Io ho ___ biglietto.", listOf("il", "l'"), 0, "'Biglietto' začíná souhláskou b -> používáme 'il'."),
                        LessonGrammarExercise("Vyber správný člen před 'amico':", "Ciao, ___ amico!", listOf("l'", "il"), 0, "'Amico' začíná samohláskou a -> člen se zkracuje na 'l''.")
                    ),
                    practiceSentences = listOf(
                        LessonSentence("Io ho il biglietto.", "Mám jízdenku.", "Před 'il biglietto' se 'ho' vyslovuje prostě jako 'o'."),
                        LessonSentence("Voglio il biglietto, per favore.", "Chci jízdenku, prosím.", "Slušná prosba na nádraží či letišti."),
                        LessonSentence("Ciao, amico!", "Ahoj, kamaráde!", "Přátelský pozdrav.")
                    )
                ),
                LessonUnit(
                    id = "it_u3b",
                    languageCode = "IT",
                    lessonNumber = 4,
                    level = CefrLevel.A1,
                    titleCs = "Lekce 4 (A1): Sloveso být, jít a zápor",
                    subtitleCs = "Slovesa 'essere', 'andare' a jednoduchý zápor 'non'.",
                    grammarRuleTitleCs = "Slovesa 'essere', 'andare' a zápor 'non'",
                    grammarRuleExplanationCs = "Zápor v italštině stojí vždy přímo PŘED slovesem: Non bevo il caffè (Nepiju kávu). Sloveso 'essere' má pro 'io' tvar 'sono', 'andare' má 'vado / vai'.",
                    wordsOnly = false,
                    vocabIds = listOf("it_4a_essere", "it_4a_andare", "it_4a_te", "it_4a_oggi", "it_4a_non"),
                    grammarExamples = listOf(
                        LessonGrammarExample("Io vado oggi.", "Dnes jedu.", "1. osoba od 'andare' je 'vado'."),
                        LessonGrammarExample("Non bevo il tè.", "Nepiju čaj.", "Zápor 'non' stojí přímo před slovesem.")
                    ),
                    grammarExercises = listOf(
                        LessonGrammarExercise("Jak vyjádříš zápor 'Nepiju čaj'?", "Vyber správnou větu:", listOf("Non bevo il tè.", "Bevo non il tè."), 0, "Zápor 'non' stojí v italštině vždy před určitým slovesem."),
                        LessonGrammarExercise("Doplň 2. osobu od 'andare':", "Tu ___ oggi.", listOf("vado", "vai"), 1, "Pro osobu 'tu' má sloveso 'andare' tvar 'vai'.")
                    ),
                    practiceSentences = listOf(
                        LessonSentence("Oggi bevo l'acqua.", "Dnes piju vodu.", "Přítomný čas pro dnešní den."),
                        LessonSentence("Non voglio il tè oggi.", "Dnes nechci čaj.", "'Non' stojí přímo před časovaným slovesem.")
                    )
                )
            )

            else -> listOf(
                LessonUnit(
                    id = "en_u1",
                    languageCode = "EN",
                    lessonNumber = 1,
                    level = CefrLevel.A1,
                    titleCs = "Lekce 1 (A1): Úplné základy",
                    subtitleCs = "Prvně se naučíš 5 základních slov a spojovačku. Pak si v oddělené části ukážeme první pravidlo.",
                    grammarRuleTitleCs = "Velké 'I' (já) a kdy se dává člen 'a'",
                    grammarRuleExplanationCs = "V angličtině se zájmeno 'I' (já) píše vždy velkým písmenem, i uprostřed věty. Látková podstatná jména jako 'water' nebo 'coffee' jsou nepočitatelná a v obecném významu stojí bez členu ('water'), pouze jeden šálek v kavárně může mít člen 'a coffee'.",
                    altExplanationAnalogyCs = "Malé jednopísmenné 'i' by v textu snadno zaniklo, proto angličtina určila, že 'já' je vždy velké 'I'. A 'water' či 'coffee' bere v základu jako látku bez počítání.",
                    altExplanationContextCs = "I (já) • hello (ahoj) • good water (dobrá voda) × a coffee (jeden šálek kávy).",
                    wordsOnly = true,
                    vocabIds = listOf("en_1_i", "en_1_hello", "en_1_good", "en_1_water", "en_1_coffee"),
                    grammarExamples = listOf(
                        LessonGrammarExample("Hello, I...", "Ahoj, já...", "Zájmeno 'I' píšeme vždy s velkým písmenem."),
                        LessonGrammarExample("good water", "dobrá voda", "Přídavné jméno 'good' stojí před 'water', bez členu."),
                        LessonGrammarExample("a coffee", "jedna káva (šálek)", "Počitatelný šálek v kavárně dostává neurčitý člen 'a'.")
                    ),
                    grammarExercises = listOf(
                        LessonGrammarExercise("Vyber správný zápis zájmena 'já':", "Hello, ___...", listOf("I", "i"), 0, "Anglické zájmeno 'I' (já) se píše vždy s velkým písmenem."),
                        LessonGrammarExercise("Jak řekneš 'dobrá voda' (obecně)?", "Vyber správné spojení:", listOf("good water", "water good"), 0, "Přídavné jméno (good) stojí v angličtině před podstatným jménem (water).")
                    )
                ),
                LessonUnit(
                    id = "en_u2",
                    languageCode = "EN",
                    lessonNumber = 2,
                    level = CefrLevel.A1,
                    titleCs = "Lekce 2 (A1): První slovesa — přítomný čas",
                    subtitleCs = "Nejprve slovíčka a spojovačka včetně slov z 1. lekce, poté gramatika přítomného času a cvičení.",
                    grammarRuleTitleCs = "Přítomný čas prostý pro 'I' a 'you'",
                    grammarRuleExplanationCs = "Anglická věta má pevný slovosled: Podmět (I / you) + Sloveso (want / drink / have) + Předmět. U osob 'I' a 'you' zůstává sloveso v základním tvaru bez jakékoli koncovky.",
                    altExplanationAnalogyCs = "V češtině měníme koncovku podle osoby (chc-i × chc-eš). Angličtina má pro 'I' i 'you' úplně stejný základní tvar slovesa (I want / you want).",
                    altExplanationContextCs = "I drink water. (Piju vodu.) • You have good coffee. (Máš dobrou kávu.)",
                    wordsOnly = false,
                    vocabIds = listOf("en_2_you", "en_2_want", "en_2_drink", "en_2_have", "en_2_please"),
                    grammarExamples = listOf(
                        LessonGrammarExample("I want water.", "Chci vodu.", "Slovosled: Podmět (I) + Sloveso (want) + Předmět (water)."),
                        LessonGrammarExample("You drink coffee.", "Ty piješ kávu.", "Po 'you' zůstává sloveso 'drink' v základním tvaru."),
                        LessonGrammarExample("You have good coffee, please.", "Máš dobrou kávu, prosím.", "Po 'you' používáme základní tvar 'have'.")
                    ),
                    grammarExercises = listOf(
                        LessonGrammarExercise("Doplň správný tvar slovesa pro 'I':", "I ___ water.", listOf("drink", "drinks"), 0, "Po 'I' nemá sloveso v přítomném čase žádnou koncovku -> 'drink'."),
                        LessonGrammarExercise("Doplň správné sloveso 'mít' pro 'you':", "You ___ coffee.", listOf("have", "has"), 0, "Pro osoby 'I' a 'you' používáme tvar 'have'."),
                        LessonGrammarExercise("Vyber správný slovosled:", "Přelož 'dobrá káva':", listOf("good coffee", "coffee good"), 0, "Přídavné jméno 'good' stojí vždy PŘED podstatným jménem 'coffee'.")
                    ),
                    practiceSentences = listOf(
                        LessonSentence("I want water.", "Chci vodu.", "Základní slovosled: Podmět (I) + Sloveso (want) + Předmět (water)."),
                        LessonSentence("I drink coffee.", "Piju kávu.", "Po 'I' a 'you' má sloveso svůj základní tvar bez koncovky -s."),
                        LessonSentence("You have good coffee.", "Máš dobrou kávu.", "Přídavné jméno 'good' stojí vždy PŘED podstatným jménem 'coffee'."),
                        LessonSentence("Water, please.", "Vodu, prosím.", "Krátká zdvořilá žádost ze slov 1. a 2. lekce.")
                    )
                ),
                LessonUnit(
                    id = "en_u3",
                    languageCode = "EN",
                    lessonNumber = 3,
                    level = CefrLevel.A1,
                    titleCs = "Lekce 3 (A1): Cestování a členy a / an",
                    subtitleCs = "Po slovíčkách a spojovačce si v samostatné části procvičíš doplňování členů a / an.",
                    grammarRuleTitleCs = "Neurčitý člen 'a' vs. 'an'",
                    grammarRuleExplanationCs = "Člen 'an' dáváme před slovo, které VÝSLOVNOSTÍ začíná na samohlásku (an electric train, an airport). Před souhláskou ve výslovnosti dáváme 'a' (a train, a ticket, a departure gate).",
                    altExplanationAnalogyCs = "Zkuste rychle říct 'a airport' — jazyk se zasekne mezi dvěma 'a'. Angličané si mezi ně pro plynulost vložili 'n': 'an airport', 'an electric train' (stejně jako naše 'ku oknu').",
                    altExplanationContextCs = "a train (t = souhláska) • a ticket • an airport (a = samohláska) • an electric train (e = samohláska).",
                    wordsOnly = false,
                    vocabIds = listOf("en_3_train", "en_3_ticket", "en_3_airport", "en_3_gate", "en_3_electric"),
                    grammarExamples = listOf(
                        LessonGrammarExample("I want a ticket, please.", "Chci jízdenku, prosím.", "Před souhláskou (t) stojí člen 'a'."),
                        LessonGrammarExample("I have an airport ticket.", "Mám lístek na letiště.", "Před samohláskou (a) píšeme 'an'."),
                        LessonGrammarExample("You have an electric train.", "Máš elektrický vlak.", "Před samohláskou (e) patří člen 'an'.")
                    ),
                    grammarExercises = listOf(
                        LessonGrammarExercise("Doplň správný člen před 'ticket':", "I want ___ ticket, please.", listOf("a", "an"), 0, "Slovo 'ticket' začíná souhláskou /t/, proto sem patří 'a'."),
                        LessonGrammarExercise("Doplň správný člen před 'electric':", "I have ___ electric train.", listOf("a", "an"), 1, "Slovo 'electric' začíná samohláskou /ɪ/, proto musíme použít 'an'."),
                        LessonGrammarExercise("Doplň správný člen před 'airport':", "You have ___ airport ticket.", listOf("a", "an"), 1, "Slovo 'airport' začíná samohláskou -> používáme člen 'an'.")
                    ),
                    practiceSentences = listOf(
                        LessonSentence("I want a ticket, please.", "Chci jízdenku, prosím.", "Před 'ticket' (souhláska t) používáme člen 'a'."),
                        LessonSentence("I have an electric train.", "Mám elektrický vlak.", "Před 'electric' (samohláska e) MUSÍ být člen 'an', aby se slova dobře vyslovila."),
                        LessonSentence("You have a departure gate.", "Máš odletovou bránu.", "'Departure' začíná na souhlásku d -> člen 'a'.")
                    )
                ),
                LessonUnit(
                    id = "en_u3b",
                    languageCode = "EN",
                    lessonNumber = 4,
                    level = CefrLevel.A1,
                    titleCs = "Lekce 4 (A1): Sloveso být a 3. osoba",
                    subtitleCs = "Po nových slovíčkách oddělené cvičení na tvary 'to be' a koncovku -s u 'he / she'.",
                    grammarRuleTitleCs = "Tvary 'to be' (am / is / are) a -s ve 3. osobě",
                    grammarRuleExplanationCs = "Sloveso 'to be' má tři tvary: I am, you/they are, he/she is. Ostatní slovesa jen ve 3. osobě jednotného čísla (he / she) přibírají koncovku -s (she likes, he drinks) nebo nepravidelné 'has'.",
                    altExplanationAnalogyCs = "'To be' má tři tvary (am, is, are). Všechna ostatní slovesa jsou jednoduchá: jen u 'he / she' dostanou na konec malé -s.",
                    altExplanationContextCs = "He is a good friend. • She likes coffee. • He has a ticket.",
                    wordsOnly = false,
                    vocabIds = listOf("en_4a_he_she", "en_4a_be", "en_4a_go", "en_4a_like", "en_4_friend"),
                    grammarExamples = listOf(
                        LessonGrammarExample("I am a friend. / He is a good friend.", "Jsem kamarád. / On je dobrý kamarád.", "'to be' se mění na am / is / are."),
                        LessonGrammarExample("She likes coffee.", "Ona má ráda kávu.", "Po 'she' přidáváme koncovku -s."),
                        LessonGrammarExample("He has a train ticket.", "On má jízdenku na vlak.", "Pro 'he / she' má 'have' tvar 'has'.")
                    ),
                    grammarExercises = listOf(
                        LessonGrammarExercise("Doplň správný tvar slovesa 'to be':", "He ___ a good friend.", listOf("am", "is", "are"), 1, "Pro osobu 'he' (nebo 'she') používáme tvar 'is'."),
                        LessonGrammarExercise("Doplň tvar slovesa ve 3. osobě:", "She ___ coffee.", listOf("like", "likes"), 1, "Po 'she' nebo 'he' musíme přidat koncovku -s: she likes."),
                        LessonGrammarExercise("Doplň správný tvar od 'to have':", "He ___ a ticket.", listOf("have", "has"), 1, "Ve 3. osobě jednotného čísla používáme 'has'.")
                    ),
                    practiceSentences = listOf(
                        LessonSentence("He is a good friend.", "On je dobrý kamarád.", "Pro osobu 'he' má sloveso být tvar 'is'."),
                        LessonSentence("She likes good coffee.", "Ona má ráda dobrou kávu.", "Ve 3. osobě jednotného čísla přidáváme k 'like' koncovku -s: likes."),
                        LessonSentence("They have a ticket.", "Oni mají jízdenku.", "Po 'they' je sloveso 'have' v základním tvaru.")
                    )
                ),
                LessonUnit(
                    id = "en_u3c",
                    languageCode = "EN",
                    lessonNumber = 5,
                    level = CefrLevel.A1,
                    titleCs = "Lekce 5 (A1): Otázky a zápor (přítomný čas)",
                    subtitleCs = "Nejprve slovíčka (čaj, domů, dnes, do/don't) a pak samostatný trénink otázek a záporu.",
                    grammarRuleTitleCs = "Pomocné 'do / does' a zápor 'don't / doesn't'",
                    grammarRuleExplanationCs = "Otázku tvoříme pomocným 'Do' (nebo 'Does' pro he/she) na začátku věty: Do you want tea? Zápor tvoříme přes 'don't / doesn't': I don't drink coffee. Pozor: za 'does/doesn't' už sloveso nemá koncovku -s!",
                    altExplanationAnalogyCs = "Představ si 'Do / Does' jako otvírák věty, který přebere osobu na sebe. Protože už 'Does' na konci má své -s, samotné sloveso za ním zůstane čisté (doesn't go, nikoli goes).",
                    altExplanationContextCs = "Do you want tea? • Does he like coffee? • I don't drink coffee today. • She doesn't go home.",
                    wordsOnly = false,
                    vocabIds = listOf("en_5a_tea", "en_5a_home", "en_5a_today", "en_5a_dont", "en_5a_do"),
                    grammarExamples = listOf(
                        LessonGrammarExample("Do you want tea?", "Chceš čaj?", "Otázku s 'you' otevírá 'Do'."),
                        LessonGrammarExample("I don't drink coffee today.", "Dnes nepiju kávu.", "Zápor pro 'I / you / they' je 'don't'."),
                        LessonGrammarExample("She doesn't go home today.", "Ona dnes nejde domů.", "Po 'doesn't' je sloveso 'go' bez koncovky -s.")
                    ),
                    grammarExercises = listOf(
                        LessonGrammarExercise("Doplň začátek otázky:", "___ you want tea?", listOf("Do", "Does"), 0, "Pro osobu 'you' tvoříme otázku pomocným 'Do'."),
                        LessonGrammarExercise("Doplň zápor pro 'she':", "She ___ drink coffee today.", listOf("don't", "doesn't"), 1, "Pro osoby 'he / she' používáme zápor 'doesn't'."),
                        LessonGrammarExercise("Vyber správný tvar slovesa za 'doesn't':", "He doesn't ___ home today.", listOf("go", "goes"), 0, "Koncovku -s už nese 'doesn't', proto zůstává základní tvar 'go'.")
                    ),
                    practiceSentences = listOf(
                        LessonSentence("Do you want tea?", "Chceš čaj?", "Otázka s pomocným 'Do' před podmětem 'you'."),
                        LessonSentence("I don't drink coffee today.", "Dnes nepiju kávu.", "Zápor v přítomném čase tvoříme pomocí 'don't' před slovesem."),
                        LessonSentence("She doesn't go home today.", "Ona dnes nejde domů.", "Po 'doesn't' zůstává sloveso 'go' v základním tvaru.")
                    )
                )
            )
        }
        return a1Units + CurriculumUnitsMore.advancedUnitsForLanguage(languageCode)
    }
}
