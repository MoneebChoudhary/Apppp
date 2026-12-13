package com.example.ui.navigation

import kotlinx.serialization.Serializable

sealed interface BwpRoute {
    @Serializable data object Auth : BwpRoute
    @Serializable data object Home : BwpRoute
    @Serializable data class Map(val initialMode: String = "CIVIC") : BwpRoute
    @Serializable data object CivicList : BwpRoute
    @Serializable data object SubmitComplaint : BwpRoute
    @Serializable data class ComplaintDetail(val trackingId: String) : BwpRoute
    @Serializable data object AlertsHub : BwpRoute
    @Serializable data object ReportTheft : BwpRoute
    @Serializable data class TheftDetail(val caseId: String) : BwpRoute
    @Serializable data object AqiDashboard : BwpRoute
    @Serializable data object TransparencyStats : BwpRoute
    @Serializable data object OperationsConsole : BwpRoute
    @Serializable data object Notifications : BwpRoute
    @Serializable data object AccountProfile : BwpRoute
}
