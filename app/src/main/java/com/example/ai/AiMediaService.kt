package com.example.ai

import android.util.Log
import com.example.model.MediaItem
import com.google.firebase.Firebase
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.generationConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.withTimeout

private const val TAG = "AiMediaService"

sealed interface AiResult {
    data object Idle : AiResult
    data object Loading : AiResult
    data class Success(val text: String, val badges: List<String> = emptyList()) : AiResult
    data class Error(val message: String) : AiResult
}

class AiMediaService {

    private val model by lazy {
        Firebase.ai.generativeModel(
            modelName = "gemini-3.8-flash",
            generationConfig = generationConfig {
                temperature = 0.7f
                topK = 40
                topP = 0.95f
            }
        )
    }

    // 1. Analyze 4K Media Specs, Cinematography, and Wallpaper Suitability
    suspend fun analyzeMediaCinematics(item: MediaItem, isArabic: Boolean): AiResult {
        return try {
            val prompt = if (isArabic) {
                """
                أنت خبير تصوير سينمائي ومخرج محترف بدقة 4K و 8K.
                قم بتحليل هذا المحتوى بدقة:
                - العنوان: ${item.titleAr} (${item.title})
                - الوصف: ${item.descriptionAr}
                - النوع: ${item.type.titleAr}
                - الفئة: ${item.category.titleAr}
                - الدقة ومعدل الإطارات: ${item.resolution} (${item.fps} FPS)
                - الكاميرا والعدسة: ${item.cameraSpecs}
                - إعدادات التصوير: ${item.aperture} | ${item.shutterSpeed} | ${item.iso} | معدل البت: ${item.bitrate}
                
                قدم تقريراً مختصراً وملهماً يتضمن:
                1. تقييم جودة الإضاءة وتدرج الألوان (Color Grading).
                2. نصيحة للمصور أو المشاهد للاستمتاع بأعلى جودة.
                3. تقييم ملاءمتها كخلفية شاشة هاتف OLED/AMOLED (من 10/10).
                4. الهاشتاجات المقترحة لتيك توك وريلز.
                تكلم بأسلوب احترافي وعصري بالعربية.
                """.trimIndent()
            } else {
                """
                You are an award-winning cinematographer and 8K/4K display tech expert.
                Analyze this media piece:
                - Title: ${item.title}
                - Type: ${item.type.name} (${item.resolution})
                - Camera & Lens: ${item.cameraSpecs}
                - Exposure Settings: ${item.aperture}, ${item.shutterSpeed}, ${item.iso}, Bitrate: ${item.bitrate}
                - Category: ${item.category.name}
                
                Provide a crisp professional critique:
                1. Dynamic range and color grading breakdown.
                2. AMOLED screen suitability score (out of 10).
                3. Pro tip for viewing/downloading in master resolution.
                4. Top viral TikTok/Reels hashtags.
                """.trimIndent()
            }

            val response = withTimeout(60_000L) {
                model.generateContent(prompt)
            }

            val text = response.text
            if (!text.isNullOrBlank()) {
                AiResult.Success(text)
            } else {
                AiResult.Error("لم يتمكن النموذج من إنتاج التحليل.")
            }
        } catch (e: TimeoutCancellationException) {
            Log.e(TAG, "AI Generation timed out", e)
            AiResult.Error("استغرق التحليل وقتاً أطول من المعتاد. يرجى المحاولة مرة أخرى.")
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e(TAG, "AI Generation failed", e)
            AiResult.Error(e.localizedMessage ?: "حدث خطأ أثناء الاتصال بخدمة الذكاء الاصطناعي.")
        }
    }

    // 2. Generate Creative 4K TikTok Captions & Moroccan Audio Suggestions
    suspend fun generateViralCaption(item: MediaItem, isArabic: Boolean): AiResult {
        return try {
            val prompt = if (isArabic) {
                """
                أنت صانع محتوى محترف على تيك توك وريلز متخصص في الفيديوهات والصور فائقة الجودة 4K/8K.
                اكتب كابشن جذاب وعصري جداً لهذا المحتوى:
                - العنوان: ${item.titleAr}
                - الفئة: ${item.category.titleAr}
                - الموسيقى: ${item.soundTrack}
                
                المطلوب:
                1. جملة افتتاحية تخطف الأنظار في أول ثانيتين (Hook).
                2. كابشن حماسي بالعربية المعاصرة مع لمسة مغربية راقية إذا ناسب ذلك.
                3. دعوة للتفاعل (CTA) مثل "احفظ الفيديو لخلفية شاشتك بدقة 4K".
                4. أفضل 5 هاشتاجات ريج للتيك توك.
                """.trimIndent()
            } else {
                """
                Create a high-engagement viral TikTok/Reels caption for this 4K asset:
                - Title: ${item.title}
                - Category: ${item.category.name}
                - Audio: ${item.soundTrack}
                
                Include:
                1. Scroll-stopping hook.
                2. Engaging body copy.
                3. Call to Action ("Save in 4K for your lockscreen").
                4. Top 5 viral hashtags.
                """.trimIndent()
            }

            val response = withTimeout(60_000L) {
                model.generateContent(prompt)
            }

            val text = response.text
            if (!text.isNullOrBlank()) {
                AiResult.Success(text)
            } else {
                AiResult.Error("لم يتم استلام نص من الذكاء الاصطناعي.")
            }
        } catch (e: TimeoutCancellationException) {
            Log.e(TAG, "AI Generation timed out", e)
            AiResult.Error("انتهت مهلة طلب الكابشن.")
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e(TAG, "AI Generation failed", e)
            AiResult.Error(e.localizedMessage ?: "فشل إنشاء الكابشن.")
        }
    }

    // 3. Smart Curated Search & Mood Recommendation
    suspend fun recommendMediaByMood(moodQuery: String, isArabic: Boolean): AiResult {
        return try {
            val prompt = if (isArabic) {
                """
                المستخدم يبحث في معرض Lumina 4K عن صور أو فيديوهات تناسب هذا المزاج أو الطلب:
                "$moodQuery"
                
                أنت المساعد الذكي للمعرض:
                - اقترح للمستخدم أنسب فئة للبحث (مناظر طبيعية، بورتريه، فيديو موسيقي، سينمائي، نيون، ماكرو).
                - اقترح أفضل نمط ألوان وإعدادات شاشة (AMOLED, HDR, 60FPS).
                - اكتب نصيحة ملهمة لكيفية الاستمتاع بهذا المزاج عبر الشاشة.
                اجعل الإجابة ودودة ومباشرة ومقسمة بنقاط واضحة.
                """.trimIndent()
            } else {
                """
                User is looking for 4K media in Lumina 4K matching this mood:
                "$moodQuery"
                
                Recommend:
                1. The best matching category (Landscapes, Portraits, Music Videos, Cinematic, Cyberpunk, Wildlife).
                2. Optimal display profile (AMOLED dark, High Dynamic Range, 60fps).
                3. Quick inspirational viewing tip.
                """.trimIndent()
            }

            val response = withTimeout(60_000L) {
                model.generateContent(prompt)
            }

            val text = response.text
            if (!text.isNullOrBlank()) {
                AiResult.Success(text)
            } else {
                AiResult.Error("لم يتمكن المساعد من اقتراح المحتوى.")
            }
        } catch (e: TimeoutCancellationException) {
            Log.e(TAG, "AI recommendation timed out", e)
            AiResult.Error("انتهت مهلة التوصية الذكية.")
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e(TAG, "AI recommendation failed", e)
            AiResult.Error(e.localizedMessage ?: "حدث خطأ أثناء التواصل مع الذكاء الاصطناعي.")
        }
    }
}
