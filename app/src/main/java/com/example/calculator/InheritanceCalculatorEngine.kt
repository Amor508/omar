package com.example.calculator

import kotlin.math.abs

enum class DeceasedGender(val labelAr: String, val labelEn: String) {
    MALE("متوفّى (ذكر)", "Deceased Male"),
    FEMALE("متوفّاة (أنثى)", "Deceased Female")
}

data class InheritanceInput(
    val estateAmount: Double = 100_000.0,
    val deceasedGender: DeceasedGender = DeceasedGender.MALE,
    val hasSpouse: Boolean = true,
    val wivesCount: Int = 1,
    val hasFather: Boolean = false,
    val hasMother: Boolean = true,
    val sonsCount: Int = 1,
    val daughtersCount: Int = 1,
    val fullBrothersCount: Int = 0,
    val fullSistersCount: Int = 0
)

data class HeirShareResult(
    val heirTitleAr: String,
    val heirTitleEn: String,
    val count: Int,
    val shareRuleAr: String,
    val shareFraction: Double,
    val totalAmount: Double,
    val perPersonAmount: Double
)

data class InheritanceResult(
    val estateAmount: Double,
    val shares: List<HeirShareResult>,
    val blockedNotesAr: List<String>,
    val isAwlApplied: Boolean,
    val isRaddApplied: Boolean,
    val isUmariyyatayn: Boolean,
    val remainingToTreasury: Double
)

/**
 * Pure Kotlin Islamic Fara'id (المواريث الشرعية) calculator following majority Sunni Fiqh (الجمهور).
 * Covers fixed shares (أصحاب الفروض), residuary heirs (العصبة), Hijab (الحجب),
 * Umariyyatayn (العمريتان), Awl (العول), and Radd (الرد على غير الزوجين).
 */
object InheritanceCalculatorEngine {

