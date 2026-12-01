package com.example.data.seed

import com.example.data.model.CefrLevel
import com.example.data.model.DialogueLine
import com.example.data.model.DialogueScene
import com.example.data.model.GrammarQuestion
import com.example.data.model.GrammarTopic

object CurriculumPart2 {

    val grammarQuestions: List<GrammarQuestion> = listOf(
        // ENGLISH
        GrammarQuestion("g_en_1", "EN", CefrLevel.A1, GrammarTopic.ARTICLES, "Doplň správný člen:", "I bought ___ electric guitar yesterday.", listOf("a", "an", "the"), 1, "Před samohláskou (electric) používáme neurčitý člen 'an'."),
        GrammarQuestion("g_en_2", "EN", CefrLevel.A2, GrammarTopic.TENSES, "Vyber správný čas:", "We ___ to London twice this year.", listOf("have been", "was", "are go"), 0, "Pro zkušenost do současnosti (this year) se používá předpřítomný čas 'have been'."),
        GrammarQuestion("g_en_3", "EN", CefrLevel.B1, GrammarTopic.PREPOSITIONS, "Správná předložka:", "I'm really keen ___ classic motorcycles.", listOf("in", "at", "on"), 2, "Vazba 'keen on' znamená mít o něco velký zájem."),
        GrammarQuestion("g_en_4", "EN", CefrLevel.B2, GrammarTopic.CONDITIONALS, "Druhý kondicionál:", "If I ___ faster, I would win the race.", listOf("drive", "drove", "will drive"), 1, "Druhý kondicionál (nereálná podmínka) používá minulý čas v vedlejší větě."),
        GrammarQuestion("g_en_5", "EN", CefrLevel.C1, GrammarTopic.PHRASALS, "Frázové sloveso:", "The concert was ___ due to heavy rain.", listOf("called off", "put on", "turned up"), 0, "'Call off' znamená zrušit událost."),

        // GERMAN
        GrammarQuestion("g_de_1", "DE", CefrLevel.A1, GrammarTopic.ARTICLES, "Správný člen pro 'Motorrad':", "Das ist ___ neues Motorrad.", listOf("ein", "eine", "einen"), 0, "Slovo 'das Motorrad' je středního rodu, proto v 1. pádě 'ein'."),
        GrammarQuestion("g_de_2", "DE", CefrLevel.A2, GrammarTopic.TENSES, "Perfektum s 'fahren':", "Wir ___ gestern nach Berlin gefahren.", listOf("haben", "sind", "werden"), 1, "Slovesa pohybu (fahren) tvoří perfektum s pomocným slovesem 'sein'."),
        GrammarQuestion("g_de_3", "DE", CefrLevel.B1, GrammarTopic.PREPOSITIONS, "Předložka se 3. pádem:", "Ich fahre mit ___ Zug.", listOf("dem", "den", "der"), 0, "Předložka 'mit' se vždy pojí s 3. pádem (der Zug -> dem Zug)."),
        GrammarQuestion("g_de_4", "DE", CefrLevel.B2, GrammarTopic.CONDITIONALS, "Konjunktiv II:", "Wenn ich mehr Zeit ___, würde ich öfter üben.", listOf("habe", "hätte", "hatte"), 1, "Konjunktiv II od 'haben' je 'hätte'."),
        GrammarQuestion("g_de_5", "DE", CefrLevel.C1, GrammarTopic.PHRASALS, "Odloučitelná předpona:", "Er ___ das Projekt erfolgreich ab.", listOf("schließt", "macht", "nimmt"), 0, "'Abschließen' znamená úspěšně dokončit/uzavřít."),

        // SPANISH
        GrammarQuestion("g_es_1", "ES", CefrLevel.A1, GrammarTopic.ARTICLES, "Správný člen:", "___ música rock es muy popular.", listOf("El", "La", "Los"), 1, "Podstatné jméno 'música' je ženského rodu -> 'la'."),
        GrammarQuestion("g_es_2", "ES", CefrLevel.A2, GrammarTopic.TENSES, "Ser vs. Estar (poloha):", "El aeropuerto ___ cerca de la ciudad.", listOf("es", "está", "son"), 1, "Pro vyjádření polohy v prostoru používáme sloveso 'estar'."),
        GrammarQuestion("g_es_3", "ES", CefrLevel.B1, GrammarTopic.PREPOSITIONS, "Por vs. Para (účel):", "Este regalo es ___ ti.", listOf("por", "para", "de"), 1, "Příjemce nebo účel se vyjadřuje předložkou 'para'."),
        GrammarQuestion("g_es_4", "ES", CefrLevel.B2, GrammarTopic.CONDITIONALS, "Subjuntivo / Podmínka:", "Si ___ dinero, viajaría por todo el mundo.", listOf("tengo", "tuviera", "tendré"), 1, "Nereálná podmínka v přítomnosti používá Imperfecto de Subjuntivo ('tuviera')."),
        GrammarQuestion("g_es_5", "ES", CefrLevel.C1, GrammarTopic.PHRASALS, "Slovesná vazba:", "Acabo ___ terminar la canción.", listOf("de", "a", "en"), 0, "'Acabar de + infinitiv' znamená právě něco dokončit."),

        // FRENCH
        GrammarQuestion("g_fr_1", "FR", CefrLevel.A1, GrammarTopic.ARTICLES, "Určitý člen:", "J'aime ___ musique jazz.", listOf("le", "la", "les"), 1, "'La musique' je ženského rodu."),
        GrammarQuestion("g_fr_2", "FR", CefrLevel.A2, GrammarTopic.TENSES, "Passé composé:", "Elle ___ allée au concert.", listOf("a", "est", "va"), 1, "Pohybové sloveso 'aller' používá v minulém čase pomocné sloveso 'être'."),
        GrammarQuestion("g_fr_3", "FR", CefrLevel.B1, GrammarTopic.PREPOSITIONS, "Předložka před městem:", "Nous habitons ___ Lyon.", listOf("en", "au", "à"), 2, "Před názvy měst používáme předložku 'à'."),
        GrammarQuestion("g_fr_4", "FR", CefrLevel.B2, GrammarTopic.CONDITIONALS, "Podmínková věta:", "Si j'___ le temps, je viendrais.", listOf("avais", "aurai", "ai"), 0, "Po 'si' v podmínkové větě 2. typu stojí imparfait ('avais')."),
        GrammarQuestion("g_fr_5", "FR", CefrLevel.C1, GrammarTopic.PHRASALS, "Idiom:", "Il faut prendre son courage à ___ mains.", listOf("deux", "trois", "une"), 0, "'Prendre son courage à deux mains' znamená sebrat veškerou odvahu."),

        // ITALIAN
        GrammarQuestion("g_it_1", "IT", CefrLevel.A1, GrammarTopic.ARTICLES, "Správný člen pro 'spettacolo':", "___ spettacolo inizia alle otto.", listOf("Il", "Lo", "La"), 1, "Před 's + souhláska' (spettacolo) stojí mužský člen 'lo'."),
        GrammarQuestion("g_it_2", "IT", CefrLevel.A2, GrammarTopic.TENSES, "Passato prossimo:", "Ieri ___ mangiato una pizza fantastica.", listOf("ho", "sono", "era"), 0, "Přechodné sloveso 'mangiare' tvoří minulý čas s 'avere' -> 'ho mangiato'."),
        GrammarQuestion("g_it_3", "IT", CefrLevel.B1, GrammarTopic.PREPOSITIONS, "Předložka + člen:", "Vado ___ stazione in bici.", listOf("alla", "nella", "dalla"), 0, "Směr k ženskému slovu 'la stazione' = 'a + la = alla'."),
        GrammarQuestion("g_it_4", "IT", CefrLevel.B2, GrammarTopic.CONDITIONALS, "Congiuntivo imperfetto:", "Se ___ tempo, farei un giro in moto.", listOf("ho", "avessi", "avrò"), 1, "Podmínková věta 2. typu používá 'congiuntivo imperfetto' ('avessi')."),
        GrammarQuestion("g_it_5", "IT", CefrLevel.C1, GrammarTopic.PHRASALS, "Průběhový idiom:", "Non vedo l'___ di partire!", listOf("ora", "minuto", "giorno"), 0, "'Non vedo l'ora' znamená nemohu se dočkat.")
    )

