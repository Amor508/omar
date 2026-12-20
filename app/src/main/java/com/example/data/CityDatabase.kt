package com.example.data

import com.example.model.City

enum class CityRegionFilter(
    val titleAr: String,
    val titleEn: String
) {
    ALL("الكل", "All"),
    EGYPT("محافظات مصر", "Egypt"),
    SUDAN("ولايات السودان", "Sudan"),
    SAUDI_GULF("السعودية والخليج", "Saudi & Gulf"),
    LEVANT_IRAQ("الشام والعراق", "Levant & Iraq"),
    AFRICA("أفريقيا والمغرب", "Africa"),
    ASIA_TURKEY("آسيا وتركيا", "Asia & Turkey"),
    EUROPE("أوروبا", "Europe"),
    AMERICAS_OCEANIA("أمريكا وأستراليا", "Americas & Oceania")
}

object CityDatabase {

    val CITIES: List<City> by lazy {
        listOf(
            // =========================================================================
            // 1. ALL 27 GOVERNORATES OF EGYPT + KEY EGYPTIAN CITIES (جميع محافظات مصر)
            // =========================================================================
            City("القاهرة", "Cairo", "مصر", "Egypt", 30.0444, 31.2357, "Africa/Cairo"),
            City("الإسكندرية", "Alexandria", "مصر", "Egypt", 31.2001, 29.9187, "Africa/Cairo"),
            City("الجيزة", "Giza", "مصر", "Egypt", 30.0131, 31.2089, "Africa/Cairo"),
            City("القليوبية (بنها)", "Qalyubia (Banha)", "مصر", "Egypt", 30.4660, 31.1848, "Africa/Cairo"),
            City("الدقهلية (المنصورة)", "Dakahlia (Mansoura)", "مصر", "Egypt", 31.0409, 31.3785, "Africa/Cairo"),
            City("الشرقية (الزقازيق)", "Sharqia (Zagazig)", "مصر", "Egypt", 30.5877, 31.5020, "Africa/Cairo"),
            City("الغربية (طنطا)", "Gharbia (Tanta)", "مصر", "Egypt", 30.7865, 31.0004, "Africa/Cairo"),
            City("المنوفية (شبين الكوم)", "Monufia (Shibin El Kom)", "مصر", "Egypt", 30.5526, 31.0101, "Africa/Cairo"),
            City("البحيرة (دمنهور)", "Beheira (Damanhur)", "مصر", "Egypt", 31.0409, 30.4700, "Africa/Cairo"),
            City("كفر الشيخ", "Kafr El Sheikh", "مصر", "Egypt", 31.1107, 30.9388, "Africa/Cairo"),
            City("دمياط", "Damietta", "مصر", "Egypt", 31.4175, 31.8144, "Africa/Cairo"),
            City("بورسعيد", "Port Said", "مصر", "Egypt", 31.2653, 32.3019, "Africa/Cairo"),
            City("الإسماعيلية", "Ismailia", "مصر", "Egypt", 30.5965, 32.2715, "Africa/Cairo"),
            City("السويس", "Suez", "مصر", "Egypt", 29.9668, 32.5498, "Africa/Cairo"),
            City("الفيوم", "Faiyum", "مصر", "Egypt", 29.3084, 30.8428, "Africa/Cairo"),
            City("بني سويف", "Beni Suef", "مصر", "Egypt", 29.0661, 31.0994, "Africa/Cairo"),
            City("المنيا", "Minya", "مصر", "Egypt", 28.0871, 30.7618, "Africa/Cairo"),
            City("أسيوط", "Asyut", "مصر", "Egypt", 27.1809, 31.1837, "Africa/Cairo"),
            City("سوهاج", "Sohag", "مصر", "Egypt", 26.5569, 31.6948, "Africa/Cairo"),
            City("قنا", "Qena", "مصر", "Egypt", 26.1551, 32.7160, "Africa/Cairo"),
            City("الأقصر", "Luxor", "مصر", "Egypt", 25.6872, 32.6396, "Africa/Cairo"),
            City("أسوان", "Aswan", "مصر", "Egypt", 24.0889, 32.8998, "Africa/Cairo"),
            City("البحر الأحمر (الغردقة)", "Red Sea (Hurghada)", "مصر", "Egypt", 27.2579, 33.8116, "Africa/Cairo"),
            City("الوادي الجديد (الخارجة)", "New Valley (Kharga)", "مصر", "Egypt", 25.4400, 30.5586, "Africa/Cairo"),
            City("مطروح (مرسى مطروح)", "Matrouh (Marsa Matruh)", "مصر", "Egypt", 31.3543, 27.2373, "Africa/Cairo"),
            City("شمال سيناء (العريش)", "North Sinai (Arish)", "مصر", "Egypt", 31.1321, 33.8033, "Africa/Cairo"),
            City("جنوب سيناء (الطور)", "South Sinai (El Tor)", "مصر", "Egypt", 28.2417, 33.6222, "Africa/Cairo"),
            // Major Egyptian Cities & Hubs
            City("شرم الشيخ", "Sharm El Sheikh", "مصر", "Egypt", 27.9158, 34.3300, "Africa/Cairo"),
            City("السادس من أكتوبر", "6th of October", "مصر", "Egypt", 29.9285, 30.9188, "Africa/Cairo"),
            City("القاهرة الجديدة", "New Cairo", "مصر", "Egypt", 30.0074, 31.4913, "Africa/Cairo"),
            City("العاشر من رمضان", "10th of Ramadan", "مصر", "Egypt", 30.2994, 31.7422, "Africa/Cairo"),
            City("المحلة الكبرى", "El-Mahalla El-Kubra", "مصر", "Egypt", 30.9706, 31.1669, "Africa/Cairo"),
            City("العلمين الجديدة", "New Alamein", "مصر", "Egypt", 30.8301, 28.9544, "Africa/Cairo"),
            City("واحة سيوة", "Siwa Oasis", "مصر", "Egypt", 29.2032, 25.5195, "Africa/Cairo"),
            City("دهب", "Dahab", "مصر", "Egypt", 28.5091, 34.5136, "Africa/Cairo"),
            City("مرسى علم", "Marsa Alam", "مصر", "Egypt", 25.0676, 34.8790, "Africa/Cairo"),

            // =========================================================================
            // 2. ALL 18 STATES OF SUDAN + KEY SUDANESE CITIES (جميع ولايات السودان)
            // =========================================================================
            City("الخرطوم", "Khartoum", "السودان", "Sudan", 15.5007, 32.5599, "Africa/Khartoum"),
            City("أم درمان", "Omdurman", "السودان", "Sudan", 15.6445, 32.4777, "Africa/Khartoum"),
            City("الخرطوم بحري", "Khartoum North (Bahri)", "السودان", "Sudan", 15.6333, 32.5333, "Africa/Khartoum"),
            City("الجزيرة (ود مدني)", "Al Jazirah (Wad Madani)", "السودان", "Sudan", 14.4012, 33.5199, "Africa/Khartoum"),
            City("البحر الأحمر (بورتسودان)", "Red Sea (Port Sudan)", "السودان", "Sudan", 19.6158, 37.2164, "Africa/Khartoum"),
            City("نهر النيل (الدامر)", "River Nile (Al-Damar)", "السودان", "Sudan", 17.5928, 33.9721, "Africa/Khartoum"),
            City("عطبرة", "Atbara", "السودان", "Sudan", 17.7022, 33.9864, "Africa/Khartoum"),
            City("شندي", "Shendi", "السودان", "Sudan", 16.6915, 33.4341, "Africa/Khartoum"),
            City("الشمالية (دنقلا)", "Northern State (Dongola)", "السودان", "Sudan", 19.1698, 30.4749, "Africa/Khartoum"),
            City("مروي", "Merowe", "السودان", "Sudan", 18.4704, 31.8113, "Africa/Khartoum"),
            City("كسلا", "Kassala", "السودان", "Sudan", 15.4510, 36.4000, "Africa/Khartoum"),
            City("القضارف", "Al Qadarif", "السودان", "Sudan", 14.0349, 35.3834, "Africa/Khartoum"),
            City("سنار (سنجة)", "Sennar (Singa)", "السودان", "Sudan", 13.1500, 33.9333, "Africa/Khartoum"),
            City("النيل الأبيض (ربك)", "White Nile (Rabak)", "السودان", "Sudan", 13.1809, 32.7400, "Africa/Khartoum"),
            City("كوستي", "Kosti", "السودان", "Sudan", 13.1629, 32.6635, "Africa/Khartoum"),
            City("النيل الأزرق (الدمازين)", "Blue Nile (Ed Damazin)", "السودان", "Sudan", 11.7891, 34.3592, "Africa/Khartoum"),
            City("شمال كردفان (الأبيض)", "North Kordofan (El-Obeid)", "السودان", "Sudan", 13.1833, 30.2167, "Africa/Khartoum"),
            City("جنوب كردفان (كادقلي)", "South Kordofan (Kadugli)", "السودان", "Sudan", 11.0111, 29.7183, "Africa/Khartoum"),
            City("غرب كردفان (الفولة)", "West Kordofan (Al-Fulah)", "السودان", "Sudan", 11.7329, 28.3579, "Africa/Khartoum"),
            City("شمال دارفور (الفاشر)", "North Darfur (El Fasher)", "السودان", "Sudan", 13.6279, 25.3494, "Africa/Khartoum"),
            City("جنوب دارفور (نيالا)", "South Darfur (Nyala)", "السودان", "Sudan", 12.0489, 24.8807, "Africa/Khartoum"),
            City("غرب دارفور (الجنينة)", "West Darfur (Geneina)", "السودان", "Sudan", 13.4526, 22.4473, "Africa/Khartoum"),
            City("وسط دارفور (زالنجي)", "Central Darfur (Zalingei)", "السودان", "Sudan", 12.9092, 23.4706, "Africa/Khartoum"),
            City("شرق دارفور (الضعين)", "East Darfur (Ed Daein)", "السودان", "Sudan", 11.4619, 26.1258, "Africa/Khartoum"),

            // =========================================================================
            // 3. SAUDI ARABIA & ARABIAN GULF (المملكة العربية السعودية والخليج العربي)
            // =========================================================================
            City("مكة المكرمة", "Makkah", "المملكة العربية السعودية", "Saudi Arabia", 21.3891, 39.8579, "Asia/Riyadh"),
            City("المدينة المنورة", "Madinah", "المملكة العربية السعودية", "Saudi Arabia", 24.5247, 39.5692, "Asia/Riyadh"),
            City("الرياض", "Riyadh", "المملكة العربية السعودية", "Saudi Arabia", 24.7136, 46.6753, "Asia/Riyadh"),
            City("جدة", "Jeddah", "المملكة العربية السعودية", "Saudi Arabia", 21.5433, 39.1728, "Asia/Riyadh"),
            City("الطائف", "Taif", "المملكة العربية السعودية", "Saudi Arabia", 21.2703, 40.4158, "Asia/Riyadh"),
            City("الدمام", "Dammam", "المملكة العربية السعودية", "Saudi Arabia", 26.4207, 50.0888, "Asia/Riyadh"),
            City("الخبر", "Khobar", "المملكة العربية السعودية", "Saudi Arabia", 26.2172, 50.1971, "Asia/Riyadh"),
            City("الأحساء (الهفوف)", "Al-Ahsa (Hofuf)", "المملكة العربية السعودية", "Saudi Arabia", 25.3800, 49.5888, "Asia/Riyadh"),
            City("القصيم (بريدة)", "Qassim (Buraidah)", "المملكة العربية السعودية", "Saudi Arabia", 26.3260, 43.9750, "Asia/Riyadh"),
            City("عسير (أبها)", "Asir (Abha)", "المملكة العربية السعودية", "Saudi Arabia", 18.2164, 42.5053, "Asia/Riyadh"),
            City("خميس مشيط", "Khamis Mushait", "المملكة العربية السعودية", "Saudi Arabia", 18.3000, 42.7333, "Asia/Riyadh"),
            City("تبوك", "Tabuk", "المملكة العربية السعودية", "Saudi Arabia", 28.3835, 36.5662, "Asia/Riyadh"),
            City("حائل", "Hail", "المملكة العربية السعودية", "Saudi Arabia", 27.5114, 41.7208, "Asia/Riyadh"),
            City("جازان", "Jazan", "المملكة العربية السعودية", "Saudi Arabia", 16.8892, 42.5511, "Asia/Riyadh"),
            City("نجران", "Najran", "المملكة العربية السعودية", "Saudi Arabia", 17.4924, 44.1277, "Asia/Riyadh"),
            City("الباحة", "Al-Baha", "المملكة العربية السعودية", "Saudi Arabia", 20.0129, 41.4677, "Asia/Riyadh"),
            City("ينبع", "Yanbu", "المملكة العربية السعودية", "Saudi Arabia", 24.0895, 38.0618, "Asia/Riyadh"),
            City("الجوف (سكاكا)", "Al-Jouf (Sakaka)", "المملكة العربية السعودية", "Saudi Arabia", 29.9697, 40.2064, "Asia/Riyadh"),
            City("عرعر", "Arar", "المملكة العربية السعودية", "Saudi Arabia", 30.9753, 41.0381, "Asia/Riyadh"),
            City("العلا", "AlUla", "المملكة العربية السعودية", "Saudi Arabia", 26.6085, 37.9232, "Asia/Riyadh"),

            City("أبو ظبي", "Abu Dhabi", "الإمارات العربية المتحدة", "UAE", 24.4539, 54.3773, "Asia/Dubai"),
            City("دبي", "Dubai", "الإمارات العربية المتحدة", "UAE", 25.2048, 55.2708, "Asia/Dubai"),
            City("الشارقة", "Sharjah", "الإمارات العربية المتحدة", "UAE", 25.3463, 55.4209, "Asia/Dubai"),
            City("العين", "Al Ain", "الإمارات العربية المتحدة", "UAE", 24.2075, 55.7447, "Asia/Dubai"),
            City("عجمان", "Ajman", "الإمارات العربية المتحدة", "UAE", 25.4052, 55.5136, "Asia/Dubai"),
            City("رأس الخيمة", "Ras Al Khaimah", "الإمارات العربية المتحدة", "UAE", 25.7895, 55.9432, "Asia/Dubai"),
            City("الفجيرة", "Fujairah", "الإمارات العربية المتحدة", "UAE", 25.1288, 56.3265, "Asia/Dubai"),

            City("الكويت", "Kuwait City", "الكويت", "Kuwait", 29.3759, 47.9774, "Asia/Kuwait"),
            City("الجهراء", "Al Jahra", "الكويت", "Kuwait", 29.3375, 47.6581, "Asia/Kuwait"),
            City("الدوحة", "Doha", "قطر", "Qatar", 25.2854, 51.5310, "Asia/Qatar"),
            City("الوكرة", "Al Wakrah", "قطر", "Qatar", 25.1715, 51.6034, "Asia/Qatar"),
            City("المنامة", "Manama", "البحرين", "Bahrain", 26.2285, 50.5860, "Asia/Bahrain"),
            City("مسقط", "Muscat", "سلطنة عُمان", "Oman", 23.5880, 58.3829, "Asia/Muscat"),
            City("صلالة", "Salalah", "سلطنة عُمان", "Oman", 17.0151, 54.0924, "Asia/Muscat"),
            City("نزوى", "Nizwa", "سلطنة عُمان", "Oman", 22.9333, 57.5333, "Asia/Muscat"),
            City("صنعاء", "Sana'a", "اليمن", "Yemen", 15.3694, 44.1910, "Asia/Aden"),
            City("عدن", "Aden", "اليمن", "Yemen", 12.7855, 45.0187, "Asia/Aden"),
            City("تعز", "Taiz", "اليمن", "Yemen", 13.5795, 44.0209, "Asia/Aden"),
            City("حضرموت (المكلا)", "Hadhramaut (Mukalla)", "اليمن", "Yemen", 14.5425, 49.1242, "Asia/Aden"),

            // =========================================================================
            // 4. LEVANT & IRAQ (بلاد الشام والعراق)
            // =========================================================================
            City("القدس الشريف", "Jerusalem", "فلسطين", "Palestine", 31.7683, 35.2137, "Asia/Hebron"),
            City("غزة", "Gaza", "فلسطين", "Palestine", 31.5017, 34.4668, "Asia/Gaza"),
            City("الخليل", "Hebron", "فلسطين", "Palestine", 31.5326, 35.0998, "Asia/Hebron"),
            City("نابلس", "Nablus", "فلسطين", "Palestine", 32.2211, 35.2544, "Asia/Hebron"),
            City("رام الله", "Ramallah", "فلسطين", "Palestine", 31.9038, 35.2034, "Asia/Hebron"),
            City("حيفا", "Haifa", "فلسطين", "Palestine", 32.7940, 34.9896, "Asia/Hebron"),
            City("عمّان", "Amman", "الأردن", "Jordan", 31.9454, 35.9284, "Asia/Amman"),
            City("إربد", "Irbid", "الأردن", "Jordan", 32.5568, 35.8469, "Asia/Amman"),
            City("الزرقاء", "Zarqa", "الأردن", "Jordan", 32.0728, 36.0880, "Asia/Amman"),
            City("العقبة", "Aqaba", "الأردن", "Jordan", 29.5321, 35.0063, "Asia/Amman"),
            City("دمشق", "Damascus", "سوريا", "Syria", 33.5138, 36.2765, "Asia/Damascus"),
            City("حلب", "Aleppo", "سوريا", "Syria", 36.2021, 37.1343, "Asia/Damascus"),
            City("حمص", "Homs", "سوريا", "Syria", 34.7324, 36.7137, "Asia/Damascus"),
            City("حماة", "Hama", "سوريا", "Syria", 35.1318, 36.7578, "Asia/Damascus"),
            City("اللاذقية", "Latakia", "سوريا", "Syria", 35.5317, 35.7901, "Asia/Damascus"),
            City("بيروت", "Beirut", "لبنان", "Lebanon", 33.8938, 35.5018, "Asia/Beirut"),
            City("طرابلس الشام", "Tripoli (Lebanon)", "لبنان", "Lebanon", 34.4367, 35.8497, "Asia/Beirut"),
            City("صيدا", "Sidon", "لبنان", "Lebanon", 33.5571, 35.3729, "Asia/Beirut"),
            City("بغداد", "Baghdad", "العراق", "Iraq", 33.3152, 44.3661, "Asia/Baghdad"),
            City("البصرة", "Basra", "العراق", "Iraq", 30.5085, 47.7804, "Asia/Baghdad"),
            City("الموصل", "Mosul", "العراق", "Iraq", 36.3400, 43.1300, "Asia/Baghdad"),
            City("أربيل", "Erbil", "العراق", "Iraq", 36.1901, 44.0091, "Asia/Baghdad"),
            City("النجف", "Najaf", "العراق", "Iraq", 32.0000, 44.3360, "Asia/Baghdad"),
            City("كربلاء", "Karbala", "العراق", "Iraq", 32.6160, 44.0249, "Asia/Baghdad"),
            City("السليمانية", "Sulaymaniyah", "العراق", "Iraq", 35.5650, 45.4329, "Asia/Baghdad"),
            City("كركوك", "Kirkuk", "العراق", "Iraq", 35.4681, 44.3922, "Asia/Baghdad"),

            // =========================================================================
            // 5. MAGHREB & AFRICA (المغرب العربي وأفريقيا)
            // =========================================================================
            City("الرباط", "Rabat", "المغرب", "Morocco", 34.0209, -6.8416, "Africa/Casablanca"),
            City("الدار البيضاء", "Casablanca", "المغرب", "Morocco", 33.5731, -7.5898, "Africa/Casablanca"),
            City("مراكش", "Marrakech", "المغرب", "Morocco", 31.6295, -7.9811, "Africa/Casablanca"),
            City("فاس", "Fes", "المغرب", "Morocco", 34.0331, -5.0003, "Africa/Casablanca"),
            City("طنجة", "Tangier", "المغرب", "Morocco", 35.7595, -5.8340, "Africa/Casablanca"),
            City("أغادير", "Agadir", "المغرب", "Morocco", 30.4278, -9.5981, "Africa/Casablanca"),
            City("مكناس", "Meknes", "المغرب", "Morocco", 33.8935, -5.5473, "Africa/Casablanca"),
            City("الجزائر", "Algiers", "الجزائر", "Algeria", 36.7538, 3.0588, "Africa/Algiers"),
            City("وهران", "Oran", "الجزائر", "Algeria", 35.6987, -0.6349, "Africa/Algiers"),
            City("قسنطينة", "Constantine", "الجزائر", "Algeria", 36.3650, 6.6147, "Africa/Algiers"),
            City("عنابة", "Annaba", "الجزائر", "Algeria", 36.9000, 7.7667, "Africa/Algiers"),
            City("تلمسان", "Tlemcen", "الجزائر", "Algeria", 34.8783, -1.3150, "Africa/Algiers"),
            City("تونس", "Tunis", "تونس", "Tunisia", 36.8065, 10.1815, "Africa/Tunis"),
            City("صفاقس", "Sfax", "تونس", "Tunisia", 34.7406, 10.7603, "Africa/Tunis"),
            City("سوسة", "Sousse", "تونس", "Tunisia", 35.8256, 10.6369, "Africa/Tunis"),
            City("القيروان", "Kairouan", "تونس", "Tunisia", 35.6781, 10.0963, "Africa/Tunis"),
            City("طرابلس", "Tripoli", "ليبيا", "Libya", 32.8872, 13.1913, "Africa/Tripoli"),
            City("بنغازي", "Benghazi", "ليبيا", "Libya", 32.1166, 20.0686, "Africa/Tripoli"),
            City("مصراتة", "Misrata", "ليبيا", "Libya", 32.3754, 15.0925, "Africa/Tripoli"),
            City("سبها", "Sabha", "ليبيا", "Libya", 27.0377, 14.4283, "Africa/Tripoli"),
            City("نواكشوط", "Nouakchott", "موريتانيا", "Mauritania", 18.0735, -15.9582, "Africa/Nouakchott"),
            City("مقديشو", "Mogadishu", "الصومال", "Somalia", 2.0469, 45.3182, "Africa/Mogadishu"),
            City("جيبوتي", "Djibouti", "جيبوتي", "Djibouti", 11.5886, 43.1456, "Africa/Djibouti"),
            City("موروني", "Moroni", "جزر القمر", "Comoros", -11.7172, 43.2473, "Indian/Comoro"),
            City("نجامينا", "N'Djamena", "تشاد", "Chad", 12.1348, 15.0557, "Africa/Ndjamena"),
            City("لاغوس", "Lagos", "نيجيريا", "Nigeria", 6.5244, 3.3792, "Africa/Lagos"),
            City("كانو", "Kano", "نيجيريا", "Nigeria", 12.0022, 8.5920, "Africa/Lagos"),
            City("أبوجا", "Abuja", "نيجيريا", "Nigeria", 9.0765, 7.3986, "Africa/Lagos"),
            City("داكار", "Dakar", "السنغال", "Senegal", 14.7167, -17.4677, "Africa/Dakar"),
            City("أديس أبابا", "Addis Ababa", "إثيوبيا", "Ethiopia", 9.0320, 38.7469, "Africa/Addis_Ababa"),
            City("نيروبي", "Nairobi", "كينيا", "Kenya", -1.2921, 36.8219, "Africa/Nairobi"),
            City("جوهانسبرغ", "Johannesburg", "جنوب أفريقيا", "South Africa", -26.2041, 28.0473, "Africa/Johannesburg"),
            City("كيب تاون", "Cape Town", "جنوب أفريقيا", "South Africa", -33.9249, 18.4241, "Africa/Johannesburg"),

            // =========================================================================
            // 6. TURKEY & ASIA (تركيا وآسيا الإسلامية والعالمية)
            // =========================================================================
            City("إسطنبول", "Istanbul", "تركيا", "Turkey", 41.0082, 28.9784, "Europe/Istanbul"),
            City("أنقرة", "Ankara", "تركيا", "Turkey", 39.9334, 32.8597, "Europe/Istanbul"),
            City("إزمير", "Izmir", "تركيا", "Turkey", 38.4237, 27.1428, "Europe/Istanbul"),
            City("بورصة", "Bursa", "تركيا", "Turkey", 40.1885, 29.0610, "Europe/Istanbul"),
            City("قونية", "Konya", "تركيا", "Turkey", 37.8746, 32.4932, "Europe/Istanbul"),
            City("أنطاليا", "Antalya", "تركيا", "Turkey", 36.8969, 30.7133, "Europe/Istanbul"),
            City("طرابزون", "Trabzon", "تركيا", "Turkey", 41.0027, 39.7168, "Europe/Istanbul"),
            City("غازي عنتاب", "Gaziantep", "تركيا", "Turkey", 37.0662, 37.3833, "Europe/Istanbul"),

            City("جاكرتا", "Jakarta", "إندونيسيا", "Indonesia", -6.2088, 106.8456, "Asia/Jakarta"),
            City("سورابايا", "Surabaya", "إندونيسيا", "Indonesia", -7.2575, 112.7521, "Asia/Jakarta"),
            City("باندونغ", "Bandung", "إندونيسيا", "Indonesia", -6.9175, 107.6191, "Asia/Jakarta"),
            City("بالي (دينباسار)", "Bali (Denpasar)", "إندونيسيا", "Indonesia", -8.6705, 115.2126, "Asia/Makassar"),
            City("كوالالمبور", "Kuala Lumpur", "ماليزيا", "Malaysia", 3.1390, 101.6869, "Asia/Kuala_Lumpur"),
            City("بينانغ", "Penang", "ماليزيا", "Malaysia", 5.4164, 100.3327, "Asia/Kuala_Lumpur"),
            City("جوهر بهرو", "Johor Bahru", "ماليزيا", "Malaysia", 1.4927, 103.7414, "Asia/Kuala_Lumpur"),
            City("بندر سري بكاوان", "Bandar Seri Begawan", "بروناي", "Brunei", 4.9031, 114.9398, "Asia/Brunei"),
            City("سنغافورة", "Singapore", "سنغافورة", "Singapore", 1.3521, 103.8198, "Asia/Singapore"),

            City("إسلام آباد", "Islamabad", "باكستان", "Pakistan", 33.6844, 73.0479, "Asia/Karachi"),
            City("كراتشي", "Karachi", "باكستان", "Pakistan", 24.8607, 67.0011, "Asia/Karachi"),
            City("لاهور", "Lahore", "باكستان", "Pakistan", 31.5204, 74.3587, "Asia/Karachi"),
            City("بيشاور", "Peshawar", "باكستان", "Pakistan", 34.0151, 71.5249, "Asia/Karachi"),
            City("نيودلهي", "New Delhi", "الهند", "India", 28.6139, 77.2090, "Asia/Kolkata"),
            City("مومباي", "Mumbai", "الهند", "India", 19.0760, 72.8777, "Asia/Kolkata"),
            City("حيدر آباد", "Hyderabad", "الهند", "India", 17.3850, 78.4867, "Asia/Kolkata"),
            City("بنغالور", "Bengaluru", "الهند", "India", 12.9716, 77.5946, "Asia/Kolkata"),
            City("دكا", "Dhaka", "بنغلاديش", "Bangladesh", 23.8103, 90.4125, "Asia/Dhaka"),
            City("كابول", "Kabul", "أفغانستان", "Afghanistan", 34.5553, 69.2075, "Asia/Kabul"),

            City("طشقند", "Tashkent", "أوزبكستان", "Uzbekistan", 41.2995, 69.2401, "Asia/Tashkent"),
            City("سمرقند", "Samarkand", "أوزبكستان", "Uzbekistan", 39.6542, 66.9597, "Asia/Samarkand"),
            City("بخارى", "Bukhara", "أوزبكستان", "Uzbekistan", 39.7747, 64.4286, "Asia/Samarkand"),
            City("أستانا", "Astana", "كازاخستان", "Kazakhstan", 51.1605, 71.4704, "Asia/Almaty"),
            City("ألماتي", "Almaty", "كازاخستان", "Kazakhstan", 43.2220, 76.8512, "Asia/Almaty"),
            City("باكو", "Baku", "أذربيجان", "Azerbaijan", 40.4093, 49.8671, "Asia/Baku"),
            City("طهران", "Tehran", "إيران", "Iran", 35.6892, 51.3890, "Asia/Tehran"),
            City("طوكيو", "Tokyo", "اليابان", "Japan", 35.6762, 139.6503, "Asia/Tokyo"),
            City("أوساكا", "Osaka", "اليابان", "Japan", 34.6937, 135.5023, "Asia/Tokyo"),
            City("سول", "Seoul", "كوريا الجنوبية", "South Korea", 37.5665, 126.9780, "Asia/Seoul"),
            City("بكين", "Beijing", "الصين", "China", 39.9042, 116.4074, "Asia/Shanghai"),
            City("شنغهاي", "Shanghai", "الصين", "China", 31.2304, 121.4737, "Asia/Shanghai"),
            City("هونغ كونغ", "Hong Kong", "الصين", "China", 22.3193, 114.1694, "Asia/Hong_Kong"),
            City("بانكوك", "Bangkok", "تايلاند", "Thailand", 13.7563, 100.5018, "Asia/Bangkok"),
            City("مانيلا", "Manila", "الفلبين", "Philippines", 14.5995, 120.9842, "Asia/Manila"),

            // =========================================================================
            // 7. EUROPE (أوروبا)
            // =========================================================================
            City("لندن", "London", "المملكة المتحدة", "United Kingdom", 51.5074, -0.1278, "Europe/London"),
            City("مانشستر", "Manchester", "المملكة المتحدة", "United Kingdom", 53.4808, -2.2426, "Europe/London"),
            City("برمنغهام", "Birmingham", "المملكة المتحدة", "United Kingdom", 52.4862, -1.8904, "Europe/London"),
            City("ليفربول", "Liverpool", "المملكة المتحدة", "United Kingdom", 53.4084, -2.9916, "Europe/London"),
            City("إدنبرة", "Edinburgh", "المملكة المتحدة", "United Kingdom", 55.9533, -3.1883, "Europe/London"),
            City("باريس", "Paris", "فرنسا", "France", 48.8566, 2.3522, "Europe/Paris"),
            City("مارسيليا", "Marseille", "فرنسا", "France", 43.2965, 5.3698, "Europe/Paris"),
            City("ليون", "Lyon", "فرنسا", "France", 45.7640, 4.8357, "Europe/Paris"),
            City("برلين", "Berlin", "ألمانيا", "Germany", 52.5200, 13.4050, "Europe/Berlin"),
            City("ميونخ", "Munich", "ألمانيا", "Germany", 48.1351, 11.5820, "Europe/Berlin"),
            City("فرانكفورت", "Frankfurt", "ألمانيا", "Germany", 50.1109, 8.6821, "Europe/Berlin"),
            City("هامبورغ", "Hamburg", "ألمانيا", "Germany", 53.5511, 9.9937, "Europe/Berlin"),
            City("كولونيا", "Cologne", "ألمانيا", "Germany", 50.9375, 6.9603, "Europe/Berlin"),
            City("مدريد", "Madrid", "إسبانيا", "Spain", 40.4168, -3.7038, "Europe/Madrid"),
            City("برشلونة", "Barcelona", "إسبانيا", "Spain", 41.3874, 2.1686, "Europe/Madrid"),
            City("غرناطة", "Granada", "إسبانيا", "Spain", 37.1773, -3.5986, "Europe/Madrid"),
            City("قرطبة", "Cordoba", "إسبانيا", "Spain", 37.8882, -4.7794, "Europe/Madrid"),
            City("روما", "Rome", "إيطاليا", "Italy", 41.9028, 12.4964, "Europe/Rome"),
            City("ميلانو", "Milan", "إيطاليا", "Italy", 45.4642, 9.1900, "Europe/Rome"),
            City("أمستردام", "Amsterdam", "هولندا", "Netherlands", 52.3676, 4.9041, "Europe/Amsterdam"),
            City("روتردام", "Rotterdam", "هولندا", "Netherlands", 51.9244, 4.4777, "Europe/Amsterdam"),
            City("بروكسل", "Brussels", "بلجيكا", "Belgium", 50.8503, 4.3517, "Europe/Brussels"),
            City("زيورخ", "Zurich", "سويسرا", "Switzerland", 47.3769, 8.5417, "Europe/Zurich"),
            City("جنيف", "Geneva", "سويسرا", "Switzerland", 46.2044, 6.1432, "Europe/Zurich"),
            City("فيينا", "Vienna", "النمسا", "Austria", 48.2082, 16.3738, "Europe/Vienna"),
            City("ستوكهولم", "Stockholm", "السويد", "Sweden", 59.3293, 18.0686, "Europe/Stockholm"),
            City("مالمو", "Malmo", "السويد", "Sweden", 55.6050, 13.0038, "Europe/Stockholm"),
            City("أوسلو", "Oslo", "النرويج", "Norway", 59.9139, 10.7522, "Europe/Oslo"),
            City("كوبنهاغن", "Copenhagen", "الدنمارك", "Denmark", 55.6761, 12.5683, "Europe/Copenhagen"),
            City("سراييفو", "Sarajevo", "البوسنة والهرسك", "Bosnia and Herzegovina", 43.8563, 18.4131, "Europe/Sarajevo"),
            City("تيرانا", "Tirana", "ألبانيا", "Albania", 41.3275, 19.8187, "Europe/Tirane"),
            City("أثينا", "Athens", "اليونان", "Greece", 37.9838, 23.7275, "Europe/Athens"),
            City("موسكو", "Moscow", "روسيا", "Russia", 55.7558, 37.6173, "Europe/Moscow"),
            City("قازان", "Kazan", "روسيا", "Russia", 55.7963, 49.1088, "Europe/Moscow"),
            City("دبلن", "Dublin", "أيرلندا", "Ireland", 53.3498, -6.2603, "Europe/Dublin"),
            City("لشبونة", "Lisbon", "البرتغال", "Portugal", 38.7223, -9.1393, "Europe/Lisbon"),

            // =========================================================================
            // 8. AMERICAS & OCEANIA (الأمريكتان وأستراليا ونيوزيلندا)
            // =========================================================================
            City("نيويورك", "New York", "الولايات المتحدة", "USA", 40.7128, -74.0060, "America/New_York"),
            City("واشنطن العاصمة", "Washington, D.C.", "الولايات المتحدة", "USA", 38.9072, -77.0369, "America/New_York"),
            City("شيكاغو", "Chicago", "الولايات المتحدة", "USA", 41.8781, -87.6298, "America/Chicago"),
            City("لوس أنجلوس", "Los Angeles", "الولايات المتحدة", "USA", 34.0522, -118.2437, "America/Los_Angeles"),
            City("هيوستن", "Houston", "الولايات المتحدة", "USA", 29.7604, -95.3698, "America/Chicago"),
            City("دالاس", "Dallas", "الولايات المتحدة", "USA", 32.7767, -96.7970, "America/Chicago"),
            City("ديترويت (ديربورن)", "Detroit (Dearborn)", "الولايات المتحدة", "USA", 42.3223, -83.1763, "America/Detroit"),
            City("ميامي", "Miami", "الولايات المتحدة", "USA", 25.7617, -80.1918, "America/New_York"),
            City("سان فرانسيسكو", "San Francisco", "الولايات المتحدة", "USA", 37.7749, -122.4194, "America/Los_Angeles"),
            City("بوسطن", "Boston", "الولايات المتحدة", "USA", 42.3601, -71.0589, "America/New_York"),
            City("سياتل", "Seattle", "الولايات المتحدة", "USA", 47.6062, -122.3321, "America/Los_Angeles"),
            City("أتلانتا", "Atlanta", "الولايات المتحدة", "USA", 33.7490, -84.3880, "America/New_York"),

            City("تورونتو", "Toronto", "كندا", "Canada", 43.6532, -79.3832, "America/Toronto"),
            City("مونتريال", "Montreal", "كندا", "Canada", 45.5017, -73.5673, "America/Toronto"),
            City("أوتاوا", "Ottawa", "كندا", "Canada", 45.4215, -75.6972, "America/Toronto"),
            City("فانكوفر", "Vancouver", "كندا", "Canada", 49.2827, -123.1207, "America/Vancouver"),
            City("كالغاري", "Calgary", "كندا", "Canada", 51.0447, -114.0719, "America/Edmonton"),
            City("إدمونتون", "Edmonton", "كندا", "Canada", 53.5461, -113.4938, "America/Edmonton"),

            City("مكسيكو سيتي", "Mexico City", "المكسيك", "Mexico", 19.4326, -99.1332, "America/Mexico_City"),
            City("ساو باولو", "Sao Paulo", "البرازيل", "Brazil", -23.5505, -46.6333, "America/Sao_Paulo"),
            City("ريو دي جانيرو", "Rio de Janeiro", "البرازيل", "Brazil", -22.9068, -43.1729, "America/Sao_Paulo"),
            City("بوينس آيرس", "Buenos Aires", "الأرجنتين", "Argentina", -34.6037, -58.3816, "America/Argentina/Buenos_Aires"),

            City("سيدني", "Sydney", "أستراليا", "Australia", -33.8688, 151.2093, "Australia/Sydney"),
            City("ملبورن", "Melbourne", "أستراليا", "Australia", -37.8136, 144.9631, "Australia/Melbourne"),
            City("بريزبن", "Brisbane", "أستراليا", "Australia", -27.4698, 153.0251, "Australia/Brisbane"),
            City("بيرث", "Perth", "أستراليا", "Australia", -31.9505, 115.8605, "Australia/Perth"),
            City("أوكلاند", "Auckland", "نيوزيلندا", "New Zealand", -36.8509, 174.7645, "Pacific/Auckland"),
            City("ويلينغتون", "Wellington", "نيوزيلندا", "New Zealand", -41.2865, 174.7762, "Pacific/Auckland")
        )
    }

