package com.example.data.repository

import com.example.BuildConfig
import com.example.data.api.Content
import com.example.data.api.GenerateContentRequest
import com.example.data.api.GenerationConfig
import com.example.data.api.Part
import com.example.data.api.RetrofitClient
import com.example.data.db.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.withContext

class AppRepository(private val db: AppDatabase) {

    private val localExperienceDao = db.localExperienceDao()
    private val bookedExperienceDao = db.bookedExperienceDao()
    private val smartTripDao = db.smartTripDao()
    private val surpriseTripDao = db.surpriseTripDao()
    private val giftDao = db.giftDao()

    // --- Local Experiences ---
    val allExperiences: Flow<List<LocalExperience>> = localExperienceDao.getAllExperiences()
    suspend fun insertExperience(experience: LocalExperience) = withContext(Dispatchers.IO) {
        localExperienceDao.insertExperience(experience)
    }

    // --- Bookings ---
    val allBookings: Flow<List<BookedExperience>> = bookedExperienceDao.getAllBooked()
    suspend fun insertBooking(booking: BookedExperience) = withContext(Dispatchers.IO) {
        bookedExperienceDao.insertBooking(booking)
    }

    // --- Smart Trips ---
    val allSmartTrips: Flow<List<SmartTrip>> = smartTripDao.getAllTrips()
    suspend fun insertSmartTrip(trip: SmartTrip) = withContext(Dispatchers.IO) {
        smartTripDao.insertTrip(trip)
    }

    // --- Surprise Trips ---
    val allSurpriseTrips: Flow<List<SurpriseTrip>> = surpriseTripDao.getAllSurpriseTrips()
    suspend fun insertSurpriseTrip(trip: SurpriseTrip) = withContext(Dispatchers.IO) {
        surpriseTripDao.insertSurpriseTrip(trip)
    }
    suspend fun unlockSurpriseTrip(id: Int) = withContext(Dispatchers.IO) {
        db.surpriseTripDao().unlockTrip(id)
    }

    // --- Gifts ---
    val allGifts: Flow<List<Gift>> = giftDao.getAllGifts()
    suspend fun insertGift(gift: Gift) = withContext(Dispatchers.IO) {
        giftDao.insertGift(gift)
    }

    // --- Gemini API Trip Generator ---
    suspend fun generateSmartTripPlan(
        budget: Double,
        peopleCount: Int,
        durationDays: Int,
        tripType: String,
        preferredActivities: String = "",
        accommodationType: String = "",
        dietaryRestrictions: String = "",
        physicalLevel: String = ""
    ): SmartTripPlanResult = withContext(Dispatchers.IO) {
        val apiKey = BuildConfig.GEMINI_API_KEY
        if (apiKey.isEmpty() || apiKey == "MY_GEMINI_API_KEY") {
            // Graceful fallback for offline / missing key
            return@withContext getLocalFallbackTrip(
                budget, peopleCount, durationDays, tripType,
                preferredActivities, accommodationType, dietaryRestrictions, physicalLevel
            )
        }

        val prompt = """
            أنت خبير ومخطط رحلات سياحية ذكية متميز ومحلي في السعودية. صمم لي برنامجاً سياحياً لرحلة داخل المملكة العربية السعودية بالمواصفات التالية باللغة العربية الفصحى:
            الميزانية الإجمالية المتاحة: $budget ريال سعودي.
            عدد الأشخاص: $peopleCount أشخاص.
            مدة الرحلة: $durationDays أيام.
            نوع وجو الرحلة المفضل: $tripType (مثال: عائلية، مغامرة واستكشاف، استرخاء وطبيعة، ثقافية وتراثية).
            نوع الأنشطة المفضلة: $preferredActivities (مثال: مغامرة، ثقافة، استرخاء).
            نوع الإقامة المفضل: $accommodationType (مثال: فنادق، شقق، بيوت ضيافة).
            القيود الغذائية: $dietaryRestrictions (إن وجدت).
            مستوى النشاط البدني المطلوب: $physicalLevel (مثال: خفيف، متوسط، عالي).
            
            يرجى تقديم تفاصيل الرحلة بدقة وبشكل منظم ومختصر وجميل بالهيكل التالي تماماً (بدون أي مقدمات أو هوامش أو علامات ماركداون معقدة):
            المدينة المقترحة: [اكتب اسم المدينة فقط هنا، مثال: العلا أو أبها أو الطائف أو العلا]
            الفندق المقترح: [اكتب اسم الفندق ووصفاً قصيراً له]
            برنامج الرحلة اليومي:
            [اكتب برنامجاً جميلاً ومفصلاً لليوم الأول، واليوم الثاني، وهكذا بحسب عدد الأيام، مع مراعاة نوع الأنشطة والقيود الغذائية ومستوى النشاط المطلوب...]
            تفصيل التكلفة المتوقعة:
            [اكتب التكلفة المقدرة للسكن، الطعام، الأنشطة، والتنقل...]
            إجمالي التكلفة التقديرية: [اكتب التكلفة الإجمالية التقديرية هنا بالريال]
        """.trimIndent()

        try {
            val request = GenerateContentRequest(
                contents = listOf(Content(parts = listOf(Part(text = prompt)))),
                generationConfig = GenerationConfig(temperature = 0.7f)
            )
            val response = RetrofitClient.service.generateContent(apiKey, request)
            val text = response.candidates?.firstOrNull()?.content?.parts?.firstOrNull()?.text
            if (text != null) {
                parseGeminiTripResponse(text, budget, peopleCount, durationDays, tripType)
            } else {
                getLocalFallbackTrip(
                    budget, peopleCount, durationDays, tripType,
                    preferredActivities, accommodationType, dietaryRestrictions, physicalLevel
                )
            }
        } catch (e: Exception) {
            e.printStackTrace()
            getLocalFallbackTrip(
                budget, peopleCount, durationDays, tripType,
                preferredActivities, accommodationType, dietaryRestrictions, physicalLevel
            )
        }
    }

