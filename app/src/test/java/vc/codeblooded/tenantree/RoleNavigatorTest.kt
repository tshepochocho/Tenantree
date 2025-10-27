package vc.codeblooded.tenantree

import org.junit.Assert.assertEquals
import org.junit.Test
import vc.codeblooded.tenantree.util.RoleNavigator

class RoleNavigatorTest {

    @Test
    fun `admin-like roles route to admin`() {
        assertEquals(
            RoleNavigator.Destination.ADMIN,
            RoleNavigator.decide(listOf("Administrator"))
        )

        assertEquals(
            RoleNavigator.Destination.ADMIN,
            RoleNavigator.decide(listOf("propertyManager", "tenant"))
        )
    }

    @Test
    fun `tenant role wins over prospect`() {
        val destination = RoleNavigator.decide(listOf("ProspectTenant", "Tenant"))
        assertEquals(RoleNavigator.Destination.TENANT, destination)
    }

    @Test
    fun `prospect role routes to prospect`() {
        val destination = RoleNavigator.decide(listOf("ProspectTenant"))
        assertEquals(RoleNavigator.Destination.PROSPECT, destination)
    }

    @Test
    fun `unknown or empty roles fallback to sign in`() {
        assertEquals(RoleNavigator.Destination.SIGN_IN, RoleNavigator.decide(emptyList()))
        assertEquals(RoleNavigator.Destination.SIGN_IN, RoleNavigator.decide(listOf("Guest")))
        assertEquals(RoleNavigator.Destination.SIGN_IN, RoleNavigator.decide(null))
    }
}