    fun resolveRegion(city: City): CityRegionFilter = when (city.countryEn) {
        "Egypt" -> CityRegionFilter.EGYPT
        "Sudan" -> CityRegionFilter.SUDAN
        "Saudi Arabia", "UAE", "Kuwait", "Qatar", "Bahrain", "Oman", "Yemen" -> CityRegionFilter.SAUDI_GULF
        "Palestine", "Jordan", "Syria", "Lebanon", "Iraq" -> CityRegionFilter.LEVANT_IRAQ
        "Morocco", "Algeria", "Tunisia", "Libya", "Mauritania", "Somalia",
        "Djibouti", "Comoros", "Chad", "Nigeria", "Senegal", "Ethiopia",
        "Kenya", "South Africa" -> CityRegionFilter.AFRICA
        "Turkey", "Indonesia", "Malaysia", "Brunei", "Singapore", "Pakistan",
        "India", "Bangladesh", "Afghanistan", "Uzbekistan", "Kazakhstan",
        "Azerbaijan", "Iran", "Japan", "South Korea", "China", "Thailand",
        "Philippines" -> CityRegionFilter.ASIA_TURKEY
        "United Kingdom", "France", "Germany", "Spain", "Italy", "Netherlands",
        "Belgium", "Switzerland", "Austria", "Sweden", "Norway", "Denmark",
        "Bosnia and Herzegovina", "Albania", "Greece", "Russia", "Ireland",
        "Portugal" -> CityRegionFilter.EUROPE
        else -> CityRegionFilter.AMERICAS_OCEANIA
    }