    suspend fun generateSurpriseTripPlan(
        budget: Double,
        durationDays: Int,
        interests: String
    ): SurpriseTripPlanResult = withContext(Dispatchers.IO) {
        val apiKey = BuildConfig.GEMINI_API_KEY
        if (apiKey.isEmpty() || apiKey == "MY_GEMINI_API_KEY") {
            return@withContext getLocalFallbackSurpriseTrip(budget, durationDays, interests)
        }

        val prompt = """
            أنت خبير رحلات سياحية غامضة ومفاجئة متميز في السعودية. صمم لي برنامجاً سياحياً لرحلة "مفاجئة" داخل المملكة العربية السعودية بالمواصفات التالية باللغة العربية الفصحى:
            الميزانية الإجمالية المتاحة: $budget ريال سعودي.
            مدة الرحلة: $durationDays أيام.
            الاهتمامات الأساسية للمسافر: $interests (مثال: تسلق جبال، جولات تاريخية، غوص وتأمل البحر، تجارب طبخ).
            
            يرجى تقديم تفاصيل الرحلة بدقة وبشكل منظم ومختصر وجميل بالهيكل التالي تماماً (بدون أي مقدمات أو هوامش):
            المدينة المقترحة: [اكتب اسم مدينة سعودية مناسبة جداً للاهتمامات بشكل مفاجئ]
            الفندق المقترح: [اكتب اسم فندق ملائم ومميز في تلك المدينة]
            برنامج الرحلة اليومي:
            [برنامج منظم يومياً، مثلاً اليوم الأول كذا، اليوم الثاني كذا...]
            تفصيل التكلفة المتوقعة:
            [تقدير مبسط للتكاليف]
        """.trimIndent()

        try {
            val request = GenerateContentRequest(
                contents = listOf(Content(parts = listOf(Part(text = prompt)))),
                generationConfig = GenerationConfig(temperature = 0.8f)
            )
            val response = RetrofitClient.service.generateContent(apiKey, request)
            val text = response.candidates?.firstOrNull()?.content?.parts?.firstOrNull()?.text
            if (text != null) {
                parseGeminiSurpriseTripResponse(text, budget, durationDays, interests)
            } else {
                getLocalFallbackSurpriseTrip(budget, durationDays, interests)
            }
        } catch (e: Exception) {
            e.printStackTrace()
            getLocalFallbackSurpriseTrip(budget, durationDays, interests)
        }
    }

