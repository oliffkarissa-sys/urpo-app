package com.example.urpoapp.ui.navigation

enum class Screen(val route: String) {

    Login("login"),

    OperatorHome("operator_home"),
    EngineerHome("engineer_home"),

    Equipment("equipment"),
    EquipmentDetails("equipment_details/{equipmentId}"),

    MyFaults("my_faults"),
    Queue("queue"),
    Repairs("repairs"),
    Reports("reports"),
    Profile("profile")
}