    /**
     * Normalizes Arabic text for forgiving search (alef hamzas, ta marbuta, ya/alef maqsura, diacritics).
     */
    fun normalizeForSearch(input: String): String {
        val sb = StringBuilder(input.length)
        for (ch in input.trim().lowercase()) {
            when (ch) {
                'أ', 'إ', 'آ', 'ٱ' -> sb.append('ا')
                'ة' -> sb.append('ه')
                'ى' -> sb.append('ي')
                'ؤ' -> sb.append('و')
                'ئ' -> sb.append('ي')
                in '\u064B'..'\u065F', '\u0670', '\u0640' -> Unit // strip Arabic diacritics & tatweel
                else -> sb.append(ch)
            }
        }
        return sb.toString()
    }

    fun countInRegion(region: CityRegionFilter): Int {
        if (region == CityRegionFilter.ALL) return CITIES.size
        return CITIES.count { resolveRegion(it) == region }
    }

    fun searchCities(
        query: String,
        isArabic: Boolean,
        region: CityRegionFilter = CityRegionFilter.ALL
    ): List<City> {
        val scoped = if (region == CityRegionFilter.ALL) {
            CITIES
        } else {
            CITIES.filter { resolveRegion(it) == region }
        }
        if (query.isBlank()) return scoped
        val normalizedQuery = normalizeForSearch(query)
        return scoped.filter { city ->
            // Match both Arabic & English seamlessly regardless of current UI language
            normalizeForSearch(city.nameAr).contains(normalizedQuery) ||
                normalizeForSearch(city.countryAr).contains(normalizedQuery) ||
                city.nameEn.lowercase().contains(normalizedQuery) ||
                city.countryEn.lowercase().contains(normalizedQuery)
        }
    }