    // --- Response Parsers ---
    private fun parseGeminiTripResponse(
        rawText: String,
        budget: Double,
        peopleCount: Int,
        durationDays: Int,
        tripType: String
    ): SmartTripPlanResult {
        var city = ""
        var hotel = ""
        var costEstimate = ""
        val lines = rawText.split("\n")
        
        for (line in lines) {
            if (line.contains("المدينة المقترحة") || line.contains("المدينة:")) {
                city = line.substringAfter(":").replace("[", "").replace("]", "").trim()
            } else if (line.contains("الفندق المقترح") || line.contains("الفندق:")) {
                hotel = line.substringAfter(":").replace("[", "").replace("]", "").trim()
            } else if (line.contains("إجمالي التكلفة") || line.contains("التكلفة التقديرية")) {
                costEstimate = line.substringAfter(":").replace("[", "").replace("]", "").trim()
            }
        }

        if (city.isEmpty()) city = "المدينة السياحية المقترحة"
        if (hotel.isEmpty()) hotel = "فندق محلي فاخر ومميز"
        if (costEstimate.isEmpty()) costEstimate = "حوالي $budget ريال سعودي"

        return SmartTripPlanResult(
            suggestedCity = city,
            hotelName = hotel,
            fullItinerary = rawText,
            totalCostEstimate = costEstimate
        )
    }

    private fun parseGeminiSurpriseTripResponse(
        rawText: String,
        budget: Double,
        durationDays: Int,
        interests: String
    ): SurpriseTripPlanResult {
        var city = ""
        var hotel = ""
        val lines = rawText.split("\n")

        for (line in lines) {
            if (line.contains("المدينة المقترحة") || line.contains("المدينة:")) {
                city = line.substringAfter(":").replace("[", "").replace("]", "").trim()
            } else if (line.contains("الفندق المقترح") || line.contains("الفندق:")) {
                hotel = line.substringAfter(":").replace("[", "").replace("]", "").trim()
            }
        }

        if (city.isEmpty()) city = "مدينة المفاجآت السرية"
        if (hotel.isEmpty()) hotel = "منتجع سري وهادئ"

        return SurpriseTripPlanResult(
            cityName = city,
            hotelName = hotel,
            itinerary = rawText
        )
    }

