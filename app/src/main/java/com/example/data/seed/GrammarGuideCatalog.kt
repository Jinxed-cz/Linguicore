package com.example.data.seed

import com.example.data.model.CefrLevel
import com.example.data.model.GrammarQuestion
import com.example.data.model.GrammarTopic

data class GrammarStudyGuide(
    val titleCs: String,
    val overviewCs: String,
    val keyRulesCs: List<String>,
    val usageExamples: List<Pair<String, String>>
)

object GrammarGuideCatalog {

    fun buildGuide(
        languageCode: String,
        topic: GrammarTopic?,
        level: CefrLevel?,
        matchingQuestions: List<GrammarQuestion>
    ): GrammarStudyGuide {
        val resolvedTopic = topic ?: matchingQuestions.firstOrNull()?.topic ?: GrammarTopic.TENSES
        val resolvedLevel = level ?: matchingQuestions.firstOrNull()?.level ?: CefrLevel.A1

        val core = when (languageCode) {
            "EN" -> englishGuide(resolvedTopic, resolvedLevel)
            "DE" -> germanGuide(resolvedTopic, resolvedLevel)
            "ES" -> spanishGuide(resolvedTopic, resolvedLevel)
            "FR" -> frenchGuide(resolvedTopic, resolvedLevel)
            "IT" -> italianGuide(resolvedTopic, resolvedLevel)
            else -> englishGuide(resolvedTopic, resolvedLevel)
        }

        val extraRules = matchingQuestions
            .map { it.explanationCs.trim() }
            .filter { it.isNotBlank() }
            .distinct()
            .take(3)

        val dynamicExamples = matchingQuestions
            .take(3)
            .mapNotNull { q ->
                val answer = q.options.getOrNull(q.correctIndex) ?: return@mapNotNull null
                val full = q.sentenceWithBlank.replace("___", answer).replace("  ", " ").trim()
                full to q.promptCs
            }

        val mergedRules = (core.keyRulesCs + extraRules).distinct().take(5)
        val mergedExamples = (core.usageExamples + dynamicExamples).distinctBy { it.first }.take(4)

        return core.copy(
            keyRulesCs = mergedRules,
            usageExamples = mergedExamples
        )
    }