    /**
     * Resolves the authoritative local prayer CalculationMethod for a city/country when
     * exporting or sharing an Imsakiya for another country without altering the user's home settings.
     */
    fun resolveDefaultCalculationMethod(
        countryEn: String,
        fallback: com.example.model.CalculationMethod = com.example.model.CalculationMethod.EGYPT
    ): com.example.model.CalculationMethod {
        return when (countryEn.trim()) {
            "Saudi Arabia", "UAE", "Kuwait", "Qatar", "Bahrain", "Oman", "Yemen" ->
                com.example.model.CalculationMethod.MAKKAH
            "Egypt", "Sudan", "Libya", "Syria", "Lebanon", "Palestine", "Jordan", "Iraq",
            "Morocco", "Algeria", "Tunisia", "Mauritania", "Somalia", "Djibouti",
            "Comoros", "Chad", "Nigeria", "Senegal", "Ethiopia", "Kenya", "South Africa" ->
                com.example.model.CalculationMethod.EGYPT
            "USA", "Canada", "Mexico", "Brazil", "Argentina" ->
                com.example.model.CalculationMethod.ISNA
            "Pakistan", "India", "Bangladesh", "Afghanistan" ->
                com.example.model.CalculationMethod.KARACHI
            "Turkey", "Indonesia", "Malaysia", "Brunei", "Singapore", "Uzbekistan",
            "Kazakhstan", "Azerbaijan", "Iran", "Japan", "South Korea", "China",
            "Thailand", "Philippines", "United Kingdom", "France", "Germany", "Spain",
            "Italy", "Netherlands", "Belgium", "Switzerland", "Austria", "Sweden",
            "Norway", "Denmark", "Bosnia and Herzegovina", "Albania", "Greece",
            "Russia", "Ireland", "Portugal", "Australia", "New Zealand" ->
                com.example.model.CalculationMethod.MWL
            else -> fallback
        }
    }

