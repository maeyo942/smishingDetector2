package com.smishing.detector.model

/**
 * On-device language detector using vocabulary-based heuristics.
 * Detects Swahili (sw), English (en), and French (fr) from SMS text content.
 * No external API required — all detection happens locally using word frequency matching.
 */
object LanguageDetector {

    data class LanguageResult(
        val languageCode: String,  // "sw", "en", "fr"
        val languageName: String,  // "Swahili", "English", "French"
        val flagEmoji: String,     // 🇹🇿, 🇬🇧, 🇫🇷
        val confidence: Float      // 0.0–1.0
    )

    // Common Swahili words and phrases (including scam-specific vocabulary)
    private val swahiliWords = setOf(
        "habari", "yako", "rafiki", "kesho", "asante", "tafadhali", "ndio", "hapana",
        "karibu", "sana", "kwenye", "namba", "hii", "hiyo", "pesa", "tuma", "tumia",
        "pokea", "simu", "watoto", "mama", "baba", "nyumba", "kazi", "siku",
        "leo", "jana", "wiki", "mwezi", "mwaka", "shule", "duka", "soko",
        "chakula", "maji", "safari", "nafasi", "jina", "nchi", "mtu", "watu",
        "mtoto", "barua", "pepe", "ujumbe", "salamu", "shukuru", "omba",
        "naomba", "nimepata", "nitakuja", "nipigie", "unipigie", "nitumie",
        "unitumie", "mpesa", "airtel", "vodacom", "tigo", "halotel",
        "shilingi", "milioni", "elfu", "laki", "mkopo", "bima",
        "serikali", "polisi", "hospitali", "daktari", "mwalimu",
        "jiunge", "hongera", "umeshinda", "tuzo", "zawadi", "bure",
        "haraka", "sasa", "hapa", "pale", "kule", "ndani", "nje",
        "juu", "chini", "kabla", "baada", "wakati", "kama", "lakini",
        "pia", "pamoja", "kila", "yote", "hata", "bado", "tayari",
        "kweli", "ndiyo", "labda", "pengine", "lazima", "inabidi",
        "ninakupenda", "nakupenda", "maisha", "moyo", "upendo",
        "itume", "kafala", "biashara", "kilimo", "ufugaji",
        "freemason", "matajiri", "wakala", "kupokea", "kutuma",
        "xorry", "xhida", "xaidie", "nitakurefund", "nikifika",
        "nitatuma", "nimeshindwa", "tatizo", "msaada", "fedha",
        "hela", "piga", "wasiliana", "kujiunga", "ongea",
        "nimekutumia", "nimetuma", "unaweza", "tuweze", "tungependa",
        "tunaomba", "tunahitaji", "tutaonana", "tuelezane", "ninakuomba"
    )

    // Common English words
    private val englishWords = setOf(
        "the", "and", "for", "are", "but", "not", "you", "all", "can", "had",
        "her", "was", "one", "our", "out", "day", "get", "has", "him", "his",
        "how", "its", "may", "new", "now", "old", "see", "way", "who", "did",
        "let", "say", "she", "too", "use", "been", "call", "come", "each",
        "make", "like", "long", "look", "many", "over", "such", "take", "than",
        "them", "then", "time", "very", "when", "will", "with", "have", "this",
        "from", "they", "been", "some", "what", "your", "about", "would", "there",
        "their", "which", "could", "other", "after", "think", "also", "back",
        "into", "year", "just", "know", "more", "only", "than", "that",
        "free", "win", "winner", "prize", "claim", "congratulations", "selected",
        "urgent", "click", "link", "reward", "offer", "cash", "money",
        "text", "send", "reply", "call", "contact", "apply",
        "hello", "please", "thank", "thanks", "sorry", "okay",
        "good", "great", "nice", "love", "miss", "tonight", "tomorrow",
        "today", "yesterday", "morning", "evening", "night",
        "coming", "going", "want", "need", "help", "work",
        "home", "phone", "message", "dinner", "lunch",
        "credit", "account", "bank", "payment", "subscription",
        "update", "verify", "confirm", "security", "access",
        "password", "login", "expire", "suspended", "locked"
    )

