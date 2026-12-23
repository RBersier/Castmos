package com.example.castmos.data

/** Données des cinq variantes du composant « Listening activity / Period selector & chart ». */
object ListeningStatsData {

    fun forPeriod(period: ListeningPeriod): ListeningStats = when (period) {
        ListeningPeriod.AllTime -> ListeningStats(
            periodName = "All time",
            dates = "2024–2026",
            total = "286 h 15 min",
            axisTicks = listOf("150 h", "75 h", "0"),
            maxMinutes = 150 * 60,
            bars = listOf(ChartBar("2024", 3365), ChartBar("2025", 5010), ChartBar("2026", 8800)),
        )
        ListeningPeriod.Last12Months -> ListeningStats(
            periodName = "Last 12 months",
            dates = "Dec 2025–Nov 2026",
            total = "153 h 20 min",
            axisTicks = listOf("32 h", "16 h", "0"),
            maxMinutes = 32 * 60,
            bars = listOf(
                ChartBar("Dec", 1040), ChartBar("Feb", 1520), ChartBar("Apr", 1430),
                ChartBar("Jun", 1920), ChartBar("Aug", 1600), ChartBar("Oct", 1690),
            ),
        )
        ListeningPeriod.Last30Days -> ListeningStats(
            periodName = "Last 30 days",
            dates = "Oct 27–Nov 25",
            total = "18 h 46 min",
            axisTicks = listOf("6 h", "3 h", "0"),
            maxMinutes = 6 * 60,
            bars = listOf(
                ChartBar("Oct 27", 234), ChartBar("Nov 2", 198), ChartBar("Nov 8", 256),
                ChartBar("Nov 14", 198), ChartBar("Nov 20", 240),
            ),
        )
        ListeningPeriod.Last7Days -> ListeningStats(
            periodName = "Last 7 days",
            dates = "Nov 19–25",
            total = "4 h 32 min",
            axisTicks = listOf("60 min", "30 min", "0"),
            maxMinutes = 60,
            bars = listOf(
                ChartBar("Thu", 32), ChartBar("Fri", 44), ChartBar("Sat", 28), ChartBar("Sun", 58),
                ChartBar("Mon", 18), ChartBar("Tue", 54), ChartBar("Wed", 38),
            ),
        )
        ListeningPeriod.Last24Hours -> ListeningStats(
            periodName = "Last 24 hours",
            dates = "Nov 25",
            total = "38 min",
            axisTicks = listOf("20 min", "10 min", "0"),
            maxMinutes = 20,
            bars = listOf(
                ChartBar("12 AM", 7), ChartBar("4 AM", 0), ChartBar("8 AM", 0),
                ChartBar("12 PM", 14), ChartBar("4 PM", 5), ChartBar("8 PM", 12),
            ),
        )
    }
}