    /**
     * Guarantees a valid IANA timezone ID for a target city (never silently falling back to
     * the user's device timezone when exporting another country's Imsakiya).
     */
    fun resolveReliableTimeZoneId(
        timeZoneId: String,
        latitude: Double,
        longitude: Double
    ): String {
        val trimmed = timeZoneId.trim()
        if (trimmed.isNotEmpty()) {
            try {
                java.time.ZoneId.of(trimmed)
                return trimmed
            } catch (_: Throwable) {
            }
        }
        val nearest = CITIES.minByOrNull { c ->
            val dLat = c.latitude - latitude
            val dLng = c.longitude - longitude
            dLat * dLat + dLng * dLng
        }
        return nearest?.timeZoneId ?: java.time.ZoneId.systemDefault().id
    }

    /**
     * Formats the local UTC offset label for a given IANA timezone on a specific date
     * (e.g., "UTC+3", "UTC-5", "UTC+5:30", "UTC").
     */
    fun formatUtcOffsetLabel(
        timeZoneId: String,
        date: java.time.LocalDate
    ): String {
        return try {
            val zone = java.time.ZoneId.of(timeZoneId)
            val offsetSeconds = java.time.ZonedDateTime.of(date, java.time.LocalTime.NOON, zone).offset.totalSeconds
            if (offsetSeconds == 0) {
                "UTC"
            } else {
                val sign = if (offsetSeconds >= 0) "+" else "-"
                val absSec = kotlin.math.abs(offsetSeconds)
                val hours = absSec / 3600
                val mins = (absSec % 3600) / 60
                if (mins == 0) "UTC$sign$hours" else String.format(java.util.Locale.US, "UTC%s%d:%02d", sign, hours, mins)
            }
        } catch (_: Throwable) {
            ""
        }
    }
}
