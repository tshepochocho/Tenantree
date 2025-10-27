package vc.codeblooded.tenantree.util

object RoleNavigator {

    enum class Destination {
        ADMIN,
        CARETAKER,
        MANAGER,
        TENANT,
        PROSPECT,
        SIGN_IN
    }

    private val adminRoles = setOf("administrator", "admin")
    private val managerRoles = setOf("propertymanager", "manager")
    private val caretakerRoles = setOf("caretaker", "maintenance")

    fun decide(rawRoles: List<String?>?): Destination {
        if (rawRoles.isNullOrEmpty()) return Destination.SIGN_IN

        val normalized = rawRoles
            .mapNotNull { it?.trim()?.lowercase() }
            .filter { it.isNotBlank() }

        if (normalized.isEmpty()) return Destination.SIGN_IN

        return when {
            normalized.any { it in adminRoles } -> Destination.ADMIN
            normalized.any { it in managerRoles } -> Destination.MANAGER
            normalized.any { it in caretakerRoles } -> Destination.CARETAKER
            normalized.any { it == "tenant" } -> Destination.TENANT
            normalized.any { it.contains("prospect") } -> Destination.PROSPECT
            else -> Destination.SIGN_IN
        }
    }
}