    fun calculate(input: InheritanceInput): InheritanceResult {
        val estate = input.estateAmount.coerceAtLeast(0.0)
        val wives = if (input.deceasedGender == DeceasedGender.MALE && input.hasSpouse) {
            input.wivesCount.coerceIn(1, 4)
        } else 0
        val hasHusband = input.deceasedGender == DeceasedGender.FEMALE && input.hasSpouse
        val sons = input.sonsCount.coerceAtLeast(0)
        val daughters = input.daughtersCount.coerceAtLeast(0)
        val fullBrothers = input.fullBrothersCount.coerceAtLeast(0)
        val fullSisters = input.fullSistersCount.coerceAtLeast(0)

        val hasChildren = (sons + daughters) > 0
        val hasMaleDescendant = sons > 0
        val totalSiblings = fullBrothers + fullSisters
        val blockedNotes = mutableListOf<String>()

        if (totalSiblings > 0 && (hasMaleDescendant || input.hasFather)) {
            val blocker = if (hasMaleDescendant && input.hasFather) "الابن والأب"
            else if (hasMaleDescendant) "الابن"
            else "الأب"
            blockedNotes.add("الإخوة والأخوات الأشقاء محجوبون حجب حرمان بوجود $blocker.")
        }

        data class RawShare(
            val key: String,
            val titleAr: String,
            val titleEn: String,
            val count: Int,
            val ruleAr: String,
            var fraction: Double,
            val isSpouse: Boolean = false,
            val isResiduaryOnly: Boolean = false
        )

        val fixedShares = mutableListOf<RawShare>()

        // 1. Spouse fixed share
        var spouseFraction = 0.0
        if (hasHusband) {
            spouseFraction = if (hasChildren) 0.25 else 0.5
            fixedShares.add(
                RawShare(
                    key = "husband",
                    titleAr = "الزوج",
                    titleEn = "Husband",
                    count = 1,
                    ruleAr = if (hasChildren) "الربع (١/٤) لوجود الفرع الوارث" else "النصف (١/٢) لعدم وجود فرع وارث",
                    fraction = spouseFraction,
                    isSpouse = true
                )
            )
        } else if (wives > 0) {
            spouseFraction = if (hasChildren) 0.125 else 0.25
            val wifeTitle = if (wives == 1) "الزوجة" else "الزوجات ($wives)"
            fixedShares.add(
                RawShare(
                    key = "wives",
                    titleAr = wifeTitle,
                    titleEn = if (wives == 1) "Wife" else "Wives ($wives)",
                    count = wives,
                    ruleAr = if (hasChildren) "الثمن (١/٨) لوجود الفرع الوارث" else "الربع (١/٤) لعدم وجود فرع وارث",
                    fraction = spouseFraction,
                    isSpouse = true
                )
            )
        }

        // Check Umariyyatayn (العمريتان): Spouse + Father + Mother with NO descendants and < 2 siblings
        val isUmariyyatayn = (hasHusband || wives > 0) &&
            input.hasFather && input.hasMother &&
            !hasChildren && totalSiblings < 2

        // 2. Mother fixed share
        if (input.hasMother) {
            val (motherFrac, motherRule) = when {
                isUmariyyatayn -> ((1.0 - spouseFraction) / 3.0) to "ثلث الباقي بعد نصيب أحد الزوجين (المسألة العُمرية)"
                hasChildren || totalSiblings >= 2 -> (1.0 / 6.0) to "السدس (١/٦) لوجود فرع وارث أو جمع من الإخوة"
                else -> (1.0 / 3.0) to "الثلث (١/٣) لعدم وجود فرع وارث ولا جمع من الإخوة"
            }
            fixedShares.add(
                RawShare(
                    key = "mother",
                    titleAr = "الأم",
                    titleEn = "Mother",
                    count = 1,
                    ruleAr = motherRule,
                    fraction = motherFrac
                )
            )
        }

        // 3. Father fixed share (when descendants exist; if no descendants he inherits by residuary)
        var fatherFixedEntry: RawShare? = null
        if (input.hasFather && hasChildren) {
            val entry = RawShare(
                key = "father",
                titleAr = "الأب",
                titleEn = "Father",
                count = 1,
                ruleAr = if (hasMaleDescendant) "السدس (١/٦) فرضاً لوجود الابن" else "السدس (١/٦) فرضاً + الباقي تعصيباً لوجود البنت",
                fraction = 1.0 / 6.0
            )
            fixedShares.add(entry)
            fatherFixedEntry = entry
        }

        // 4. Daughters fixed share (only when no sons)
        if (daughters > 0 && sons == 0) {
            val (dFrac, dRule) = if (daughters == 1) {
                0.5 to "النصف (١/٢) لانفرادها وعدم المعصّب"
            } else {
                (2.0 / 3.0) to "الثلثان (٢/٣) لتعدد البنات وعدم المعصّب"
            }
            fixedShares.add(
                RawShare(
                    key = "daughters",
                    titleAr = if (daughters == 1) "البنت" else "البنات ($daughters)",
                    titleEn = if (daughters == 1) "Daughter" else "Daughters ($daughters)",
                    count = daughters,
                    ruleAr = dRule,
                    fraction = dFrac
                )
            )
        }

        // 5. Full sisters fixed share (only when no descendants, no father, and no full brothers)
        val siblingsUnblocked = !hasMaleDescendant && !input.hasFather
        if (siblingsUnblocked && fullSisters > 0 && fullBrothers == 0 && daughters == 0) {
            val (sFrac, sRule) = if (fullSisters == 1) {
                0.5 to "النصف (١/٢) لانفرادها وعدم الحاجب والمعصّب"
            } else {
                (2.0 / 3.0) to "الثلثان (٢/٣) لتعددهن وعدم الحاجب والمعصّب"
            }
            fixedShares.add(
                RawShare(
                    key = "full_sisters",
                    titleAr = if (fullSisters == 1) "الأخت الشقيقة" else "الأخوات الشقيقات ($fullSisters)",
                    titleEn = if (fullSisters == 1) "Full Sister" else "Full Sisters ($fullSisters)",
                    count = fullSisters,
                    ruleAr = sRule,
                    fraction = sFrac
                )
            )
        }

        val fixedSum = fixedShares.sumOf { it.fraction }
        var isAwlApplied = false
        var isRaddApplied = false
        var remaining = (1.0 - fixedSum).coerceAtLeast(0.0)
        val finalShares = fixedShares.toMutableList()

        // 6. Handle Awl (العول) if fixed shares exceed 1.0
        if (fixedSum > 1.000001) {
            isAwlApplied = true
            finalShares.forEach { it.fraction = it.fraction / fixedSum }
            remaining = 0.0
        } else if (remaining > 0.000001) {
            // 7. Distribute remainder to Residuary heirs (العصبة) in strict priority order
            when {
                // Priority A: Sons (and Daughters 2:1 with them)
                sons > 0 -> {
                    val totalUnits = sons * 2 + daughters
                    val sonShare = remaining * (sons * 2.0 / totalUnits)
                    finalShares.add(
                        RawShare(
                            key = "sons",
                            titleAr = if (sons == 1) "الابن" else "الأبناء ($sons)",
                            titleEn = if (sons == 1) "Son" else "Sons ($sons)",
                            count = sons,
                            ruleAr = if (daughters > 0) "عصبة بالغير (للذكر مثل حظ الأنثيين)" else "الباقي تعصيباً",
                            fraction = sonShare,
                            isResiduaryOnly = true
                        )
                    )
                    if (daughters > 0) {
                        val daughterShare = remaining * (daughters.toDouble() / totalUnits)
                        finalShares.add(
                            RawShare(
                                key = "daughters_asaba",
                                titleAr = if (daughters == 1) "البنت" else "البنات ($daughters)",
                                titleEn = if (daughters == 1) "Daughter" else "Daughters ($daughters)",
                                count = daughters,
                                ruleAr = "عصبة بالغير مع الابن (للذكر مثل حظ الأنثيين)",
                                fraction = daughterShare,
                                isResiduaryOnly = true
                            )
                        )
                    }
                    remaining = 0.0
                }

                // Priority B: Father (when no sons)
                input.hasFather -> {
                    if (fatherFixedEntry != null) {
                        fatherFixedEntry.fraction += remaining
                    } else {
                        finalShares.add(
                            RawShare(
                                key = "father_asaba",
                                titleAr = "الأب",
                                titleEn = "Father",
                                count = 1,
                                ruleAr = if (isUmariyyatayn) "الباقي تعصيباً (المسألة العُمرية)" else "الباقي تعصيباً لعدم وجود فرع وارث",
                                fraction = remaining,
                                isResiduaryOnly = true
                            )
                        )
                    }
                    remaining = 0.0
                }

                // Priority C: Full Brothers (+ Full Sisters 2:1) when unblocked
                siblingsUnblocked && fullBrothers > 0 -> {
                    val totalUnits = fullBrothers * 2 + fullSisters
                    val broShare = remaining * (fullBrothers * 2.0 / totalUnits)
                    finalShares.add(
                        RawShare(
                            key = "full_brothers",
                            titleAr = if (fullBrothers == 1) "الأخ الشقيق" else "الإخوة الأشقاء ($fullBrothers)",
                            titleEn = if (fullBrothers == 1) "Full Brother" else "Full Brothers ($fullBrothers)",
                            count = fullBrothers,
                            ruleAr = if (fullSisters > 0) "عصبة (للذكر مثل حظ الأنثيين)" else "الباقي تعصيباً",
                            fraction = broShare,
                            isResiduaryOnly = true
                        )
                    )
                    if (fullSisters > 0) {
                        val sisShare = remaining * (fullSisters.toDouble() / totalUnits)
                        finalShares.add(
                            RawShare(
                                key = "full_sisters_asaba",
                                titleAr = if (fullSisters == 1) "الأخت الشقيقة" else "الأخوات الشقيقات ($fullSisters)",
                                titleEn = if (fullSisters == 1) "Full Sister" else "Full Sisters ($fullSisters)",
                                count = fullSisters,
                                ruleAr = "عصبة بالغير مع الأخ الشقيق (للذكر مثل حظ الأنثيين)",
                                fraction = sisShare,
                                isResiduaryOnly = true
                            )
                        )
                    }
                    remaining = 0.0
                }

                // Priority D: Full Sisters as العصبة مع الغير (with Daughters when no father/sons/brothers)
                siblingsUnblocked && daughters > 0 && fullSisters > 0 -> {
                    finalShares.add(
                        RawShare(
                            key = "full_sisters_with_daughters",
                            titleAr = if (fullSisters == 1) "الأخت الشقيقة" else "الأخوات الشقيقات ($fullSisters)",
                            titleEn = if (fullSisters == 1) "Full Sister" else "Full Sisters ($fullSisters)",
                            count = fullSisters,
                            ruleAr = "عصبة مع الغير (مع البنات)",
                            fraction = remaining,
                            isResiduaryOnly = true
                        )
                    )
                    remaining = 0.0
                }

                // Priority E: Radd (الرد على أصحاب الفروض من غير الزوجين)
                else -> {
                    val raddEligible = finalShares.filter { !it.isSpouse }
                    val raddBaseSum = raddEligible.sumOf { it.fraction }
                    if (raddEligible.isNotEmpty() && raddBaseSum > 0.000001) {
                        isRaddApplied = true
                        raddEligible.forEach { heir ->
                            heir.fraction += remaining * (heir.fraction / raddBaseSum)
                        }
                        remaining = 0.0
                    }
                }
            }
        }

        val shareResults = finalShares.map { item ->
            val totalAmt = estate * item.fraction
            HeirShareResult(
                heirTitleAr = item.titleAr,
                heirTitleEn = item.titleEn,
                count = item.count,
                shareRuleAr = item.ruleAr,
                shareFraction = item.fraction,
                totalAmount = totalAmt,
                perPersonAmount = if (item.count > 0) totalAmt / item.count else totalAmt
            )
        }

        val remainingTreasury = if (abs(remaining) < 0.00001) 0.0 else estate * remaining

        return InheritanceResult(
            estateAmount = estate,
            shares = shareResults,
            blockedNotesAr = blockedNotes,
            isAwlApplied = isAwlApplied,
            isRaddApplied = isRaddApplied,
            isUmariyyatayn = isUmariyyatayn,
            remainingToTreasury = remainingTreasury
        )
    }
}
