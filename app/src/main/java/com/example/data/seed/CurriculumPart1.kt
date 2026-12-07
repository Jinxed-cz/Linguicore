package com.example.data.seed

import com.example.data.model.CefrLevel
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
                    titleCs = "Lekce 1 (A1): Úplné základy (jen slovíčka)",
                    subtitleCs = "Nejprve se nauč 5 základních slov a poslouchej jejich výslovnost. Věty přijdou až v další lekci.",
                    grammarRuleTitleCs = "Proč v němčině píšeme velká písmena?",
                    grammarRuleExplanationCs = "Všechna podstatná jména (např. das Wasser, der Kaffee) se píší vždy s velkým počátečním písmenem. Člen určuje rod: der (mužský), die (ženský), das (střední).",
                    altExplanationAnalogyCs = "V češtině píšeme velkým jen jména lidí a měst. V němčině dostane 'královské velké písmeno' úplně každá věc i nápoj (Wasser, Kaffee), abys je na první pohled poznal od sloves.",
                    altExplanationContextCs = "ich (malé i — zájmeno) × der Kaffee (velké K — věc) • hallo (malé h) × das Wasser (velké W — věc).",
                    wordsOnly = true,
                    vocabIds = listOf("de_1_ich", "de_1_hallo", "de_1_gut", "de_1_wasser", "de_1_kaffee")
                ),
                LessonUnit(
                    id = "de_u2",
                    languageCode = "DE",
                    lessonNumber = 2,
                    level = CefrLevel.A1,
                    titleCs = "Lekce 2 (A1): První slovesa — pouze přítomný čas",
                    subtitleCs = "U sloves vidíš rovnou tvary pro všechny osoby v přítomném čase. Ostatní časy přijdou až později!",
                    grammarRuleTitleCs = "Časování sloves v přítomném čase",
                    grammarRuleExplanationCs = "Po 'ich' končí sloveso obvykle na -e (ich trinke), po 'du' na -st (du trinkst), po 'er/sie' na -t (er trinkt). Ve větě oznamovací stojí sloveso vždy na 2. místě.",
                    wordsOnly = false,
                    vocabIds = listOf("de_2_du", "de_2_trinken", "de_2_moechte", "de_2_haben", "de_2_bitte"),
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
                    titleCs = "Lekce 3 (A1): Cestování a členy — stále přítomný čas",
                    subtitleCs = "Slovní zásoba na cesty, přítomný čas a osvěžení slov z 1. a 2. lekce.",
                    grammarRuleTitleCs = "Určitý člen (der/das) vs. neurčitý (ein)",
                    grammarRuleExplanationCs = "O konkrétním vlaku říkáme 'der Zug' (nebo 'das Ticket'), o nějakém obecném 'ein Zug' / 'ein Ticket'.",
                    wordsOnly = false,
                    vocabIds = listOf("de_3_zug", "de_3_ticket", "de_3_bahnhof", "de_3_gate", "de_3_fahren"),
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
                    titleCs = "Lekce 4 (A1): Sloveso být a zápor v přítomném čase",
                    subtitleCs = "Závěr přítomného času: 'sein', zápor s 'nicht' a opakování dřívějších slov.",
                    grammarRuleTitleCs = "Sloveso 'sein' (být) a zápor 'nicht'",
                    grammarRuleExplanationCs = "Sloveso 'sein' je zcela nepravidelné (ich bin, du bist, er ist, wir sind). Zápor 'nicht' stojí až za slovesem (Ich trinke nicht).",
                    wordsOnly = false,
                    vocabIds = listOf("de_4a_sein", "de_4a_tee", "de_4a_heute", "de_4a_nicht", "de_4a_freund"),
                    practiceSentences = listOf(
                        LessonSentence("Du bist mein Freund.", "Jsi můj kamarád.", "Ve 2. osobě používáme tvar 'bist'."),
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
                    titleCs = "Lekce 1 (A1): Úplné základy (jen slovíčka)",
                    subtitleCs = "Začni 5 nejčastějšími slovy a jejich poslechem. Věty ještě neskládáš.",
                    grammarRuleTitleCs = "Proč říkáme 'el agua' místo 'la agua'?",
                    grammarRuleExplanationCs = "Slovo 'agua' je sice ženského rodu, ale začíná na přízvučné a-. Aby se dvě 'a' neslévala ('la agua'), používá se v jednotném čísle člen 'el' -> el agua.",
                    wordsOnly = true,
                    vocabIds = listOf("es_1_yo", "es_1_hola", "es_1_bueno", "es_1_agua", "es_1_cafe")
                ),
                LessonUnit(
                    id = "es_u2",
                    languageCode = "ES",
                    lessonNumber = 2,
                    level = CefrLevel.A1,
                    titleCs = "Lekce 2 (A1): První slovesa — pouze přítomný čas",
                    subtitleCs = "Na kartě vidíš tvary sloves pro všechny osoby v přítomném čase.",
                    grammarRuleTitleCs = "Koncovky sloves podle osoby (přítomný čas)",
                    grammarRuleExplanationCs = "V 1. osobě (yo) končí slovesa v přítomném čase na -o (yo bebo, yo quiero), ve 2. osobě (tú) na -es (tú bebes, tú quieres).",
                    wordsOnly = false,
                    vocabIds = listOf("es_2_tu", "es_2_querer", "es_2_beber", "es_2_tener", "es_2_porfavor"),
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
                    titleCs = "Lekce 3 (A1): Na cestách — stále přítomný čas",
                    subtitleCs = "Vlak, jízdenka, letiště a průběžné osvěžení dřívějších slov.",
                    grammarRuleTitleCs = "Mužský rod (el) a ženský rod (la)",
                    grammarRuleExplanationCs = "Slova končící na -o nebo souhlásku jsou často mužská (el aeropuerto, el tren), na -a ženská (la puerta).",
                    wordsOnly = false,
                    vocabIds = listOf("es_3_tren", "es_3_billete", "es_3_aeropuerto", "es_3_puerta", "es_3_amigo"),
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
                    titleCs = "Lekce 4 (A1): Být, jít a zápor v přítomném čase",
                    subtitleCs = "Upevnění přítomného času se slovesy 'ser' a 'ir' před přechodem na minulost.",
                    grammarRuleTitleCs = "Slovesa 'ser', 'ir' a snadný zápor 'no'",
                    grammarRuleExplanationCs = "Ve španělštině tvoříme zápor jednoduše vložením 'no' přímo PŘED sloveso: No bebo café.",
                    wordsOnly = false,
                    vocabIds = listOf("es_4a_ser", "es_4a_ir", "es_4a_te", "es_4a_hoy", "es_4a_no"),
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
                    titleCs = "Lekce 1 (A1): Úplné základy (jen slovíčka)",
                    subtitleCs = "Nejprve poslech a 5 základních slov, bez skládání vět.",
                    grammarRuleTitleCs = "Zkracování členu l' před samohláskou",
                    grammarRuleExplanationCs = "Ve francouzštině se člen 'le' nebo 'la' před samohláskou a němým h zkracuje na l' (např. l'eau místo la eau), aby řeč plynula.",
                    wordsOnly = true,
                    vocabIds = listOf("fr_1_je", "fr_1_bonjour", "fr_1_bon", "fr_1_eau", "fr_1_cafe")
                ),
                LessonUnit(
                    id = "fr_u2",
                    languageCode = "FR",
                    lessonNumber = 2,
                    level = CefrLevel.A1,
                    titleCs = "Lekce 2 (A1): První slovesa — pouze přítomný čas",
                    subtitleCs = "Na kartě vidíš kompletní tvary podle osob jen v přítomném čase.",
                    grammarRuleTitleCs = "Osobní zájmena a tvary sloves",
                    grammarRuleExplanationCs = "Na rozdíl od češtiny francouzština nevynechává podmět ('je', 'tu'): vždy říkáme 'je veux' (chci), 'tu as' (máš).",
                    wordsOnly = false,
                    vocabIds = listOf("fr_2_tu", "fr_2_vouloir", "fr_2_boire", "fr_2_avoir", "fr_2_svp"),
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
                    titleCs = "Lekce 3 (A1): Nádraží a vlak — stále přítomný čas",
                    subtitleCs = "Cestovní slovíčka, osvěžení předchozích slov a jednoduché věty.",
                    grammarRuleTitleCs = "Členy le / la v praxi",
                    grammarRuleExplanationCs = "Mužský rod má člen 'le' (le train, le billet), ženský rod 'la' (la gare, la porte).",
                    wordsOnly = false,
                    vocabIds = listOf("fr_3_train", "fr_3_billet", "fr_3_gare", "fr_3_porte", "fr_3_ami"),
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
                    titleCs = "Lekce 4 (A1): Sloveso být, jít a zápor v přítomném čase",
                    subtitleCs = "Zvládnutí 'être', 'aller' a záporu 'ne ... pas' před dalšími časy.",
                    grammarRuleTitleCs = "Dvojdílný zápor 'ne ... pas'",
                    grammarRuleExplanationCs = "Francouzský zápor obklopuje určité sloveso ze dvou stran: 'ne' před slovesem a 'pas' hned za ním (Je ne bois pas).",
                    wordsOnly = false,
                    vocabIds = listOf("fr_4a_etre", "fr_4a_aller", "fr_4a_the", "fr_4a_aujourdhui", "fr_4a_nepas"),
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
                    titleCs = "Lekce 1 (A1): Úplné základy (jen slovíčka)",
                    subtitleCs = "Prvních 5 italských slov s výslovností a spojovačkou, ještě bez vět.",
                    grammarRuleTitleCs = "Člen l' před samohláskou",
                    grammarRuleExplanationCs = "Stejně jako u slova l'acqua se člen la před samohláskou zkracuje na l', aby přechod zněl měkce.",
                    wordsOnly = true,
                    vocabIds = listOf("it_1_io", "it_1_ciao", "it_1_buono", "it_1_acqua", "it_1_caffe")
                ),
                LessonUnit(
                    id = "it_u2",
                    languageCode = "IT",
                    lessonNumber = 2,
                    level = CefrLevel.A1,
                    titleCs = "Lekce 2 (A1): První slovesa — pouze přítomný čas",
                    subtitleCs = "U každého slovesa vidíš kompletní časování podle osob v přítomném čase.",
                    grammarRuleTitleCs = "Časování v přítomném čase",
                    grammarRuleExplanationCs = "1. osoba (io) končí na -o (io bevo, io voglio), 2. osoba (tu) na -i (tu bevi, tu vuoi), 3. osoba na -e/-a.",
                    wordsOnly = false,
                    vocabIds = listOf("it_2_tu", "it_2_volere", "it_2_bere", "it_2_avere", "it_2_perfavore"),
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
                    titleCs = "Lekce 3 (A1): Vlak a nástupiště — stále přítomný čas",
                    subtitleCs = "Cestovní slovíčka, osvěžení dřívějších slov a věty v přítomném čase.",
                    grammarRuleTitleCs = "Mužský člen 'il' vs. 'lo'",
                    grammarRuleExplanationCs = "Většina mužských slov používá 'il' (il treno, il biglietto), ale před s+souhláska nebo z používáme 'lo' (např. lo spettacolo).",
                    wordsOnly = false,
                    vocabIds = listOf("it_3_treno", "it_3_biglietto", "it_3_binario", "it_3_gate", "it_3_amico"),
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
                    titleCs = "Lekce 4 (A1): Sloveso být, jít a zápor v přítomném čase",
                    subtitleCs = "Dokončení přítomného času před tím, než začneme probírat minulý čas.",
                    grammarRuleTitleCs = "Slovesa 'essere', 'andare' a zápor 'non'",
                    grammarRuleExplanationCs = "Zápor v italštině stojí přímo před slovesem: Non bevo il caffè.",
                    wordsOnly = false,
                    vocabIds = listOf("it_4a_essere", "it_4a_andare", "it_4a_te", "it_4a_oggi", "it_4a_non"),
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
                    titleCs = "Lekce 1 (A1): Úplné základy (jen slovíčka)",
                    subtitleCs = "Začínáme úplně od nuly: 5 základních slov, poslech výslovnosti a spojovačka. Věty ještě neskládáš.",
                    grammarRuleTitleCs = "Proč se 'I' (já) píše vždy velké?",
                    grammarRuleExplanationCs = "V angličtině je osobní zájmeno 'I' vždy velké, i uprostřed věty. Podstatná jména jako 'water' nebo 'coffee' jsou nepočitatelná a v základu stojí bez členu 'a'.",
                    altExplanationAnalogyCs = "Malé jednopísmenné 'i' by v textu snadno zaniklo, proto angličtina zúřadovala, že 'já' je vždy velké 'I'. A 'water' či 'coffee' bere v obecném významu jako 'látku na litry', ne jako jeden kus.",
                    altExplanationContextCs = "I (já) • hello (ahoj) • water (voda obecně) × a coffee (jeden šálek kávy v kavárně).",
                    wordsOnly = true,
                    vocabIds = listOf("en_1_i", "en_1_hello", "en_1_good", "en_1_water", "en_1_coffee")
                ),
                LessonUnit(
                    id = "en_u2",
                    languageCode = "EN",
                    lessonNumber = 2,
                    level = CefrLevel.A1,
                    titleCs = "Lekce 2 (A1): První slovesa — pouze přítomný čas",
                    subtitleCs = "U každého slovesa vidíš rovnou tvary pro všechny osoby. Ostatní časy teď záměrně vynecháváme, ať se nepletou.",
                    grammarRuleTitleCs = "Přítomný čas prostý a tvary podle osob",
                    grammarRuleExplanationCs = "Anglická věta má pevný slovosled: Podmět (I / you) + Sloveso (want / drink / have) + Předmět. U osob I, you, we, they má sloveso základní tvar; pouze ve 3. osobě (he / she / it) přidáváme -s (wants, drinks) nebo tvar 'has'.",
                    altExplanationAnalogyCs = "V češtině máme koncovku pro každou osobu jinou (-u, -eš, -eme). Angličtina má pro všechny osoby stejný tvar a jen u 'on/ona/ono' přidá malé -s na konec (he wants, she drinks).",
                    altExplanationContextCs = "I drink water. (Piju vodu.) • You have good coffee. (Máš dobrou kávu.) • She wants water. (+ s ve 3. osobě).",
                    wordsOnly = false,
                    vocabIds = listOf("en_2_you", "en_2_want", "en_2_drink", "en_2_have", "en_2_please"),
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
                    titleCs = "Lekce 3 (A1): Cestování a členy 'a' vs. 'an'",
                    subtitleCs = "Stále zůstáváme jen v přítomném čase. Přibude osvěžení slovíček z 1. a 2. lekce.",
                    grammarRuleTitleCs = "Proč píšeme 'an electric' ale 'a train'?",
                    grammarRuleExplanationCs = "Člen 'an' dáváme před slovo, které VÝSLOVNOSTÍ začíná na samohlásku (an electric train, an airport, an hour — h se nečte!). Před souhláskou ve výslovnosti dáváme 'a' (a train, a ticket, a university — čte se 'j').",
                    altExplanationAnalogyCs = "Zkuste rychle říct 'a airport' — jazyk se zasekne mezi dvěma 'a'. Angličané si mezi ně pro plynulost vložili hlásku 'n': 'an airport', 'an electric train'. Zní to úplně stejně jako naše české 'k oknu' -> 'ku oknu'.",
                    altExplanationContextCs = "a train (t = souhláska) • a ticket • an airport (a = samohláska) • an electric car (e = samohláska).",
                    wordsOnly = false,
                    vocabIds = listOf("en_3_train", "en_3_ticket", "en_3_airport", "en_3_gate", "en_3_electric"),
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
                    titleCs = "Lekce 4 (A1): Sloveso být (to be) a 3. osoba v přítomném čase",
                    subtitleCs = "Upevnění přítomného času se slovesy 'be', 'go', 'like' a osobami he/she/they.",
                    grammarRuleTitleCs = "Tvary 'to be' (am / is / are) a -s ve 3. osobě",
                    grammarRuleExplanationCs = "Sloveso 'to be' má tři tvary v přítomném čase: I am, you/we/they are, he/she/it is. Ostatní slovesa jen ve 3. osobě j. č. (he / she) přibírají -s (she likes, he goes).",
                    altExplanationAnalogyCs = "'To be' je jediný vtipálek, který má v přítomném čase tři tvary (am, is, are). Všechna ostatní slovesa jsou jednoduchá: jen u 'he/she/it' dostanou na konec -s.",
                    altExplanationContextCs = "He is a good friend. • She likes coffee. • They have a ticket.",
                    wordsOnly = false,
                    vocabIds = listOf("en_4a_he_she", "en_4a_be", "en_4a_go", "en_4a_like", "en_4_friend"),
                    practiceSentences = listOf(
                        LessonSentence("He is a good friend.", "On je dobrý kamarád.", "Pro osobu 'he' má sloveso být tvar 'is'."),
                        LessonSentence("She likes good coffee.", "Ona má ráda dobrou kávu.", "Ve 3. osobě jednotného čísla přidáváme k 'like' koncovku -s: likes."),
                        LessonSentence("We go home.", "Jdeme domů.", "Po 'we' je sloveso 'go' v základním tvaru bez -s.")
                    )
                ),
                LessonUnit(
                    id = "en_u3c",
                    languageCode = "EN",
                    lessonNumber = 5,
                    level = CefrLevel.A1,
                    titleCs = "Lekce 5 (A1): Otázky a zápor v přítomném čase",
                    subtitleCs = "Závěr části přítomného času. Teprve až ji bezpečně ovládneš, přejdeme zvlášť na minulost a budoucnost.",
                    grammarRuleTitleCs = "Pomocné 'do / does' a zápor 'don't / doesn't'",
                    grammarRuleExplanationCs = "Otázku v přítomném čase tvoříme pomocným 'Do' (nebo 'Does' pro he/she) na začátku věty: Do you want tea? Zápor tvoříme přes 'don't / doesn't': I don't drink coffee. Pozor: za 'does/doesn't' už koncovku -s nepíšeme!",
                    altExplanationAnalogyCs = "Představ si 'Do / Does' jako otvírák věty, který přebere osobu na sebe. Protože už 'Does' na konci má své -s, samotné sloveso za ním si odpočine v základním tvaru.",
                    altExplanationContextCs = "Do you want tea? • Does she like coffee? • I don't drink coffee today. • He doesn't go home today.",
                    wordsOnly = false,
                    vocabIds = listOf("en_5a_tea", "en_5a_home", "en_5a_today", "en_5a_dont", "en_5a_do"),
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
