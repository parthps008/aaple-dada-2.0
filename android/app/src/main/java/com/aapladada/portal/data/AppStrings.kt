package com.aapladada.portal.data

object AppStrings {
    fun tr(mr: String, en: String, isEn: Boolean): String = if (isEn) en else mr

    fun toEnglishDigits(input: String): String {
        val map = mapOf(
            '०' to '0', '१' to '1', '२' to '2', '३' to '3', '४' to '4',
            '५' to '5', '६' to '6', '७' to '7', '८' to '8', '९' to '9'
        )
        return buildString(input.length) {
            for (ch in input) append(map[ch] ?: ch)
        }
    }

    fun statusLabel(raw: String, isEn: Boolean): String {
        if (!isEn) return raw
        return when (raw.trim()) {
            "प्रलंबित" -> "Pending"
            "तपासणी सुरू" -> "Under Review"
            "कार्य प्रगतीपथावर" -> "In Progress"
            "निकाली काढली" -> "Resolved (Done)"
            "सुरू आहे" -> "In Progress"
            "पूर्ण" -> "Completed"
            else -> raw
        }
    }

    fun taskActionLabel(currentStatus: String, isEn: Boolean): String {
        return when (currentStatus) {
            "प्रलंबित" -> tr("सुरू करा", "Start Task", isEn)
            "सुरू आहे" -> tr("पूर्ण करा", "Mark Done", isEn)
            else -> tr("पुन्हा सुरू", "Reopen", isEn)
        }
    }

    fun priorityLabel(raw: String, isEn: Boolean): String {
        if (!isEn) return raw
        return when (raw.trim()) {
            "सर्वसाधारण" -> "Normal"
            "तातडीची" -> "Urgent"
            "अतितातडीची" -> "Critical"
            else -> raw
        }
    }

    fun categoryLabel(raw: String, isEn: Boolean): String {
        if (!isEn) return raw
        return when (raw.trim()) {
            "रस्ते दुरुस्ती व खड्डे" -> "Road Repair & Potholes"
            "पाणी पुरवठा व गळती" -> "Water Supply & Leakage"
            "नगरपालिका / ग्रामपंचायत" -> "Municipality / Gram Panchayat"
            "वीज पुरवठा व पथदिवे" -> "Electricity & Streetlights"
            "शासकीय योजना" -> "Government Schemes"
            "कचरा व स्वच्छता" -> "Sanitation & Waste"
            "इतर सार्वजनिक समस्या" -> "Other Public Issues"
            "नागरी सुविधा व स्वच्छता" -> "Civic Facilities & Cleanliness"
            "युवक सक्षमीकरण व शिक्षण" -> "Youth Empowerment & Education"
            "पर्यावरण व श्रमदान" -> "Environment & Shramdaan"
            "राष्ट्रीय गौरव व सन्मान" -> "National Honour & Recognition"
            else -> raw
        }
    }

    fun categoryDescLabel(raw: String, isEn: Boolean): String {
        if (!isEn) return raw
        return when (raw.trim()) {
            "रस्त्यांवरील खड्डे, डांबरीकरण, गतिरोधक" -> "Potholes, resurfacing, speed breakers"
            "पिण्याचे पाणी, पाईपलाईन गळती, टंचाई" -> "Drinking water, pipeline leaks, shortage"
            "नागरी सुविधा, दाखले, ड्रेनेज, विकासकामे" -> "Civic services, certificates, drainage, works"
            "पथदिवे बंद, ट्रान्सफॉर्मर, वीज खंडित" -> "Streetlights, transformers, power outages"
            "लाडकी बहीण, शेतकरी सन्मान, घरकुल, इ." -> "Ladki Bahin, Shetkari Samman, Gharkul, etc."
            "कचराकुंडी सफाई, नियमित घंटागाडी" -> "Garbage collection, bin cleaning, daily van"
            "इतर कोणत्याही स्थानिक अडचणी" -> "Any other local civic issue"
            else -> raw
        }
    }

    fun filterTagLabel(raw: String, isEn: Boolean): String {
        if (!isEn) return raw
        return when (raw.trim()) {
            "सर्व" -> "All"
            "नागरी सुविधा" -> "Civic Works"
            "युवक व शिक्षण" -> "Youth & Education"
            "पर्यावरण" -> "Environment"
            "राष्ट्रीय सन्मान" -> "National Honour"
            else -> raw
        }
    }

