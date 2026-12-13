package com.xyloryn.owner.ai

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
import com.xyloryn.owner.model.KnowledgeEntry

class XylorynKnowledgeDb(context: Context) :
    SQLiteOpenHelper(context, DB_NAME, null, DB_VERSION) {

    override fun onCreate(db: SQLiteDatabase) {
        db.execSQL(
            """
            CREATE TABLE $TABLE_NAME (
                $COL_ID INTEGER PRIMARY KEY AUTOINCREMENT,
                $COL_TITLE TEXT NOT NULL,
                $COL_CATEGORY TEXT NOT NULL,
                $COL_CONTENT TEXT NOT NULL,
                $COL_BUILT_IN INTEGER NOT NULL DEFAULT 0
            )
            """.trimIndent()
        )
        seedDefaultKnowledge(db)
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        val customEntries = mutableListOf<Triple<String, String, String>>()
        runCatching {
            db.rawQuery(
                "SELECT $COL_TITLE, $COL_CATEGORY, $COL_CONTENT FROM $TABLE_NAME WHERE $COL_BUILT_IN = 0",
                null
            ).use { c ->
                while (c.moveToNext()) {
                    customEntries.add(Triple(c.getString(0), c.getString(1), c.getString(2)))
                }
            }
        }
        db.execSQL("DROP TABLE IF EXISTS $TABLE_NAME")
        onCreate(db)
        customEntries.forEach { (title, category, content) ->
            val cv = ContentValues().apply {
                put(COL_TITLE, title)
                put(COL_CATEGORY, category)
                put(COL_CONTENT, content)
                put(COL_BUILT_IN, 0)
            }
            db.insert(TABLE_NAME, null, cv)
        }
    }

    private fun seedDefaultKnowledge(db: SQLiteDatabase) {
        val defaults = listOf(
            Triple(
                "1. هوية وفلسفة XYLORYN",
                "Identity",
                "العلامة التجارية: XYLORYN | السيارة: XYLORYN SUPER EDITION SP | التصنيف: Supercar. الشعار: POWER | SILENCE | CONTROL. الفلسفة: الجمع بين القوة والأداء العالي، الهدوء والتحكم، وتكامل الأنظمة الميكانيكية والإلكترونية."
            ),
            Triple(
                "2. التصميم الخارجي والداخلي",
                "Design",
                "الألوان: Obsidian Black، Graphite، Titanium Silver، Blood Red. التصميم: مقدمة هجومية، Roof Turbo Duct، Rear Active Wing، إضاءة خلفية حمراء، عدادات رقمية، Ambient Lighting، ومقاعد X-shaped."
            ),
            Triple(
                "3. المحرك الـ 3-Rotor والتيربو",
                "Powertrain",
                "محرك Rotary مستوحى من Wankel ثلاثي الدوارات (Three-Rotor) مع Twin Turbo وناقل حركة 6 سرعات رياضي، ونظام عادم بـ 4 مراحل متوازن حسب فلسفة POWER SILENCE CONTROL."
            ),
            Triple(
                "4. الحساسات والأنظمة الميكانيكية",
                "Engineering",
                "تضم 64 حساساً لمراقبة حرارة المحرك، البطارية 12V، الجهد، الأبواب، الإطارات (TPMS)، مع Front Generator، Rear Emergency Battery، وAir & Adaptive Suspension."
            ),
            Triple(
                "5. أوضاع القيادة والسرعات التصورية",
                "Performance",
                "أوضاع القيادة: Sport (320 km/h) | Track (400 km/h) | Ghost (270 km/h بقدرة هادئة ~100 HP) | Maximum Target 450 km/h. أرقام تصورية أولية."
            ),
            Triple(
                "6. ضغط الإطارات ونظام TPMS",
                "Tires",
                "الضغط المثالي للإطارات: الأمامي FL/FR 35 PSI (97%) والخلفي RL/RR 36 PSI (98%). في حالة ثقب أي إطار أو هبوط الضغط تحت 24 PSI يضيء المؤشر باللون الأحمر في تاب الإطارات ويرسل تنبيه فوري للموبايل."
            ),
            Triple(
                "7. البطاقة السوداء XYLORYN PAY (NFC & QR)",
                "Pay",
                "البطاقة السوداء الرسمية تدعم المسح السريع عبر QR Code حقيقي وتقنية NFC Tap-to-Pay في مراكز صيانة XYLORYN، وتمنح المالك خصم 7% على الصيانة وتجميع نقاط الولاء."
            ),
            Triple(
                "8. درع الحماية والأمان (Security Shield)",
                "Security",
                "التطبيق مزود بدرع حماية داخلي يفحص سلامة التوقيع الرقمي (SHA-256)، يكشف كسر الحماية (Root)، يمنع أدوات التصحيح (Anti-Debug)، ويتكامل مع البصمة ووضع الفاليه (Valet Mode)."
            ),
            Triple(
                "9. التحديثات الخارجية (OTA Updates)",
                "Updates",
                "تحديث v6.5.9 يدعم التحقق من التحديثات من خارج المتجر (External OTA) وتحميل ملف التحديث مباشرة مع عرض سجل المميزات الجديدة."
            ),
            Triple(
                "10. ربط حساب Google و Apple",
                "Account",
                "يمكن ربط ملف المالك بحساب Google أو Apple لحفظ تفضيلات السيارة، المفتاح الرقمي، وملف الضمان (VIN: XYL-SP-2026-AE86-0001)."
            ),
            Triple(
                "11. مراقبة القطع الاستهلاكية (Wear & Tear)",
                "Maintenance",
                "يراقب التطبيق العمر المتبقي لتيل الفرامل، زيت محرك الـ 3-Rotor والـ Apex Seals، بطارية 12V، والإطارات بالكيلومتر المتبقي قبل الصيانة."
            ),
            Triple(
                "12. صندوق الوثائق الرقمي (Digital Glovebox)",
                "Glovebox",
                "يحفظ رخصة التسيير، وثيقة التأمين الشامل، وشهادة ضمان XYLORYN الممتدة حتى 2030 داخل قسم محمي بالبصمة."
            ),
            Triple(
                "13. محدد السرعة ومنطقة الأمان (Speed & Geofence)",
                "Safety",
                "يتيح تحديد سقف سرعة (80–240 km/h) ونطاق جغرافي آمن (Geofence) مع تنبيه فوري عند تجاوز الحد أو استخدام مفتاح الضيف."
            ),
            Triple(
                "14. خلفيات XYLORYN Wallpapers",
                "Personalization",
                "قسم مخصص في الإعدادات يضم تصميمات السيارة عالية الدقة لتعيينها كخلفية داخل التطبيق أو كخلفية شاشة الهاتف مباشرة."
            ),
            Triple(
                "15. الأوامر الصوتية والمساعد الذكي",
                "AI",
                "يمكنك استخدام زر المايكروفون لإعطاء أوامر صوتية مثل: اقفل العربية، شغّل الإضاءة، شغل المحرك، أو افحص ضغط الكوتش."
            ),
            Triple(
                "16. الربط الحي مع الموقع واللابتوب (XYL-8492)",
                "Remote",
                "ربط ثنائي الاتجاه عبر ntfy.sh: الموبايل يتحكم في الإضاءة والمحرك والزوايا، والموقع يرسل تنبيهات ثقب الإطارات لحظياً للموبايل."
            )
        )
        defaults.forEach { (title, category, content) ->
            val cv = ContentValues().apply {
                put(COL_TITLE, title)
                put(COL_CATEGORY, category)
                put(COL_CONTENT, content)
                put(COL_BUILT_IN, 1)
            }
            db.insert(TABLE_NAME, null, cv)
        }
    }

    fun getAllEntries(): List<KnowledgeEntry> {
        val list = mutableListOf<KnowledgeEntry>()
        readableDatabase.rawQuery(
            "SELECT $COL_ID, $COL_TITLE, $COL_CATEGORY, $COL_CONTENT, $COL_BUILT_IN FROM $TABLE_NAME ORDER BY $COL_BUILT_IN ASC, $COL_ID ASC",
            null
        ).use { cursor ->
            while (cursor.moveToNext()) {
                list.add(
                    KnowledgeEntry(
                        id = cursor.getLong(0),
                        title = cursor.getString(1),
                        category = cursor.getString(2),
                        content = cursor.getString(3),
                        isBuiltIn = cursor.getInt(4) == 1
                    )
                )
            }
        }
        return list
    }

    fun insertEntry(title: String, category: String, content: String): Long {
        val cv = ContentValues().apply {
            put(COL_TITLE, title.trim())
            put(COL_CATEGORY, category.trim().ifEmpty { "Custom" })
            put(COL_CONTENT, content.trim())
            put(COL_BUILT_IN, 0)
        }
        return writableDatabase.insert(TABLE_NAME, null, cv)
    }

    fun deleteEntry(id: Long) {
        writableDatabase.delete(TABLE_NAME, "$COL_ID = ? AND $COL_BUILT_IN = 0", arrayOf(id.toString()))
    }

    private fun normalizeText(s: String): String = s.lowercase()
        .replace('أ', 'ا')
        .replace('إ', 'ا')
        .replace('آ', 'ا')
        .replace('ة', 'ه')
        .replace('ى', 'ي')

    fun searchRelevant(query: String, limit: Int = 6): List<KnowledgeEntry> {
        val all = getAllEntries()
        val tokens = normalizeText(query)
            .split(Regex("[\\s،,.!?؟]+"))
            .map { if (it.startsWith("ال") && it.length > 3) it.drop(2) else it }
            .filter { it.length >= 2 }
        if (tokens.isEmpty()) return all.take(limit)

        val scored = all.map { entry ->
            val haystack = normalizeText("${entry.title} ${entry.category} ${entry.content}")
            var score = 0
            tokens.forEach { token ->
                if (haystack.contains(token)) score += 3
            }
            if (!entry.isBuiltIn && score > 0) score += 2
            entry to score
        }.filter { it.second > 0 }
            .sortedByDescending { it.second }
            .map { it.first }

        return if (scored.isNotEmpty()) scored.take(limit) else all.take(limit)
    }

    companion object {
        private const val DB_NAME = "xyloryn_knowledge.db"
        private const val DB_VERSION = 3
        private const val TABLE_NAME = "knowledge_entries"
        private const val COL_ID = "id"
        private const val COL_TITLE = "title"
        private const val COL_CATEGORY = "category"
        private const val COL_CONTENT = "content"
        private const val COL_BUILT_IN = "is_built_in"
    }
}
