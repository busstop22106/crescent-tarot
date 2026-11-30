package com.crescent.tarot.app.data

import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import kotlin.math.PI
import kotlin.math.cos

/** 그날 밤 달의 모습. 순수 코틀린. 서버·위치 정보 없이 날짜만으로
 *  계산한다. 앱의 초승달은 이 값을 보고 그린다. */
data class MoonInfo(
    /** 삭(초승달 시작)으로부터 지난 일수. 0 이상 29.53 미만. */
    val ageDays: Double,
    /** 비치는 비율. 0(삭)부터 1(보름달)까지. */
    val illumination: Double,
    val phaseName: String,
    val isWaxing: Boolean
) {
    /** 달이 차오르는 중이면 true. 초승달·상현달 구간에 해당한다. */
    val isCrescent: Boolean get() = ageDays < 7.4 || ageDays > 22.1
}

object MoonPhase {
    /** 삭월. 달이 한 바퀴 도는 데 걸리는 일수. */
    const val SYNODIC_MONTH_DAYS = 29.53058867

    /** 기준 삭: 2000년 1월 6일 18:14 UTC. */
    private val REFERENCE_NEW_MOON = Instant.parse("2000-01-06T18:14:00Z")

    fun forInstant(instant: Instant): MoonInfo {
        val daysSince = (instant.toEpochMilli() - REFERENCE_NEW_MOON.toEpochMilli()) / 86_400_000.0
        var age = daysSince % SYNODIC_MONTH_DAYS
        if (age < 0) age += SYNODIC_MONTH_DAYS
        val illumination = (1.0 - cos(2.0 * PI * age / SYNODIC_MONTH_DAYS)) / 2.0
        return MoonInfo(
            ageDays = age,
            illumination = illumination,
            phaseName = phaseName(age),
            isWaxing = age < SYNODIC_MONTH_DAYS / 2.0
        )
    }

    fun forDate(date: LocalDate, zone: ZoneId = ZoneId.systemDefault()): MoonInfo =
        forInstant(date.atStartOfDay(zone).toInstant())

    fun phaseName(ageDays: Double): String = when {
        ageDays < 1.0 -> "삭"
        ageDays < 6.4 -> "초승달"
        ageDays < 8.4 -> "상현달"
        ageDays < 13.8 -> "차오르는 볼록달"
        ageDays < 15.8 -> "보름달"
        ageDays < 20.4 -> "기우는 볼록달"
        ageDays < 22.4 -> "하현달"
        ageDays < 27.6 -> "그믐달"
        else -> "삭"
    }
}