    fun wardLabel(raw: String, isEn: Boolean): String {
        if (!isEn) return raw
        val replacements = listOf(
            "प्रभाग क्र." to "Ward No.",
            "शिवाजी चौक / बाजारपेठ" to "Shivaji Chowk / Market",
            "बस स्टँड परिसर / नेहरूनगर" to "Bus Stand / Nehru Nagar",
            "सोनार गल्ली / जुना विटा" to "Sonar Galli / Old Vita",
            "शांतीनगर / कॉलेज परिसर" to "Shanti Nagar / College Area",
            "आदर्श नगर / उद्योग वसाहत" to "Adarsh Nagar / MIDC",
            "विटा शहर" to "Vita City",
            "खानापूर शहर व परिसर" to "Khanapur City & Area",
            "खानापूर ग्रामीण" to "Khanapur Rural",
            "भाळवणी गाव परिसर" to "Bhalawani Village Area",
            "भिवघाट परिसर" to "Bhiwghat Area",
            "लेंगरे गाव परिसर" to "Lengare Village Area",
            "करंजे परिसर" to "Karanje Area",
            "बांबवडे गाव परिसर" to "Bambavade Village Area",
            "घोगाव परिसर" to "Ghogav Area",
            "तांबवे परिसर" to "Tambave Area",
            "इतर ग्रामीण भाग (विटा-खानापूर)" to "Other Rural Areas (Vita-Khanapur)",
            "ग्रामीण" to "Rural",
            "विटा मध्यवर्ती जनसंपर्क कार्यालय" to "Vita Central Public Relations Office"
        )
        var text = toEnglishDigits(raw)
        for ((mrPart, enPart) in replacements) {
            text = text.replace(mrPart, enPart)
        }
        return text
    }

    fun portalTitle(raw: String, isEn: Boolean): String {
        if (!isEn) return raw
        return if (raw.trim() == "आपला दादा") "Aapla Dada" else raw
    }

    fun portalSubtitle(raw: String, isEn: Boolean): String {
        if (!isEn) return raw
        return if (raw.contains("विटा-खानापूर")) "Citizen Grievance Portal • Vita-Khanapur" else raw
    }

    fun leaderNameLabel(raw: String, isEn: Boolean): String {
        if (!isEn) return raw
        return if (raw.contains("वैभव")) "Hon. Shri. Vaibhav (Dada) Patil" else raw
    }

    fun leaderTitleLabel(raw: String, isEn: Boolean): String {
        if (!isEn) return raw
        return if (raw.contains("लोकनेते") || raw.contains("विटा-खानापूर")) {
            "People's Leader • Vita-Khanapur Constituency"
        } else {
            raw
        }
    }

    fun leaderOfficeLabel(raw: String, isEn: Boolean): String {
        if (!isEn) return raw
        return if (raw.contains("शिवाजी चौक")) {
            "Public Relations Office, Shivaji Chowk, Vita - 415311"
        } else {
            toEnglishDigits(raw)
        }
    }

    fun slaLabel(raw: String, isEn: Boolean): String {
        if (!isEn) return raw
        val cleaned = toEnglishDigits(raw)
        return if (cleaned.contains("तास")) cleaned.replace("तास", "Hrs") else cleaned
    }

