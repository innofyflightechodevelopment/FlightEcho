package com.innofy.flightecho.flight.models

import kotlinx.serialization.Serializable

@Serializable
data class ObjectModel(
    @SimVarDefinition(name = "IS USER SIM", isReadOnly = true)
    var isUser: Boolean = false,

    @SimVarDefinition(name = "L:FE_IS_SPAWNED_OBJECT", isReadOnly = true)
    var isSpawnedObject: Boolean = false,

    @SimVarDefinition(name = "CATEGORY", isReadOnly = true)
    var category: String? = null,

    @SimVarDefinition(name = "TITLE", isReadOnly = true)
    var title: String? = null,

    @SimVarDefinition(name = "ATC ID", isReadOnly = true)
    var atcId: String? = null,

    @SimVarDefinition(name = "ATC FLIGHT NUMBER", isReadOnly = true)
    var flightNumber: String? = null,

    @SimVarDefinition(name = "IS LATITUDE LONGITUDE FREEZE ON", units = "Bool", isReadOnly = true)
    var isLatLongFreezeOn: Boolean = false,

    @SimVarDefinition(name = "IS ALTITUDE FREEZE ON", units = "Bool", isReadOnly = true)
    var isAltitudeFreezeOn: Boolean = false,

    @SimVarDefinition(name = "IS ATTITUDE FREEZE ON", units = "Bool", isReadOnly = true)
    var isAttitudeFreezeOn: Boolean = false,

    @SimVarDefinition(name = "VISUAL MODEL RADIUS", units = "Meters", isReadOnly = true)
    var visualModelRadius: Double = 0.0
) : Model<ObjectModel>()