    private fun englishGuide(topic: GrammarTopic, level: CefrLevel): GrammarStudyGuide = when (topic) {
        GrammarTopic.TENSES -> when (level) {
            CefrLevel.A1 -> GrammarStudyGuide(
                titleCs = "Přítomný prostý čas a sloveso 'to be' (A1)",
                overviewCs = "Na začátku se držíme výhradně přítomného času. Sloveso 'to be' se mění podle osoby (I am, you are, he/she is), zatímco u ostatních sloves přidáváme koncovku -s pouze ve 3. osobě (he/she/it).",
                keyRulesCs = listOf(
                    "Sloveso 'to be': I am • you/we/they are • he/she/it is.",
                    "Běžná slovesa v přítomném čase: I/you/we/they want • he/she/it wants.",
                    "Zápor a otázka: don't / do (I, you, we, they) vs. doesn't / does (he, she, it) + základní tvar bez -s."
                ),
                usageExamples = listOf(
                    "She drinks water every morning." to "Ona pije vodu každé ráno. (3. osoba má -s)",
                    "He doesn't want coffee today." to "On dnes nechce kávu. (po doesn't mizí -s)"
                )
            )
            CefrLevel.A2 -> GrammarStudyGuide(
                titleCs = "Minulý čas vs. Budoucí čas (A2)",
                overviewCs = "Ukončené události v minulosti (yesterday, last week) popisujeme minulým časem prostým. Plány do budoucna tvoříme vazbou 'be going to', okamžitá rozhodnutí a sliby pak pomocí 'will'.",
                keyRulesCs = listOf(
                    "Minulost pravidelná (-ed: worked) a nepravidelná (bought, drank, saw).",
                    "V otázce a záporu s 'Did / Didn't' se významové sloveso vrací do základu (Did you buy?).",
                    "Budoucnost: 'I will' (okamžité rozhodnutí) vs. 'I am going to' (předem promyšlený plán)."
                ),
                usageExamples = listOf(
                    "Yesterday I bought a train ticket." to "Včera jsem koupil jízdenku na vlak.",
                    "Tomorrow I am going to work from home." to "Zítra se chystám pracovat z domova."
                )
            )
            CefrLevel.B1 -> GrammarStudyGuide(
                titleCs = "Předpřítomný čas a 'used to' (B1)",
                overviewCs = "Předpřítomný čas (have/has + 3. tvar) spojuje minulost s přítomností — životní zkušenosti nebo děj trvající dodnes. Bývalé zvyky, které už neplatí, vyjadřuje 'used to'.",
                keyRulesCs = listOf(
                    "'For' udává délku trvání (for five years), 'since' přesný začátek (since 2021).",
                    "Pro konkrétní ukončený čas v minulosti (yesterday, in 2020) použij vždy Past Simple.",
                    "'Used to + infinitiv' = dříve jsem pravidelně něco dělal, teď už ne."
                ),
                usageExamples = listOf(
                    "She has worked here for five years." to "Pracuje tu už pět let.",
                    "I used to drink only coffee, now I prefer tea." to "Dřív jsem pil jen kávu, teď dávám přednost čaji."
                )
            )
            CefrLevel.B2 -> GrammarStudyGuide(
                titleCs = "Předminulý čas a trpný rod (B2)",
                overviewCs = "Předminulý čas (had + 3. tvar) označuje děj, který nastal ještě dříve než jiný minulý moment. Trpný rod zdůrazňuje samotný výsledek či objekt děje.",
                keyRulesCs = listOf(
                    "Past Perfect: When I arrived, the train had already left.",
                    "Trpný rod (Passive): be (v příslušném čase) + 3. tvar slovesa.",
                    "Posun časů v nepřímé řeči po minulém slovese (told me she had seen...)."
                ),
                usageExamples = listOf(
                    "When we reached the gate, the plane had taken off." to "Když jsme došli k bráně, letadlo už vzlétlo.",
                    "The agreement was signed yesterday." to "Dohoda byla podepsána včera."
                )
            )
            CefrLevel.C1, CefrLevel.C2 -> GrammarStudyGuide(
                titleCs = "Inverze, subjunktiv a předbudoucí čas (${level.code})",
                overviewCs = "Na úrovních C1–C2 dodávají projevu přesnost a formální styl obrácený slovosled (inverze po záporných výrazech), subjunktiv a děj dokončený před budoucím milníkem.",
                keyRulesCs = listOf(
                    "Po 'Never / Seldom / On no account' na začátku věty obracíme podmět a pomocné sloveso.",
                    "Formální doporučení (insist that, suggest that) užívá holý infinitiv (that the report be submitted).",
                    "Budoucí předbudoucí čas (will have + 3. tvar) popisuje stav k určitému datu v budoucnu."
                ),
                usageExamples = listOf(
                    "Never have I seen such a reliable schedule." to "Nikdy jsem neviděl tak spolehlivý jízdní řád.",
                    "By next June, she will have finished the project." to "Do příštího června projekt dokončí."
                )
            )
        }
        GrammarTopic.ARTICLES -> GrammarStudyGuide(
            titleCs = "Členy a počitatelnost (${level.code})",
            overviewCs = "Neurčitý člen 'a / an' označuje jednu blíže neurčenou věc (podle výslovnosti počáteční hlásky), 'the' konkrétní či již zmíněnou věc a nulový člen obecné pojmy a nepočitatelná jména.",
            keyRulesCs = listOf(
                "'a' před vyslovenou souhláskou (a ticket, a university /juː/), 'an' před samohláskou (an electric train, an hour).",
                "'the' pro konkrétní věc, o které oba víme, nebo jedinečné pojmy.",
                "Nepočitatelná podstatná jména (water, advice, luggage, patience) nemají 'a/an' ani množné -s."
            ),
            usageExamples = listOf(
                "I want an electric car and a coffee." to "Chci elektrické auto a jednu kávu.",
                "Advice is always welcome." to "Rada je vždy vítaná. (nepočitatelné, bez členu)"
            )
        )
        GrammarTopic.PREPOSITIONS -> GrammarStudyGuide(
            titleCs = "Předložky místa, času a vazeb (${level.code})",
            overviewCs = "Anglické předložky vyjadřují přesný prostorový či časový vztah: 'at' pro přesný bod, 'on' pro dny a plochy, 'in' pro měsíce, roky a uzavřené prostory.",
            keyRulesCs = listOf(
                "Čas: at 8:00 (hodina) • on Monday (den) • in 2026 / in May (rok, měsíc).",
                "Doprava bez členu: by train, by plane, by car (ale on foot).",
                "Po předložkách stojí sloveso vždy ve tvaru -ing (thank you for helping)."
            ),
            usageExamples = listOf(
                "The train leaves at eight on Monday." to "Vlak odjíždí v osm v pondělí.",
                "Despite the delay, we arrived on time." to "Navzdory zpoždění jsme dorazili včas."
            )
        )
        GrammarTopic.CONDITIONALS -> GrammarStudyGuide(
            titleCs = "Podmínkové věty a časové spojky (${level.code})",
            overviewCs = "Podmínková souvětí jasně rozlišují reálnou budoucnost (1. kondicionál), hypotetickou přítomnost (2. kondicionál) a nezměnitelnou minulost (3. kondicionál).",
            keyRulesCs = listOf(
                "1. reálná: If + přítomný čas, ... will + sloveso (If it rains, I will stay).",
                "2. nereálná v přítomnosti: If + minulý čas, ... would + sloveso (If I had time, I would travel).",
                "3. minulá: If + had + 3. tvar, ... would have + 3. tvar."
            ),
            usageExamples = listOf(
                "If the train arrives on time, I will call you." to "Jestli vlak přijede včas, zavolám ti.",
                "Had we known earlier, we would have taken a bus." to "Kdybychom to věděli dřív, jeli bychom autobusem."
            )
        )
        GrammarTopic.PHRASALS -> GrammarStudyGuide(
            titleCs = "Frázová slovesa, vazby a idiomy (${level.code})",
            overviewCs = "Přirozená mluvená angličtina stojí na frázových slovesech (sloveso + částice), gerundijních vazbách a ustálených obratech.",
            keyRulesCs = listOf(
                "Sloveso + předložka mění význam (put off = odložit, call off = zrušit, turn down = odmítnout).",
                "Po slovesech 'enjoy, avoid, finish' a po vazbě 'look forward to' následuje vždy -ing.",
                "Idiomy neber doslova — vyjadřují obrazný význam celé situace."
            ),
            usageExamples = listOf(
                "We put off the meeting until Friday." to "Odložili jsme schůzku až na pátek.",
                "I look forward to seeing you." to "Těším se, až tě uvidím."
            )
        )
    }

