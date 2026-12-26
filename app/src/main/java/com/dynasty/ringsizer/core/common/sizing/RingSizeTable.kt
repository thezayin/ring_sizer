package com.dynasty.ringsizer.core.common.sizing

/**
 * Complete quarter-step US → UK and US → JP lookup tables.
 *
 * Range: US 1.00 to US 15.50, every 0.25 step (59 entries each).
 *
 * Anchors verified against the v1 specification:
 * - US 7 = UK N½ = JP 14
 * - US 8 = UK P½ = JP 16
 * - US 9 = UK R½ = JP 18
 *
 * UK table: quarter-step chart with each US 0.25 = one UK half size.
 * Beyond Z the "letter+n" notation is used (Z+1, Z+1½, Z+2, …). This is the
 * least standardised part of UK sizing and should be cross-checked against
 * a physical chart before release.
 *
 * JP table: JP sizes are integers. Quarter-step US values are interpolated
 * linearly between the standard integer anchors and rounded half-up.
 *
 * If a size is outside the table range (US < 1.00 or > 15.50) the lookup
 * returns "—". No nearest-match fallback is used — a missing size never
 * silently resolves to a neighbour.
 */
object RingSizeTable {

    const val MIN_US = 1.0
    const val MAX_US = 15.5
    const val STEP_US = 0.25

    private val usToUk: Map<Double, String> = mapOf(
        1.00 to "B½",  1.25 to "C",    1.50 to "C½",  1.75 to "D",
        2.00 to "D½",  2.25 to "E",    2.50 to "E½",  2.75 to "F",
        3.00 to "F½",  3.25 to "G",    3.50 to "G½",  3.75 to "H",
        4.00 to "H½",  4.25 to "I",    4.50 to "I½",  4.75 to "J",
        5.00 to "J½",  5.25 to "K",    5.50 to "K½",  5.75 to "L",
        6.00 to "L½",  6.25 to "M",    6.50 to "M½",  6.75 to "N",
        7.00 to "N½",  7.25 to "O",    7.50 to "O½",  7.75 to "P",
        8.00 to "P½",  8.25 to "Q",    8.50 to "Q½",  8.75 to "R",
        9.00 to "R½",  9.25 to "S",    9.50 to "S½",  9.75 to "T",
        10.00 to "T½", 10.25 to "U",   10.50 to "U½", 10.75 to "V",
        11.00 to "V½", 11.25 to "W",   11.50 to "W½", 11.75 to "X",
        12.00 to "X½", 12.25 to "Y",   12.50 to "Y½", 12.75 to "Z",
        13.00 to "Z½", 13.25 to "Z+1", 13.50 to "Z+1½", 13.75 to "Z+2",
        14.00 to "Z+2½", 14.25 to "Z+3", 14.50 to "Z+3½", 14.75 to "Z+4",
        15.00 to "Z+4½", 15.25 to "Z+5", 15.50 to "Z+5½"
    )

    private val usToJp: Map<Double, String> = mapOf(
        1.00 to "1",  1.25 to "1",  1.50 to "2",  1.75 to "2",
        2.00 to "2",  2.25 to "3",  2.50 to "3",  2.75 to "4",
        3.00 to "4",  3.25 to "5",  3.50 to "6",  3.75 to "6",
        4.00 to "7",  4.25 to "8",  4.50 to "8",  4.75 to "9",
        5.00 to "9",  5.25 to "10", 5.50 to "10", 5.75 to "11",
        6.00 to "11", 6.25 to "12", 6.50 to "13", 6.75 to "13",
        7.00 to "14", 7.25 to "15", 7.50 to "15", 7.75 to "16",
        8.00 to "16", 8.25 to "17", 8.50 to "17", 8.75 to "18",
        9.00 to "18", 9.25 to "19", 9.50 to "19", 9.75 to "20",
        10.00 to "20", 10.25 to "21", 10.50 to "22", 10.75 to "22",
        11.00 to "23", 11.25 to "24", 11.50 to "24", 11.75 to "25",
        12.00 to "25", 12.25 to "26", 12.50 to "26", 12.75 to "27",
        13.00 to "27", 13.25 to "28", 13.50 to "28", 13.75 to "29",
        14.00 to "29", 14.25 to "30", 14.50 to "30", 14.75 to "31",
        15.00 to "31", 15.25 to "32", 15.50 to "32"
    )

    /** Exact lookup. Rounds the input to the nearest quarter first. */
    fun ukLabelFor(usSize: Double): String =
        usToUk[RingSizingMath.roundToQuarter(usSize)] ?: "—"

    /** Exact lookup. Rounds the input to the nearest quarter first. */
    fun jpLabelFor(usSize: Double): String =
        usToJp[RingSizingMath.roundToQuarter(usSize)] ?: "—"

    fun isInRange(usSize: Double): Boolean = usSize in MIN_US..MAX_US

    /** Exposed for tests — the full UK map, unmodifiable. */
    internal fun ukEntries(): Map<Double, String> = usToUk

    /** Exposed for tests — the full JP map, unmodifiable. */
    internal fun jpEntries(): Map<Double, String> = usToJp
}