    fun workTextLabel(raw: String, isEn: Boolean): String {
        if (!isEn) return raw
        val trimmed = raw.trim()
        val exactMap = mapOf(
            "स्वच्छ व सुंदर विटा-खानापूर अभियान आणि नागरी पाहणी दौरा" to "Clean & Beautiful Vita-Khanapur Drive & Civic Inspection Tour",
            "विटा शहर मुख्य रस्ते व प्रभाग परिसर" to "Vita City Main Roads & Ward Areas",
            "ऑक्टोबर २०२५" to "October 2025",
            "५०+ किमी परिसर स्वच्छता व पाहणी" to "50+ km Area Cleanliness & Inspection",
            "प्रभागातील नागरी सुविधांची प्रत्यक्ष जागेवर जाऊन पाहणी" to "On-site inspection of ward civic amenities",
            "स्थानिक नागरिकांशी थेट संवाद व तक्रारींचे जागीच निवारण" to "Direct dialogue with citizens & on-spot resolution",
            "स्वच्छता कर्मचाऱ्यांना आवश्यक साधने आणि पाठबळ" to "Essential equipment & support for sanitation workers",
            "कचराकुंडी मुक्त परिसर व नियमित घंटागाडीची सोय" to "Bin-free wards & regular waste collection vans",

            "युवा सक्षमीकरण व राष्ट्रीय सेवा योजना (NSS) संवाद शिबीर" to "Youth Empowerment & NSS Interaction Camp",
            "आदर्श इन्स्टिट्यूट ऑफ टेक्नॉलॉजी (AITRC), विटा" to "Adarsh Institute of Technology (AITRC), Vita",
            "डिसेंबर २०२५" to "December 2025",
            "१,२००+ विद्यार्थ्यांशी थेट संवाद" to "Direct interaction with 1,200+ students",
            "विटा परिसरातील उच्च व तंत्रशिक्षणाचा दर्जा उंचावण्यास प्राधान्य" to "Priority to upgrading higher & technical education",
            "राष्ट्रीय सेवा योजना (NSS) उपक्रमांना आर्थिक व सामाजिक बळ" to "Financial & social support for NSS youth initiatives",
            "ग्रामीण भागातील विद्यार्थ्यांसाठी स्पर्धा परीक्षा व करिअर मार्गदर्शन" to "Competitive exam & career guidance for rural youth",

            "भव्य विद्यार्थी श्रमदान, वृक्षारोपण व पर्यावरण संवर्धन अभियान" to "Mega Student Shramdaan, Tree Plantation & Green Drive",
            "विटा ग्रामीण परिसर व महाविद्यालय संकुल" to "Vita Rural Belt & College Campus",
            "जानेवारी २०२६" to "January 2026",
            "५००+ वृक्षारोपण व श्रमदान सुशोभीकरण" to "500+ trees planted & community beautification",
            "शेकडो महाविद्यालयीन तरुणांचा प्रत्यक्ष मोहिमेमध्ये सक्रिय सहभाग" to "Active participation of hundreds of college students",
            "स्वच्छता स्वयंसेवकांचा दादांच्या हस्ते जाहीर गौरव व सत्कार" to "Public felicitation of cleanliness volunteers",
            "ग्रामीण आणि शहराच्या सीमाभागात हरित पट्टा निर्मिती" to "Green belt development across town & rural borders",

            "राष्ट्रीय पातळीवर ऐतिहासिक गौरव - मा. राष्ट्रपतींच्या हस्ते सन्मान" to "Historic National Honour — Felicitation by Hon. President of India",
            "नवी दिल्ली (राष्ट्रीय सोहळा)" to "New Delhi (National Ceremony)",
            "विशेष राष्ट्रीय पुरस्कार सोहळा" to "Special National Award Ceremony",
            "विटा-खानापूरच्या जनसेवेला सर्वोच्च राष्ट्रीय मान्यता" to "Highest national recognition for Vita-Khanapur public service",
            "ग्रामीण विकास, समाजसेवा आणि उत्कृष्ट नागरी नेतृत्वाची राष्ट्रीय पावती" to "National recognition for rural development & leadership",
            "महामहीम राष्ट्रपती महोदयांकडून पाठीवर शाबासकीची थाप" to "Appreciation directly from Hon. President of India",
            "विटा-खानापूरच्या जनतेच्या विश्वासाला मिळालेला सर्वोच्च बहुमान" to "Highest honour earned through citizens' trust",

            "मा. वैभव दादांच्या सूचनेनुसार प्रत्यक्ष कार्यवाही पूर्ण झाली असून तक्रार निकाली काढण्यात आली आहे." to "Action completed on site as directed by Hon. Vaibhav Dada; grievance resolved.",
            "प्रत्यक्ष डांबरीकरण व रस्ता दुरुस्ती काम पूर्ण करण्यात आले आहे." to "Road repair and asphalting work has been completed on site.",
            "जलवाहिनी गळती दुरुस्त करण्यात आली असून पिण्याच्या पाण्याचा पुरवठा सुरळीत सुरू झाला आहे." to "Pipeline leakage fixed and regular drinking water supply restored.",
            "नवीन एलईडी पथदिवे बसवून प्रकाश व्यवस्था पूर्ववत करण्यात आली आहे." to "New LED streetlights installed and street lighting restored.",
            "परिसरातील कचराकुंडी व गटारांची संपूर्ण स्वच्छता पूर्ण करण्यात आली आहे." to "Complete cleaning of waste bins and drains finished.",
            "संबंधित शासकीय योजनेच्या लाभासाठी अर्ज मंजूर करून पुढील कार्यवाही पूर्ण केली आहे." to "Government scheme benefit application approved and processed.",
            "जनसंपर्क कार्यालय टीम (विटा)" to "Public Relations Office Team (Vita)",
            "प्रभाग प्रमुख (विटा कार्यालय टीम)" to "Ward Head (Vita Office Team)",
            "प्रभाग प्रमुख (विटा टीम)" to "Ward Head (Vita Team)"
        )
        exactMap[trimmed]?.let { return it }

        if (trimmed.startsWith("विटा आणि खानापूर")) {
            return "Hon. Shri. Vaibhav (Dada) Patil inspected roads, sanitation, drainage, and citizen amenities across Vita-Khanapur in person, guiding municipal teams for prompt, bin-free civic cleanliness."
        }
        if (trimmed.startsWith("आदर्श इन्स्टिट्यूट")) {
            return "Guided students on youth empowerment, technical education, and social responsibility at AITRC Vita during the NSS Youth Leadership Camp."
        }
        if (trimmed.startsWith("विद्यार्थ्यांच्या श्रमदानातून")) {
            return "Through student shramdaan and large-scale tree plantation, clean roads, campus beautification, and strong environmental awareness were driven across Vita."
        }
        if (trimmed.startsWith("समाजाच्या विविध")) {
            return "Public service across rural development and urban infrastructure received historic national recognition by Hon. President of India in New Delhi."
        }
        return toEnglishDigits(raw)
    }
}