    // Common French words
    private val frenchWords = setOf(
        "les", "des", "une", "est", "que", "qui", "dans", "pour", "pas", "sur",
        "sont", "avec", "tout", "mais", "plus", "elle", "nous", "vous", "ils",
        "elles", "leur", "cette", "ces", "mon", "ton", "son", "mes", "tes", "ses",
        "notre", "votre", "aussi", "bien", "peut", "fait", "dire", "comme",
        "quand", "chez", "entre", "autre", "avoir", "faire", "aller", "voir",
        "venir", "savoir", "pouvoir", "vouloir", "devoir", "falloir",
        "encore", "aussi", "moins", "alors", "rien", "jamais", "toujours",
        "souvent", "depuis", "avant", "après", "pendant", "sans",
        "merci", "bonjour", "bonsoir", "salut", "excusez", "pardon",
        "oui", "non", "peut-être", "bienvenue", "cher", "chère",
        "félicitations", "gagné", "prix", "récompense", "gratuit",
        "cliquez", "lien", "urgent", "appelez", "envoyez", "répondez",
        "compte", "banque", "paiement", "crédit", "euro", "euros",
        "argent", "somme", "montant", "offre", "promotion",
        "bonne", "journée", "demain", "aujourd", "hier", "matin", "soir",
        "nuit", "semaine", "mois", "année", "maintenant",
        "ami", "amie", "famille", "maison", "travail", "téléphone",
        "message", "appel", "droit", "recevoir", "envoyer",
        "sélectionné", "choisi", "chance", "gagnant", "valide",
        "réclamer", "contacter", "appeler", "numéro", "code"
    )

    /**
     * Detect the language of the given text.
     * Returns the most likely language based on word frequency matching.
     */
    fun detect(text: String): LanguageResult {
        if (text.isBlank()) {
            return LanguageResult("en", "English", "🇬🇧", 0.5f)
        }

        val words = text.lowercase()
            .replace(Regex("[^a-zà-ÿ\\s'-]"), " ")
            .split(Regex("\\s+"))
            .filter { it.length > 1 }

        if (words.isEmpty()) {
            return LanguageResult("en", "English", "🇬🇧", 0.5f)
        }

        val totalWords = words.size.toFloat()

        val swHits = words.count { it in swahiliWords }
        val enHits = words.count { it in englishWords }
        val frHits = words.count { it in frenchWords }

        val swScore = swHits / totalWords
        val enScore = enHits / totalWords
        val frScore = frHits / totalWords

        // Determine the best match
        return when {
            swScore >= enScore && swScore >= frScore && swHits > 0 -> {
                LanguageResult("sw", "Swahili", "\uD83C\uDDF9\uD83C\uDDFF", swScore.coerceAtMost(1f))
            }
            frScore > enScore && frHits > 0 -> {
                LanguageResult("fr", "French", "\uD83C\uDDEB\uD83C\uDDF7", frScore.coerceAtMost(1f))
            }
            else -> {
                LanguageResult("en", "English", "\uD83C\uDDEC\uD83C\uDDE7", enScore.coerceIn(0.5f, 1f))
            }
        }
    }

    /**
     * Get the flag emoji for a language code.
     */
    fun getFlagEmoji(languageCode: String): String {
        return when (languageCode) {
            "sw" -> "\uD83C\uDDF9\uD83C\uDDFF"
            "fr" -> "\uD83C\uDDEB\uD83C\uDDF7"
            "en" -> "\uD83C\uDDEC\uD83C\uDDE7"
            else -> "\uD83C\uDF10"  // globe emoji for unknown
        }
    }

    /**
     * Get the human-readable language name for a language code.
     */
    fun getLanguageName(languageCode: String): String {
        return when (languageCode) {
            "sw" -> "Swahili"
            "fr" -> "French"
            "en" -> "English"
            else -> "Unknown"
        }
    }
}
