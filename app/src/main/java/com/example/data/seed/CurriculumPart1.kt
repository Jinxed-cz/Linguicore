package com.example.data.seed

import com.example.data.model.CefrLevel
import com.example.data.model.EasterEggType
import com.example.data.model.VocabItem

object CurriculumPart1 {

    val availableHobbies = listOf(
        "Cestování",
        "Technika a Sci-Fi",
        "Motorsport",
        "Hudba",
        "Vaření",
        "Byznys",
        "Hovorová řeč"
    )

    val seedVocabulary: List<VocabItem> = listOf(
        // ==================== ENGLISH (A1 -> C1) ====================
        VocabItem("en_1", "EN", "departure gate", "odletová brána", "/dɪˈpɑːtʃər ɡeɪt/", "Please proceed to departure gate 12.", "Dostavte se prosím k odletové bráně 12.", CefrLevel.A1, "Cestování"),
        VocabItem("en_2", "EN", "crack", "prasklina", "/kræk/", "There is a tiny crack on the windshield.", "Na čelním skle je malá prasklina.", CefrLevel.A1, "Motorsport", easterEggTrigger = EasterEggType.CRACK),
        VocabItem("en_3", "EN", "mushroom", "houba", "/ˈmʌʃruːm/", "Wild mushroom risotto tastes amazing.", "Risotto z lesních hub chutná skvěle.", CefrLevel.A1, "Vaření", easterEggTrigger = EasterEggType.MUSHROOM),
        VocabItem("en_4", "EN", "explosion", "výbuch", "/ɪkˈspləʊʒən/", "A controlled explosion cleared the rock.", "Řízený výbuch uvolnil skálu.", CefrLevel.A2, "Technika a Sci-Fi", easterEggTrigger = EasterEggType.EXPLOSION),
        VocabItem("en_5", "EN", "piece of cake", "úplná hračka", "/piːs əv keɪk/", "Fixing this carburetor is a piece of cake.", "Opravit tenhle karburátor je hračka.", CefrLevel.A2, "Hovorová řeč", colloquial = true, literalMeaningNote = "Doslova 'kousek dortu', ve skutečnosti znamená něco velmi snadného."),
        VocabItem("en_6", "EN", "break a leg", "zlom vaz (hodně štěstí)", "/breɪk ə leɡ/", "Go out on stage and break a leg!", "Běž na pódium a zlom vaz!", CefrLevel.B1, "Hudba", colloquial = true, literalMeaningNote = "Doslova 'zlom si nohu', ale přeje se tím štěstí před vystoupením."),
        VocabItem("en_7", "EN", "hit the road", "vyrazit na cestu", "/hɪt ðə rəʊd/", "Let's fuel up and hit the road early.", "Natankujme a vyrazme brzy na cestu.", CefrLevel.B1, "Motorsport", colloquial = true, literalMeaningNote = "Doslova 'udeřit do silnice', znamená vyjet/vyrazit."),
        VocabItem("en_8", "EN", "under the weather", "nebýt ve své kůži", "/ˈʌndə ðə ˈweðə/", "I feel a bit under the weather today.", "Dneska mi není úplně do zpěvu.", CefrLevel.B2, "Hovorová řeč", colloquial = true, literalMeaningNote = "Doslova 'pod počasím', znamená být mírně nachlazený nebo unavený."),
        VocabItem("en_9", "EN", "spill the beans", "prořeknout tajemství", "/spɪl ðə biːnz/", "Come on, spill the beans about the launch!", "No tak, vyklop to tajemství o startu!", CefrLevel.B2, "Byznys", colloquial = true, literalMeaningNote = "Doslova 'vysypat fazole', znamená vyzradit tajemství."),
        VocabItem("en_10", "EN", "orbit trajectory", "oběžná dráha", "/ˈɔːbɪt trəˈdʒektəri/", "Adjusting the orbit trajectory saves fuel.", "Úprava oběžné dráhy šetří palivo.", CefrLevel.C1, "Technika a Sci-Fi"),
        VocabItem("en_11", "EN", "cut corners", "odfláknout / šetřit na nesprávném místě", "/kʌt ˈkɔːnəz/", "Never cut corners on brake pads.", "U brzdových destiček nikdy nešetři na kvalitě.", CefrLevel.C1, "Motorsport", colloquial = true, literalMeaningNote = "Doslova 'řezat rohy', znamená zjednodušit si práci na úkor kvality."),

        // ==================== GERMAN (A1 -> C1) ====================
        VocabItem("de_1", "DE", "der Bahnhof", "nádraží", "/deːɐ̯ ˈbaːnhoːf/", "Der Zug fährt pünktlich vom Bahnhof ab.", "Vlak odjíždí z nádraží načas.", CefrLevel.A1, "Cestování"),
        VocabItem("de_2", "DE", "der Riss", "prasklina", "/deːɐ̯ ʁɪs/", "Der Riss im Display ist nur ein Scherz!", "Ta prasklina na displeji je jen vtip!", CefrLevel.A1, "Technika a Sci-Fi", easterEggTrigger = EasterEggType.CRACK),
        VocabItem("de_3", "DE", "der Pilz", "houba", "/deːɐ̯ pɪlt͡s/", "Im Wald wachsen viele frische Pilze.", "V lese roste spousta čerstvých hub.", CefrLevel.A1, "Vaření", easterEggTrigger = EasterEggType.MUSHROOM),
        VocabItem("de_4", "DE", "die Explosion", "výbuch", "/diː ɛksploˈzi̯oːn/", "Nach der Explosion stieg Rauch auf.", "Po výbuchu stoupal kouř.", CefrLevel.A2, "Technika a Sci-Fi", easterEggTrigger = EasterEggType.EXPLOSION),
        VocabItem("de_5", "DE", "Das ist mir Wurst", "to je mi úplně jedno", "/das ɪst miːɐ̯ vʊʁst/", "Regen oder Sonne? Das ist mir Wurst!", "Déšť nebo slunce? To je mi fuk!", CefrLevel.A2, "Hovorová řeč", colloquial = true, literalMeaningNote = "Doslova 'to je mi klobása', v hovorové němčině znamená 'je mi to jedno'."),
        VocabItem("de_6", "DE", "die Kurvenlage", "průjezd zatáčkou / náklon", "/diː ˈkʊʁfn̩ˌlaːɡə/", "Dieses Motorrad hat eine geniale Kurvenlage.", "Tahle motorka skvěle drží v zatáčkách.", CefrLevel.B1, "Motorsport"),
        VocabItem("de_7", "DE", "Tomaten auf den Augen haben", "být slepý / přehlédnout zřejmé", "/toˈmaːtn̩ aʊ̯f deːn ˈaʊ̯ɡn̩/", "Hast du Tomaten auf den Augen?", "Máš snad vlčí mlhu?", CefrLevel.B2, "Hovorová řeč", colloquial = true, literalMeaningNote = "Doslova 'mít rajčata na očích', znamená nevšimnout si něčeho zřejmého."),
        VocabItem("de_8", "DE", "die Klangfarbe", "barva tónu", "/diː ˈklaŋˌfaʁbə/", "Die Klangfarbe der E-Gitarre ist warm.", "Barva tónu elektrické kytary je hřejivá.", CefrLevel.B2, "Hudba"),
        VocabItem("de_9", "DE", "die Nachhaltigkeit", "udržitelnost", "/diː ˈnaːxhaltɪçkaɪ̯t/", "Nachhaltigkeit prägt moderne Lieferketten.", "Udržitelnost formuje moderní dodavatelské řetězce.", CefrLevel.C1, "Byznys"),

        // ==================== SPANISH (A1 -> C1) ====================
        VocabItem("es_1", "ES", "el billete de ida", "jednosměrná jízdenka", "/el biˈʎete de ˈiða/", "Quiero un billete de ida a Madrid.", "Chci jednosměrnou jízdenku do Madridu.", CefrLevel.A1, "Cestování"),
        VocabItem("es_2", "ES", "la grieta", "prasklina", "/la ˈɡɾjeta/", "Hay una grieta en la pantalla.", "Na obrazovce je prasklina.", CefrLevel.A1, "Technika a Sci-Fi", easterEggTrigger = EasterEggType.CRACK),
        VocabItem("es_3", "ES", "el hongo", "houba", "/el ˈoŋɡo/", "Este plato lleva hongos silvestres.", "Tohle jídlo obsahuje lesní houby.", CefrLevel.A1, "Vaření", easterEggTrigger = EasterEggType.MUSHROOM),
        VocabItem("es_4", "ES", "la explosión", "výbuch", "/la eksploˈsjon/", "La explosión del motor fue ruidosa.", "Výbuch motoru byl hlasitý.", CefrLevel.A2, "Motorsport", easterEggTrigger = EasterEggType.EXPLOSION),
        VocabItem("es_5", "ES", "tomar el pelo", "dělat si z někoho legraci", "/toˈmaɾ el ˈpelo/", "¿Me estás tomando el pelo?", "Děláš si ze mě srandu?", CefrLevel.A2, "Hovorová řeč", colloquial = true, literalMeaningNote = "Doslova 'brát někomu vlas', ve španělštině znamená 'dobírat si někoho'."),
        VocabItem("es_6", "ES", "estar en las nubes", "mít hlavu v oblacích", "/esˈtaɾ en las ˈnuβes/", "Siempre estás en las nubes durante clase.", "Během hodiny máš vždy hlavu v oblacích.", CefrLevel.B1, "Hovorová řeč", colloquial = true, literalMeaningNote = "Doslova 'být v mracích', znamená být duchem nepřítomný."),
        VocabItem("es_7", "ES", "la puesta a punto", "seřízení / ladění", "/la ˈpwesta a ˈpunto/", "La moto necesita una puesta a punto.", "Motorka potřebuje seřídit.", CefrLevel.B2, "Motorsport"),
        VocabItem("es_8", "ES", "el acorde menor", "mollový akord", "/el aˈkoɾðe meˈnoɾ/", "Toca este acorde menor más despacio.", "Zahraj ten mollový akord pomaleji.", CefrLevel.B2, "Hudba"),
        VocabItem("es_9", "ES", "sin rodeos", "přímo k věci / bez okolků", "/sin roˈðeos/", "Hablemos sin rodeos sobre el presupuesto.", "Mluvme o rozpočtu bez okolků.", CefrLevel.C1, "Byznys", colloquial = true),

        // ==================== FRENCH (A1 -> C1) ====================
        VocabItem("fr_1", "FR", "la gare", "nádraží", "/la ɡaʁ/", "Le train arrive à la gare du Nord.", "Vlak přijíždí na Severní nádraží.", CefrLevel.A1, "Cestování"),
        VocabItem("fr_2", "FR", "la fissure", "prasklina", "/la fi.syʁ/", "Regarde cette fissure sur l'écran !", "Podívej se na tu prasklinu na displeji!", CefrLevel.A1, "Technika a Sci-Fi", easterEggTrigger = EasterEggType.CRACK),
        VocabItem("fr_3", "FR", "le champignon", "houba", "/lə ʃɑ̃.pi.ɲɔ̃/", "La sauce aux champignons est délicieuse.", "Houbová omáčka je vynikající.", CefrLevel.A1, "Vaření", easterEggTrigger = EasterEggType.MUSHROOM),
        VocabItem("fr_4", "FR", "l'explosion", "výbuch", "/lɛks.plo.zjɔ̃/", "Une explosion stellaire illumine le ciel.", "Hvězdný výbuch osvětluje oblohu.", CefrLevel.A2, "Technika a Sci-Fi", easterEggTrigger = EasterEggType.EXPLOSION),
        VocabItem("fr_5", "FR", "avoir le coup de foudre", "zamilovat se na první pohled", "/a.vwaʁ lə ku də fudʁ/", "J'ai eu le coup de foudre pour cette moto.", "Do té motorky jsem se zamiloval na první pohled.", CefrLevel.B1, "Hovorová řeč", colloquial = true, literalMeaningNote = "Doslova 'dostat zásah bleskem', znamená zamilovat se na první pohled."),
        VocabItem("fr_6", "FR", "c'est du gâteau", "je to hračka", "/sɛ dy ɡɑ.to/", "Parler français devient du gâteau.", "Mluvit francouzsky začíná být hračka.", CefrLevel.A2, "Hovorová řeč", colloquial = true, literalMeaningNote = "Doslova 'je to dort', v hovorové francouzštině znamená 'je to snadné'."),
        VocabItem("fr_7", "FR", "le refrain", "refrén", "/lə ʁə.fʁɛ̃/", "Tout le public chante le refrain.", "Celé publikum zpívá refrén.", CefrLevel.B1, "Hudba"),
        VocabItem("fr_8", "FR", "mettre les bouchées doubles", "přidat do kroku / máknout", "/mɛtʁ le bu.ʃe dubl/", "On doit mettre les bouchées doubles avant vendredi.", "Do pátku musíme pořádně zabrat.", CefrLevel.B2, "Byznys", colloquial = true),
        VocabItem("fr_9", "FR", "l'apesanteur", "beztížný stav", "/l‿a.pə.zɑ̃.tœʁ/", "Flotter en apesanteur est fascinant.", "Vznášet se ve stavu beztíže je fascinující.", CefrLevel.C1, "Technika a Sci-Fi"),

        // ==================== ITALIAN (A1 -> C1) ====================
        VocabItem("it_1", "IT", "il binario", "nástupiště", "/il biˈnaːrjo/", "Il treno parte dal binario quattro.", "Vlak odjíždí ze čtvrtého nástupiště.", CefrLevel.A1, "Cestování"),
        VocabItem("it_2", "IT", "la crepa", "prasklina", "/la ˈkrɛːpa/", "C'è una crepa sullo schermo!", "Na obrazovce je prasklina!", CefrLevel.A1, "Technika a Sci-Fi", easterEggTrigger = EasterEggType.CRACK),
        VocabItem("it_3", "IT", "il fungo", "houba", "/il ˈfuŋɡo/", "I funghi porcini sono ottimi con la pasta.", "Hřiby jsou skvělé s těstovinami.", CefrLevel.A1, "Vaření", easterEggTrigger = EasterEggType.MUSHROOM),
        VocabItem("it_4", "IT", "l'esplosione", "výbuch", "/lesploˈzjoːne/", "Un'esplosione di sapori!", "Výbuch chutí!", CefrLevel.A2, "Vaření", easterEggTrigger = EasterEggType.EXPLOSION),
        VocabItem("it_5", "IT", "in bocca al lupo", "hodně štěstí (zlom vaz)", "/in ˈbokka al ˈluːpo/", "In bocca al lupo per l'esame!", "Hodně štěstí u zkoušky!", CefrLevel.A2, "Hovorová řeč", colloquial = true, literalMeaningNote = "Doslova 'do vlčí tlamy', tradiční italské přání štěstí (odpovídá se 'crepi!')."),
        VocabItem("it_6", "IT", "costare un occhio della testa", "stát majlant", "/kosˈtaːre un ˈɔkkjo/", "Questa chitarra costa un occhio della testa.", "Tahle kytara stojí majlant.", CefrLevel.B1, "Hudba", colloquial = true, literalMeaningNote = "Doslova 'stát oko z hlavy', znamená být extrémně drahý."),
        VocabItem("it_7", "IT", "la scuderia", "závodní stáj", "/la skudeˈriːa/", "La scuderia prepara la nuova monoposto.", "Závodní stáj připravuje nový monopost.", CefrLevel.B2, "Motorsport"),
        VocabItem("it_8", "IT", "prendere due piccioni con una fava", "zabít dvě mouchy jednou ranou", "/ˈprɛndere ˈduːe pitˈtʃoːni/", "Così prendiamo due piccioni con una fava.", "Takhle zabijeme dvě mouchy jednou ranou.", CefrLevel.B2, "Byznys", colloquial = true),
        VocabItem("it_9", "IT", "la lungimiranza", "prozíravost", "/la lundʒiˈmirantsa/", "La sua lungimiranza ha salvato il progetto.", "Jeho prozíravost zachránila projekt.", CefrLevel.C1, "Byznys")
    )
}
