package com.example

import com.example.data.KadunaGeoCatalog
import com.example.data.KsdcpcRole
import com.example.ui.theme.BrandEnvironment
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class KsdcpcCoreUnitTest {

    @Test
    fun kadunaGeoCatalog_containsExactly23LgasAnd255Wards() {
        assertEquals(23, KadunaGeoCatalog.totalLgaCount)
        assertEquals(255, KadunaGeoCatalog.totalWardCount)
        val uniqueCodes = KadunaGeoCatalog.lgas.map { it.code }.toSet()
        assertEquals(23, uniqueCodes.size)
        val districts = KadunaGeoCatalog.lgas.map { it.senatorialDistrict }.toSet()
        assertEquals(setOf("Kaduna North", "Kaduna Central", "Kaduna South"), districts)
    }

    @Test
    fun rbacRoles_enforceLeastPrivilegeSeparation() {
        assertTrue(KsdcpcRole.SUPER_ADMINISTRATOR.canApprove)
        assertTrue(KsdcpcRole.SUPER_ADMINISTRATOR.canManageFinance)
        assertTrue(KsdcpcRole.SUPER_ADMINISTRATOR.canAudit)

        assertFalse(KsdcpcRole.EXECUTIVE_VIEWER.canApprove)
        assertFalse(KsdcpcRole.EXECUTIVE_VIEWER.canManageFinance)
        assertFalse(KsdcpcRole.EXECUTIVE_VIEWER.canAudit)

        assertTrue(KsdcpcRole.AUDITOR.canAudit)
        assertFalse(KsdcpcRole.AUDITOR.canManageFinance)
    }

    @Test
    fun brandEnvironments_remainStrictlySeparated() {
        assertEquals(BrandEnvironment.GOVERNMENT, BrandEnvironment.fromWire("GOVERNMENT"))
        assertEquals(BrandEnvironment.CAMPAIGN, BrandEnvironment.fromWire("CAMPAIGN"))
        assertEquals(BrandEnvironment.GOVERNMENT, BrandEnvironment.fromWire("UNKNOWN"))
    }
}