    private fun germanGuide(topic: GrammarTopic, level: CefrLevel): GrammarStudyGuide = when (topic) {
        GrammarTopic.TENSES -> GrammarStudyGuide(
            titleCs = "Německá slovesa, časy a slovosled (${level.code})",
            overviewCs = "Určité sloveso v německé oznamovací větě stojí vždy na 2. místě. Při učení se začíná přítomným časem a tvary podle osob (ich -e, du -st, er/sie -t, wir/sie -en).",
            keyRulesCs = listOf(
                "Přítomný čas: ich trinke, du trinkst, er/sie trinkt, wir/sie trinken.",
                "Minulost (Perfektum) tvoří pomocné haben/sein na 2. místě a příčestí na konci věty.",
                "Budoucnost tvoří 'werden' na 2. místě + infinitiv na samém konci věty."
            ),
            usageExamples = listOf(
                "Heute trinke ich Tee." to "Dnes piju čaj. (sloveso na 2. místě)",
                "Morgen werde ich nach Prag fahren." to "Zítra pojedu do Prahy."
            )
        )
        GrammarTopic.ARTICLES -> GrammarStudyGuide(
            titleCs = "Rody a členy der / die / das (${level.code})",
            overviewCs = "Každé německé podstatné jméno má rod (der mužský, die ženský, das střední) a píše se vždy s velkým písmenem. V 4. pádě (koho/co) se mění mužský člen 'der -> den / einen'.",
            keyRulesCs = listOf(
                "Podstatná jména se píší vždy s velkým písmenem (der Kaffee, das Wasser).",
                "4. pád mužského rodu: Ich möchte einen Kaffee / den Zug.",
                "Ženský a střední rod zůstávají ve 4. pádě beze změny (die Rechnung, das Ticket)."
            ),
            usageExamples = listOf(
                "Ich habe einen Freund in München." to "Mám kamaráda v Mnichově.",
                "Das Wasser ist kalt." to "Ta voda je studená."
            )
        )
        else -> GrammarStudyGuide(
            titleCs = "${topic.czechTitle} v němčině (${level.code})",
            overviewCs = "Klíčovým principem německé stavby věty jsou pevné předložkové pády (mit/bei/von/zu + 3. pád, für/ohne/durch + 4. pád) a spojky odsouvající sloveso na konec (weil, obwohl).",
            keyRulesCs = listOf(
                "Po předložkách 'mit, nach, von, zu' následuje vždy 3. pád (mit dem Zug).",
                "Po vedlejších spojkách 'weil, obwohl, dass' putuje určité sloveso až na konec věty.",
                "Předložka 'für' (pro) se pojí vždy se 4. pádem."
            ),
            usageExamples = listOf(
                "Ich fahre mit dem Zug, obwohl es regnet." to "Jedu vlakem, ačkoli prší.",
                "Das Ticket ist für dich." to "Ta jízdenka je pro tebe."
            )
        )
    }

