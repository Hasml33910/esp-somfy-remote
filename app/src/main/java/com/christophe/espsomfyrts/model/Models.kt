package com.christophe.espsomfyrts.model

/**
 * Reflects the shade reference object returned by GET /shades and by
 * /shadeCommand, /tiltCommand, /setPositions.
 * See: https://github.com/rstrouse/ESPSomfy-RTS/wiki/Integrations
 */
data class Shade(
    val shadeId: Int = 0,
    val name: String = "",
    val position: Int = 0,
    val target: Int = 0,
    val direction: Int = 0,
    val tiltPosition: Int = 0,
    val tiltTarget: Int = 0,
    val tiltType: Int = 0,
    val myPos: Int = -1,
    val myTiltPos: Int = -1,
    val shadeType: Int = 0,
    val inGroup: Boolean = false
)

data class LinkedShadeRef(
    val shadeId: Int = 0,
    val name: String = ""
)

/**
 * Reflects the group reference object returned by GET /groups.
 */
data class Group(
    val groupId: Int = 0,
    val name: String = "",
    val linkedShades: List<LinkedShadeRef> = emptyList()
)

/**
 * Reflects GET /discovery, used only to validate the connection settings.
 */
data class Discovery(
    val serverId: String = "",
    val version: String = "",
    val model: String = "",
    val hostname: String = "",
    val authType: Int = 0
)