    val dialogueScenes: List<DialogueScene> = listOf(
        DialogueScene(
            id = "d_en_1",
            languageCode = "EN",
            level = CefrLevel.A2,
            titleCs = "Ranní káva a zpožděný let",
            settingCs = "Kavárna na letišti Heathrow",
            category = "Cestování",
            lines = listOf(
                DialogueLine("Barista", "Morning! What can I get started for you?", "Dobré ráno! Co vám mohu připravit?"),
                DialogueLine("Alex", "Just a double espresso, please. My flight got pushed back an hour.", "Jen dvojité espresso, prosím. Můj let posunuli o hodinu."),
                DialogueLine("Barista", "Oh, bummer! Hang in there, this one's on the house.", "Ach, to je smůla! Vydržte to, tahle káva je na účet podniku.")
            ),
            questionCs = "Co znamená hovorové 'on the house'?",
            answerOptions = listOf("Zadarmo / na účet podniku", "Na střeše budovy", "S extra mlékem"),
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
                DialogueLine("Marek", "Moin! Kannst du kurz die Bremsen checken?", "Ahoj! Mrkneš mi prosím krátce na brzdy?"),
                DialogueLine("Mechanik", "Klar, kein Problem. Aber der Hinterreifen ist fast durch.", "Jasně, žádný problém. Ale zadní guma je skoro sjetá."),
                DialogueLine("Marek", "Echt? Dann wechseln wir ihn sofort, sicher ist sicher.", "Vážně? Tak ji hned vyměníme, jistota je jistota.")
            ),
            questionCs = "Co je s motorkou v pořádku až po opravě?",
            answerOptions = listOf("Zadní pneumatika", "Přední světlo", "Řetěz"),
            correctAnswerIndex = 0
        ),
        DialogueScene(
            id = "d_es_1",
            languageCode = "ES",
            level = CefrLevel.A2,
            titleCs = "Tapas v Barceloně",
            settingCs = "Večerní bar v centru",
            category = "Vaření",
            lines = listOf(
                DialogueLine("Camarero", "¿Qué os apetece picar esta noche?", "Na co máte dnes večer chuť k zakousnutí?"),
                DialogueLine("Lucía", "Unas bravas y setas a la plancha, por favor.", "Patatas bravas a grilované houby, prosím."),
                DialogueLine("Camarero", "¡Marchando! Os va a encantar.", "Hned to bude! Budete nadšení.")
            ),
            questionCs = "Co znamená výraz 'picar' v restauraci?",
            answerOptions = listOf("Zobat / dát si menší jídlo", "Pospíchat domů", "Zaplatit kartou"),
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
        )
    )

    fun questionsForLanguageAndLevel(languageCode: String, level: CefrLevel): List<GrammarQuestion> {
        val exact = grammarQuestions.filter { it.languageCode == languageCode && it.level == level }
        val langAll = grammarQuestions.filter { it.languageCode == languageCode }
        return (exact + langAll).distinctBy { it.id }.take(5)
    }
}
