package com.christophe.espsomfyrts.network

import com.christophe.espsomfyrts.model.Discovery
import com.christophe.espsomfyrts.model.Group
import com.christophe.espsomfyrts.model.Shade
import retrofit2.http.GET
import retrofit2.http.Query

/**
 * Maps directly to the REST interface documented at:
 * https://github.com/rstrouse/ESPSomfy-RTS/wiki/Integrations
 *
 * The interface listens on port 8081 by default.
 */
interface ESPSomfyApi {

    @GET("discovery")
    suspend fun getDiscovery(): Discovery

    @GET("shades")
    suspend fun getShades(): List<Shade>

    @GET("groups")
    suspend fun getGroups(): List<Group>

    /** command is one of: up | down | my */
    @GET("shadeCommand")
    suspend fun sendShadeCommand(
        @Query("shadeId") shadeId: Int,
        @Query("command") command: String
    ): Shade

    /** target is a lift position percentage from 0 (open) to 100 (closed) */
    @GET("shadeCommand")
    suspend fun setShadeTarget(
        @Query("shadeId") shadeId: Int,
        @Query("target") target: Int
    ): Shade

    /** command is one of: up | down | my */
    @GET("groupCommand")
    suspend fun sendGroupCommand(
        @Query("groupId") groupId: Int,
        @Query("command") command: String
    ): Group
}