    // --- Pre-baked Fallbacks ---
    private fun getLocalFallbackTrip(
        budget: Double,
        peopleCount: Int,
        durationDays: Int,
        tripType: String,
        preferredActivities: String,
        accommodationType: String,
        dietaryRestrictions: String,
        physicalLevel: String
    ): SmartTripPlanResult {
        val (city, hotel, itinerary, cost) = when {
            preferredActivities.contains("مغامرة") || tripType.contains("طبيعة") || tripType.contains("استرخاء") || budget < 1500 -> {
                val cityStr = "أبها البهية"
                val hotelStr = if (accommodationType.contains("شقق")) "شقق قصر السحاب الفندقية" else if (accommodationType.contains("بيوت")) "بيت ضيافة عسيري تراثي" else "منتجع السحاب بقمة جبل السودة"
                val costStr = "سكن وتأجير سيارة: ٧٠0 ريال | طعام ومقاهي: ٣٠٠ ريال | فعاليات الحبلة: ٢٠٠ ريال | الإجمالي: ١٢٠٠ ريال"
                val physicalInfo = if (physicalLevel.isNotEmpty()) "\n- مستوى النشاط البدني: $physicalLevel" else ""
                val dietaryInfo = if (dietaryRestrictions.isNotEmpty()) "\n- التوجيهات الغذائية: $dietaryRestrictions" else ""
                val itineraryStr = """
                    المدينة المقترحة: أبها
                    الفندق المقترح: $hotelStr
                    $physicalInfo$dietaryInfo
                    
                    برنامج الرحلة اليومي:
                    اليوم الأول: الوصول والاستقبال، الاستقرار في الإقامة المحددة ($hotelStr) مع إطلالة السحاب الساحرة، ثم جولة مسائية في قرية المفتاحة التشكيلية وتناول العشاء التراثي (مع مراعاة القيود الغذائية إن وجدت).
                    اليوم الثاني: الذهاب مبكراً لقمة جبل السودة، تجربة ركوب التلفريك، وجولة استكشافية أو مسار مشي لمسافات طويلة بحسب مستوى النشاط المطلوب ($physicalLevel) وتناول القهوة السعودية.
                    اليوم الثالث: زيارة قرية رجال ألمع التراثية العريقة، التعرف على طرازها المعماري الفريد ومتاحفها، وشراء الهدايا التذكارية المحلية قبل المغادرة.
                    
                    تفصيل التكلفة المتوقعة:
                    السكن: ٧٠٠ ريال
                    الطعام والترفيه: ٣٠٠ ريال
                    التنقل والأنشطة: ٢٠٠ ريال
                    المجموع المقدر: ١٢٠٠ ريال سعودي
                """.trimIndent()
                Quadruple(cityStr, hotelStr, itineraryStr, costStr)
            }
            preferredActivities.contains("ثقافة") || tripType.contains("ثقافية") || tripType.contains("استكشاف") || budget >= 4000 -> {
                val cityStr = "العلا التاريخية"
                val hotelStr = if (accommodationType.contains("شقق")) "شقق واحة العلا الفندقية" else if (accommodationType.contains("بيوت")) "مزرعة بيت ضيافة ريفي" else "مخيم ديسيرت إكس بقلب الجبال"
                val costStr = "السكن الفاخر: ٢٠٠٠ ريال | جولات الحجر والمقابر: ٦٠٠ ريال | طعام وتنقل: ١٠٠٠ ريال | الإجمالي: ٣٦٠٠ ريال"
                val physicalInfo = if (physicalLevel.isNotEmpty()) "\n- مستوى النشاط البدني: $physicalLevel" else ""
                val dietaryInfo = if (dietaryRestrictions.isNotEmpty()) "\n- التوجيهات الغذائية: $dietaryRestrictions" else ""
                val itineraryStr = """
                    المدينة المقترحة: العلا التاريخية
                    الفندق المقترح: $hotelStr
                    $physicalInfo$dietaryInfo
                    
                    برنامج الرحلة اليومي:
                    اليوم الأول: الوصول للعلا والاستقرار بـ $hotelStr، والاستمتاع بجمال التكوينات الصخرية. في المساء، زيارة صخرة الفيل الشهيرة والاسترخاء تحت النجوم.
                    اليوم الثاني: رحلة إرشادية خاصة إلى موقع "الحِجر" الأثري (مدائن صالح) لمشاهدة المقابر النبطية المنحوتة في الصخر، ثم زيارة دادان وجبل عكمة التاريخي. يتخللها أنشطة ملائمة لمستوى اللياقة المختار ($physicalLevel).
                    اليوم الثالث: جولة في البلدة القديمة وتسوق المنتجات المحلية، وتناول الغداء اللذيذ المتوافق مع شروطكم الغذائية ($dietaryRestrictions)، ثم الاستعداد لرحلة الطيران قبل المساء.
                    
                    تفصيل التكلفة المتوقعة:
                    السكن: ٢٠٠٠ ريال
                    الأنشطة والأدلة: ٦٠٠ ريال
                    الطعام والتنقل: ١٠٠٠ ريال
                    المجموع المقدر: ٣٦٠٠ ريال سعودي
                """.trimIndent()
                Quadruple(cityStr, hotelStr, itineraryStr, costStr)
            }
            else -> {
                val cityStr = "الطائف عروس المصايف"
                val hotelStr = if (accommodationType.contains("شقق")) "شقق الهدا المطلة" else if (accommodationType.contains("بيوت")) "منزل ريفي بوسط المزارع" else "فندق الغزال الجبلي في الهدا"
                val costStr = "السكن: ٨٠٠ ريال | طعام ومطاعم شعبية: ٣٥٠ ريال | تذاكر تلفريك وتلفريك الورد: ٢٥٠ ريال | الإجمالي: ١٤٠٠ ريال"
                val physicalInfo = if (physicalLevel.isNotEmpty()) "\n- مستوى النشاط البدني: $physicalLevel" else ""
                val dietaryInfo = if (dietaryRestrictions.isNotEmpty()) "\n- التوجيهات الغذائية: $dietaryRestrictions" else ""
                val itineraryStr = """
                    المدينة المقترحة: الطائف
                    الفندق المقترح: $hotelStr
                    $physicalInfo$dietaryInfo
                    
                    برنامج الرحلة اليومي:
                    اليوم الأول: الوصول والاستقرار بـ $hotelStr، ثم جولة مسائية في جبل دكا والاستمتاع بالطقس البارد والضباب اللطيف، وتناول عشاء شعبى دافئ متوافق مع نظامكم الغذائي.
                    اليوم الثاني: زيارة مصانع الورد الطائفي التقليدية للتعرف على طريقة التقطير، ثم قضاء فترة الظهر في حديقة الملك فهد الترفيهية والتسوق بوسط البلد التاريخي بمجهود بدني ملائم ($physicalLevel).
                    اليوم الثالث: ركوب تلفريك الهدا وتجربة المغامرات الجبلية والانزلاق، والاستمتاع بوجبة الغداء المطلة على جبال كرا قبل حزم الحقائب للمغادرة.
                    
                    تفصيل التكلفة المتوقعة:
                    السكن: ٨٠٠ ريال
                    الطعام والشراب: ٣٥٠ ريال
                    الأنشطة والتنقل: ٢٥٠ ريال
                    المجموع المقدر: ١٤٠٠ ريال سعودي
                """.trimIndent()
                Quadruple(cityStr, hotelStr, itineraryStr, costStr)
            }
        }

        return SmartTripPlanResult(
            suggestedCity = city,
            hotelName = hotel,
            fullItinerary = itinerary,
            totalCostEstimate = cost
        )
    }

