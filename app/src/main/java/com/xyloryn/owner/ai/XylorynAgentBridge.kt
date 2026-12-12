package com.xyloryn.owner.ai

import com.xyloryn.owner.model.AppLanguage
import com.xyloryn.owner.model.OwnerNotification
import com.xyloryn.owner.model.VehicleStatusData

/**
 * On-device rule-based XYLORYN AI assistant.
 * Explicitly operates offline in Demo mode; no external cloud AI backend is configured.
 */
object XylorynAgentBridge {

    fun generateReply(
        query: String,
        language: AppLanguage,
        status: VehicleStatusData,
        notifications: List<OwnerNotification>
    ): String {
        val q = query.trim().lowercase()
        val isSpecs = q.contains("spec") || q.contains("engine") || q.contains("rotary") || q.contains("مواصفات") || q.contains("محرك") || q.contains("规格") || q.contains("moteur") || q.contains("motor")
        val isNav = q.contains("nav") || q.contains("tab") || q.contains("page") || q.contains("تنقل") || q.contains("صفح") || q.contains("导航") || q.contains("aller") || q.contains("menü")
        val isNotif = q.contains("notif") || q.contains("alert") || q.contains("warn") || q.contains("تنبيه") || q.contains("إشعار") || q.contains("通知") || q.contains("alerte") || q.contains("meldung")
        val isLighting = q.contains("light") || q.contains("3d") || q.contains("door") || q.contains("glb") || q.contains("إضاءة") || q.contains("أبواب") || q.contains("灯光") || q.contains("feu") || q.contains("licht")

        return when (language) {
            AppLanguage.AR -> when {
                isSpecs -> "مواصفات XYLORYN SUPER EDITION SP (عرض تجريبي): محرك دوار ثلاثي الدوار (3-Rotor Wankel)، هيكل أحادي من ألياف الكربون، فرامل كربون-سيراميك. الوقود الحالي ${status.fuelPercent}% (${status.rangeKm} كم) والبطارية ${status.batteryPercent}% (${status.batteryVoltage})."
                isNav -> "يمكنك التنقل عبر الشريط الزجاجي السفلي بين 5 أقسام: الرئيسية (عرض 3D التفاعلي)، المركبة (الحالة والرحلة والمواصفات)، XYLORYN AI، التحكم (الأقفال والإضاءة والإشعارات)، والإعدادات (الثيمات واللغات السبع)."
                isNotif -> if (notifications.isEmpty()) "لا توجد إشعارات نشطة حالياً. يمكنك تفعيل التنبيهات التجريبية من تبويب التحكم." else "لديك ${notifications.size} إشعار(ات) تجريبية نشطة في مركز الإشعارات ضمن تبويب التحكم."
                isLighting -> "يمكنك التحكم في المصابيح الأمامية و DRL والمصابيح الخلفية والإضاءة المحيطية من تبويب التحكم أو بالضغط مباشرة على المصابيح في مجسم 3D. ملاحظة: ملف GLB لا يحتوي على مفاصل أبواب متحركة."
                else -> "أنا مساعد XYLORYN AI المحلي (وضع تجريبي بدون خادم سحابي). اسألني عن مواصفات السيارة، حالة الأنظمة، الإضاءة و 3D، الإشعارات، أو التنقل."
            }
            AppLanguage.ZH -> when {
                isSpecs -> "XYLORYN SUPER EDITION SP 规格（演示）：中置三转子汪克尔引擎、曜石碳纤维单体壳、碳陶瓷刹车。当前燃油 ${status.fuelPercent}%（续航 ${status.rangeKm} 公里），电池 ${status.batteryPercent}%（${status.batteryVoltage}）。"
                isNav -> "底部流体玻璃导航栏包含 5 个页面：主页（3D 车辆展示）、车辆（状态、行程与规格）、XYLORYN AI、控制（锁止、灯光与通知）以及设置（主题与 7 种语言）。"
                isNotif -> if (notifications.isEmpty()) "当前没有活动通知。您可以在“控制”页面开启演示通知流。" else "当前共有 ${notifications.size} 条演示通知，可在“控制”页面查看详情。"
                isLighting -> "您可以在“控制”页面或直接点击主页 3D 车模上的大灯来演示灯光。注意：当前 GLB 模型不含独立可动车门节点。"
                else -> "我是本地 XYLORYN AI 演示助手（未连接云端 AI）。您可以询问车辆规格、系统说明、通知解读或应用导航。"
            }
            AppLanguage.FR -> when {
                isSpecs -> "XYLORYN SUPER EDITION SP (Démo) : moteur rotatif Wankel 3 rotors, monocoque carbone obsidienne, freins carbone-céramique. Carburant ${status.fuelPercent}% (${status.rangeKm} km), batterie ${status.batteryPercent}% (${status.batteryVoltage})."
                isNav -> "La barre Liquid Glass propose 5 onglets : Accueil (modèle 3D), Véhicule (état, trajet, specs), XYLORYN AI, Contrôles (verrous, feux, alertes) et Paramètres (thèmes et 7 langues)."
                isNotif -> if (notifications.isEmpty()) "Aucune notification active. Activez les alertes démo dans l'onglet Contrôles." else "Vous avez ${notifications.size} notification(s) démo dans l'onglet Contrôles."
                isLighting -> "Contrôlez les phares, DRL, feux arrière et ambiance depuis Contrôles ou en touchant les phares en 3D. Note : le GLB n'a pas de portes articulées."
                else -> "Je suis l'assistant local XYLORYN AI (mode démo hors ligne). Demandez-moi les specs, les systèmes, les alertes ou la navigation."
            }
            AppLanguage.DE -> when {
                isSpecs -> "XYLORYN SUPER EDITION SP (Demo): 3-Scheiben-Wankelmotor, Obsidian-Carbon-Monocoque, Carbon-Keramik-Bremsen. Kraftstoff ${status.fuelPercent}% (${status.rangeKm} km), Batterie ${status.batteryPercent}% (${status.batteryVoltage})."
                isNav -> "Die Liquid-Glass-Leiste bietet 5 Tabs: Start (3D-Modell), Fahrzeug (Status, Fahrt, Daten), XYLORYN AI, Steuerung (Schlösser, Licht, Mitteilungen) und Einstellungen (Themen & 7 Sprachen)."
                isNotif -> if (notifications.isEmpty()) "Keine aktiven Mitteilungen. Sie können Demo-Meldungen unter Steuerung aktivieren." else "Es liegen ${notifications.size} Demo-Mitteilung(en) unter Steuerung vor."
                isLighting -> "Steuern Sie Scheinwerfer, Tagfahrlicht, Rückleuchten und Ambiente unter Steuerung oder direkt im 3D-Modell. Hinweis: Das GLB hat keine beweglichen Türen."
                else -> "Ich bin der lokale XYLORYN AI Demo-Assistent (ohne Cloud-KI). Fragen Sie nach Fahrzeugdaten, Systemen, Meldungen oder Navigation."
            }
            AppLanguage.PT -> when {
                isSpecs -> "XYLORYN SUPER EDITION SP (Demo): motor rotativo Wankel de 3 rotores, monocoque em carbono, travões carbono-cerâmica. Combustível ${status.fuelPercent}% (${status.rangeKm} km), bateria ${status.batteryPercent}% (${status.batteryVoltage})."
                isNav -> "A barra Liquid Glass tem 5 separadores: Início (3D), Veículo (estado, viagem, specs), XYLORYN AI, Controlos (fechos, luzes, alertas) e Definições (temas e 7 idiomas)."
                isNotif -> if (notifications.isEmpty()) "Sem notificações ativas. Pode ativar alertas demo em Controlos." else "Existem ${notifications.size} notificação(ões) demo em Controlos."
                isLighting -> "Controle faróis, DRL, farolins e ambiente em Controlos ou tocando nos faróis 3D. Nota: o GLB não possui portas articuladas."
                else -> "Sou o assistente local XYLORYN AI (modo demo sem IA na cloud). Pergunte sobre especificações, sistemas, alertas ou navegação."
            }
            AppLanguage.ES -> when {
                isSpecs -> "XYLORYN SUPER EDITION SP (Demo): motor rotativo Wankel de 3 rotores, monocasco de carbono, frenos carbocerámicos. Combustible ${status.fuelPercent}% (${status.rangeKm} km), batería ${status.batteryPercent}% (${status.batteryVoltage})."
                isNav -> "La barra Liquid Glass ofrece 5 pestañas: Inicio (3D), Vehículo (estado, viaje, specs), XYLORYN AI, Controles (cierres, luces, alertas) y Ajustes (temas y 7 idiomas)."
                isNotif -> if (notifications.isEmpty()) "Sin notificaciones activas. Puedes activar alertas demo en Controles." else "Tienes ${notifications.size} notificación(es) demo en Controles."
                isLighting -> "Controla faros, DRL, pilotos traseros y luz ambiental desde Controles o tocando los faros 3D. Nota: el GLB no incluye puertas articuladas."
                else -> "Soy el asistente local XYLORYN AI (modo demo sin IA en la nube). Pregunta por especificaciones, sistemas, alertas o navegación."
            }
            AppLanguage.EN -> when {
                isSpecs -> "XYLORYN SUPER EDITION SP (Demo): Mid-mounted 3-rotor Wankel rotary powertrain, Obsidian carbon monocoque, carbon-ceramic brakes. Fuel ${status.fuelPercent}% (${status.rangeKm} km range), Battery ${status.batteryPercent}% (${status.batteryVoltage})."
                isNav -> "The Liquid Glass bottom bar has 5 sections: Home (3D interactive vehicle), Vehicle (status, trip info, specs), XYLORYN AI, Controls (locks, lighting, notifications), and Settings (themes & 7 languages)."
                isNotif -> if (notifications.isEmpty()) "No active notifications right now. You can enable the Demo Alert Feed in Controls." else "You have ${notifications.size} active demo notification(s) in the Controls tab."
                isLighting -> "Toggle headlights, DRL, Blood Red taillights, and ambient glow in Controls or tap the 3D headlights directly. Note: the GLB uses a unified body mesh without hinged door animations."
                else -> "I am the on-device XYLORYN AI assistant (Demo mode — no cloud AI backend). Ask about vehicle specs, systems, notifications, or navigating the app."
            }
        }
    }
}
