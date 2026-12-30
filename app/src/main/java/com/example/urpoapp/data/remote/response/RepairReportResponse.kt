package com.example.urpoapp.data.remote.response

data class RepairReportResponse(
    val fault: FaultResponse,
    val startedAt: String,
    val completedAt: String,
    val completedBy: ReportParticipant,
    val participants: List<ReportParticipant>,
    val works: List<RepairWork>
)