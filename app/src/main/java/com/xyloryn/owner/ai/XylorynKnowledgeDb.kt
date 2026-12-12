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
        // Preserve custom user entries across DB upgrades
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
                "العلامة التجارية: XYLORYN | السيارة: XYLORYN SUPER EDITION SP | تصنيف السيارة: Supercar (وليست Hypercar). الهوية والشعار: POWER | SILENCE | CONTROL (A NEW EXPRESSION OF CONTROLLED PERFORMANCE). الفلسفة: الجمع بين القوة والأداء العالي، الهدوء والتحكم، التكنولوجيا والهندسة المتقدمة، وتكامل الأنظمة الميكانيكية والإلكترونية — القوة الحقيقية تظهر في القدرة على التحكم فيها."
            ),
            Triple(
                "2. الهوية البصرية والتصميم الخارجي والداخلي",
                "Design",
                "الألوان الرئيسية: Obsidian Black، Graphite، Titanium Silver، Blood Red. التصميم الخارجي: مقدمة هجومية، جسم منخفض رياضي، خطوط انسيابية، قنوات هواء جانبية، جناح خلفي متحرك (Rear Active Wing)، Diffuser خلفي، إضاءة خلفية حمراء مميزة، عجلات بشعار XYLORYN، Roof Turbo Duct، وIntercooler. التصميم الداخلي: قمرة موجهة للسائق، عدادات دائرية رقمية، شاشة مركزية، Ambient Lighting، زر تشغيل مستوحى من الطائرات، ومقاعد وأحزمة أمان بتصميم X-shaped."
            ),
            Triple(
                "3. المحرك ونظام الحركة والعادم",
                "Powertrain",
                "المحرك: تصور محرك Rotary مستوحى من Wankel ثلاثي الدوارات (Three-Rotor) مع Twin Turbo وتصميم مدمج يركز على توزيع الحرارة وسهولة الصيانة. ناقل الحركة: 6 سرعات رياضي يركز على الاستجابة والتحكم (نظام الدفع النهائي ما زال بحاجة إلى اعتماد هندسي). نظام العادم: 4 مراحل يوازن بين الصوت والأداء حسب فلسفة POWER SILENCE CONTROL."
            ),
            Triple(
                "4. الأنظمة الميكانيكية والتبريد والحساسات",
                "Engineering",
                "الأنظمة: نظام تبريد بالماء وإدارة سائل التبريد وفصل حراري للمحرك والتيربو، Front Generator، Rear Emergency Battery، Air & Adaptive Suspension، Rear Active Wing، Turbo & Intercooler، ونظام تشخيص الأعطال مع QR Code. الحساسات: تصور 64 حساساً لمراقبة حرارة المحرك، البطارية، الجهد، الأبواب، بيانات التشغيل، واكتشاف الأعطال."
            ),
            Triple(
                "5. أوضاع القيادة وأهداف الأداء التصورية",
                "Performance",
                "أوضاع القيادة: Sport Mode، Track Mode، وGhost Mode (وضع هادئ بقدرة تصورية تقارب 100 HP وحد دوران مستوى 3). السرعات المستهدفة التصورية: Maximum 450 km/h | Track 400 km/h | Sport 320 km/h | Ghost 270 km/h. تنبيه هندسي: كل هذه الأرقام والمواصفات أهداف تصورية أولية وليست نتائج اختبارات أو سرعات معتمدة هندسياً للتصنيع."
            ),
            Triple(
                "6. الموقع الرسمي وتجربة المحرك 3D",
                "Web",
                "الموقع الرسمي: https://xyloryn.vercel.app/#home ونسخة المحرك: https://xyloryn-engines.vercel.app/#design (مبني بـ HTML, CSS, JavaScript, Tailwind CSS, Three.js). يضم أقسام Home, Vision, Design, Engineering, Technical, Technology, About, 3D Engine Experience وزر IGNITION لتجربة تشغيل المحرك بصرياً."
            ),
            Triple(
                "7. تطبيق المالك XYLORYN OWNER APP",
                "App",
                "مطور بـ Android Native (Kotlin, Jetpack Compose, Material 3, MVVM) مع واجهة Liquid Glass، 7 لغات (العربية RTL، الإنجليزية، الصينية، الفرنسية، الألمانية، البرتغالية، الإسبانية)، 6 ثيمات (Original, Red, Blue, Graphite, Silver, Emerald)، قفل بيومتري، مفتاح رقمي، رسائل Web-to-Phone عبر ntfy.sh، وويدجت الشاشة الرئيسية. بيانات السيارة في النسخة الحالية تجريبية (Demo Data)."
            ),
            Triple(
                "8. تنبيه هندسي وأهداف التطوير المستقبلية",
                "Roadmap",
                "كل أرقام الأداء والمواصفات الميكانيكية تصورات أولية تحتاج حسابات هندسية ومحاكاة واختبارات قبل التصنيع. الأهداف المستقبلية: تحويل التصورات لأبحاث هندسية موثقة، دراسة تنفيذ المحرك والتبريد والطاقة، تطوير نظام السيارة الذكي، وربط التطبيق بسيارة فعلية مستقبلاً."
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
        private const val DB_VERSION = 2
        private const val TABLE_NAME = "knowledge_entries"
        private const val COL_ID = "id"
        private const val COL_TITLE = "title"
        private const val COL_CATEGORY = "category"
        private const val COL_CONTENT = "content"
        private const val COL_BUILT_IN = "is_built_in"
    }
}
