package com.example.data.db

import android.content.Context
import androidx.room.*
import kotlinx.coroutines.flow.Flow
import androidx.sqlite.db.SupportSQLiteDatabase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

// ----------------- ENTITIES -----------------

@Entity(tableName = "local_experiences")
data class LocalExperience(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val title: String,
    val host: String,
    val hostRole: String,
    val description: String,
    val location: String,
    val price: Double,
    val category: String,
    val duration: String,
    val imageResName: String,
    val isCustom: Boolean = false
)

@Entity(tableName = "booked_experiences")
data class BookedExperience(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val experienceId: Int,
    val experienceTitle: String,
    val host: String,
    val bookingDate: Long,
    val numberOfPeople: Int,
    val totalPrice: Double,
    val status: String = "مؤكد"
)

@Entity(tableName = "smart_trips")
data class SmartTrip(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val budget: Double,
    val peopleCount: Int,
    val durationDays: Int,
    val tripType: String,
    val suggestedCity: String,
    val hotelName: String,
    val fullItineraryJson: String,
    val totalCostEstimate: String,
    val preferredActivities: String = "",
    val accommodationType: String = "",
    val dietaryRestrictions: String = "",
    val physicalLevel: String = "",
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "surprise_trips")
data class SurpriseTrip(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val budget: Double,
    val durationDays: Int,
    val interests: String,
    val cityName: String,
    val hotelName: String,
    val itinerary: String,
    val createdAt: Long = System.currentTimeMillis(),
    val isLocked: Boolean = true
)

@Entity(tableName = "gifts")
data class Gift(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val recipientName: String,
    val recipientPhone: String,
    val giftType: String, // "تجربة" or "رحلة"
    val giftTitle: String,
    val message: String,
    val isSent: Boolean = true,
    val createdAt: Long = System.currentTimeMillis()
)

// ----------------- DAOS -----------------

@Dao
interface LocalExperienceDao {
    @Query("SELECT * FROM local_experiences ORDER BY id DESC")
    fun getAllExperiences(): Flow<List<LocalExperience>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertExperience(experience: LocalExperience)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(experiences: List<LocalExperience>)
}

@Dao
interface BookedExperienceDao {
    @Query("SELECT * FROM booked_experiences ORDER BY bookingDate DESC")
    fun getAllBooked(): Flow<List<BookedExperience>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertBooking(booking: BookedExperience)
}

@Dao
interface SmartTripDao {
    @Query("SELECT * FROM smart_trips ORDER BY createdAt DESC")
    fun getAllTrips(): Flow<List<SmartTrip>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTrip(trip: SmartTrip)
}

@Dao
interface SurpriseTripDao {
    @Query("SELECT * FROM surprise_trips ORDER BY createdAt DESC")
    fun getAllSurpriseTrips(): Flow<List<SurpriseTrip>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSurpriseTrip(trip: SurpriseTrip)

    @Query("UPDATE surprise_trips SET isLocked = 0 WHERE id = :id")
    suspend fun unlockTrip(id: Int)
}

@Dao
interface GiftDao {
    @Query("SELECT * FROM gifts ORDER BY createdAt DESC")
    fun getAllGifts(): Flow<List<Gift>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertGift(gift: Gift)
}

// ----------------- DATABASE -----------------

