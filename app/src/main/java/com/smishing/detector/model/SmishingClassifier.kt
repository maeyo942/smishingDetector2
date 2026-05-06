package com.smishing.detector.model

import android.content.Context
import android.util.Log
import com.google.gson.Gson
import com.google.gson.annotations.SerializedName
import kotlin.math.exp
import kotlin.math.ln
import kotlin.math.sqrt

data class ModelData(
    @SerializedName("vocabulary")     val vocabulary: Map<String, Int>,
    @SerializedName("idf")            val idf: List<Double>,
    @SerializedName("feature_names")  val featureNames: List<String>,
    @SerializedName("coef")           val coef: List<Double>,
    @SerializedName("intercept")      val intercept: Double,
    @SerializedName("ngram_range")    val ngramRange: List<Int>,
    @SerializedName("max_features")   val maxFeatures: Int
)

data class PredictionResult(
    val isScam: Boolean,
    val confidence: Float,
    val label: String,
    val detectedLanguage: String = "unknown",
    val languageFlag: String = "\uD83C\uDF10"
)

class SmishingClassifier(private val context: Context) {

    private var modelData: ModelData? = null
    var isLoaded = false
        private set

    companion object {
        private const val TAG = "SmishingClassifier"
        private const val MODEL_FILE = "smishing_model.json"
        private const val SCAM_THRESHOLD = 0.5f
    }

    fun load(): Boolean {
        return try {
            val json = context.assets.open(MODEL_FILE).bufferedReader().use { it.readText() }
            modelData = Gson().fromJson(json, ModelData::class.java)
            isLoaded = true
            Log.d(TAG, "Model loaded. Vocab size: ${modelData?.vocabulary?.size}")
            true
        } catch (e: Exception) {
            Log.e(TAG, "Failed to load model: ${e.message}", e)
            false
        }
    }

    fun predict(smsText: String): PredictionResult {
        // Detect language regardless of model state
        val langResult = LanguageDetector.detect(smsText)

        if (!isLoaded || modelData == null) {
            return PredictionResult(
                isScam = false,
                confidence = 0f,
                label = "UNKNOWN",
                detectedLanguage = langResult.languageCode,
                languageFlag = langResult.flagEmoji
            )
        }

        val model = modelData!!
        val cleaned = cleanText(smsText)
        val tokens = tokenize(cleaned)
        val ngrams = extractNgrams(tokens, model.ngramRange[0], model.ngramRange[1])

        // Build raw term frequency map
        val tf = mutableMapOf<Int, Double>()
        for (ngram in ngrams) {
            val idx = model.vocabulary[ngram] ?: continue
            tf[idx] = (tf[idx] ?: 0.0) + 1.0
        }

        if (tf.isEmpty()) {
            // No known tokens → predict safe
            return PredictionResult(
                isScam = false,
                confidence = 0.5f,
                label = "SAFE",
                detectedLanguage = langResult.languageCode,
                languageFlag = langResult.flagEmoji
            )
        }

        // Compute L2 norm for TF-IDF normalisation
        var sumSq = 0.0
        for ((idx, rawTf) in tf) {
            if (idx < model.idf.size) {
                val v = (1.0 + ln(rawTf)) * model.idf[idx]
                sumSq += v * v
            }
        }
        val norm = sqrt(sumSq)

        // Build normalised TF-IDF vector and compute dot product
        var score = model.intercept
        for ((idx, rawTf) in tf) {
            if (idx < model.idf.size && idx < model.coef.size) {
                val tfidf = if (norm > 0) ((1.0 + ln(rawTf)) * model.idf[idx]) / norm else 0.0
                score += tfidf * model.coef[idx]
            }
        }

        val prob = sigmoid(score).toFloat()
        val isScam = prob >= SCAM_THRESHOLD

        return PredictionResult(
            isScam = isScam,
            confidence = if (isScam) prob else 1f - prob,
            label = if (isScam) "SCAM" else "SAFE",
            detectedLanguage = langResult.languageCode,
            languageFlag = langResult.flagEmoji
        )
    }

    private fun cleanText(text: String): String {
        var t = text.lowercase()
        t = t.replace(Regex("\\d{10,}"), "phonenumber")
        t = t.replace(Regex("http\\S+"), "url")
        t = t.replace(Regex("\\s+"), " ")
        return t.trim()
    }

    private fun tokenize(text: String): List<String> =
        text.split(Regex("[\\s,!?;:()\\.]+")).filter { it.isNotBlank() }

    private fun extractNgrams(tokens: List<String>, minN: Int, maxN: Int): List<String> {
        val result = mutableListOf<String>()
        for (n in minN..maxN) {
            for (i in 0..tokens.size - n) {
                result.add(tokens.subList(i, i + n).joinToString(" "))
            }
        }
        return result
    }

    private fun sigmoid(x: Double): Double = 1.0 / (1.0 + exp(-x))
}