    private fun spanishGuide(topic: GrammarTopic, level: CefrLevel): GrammarStudyGuide = when (topic) {
        GrammarTopic.TENSES -> GrammarStudyGuide(
            titleCs = "Španělská slovesa a rozlišení časů (${level.code})",
            overviewCs = "Španělská slovesa mají výrazné osobní koncovky, takže zájmeno (yo, tú) často ani nemusíme vyslovit. Pro 'být' rozlišujeme trvalou vlastnost ('ser') a polohu či momentální stav ('estar').",
            keyRulesCs = listOf(
                "Přítomný čas -er/-ir/-ar: yo -o, tú -es/-as, él/ella -e/-a, nosotros -emos/-amos.",
                "Ser (trvalé vlastnosti, profese) vs. Estar (místo, nálada, momentální stav).",
                "Blízká budoucnost: 'ir a + infinitiv' (Voy a beber té = Budu pít čaj)."
            ),
            usageExamples = listOf(
                "Soy de Praga, pero estoy en Madrid." to "Jsem z Prahy, ale teď jsem v Madridu.",
                "Mañana voy a trabajar en la oficina." to "Zítra budu pracovat v kanceláři."
            )
        )
        else -> GrammarStudyGuide(
            titleCs = "${topic.czechTitle} ve španělštině (${level.code})",
            overviewCs = "Španělské členy rozlišují rod a číslo (el/los mužský, la/las ženský). Záporné slovo 'no' stojí vždy přímo před slovesem.",
            keyRulesCs = listOf(
                "Členy: el / un (mužský j. č.), la / una (ženský j. č.).",
                "Výjimka pro výslovnost: 'el agua' je ženského rodu, ale má 'el' před přízvučným a-.",
                "Zápor: 'No quiero café' (stačí jedno 'no' přímo před slovesem)."
            ),
            usageExamples = listOf(
                "Quiero el agua fría, por favor." to "Chci studenou vodu, prosím.",
                "No tengo tiempo hoy." to "Dnes nemám čas."
            )
        )
    }