@Database(
    entities = [
        LocalExperience::class,
        BookedExperience::class,
        SmartTrip::class,
        SurpriseTrip::class,
        Gift::class
    ],
    version = 2,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun localExperienceDao(): LocalExperienceDao
    abstract fun bookedExperienceDao(): BookedExperienceDao
    abstract fun smartTripDao(): SmartTripDao
    abstract fun surpriseTripDao(): SurpriseTripDao
    abstract fun giftDao(): GiftDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "tejrabah_database"
                )
                .addCallback(object : RoomDatabase.Callback() {
                    override fun onCreate(db: SupportSQLiteDatabase) {
                        super.onCreate(db)
                        // Prepopulate default experiences
                        INSTANCE?.let { database ->
                            CoroutineScope(Dispatchers.IO).launch {
                                val defaultExperiences = listOf(
                                    LocalExperience(
                                        title = "جني العسل البلدي في جبال الطائف",
                                        host = "أبو فهد",
                                        hostRole = "نحال خبير منذ ٢٠ عاماً",
                                        description = "انضم إلي في جولة تفاعلية فريدة في جبال الطائف الشامخة لتعلم أسرار فحص خلايا النحل، والتعرف على الزهور المحلية التي يتغذى عليها النحل، واستخراج العسل الجبلي النقي يدوياً. ستنتهي التجربة بجلسة شاي طائفي وتذوق العسل مباشرة من الشمع.",
                                        location = "الهدا، الطائف",
                                        price = 180.0,
                                        category = "نحل",
                                        duration = "٤ ساعات",
                                        imageResName = "honey"
                                    ),
                                    LocalExperience(
                                        title = "يوم الورد الطائفي وتقطيره",
                                        host = "العم عبد الله",
                                        hostRole = "مزارع شغوف بورود الطائف",
                                        description = "رافقني في حقول الورد العطرة مع ساعات الصباح الأولى. سنتعلم كيفية حصاد بتلات الورد بعناية، ثم ننتقل إلى المعمل التقليدي لنتعلم عملية تقطير الورد تحت البخار لإنتاج دهن الورد الفاخر ومياه الورد. ستأخذ معك زجاجة عينة من إنتاج يدك!",
                                        location = "الشفا، الطائف",
                                        price = 120.0,
                                        category = "زراعة",
                                        duration = "٥ ساعات",
                                        imageResName = "rose"
                                    ),
                                    LocalExperience(
                                        title = "الصيد التقليدي وقراءة البحر في ثول",
                                        host = "الكابتن خالد",
                                        hostRole = "صياد وبحار محترف",
                                        description = "أبحر معي على متناول قارب صيد تقليدي في مياه ثول الغنية. سأعلمك كيفية قراءة الرياح والتيارات البحرية واختيار مواقع الصيد، بالإضافة إلى تدريب عملي على الصيد بالخيط التقليدي والشبكة. في النهاية، سنقوم بشواء ما صدناه معاً على الشاطئ.",
                                        location = "ثول، جدة",
                                        price = 250.0,
                                        category = "صيد",
                                        duration = "٦ ساعات",
                                        imageResName = "fishing"
                                    ),
                                    LocalExperience(
                                        title = "فن الطبخ العسيري والمندي تحت الأرض",
                                        host = "أم سعود",
                                        hostRole = "طاهية شعبية وخبيرة التراث",
                                        description = "تعالي أو تعال معي في مطبخي التقليدي بقرية رجال ألمع التراثية. سنقوم بإعداد المندي الأصيل خطوة بخطوة، بداية من تتبيل اللحم بالبهارات المحلية الخاصة، ثم إنزاله في حفرة المندي (المحنذ) المغطاة بأغصان المرخ والحطب. تجربة طعام لا تُنسى.",
                                        location = "رجال ألمع، عسير",
                                        price = 160.0,
                                        category = "طبخ",
                                        duration = "٣ ساعات",
                                        imageResName = "cooking"
                                    ),
                                    LocalExperience(
                                        title = "تشكيل الطين وصناعة الفخار يدوياً",
                                        host = "الحرفي جعفر",
                                        hostRole = "حرفي فخار متوارث",
                                        description = "أهلاً بكم في ورشتي العتيقة بالهفوف. سأعلمكم طريقة خلط الطين المحلي وتشكيله على عجلة الفخار الدوارة لتصنيع الأواني والمباخر التراثية. ستخوض تجربة حسية رائعة وتشكل قطعة فنية بيدك لتجف وتأخذها معك كتذكار.",
                                        location = "الهفوف، الأحساء",
                                        price = 90.0,
                                        category = "حرف",
                                        duration = "٣ ساعات",
                                        imageResName = "pottery"
                                    )
                                )
                                database.localExperienceDao().insertAll(defaultExperiences)
                            }
                        }
                    }
                })
                .fallbackToDestructiveMigration()
                .build()
                INSTANCE = instance
                instance
            }
        }
    }
}
