package com.ramza.kantinkampus

import com.ramza.kantinkampus.data.model.CartItem
import com.ramza.kantinkampus.data.model.MenuItem
import com.ramza.kantinkampus.data.model.User
import com.ramza.kantinkampus.utils.CurrencyUtils
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class KantinKampusUnitTest {

    @Test
    fun testUserRoleDetection() {
        val student = User(uid = "1", name = "Ramza", email = "ramza@mahasiswa.ac.id", role = User.ROLE_USER)
        assertFalse(student.isAdmin)

        val admin = User(uid = "2", name = "Admin", email = "admin@kantinkampus.com", role = User.ROLE_ADMIN)
        assertTrue(admin.isAdmin)
    }

    @Test
    fun testCartItemSubtotalCalculation() {
        val menu = MenuItem(
            menuId = "m1",
            name = "Ayam Geprek Sambal Bawang",
            price = 15000.0
        )
        val cartItem = CartItem(menu = menu, quantity = 3)
        assertEquals(45000.0, cartItem.subtotal, 0.001)
    }

    @Test
    fun testCurrencyFormatting() {
        val formatted = CurrencyUtils.formatRupiah(15000.0)
        assertTrue(formatted.contains("15.000"))
    }

    @Test
    fun testMenuCategoriesContainExpectedDefaults() {
        assertTrue(MenuItem.ALL_CATEGORIES.contains(MenuItem.CATEGORY_MAKANAN))
        assertTrue(MenuItem.ALL_CATEGORIES.contains(MenuItem.CATEGORY_MINUMAN))
        assertTrue(MenuItem.ALL_CATEGORIES.contains(MenuItem.CATEGORY_SNACK))
        assertTrue(MenuItem.ALL_CATEGORIES.contains(MenuItem.CATEGORY_PAKET))
    }
}