    private fun frenchGuide(topic: GrammarTopic, level: CefrLevel): GrammarStudyGuide = when (topic) {
        GrammarTopic.TENSES -> GrammarStudyGuide(
            titleCs = "Francouzská slovesa, zápor a časy (${level.code})",
            overviewCs = "Základní francouzská slovesa (être, avoir, aller, vouloir) se v přítomném čase časují nepravidelně. Zápor obklopuje sloveso ze dvou stran jako kleště: ne ... pas.",
            keyRulesCs = listOf(
                "Zápor: 'Je ne bois pas' (před samohláskou zkrácené n' -> Je n'ai pas).",
                "Blízká budoucnost (futur proche): aller + infinitiv (Je vais boire = Budu pít).",
                "Složená minulost (passé composé): avoir/être + příčestí (Hier, j'ai bu un café)."
            ),
            usageExamples = listOf(
                "Je ne veux pas de café aujourd'hui." to "Dnes nechci kávu.",
                "Demain, je vais aller à la gare." to "Zítra půjdu na nádraží."
            )
        )
        else -> GrammarStudyGuide(
            titleCs = "${topic.czechTitle} ve francouzštině (${level.code})",
            overviewCs = "Ve francouzštině se před samohláskou nebo němým h členy zkracují apostrofem (l'eau, l'hôtel, l'ami). Každé podstatné jméno nese rod le nebo la.",
            keyRulesCs = listOf(
                "Elize apostrofem: le / la + samohláska -> l' (l'eau, l'hôtel).",
                "Spojení předložek: à + le = au (Je vais au bureau).",
                "Dělivý člen du / de la / de l' pro neurčité množství jídla a pití (du pain, de l'eau)."
            ),
            usageExamples = listOf(
                "Je voudrais du pain et de l'eau." to "Chtěl bych chléb a vodu.",
                "L'hôtel est près de la gare." to "Hotel je blízko nádraží."
            )
        )
    }

    private fun italianGuide(topic: GrammarTopic, level: CefrLevel): GrammarStudyGuide = when (topic) {
        GrammarTopic.TENSES -> GrammarStudyGuide(
            titleCs = "Italská slovesa a časy (${level.code})",
            overviewCs = "Italská slovesa nesou jasnou osobní koncovku (io -o, tu -i, lui/lei -a/-e, noi -iamo), zájmena proto běžně vynecháváme. Zápor tvoří krátké 'non' před slovesem.",
            keyRulesCs = listOf(
                "Přítomný čas: bevo, bevi, beve, beviamo, bevete, bevono.",
                "Zápor: 'Non' stojí vždy přímo před slovesem (Non bevo caffè).",
                "Budoucnost (Futuro semplice): berrò, andrò, avrò."
            ),
            usageExamples = listOf(
                "Oggi bevo l'acqua, non il caffè." to "Dnes piju vodu, ne kávu.",
                "Domani andrò in ufficio in treno." to "Zítra pojedu do kanceláře vlakem."
            )
        )
        else -> GrammarStudyGuide(
            titleCs = "${topic.czechTitle} v italštině (${level.code})",
            overviewCs = "Italština rozlišuje určitý člen il / lo / l' / la podle počátečního písmene a rodu podstatného jména.",
            keyRulesCs = listOf(
                "il (běžný mužský rod: il caffè, il treno), lo (před s+souhl., z: lo zaino).",
                "l' před samohláskou v obou rodech (l'acqua, l'amico, l'ufficio).",
                "la pro ženský rod před souhláskou (la farmacia)."
            ),
            usageExamples = listOf(
                "Vorrei il biglietto e l'acqua fresca." to "Chtěl bych jízdenku a čerstvou vodu.",
                "La farmacia è vicina all'albergo." to "Lékárna je blízko hotelu."
            )
        )
    }
}