    private fun getLocalFallbackSurpriseTrip(
        budget: Double,
        durationDays: Int,
        interests: String
    ): SurpriseTripPlanResult {
        val (city, hotel, itinerary) = when {
            interests.contains("بحر") || interests.contains("صيد") || interests.contains("غوص") -> {
                val cityStr = "فرسان الحالمة"
                val hotelStr = "فندق شاطئ جزيرة فرسان"
                val itineraryStr = """
                    المدينة المقترحة: جزر فرسان الهادئة
                    الفندق المقترح: منتجع فرسان السياحي
                    
                    برنامج الرحلة اليومي:
                    اليوم الأول: الانتقال بالعبارة البحرية من جازان إلى فرسان، الاستقرار في المنتجع المطل على البحر الأحمر، الاستجمام والاسترخاء مساءً على شاطئ الغدير.
                    اليوم الثاني: رحلة بحرية بالقارب لزيارة غابات المانغروف وجزر الصيد البكر، ممارسة الغوص والسباحة، وتناول سمك الحريد المشوي الطازج على الطريقة الفرسانية.
                    اليوم الثالث: جولة تاريخية تشمل بيت الرفاعي الأثري، قلعة لقمة والقرية القديمة، ثم العودة عبر العبارة باتجاه جازان.
                """.trimIndent()
                Triple(cityStr, hotelStr, itineraryStr)
            }
            interests.contains("تسلق") || interests.contains("طبيعة") || interests.contains("جبال") -> {
                val cityStr = "تنومة الخضراء"
                val hotelStr = "شاليهات المطل الجبلية بتنومة"
                val itineraryStr = """
                    المدينة المقترحة: جبال تنومة والباحة
                    الفندق المقترح: نزل المطل الصخري
                    
                    برنامج الرحلة اليومي:
                    اليوم الأول: الوصول لتنومة الشاهقة، الاستقرار بنزل جبلي بين الضباب، وجولة استكشافية خفيفة في شلال الدهناء والتقاط صور تذكارية.
                    اليوم الثاني: خوض مغامرة هايكنج (مشي جبلي) بصحبة مرشد محلي في جبال منعاء الشاهقة ومصادفة الحياة الفطرية والطيور الجبلية، والاستراحة لتناول القهوة والتمور في الغابة.
                    اليوم الثالث: زيارة سوق السبت الشعبي لشراء العسل العسيري الأصيل والسمن البري قبل توديع الطبيعة الخلابة.
                """.trimIndent()
                Triple(cityStr, hotelStr, itineraryStr)
            }
            else -> {
                val cityStr = "دومة الجندل الأثرية"
                val hotelStr = "فندق الجوف السياحي"
                val itineraryStr = """
                    المدينة المقترحة: دومة الجندل التاريخية بالجوف
                    الفندق المقترح: نزل النخيل التراثي
                    
                    برنامج الرحلة اليومي:
                    اليوم الأول: الوصول لمنطقة الجوف، وزيارة بحيرة دومة الجندل الصناعية بالصحراء والاستمتاع بالألعاب المائية الخفيفة والعشاء المطل على البحيرة.
                    اليوم الثاني: زيارة قلعة مارد الأثرية الشامخة ومسجد عمر بن الخطاب التاريخي ومئذنته الشهيرة الأولى في الإسلام، والتجول في بساتين النخيل والزيتون العتيقة.
                    اليوم الثالث: زيارة أعمدة الرجاجيل التاريخية الغامضة (أقدم مرصد فلكي بالمنطقة)، وتذوق وتسوّق حلوة الجوف وزيت الزيتون البكر قبل المغادرة.
                """.trimIndent()
                Triple(cityStr, hotelStr, itineraryStr)
            }
        }

        return SurpriseTripPlanResult(
            cityName = city,
            hotelName = hotel,
            itinerary = itinerary
        )
    }

    private data class Quadruple<A, B, C, D>(val first: A, val second: B, val third: C, val fourth: D)
}

data class SmartTripPlanResult(
    val suggestedCity: String,
    val hotelName: String,
    val fullItinerary: String,
    val totalCostEstimate: String
)

data class SurpriseTripPlanResult(
    val cityName: String,
    val hotelName: String,
    val itinerary: String
)
