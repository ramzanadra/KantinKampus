package com.ramza.kantinkampus.utils

import com.ramza.kantinkampus.data.model.MenuItem
import com.ramza.kantinkampus.data.model.Outlet

object SeedData {

    val outlets = listOf(
        Outlet(
            outletId = "outlet_01",
            name = "Kantin Utama Gedung Bersama",
            address = "Kantin Pusat Lt. 1, Belakang Gedung Rektorat Kampus",
            latitude = -6.200000,
            longitude = 106.816666,
            description = "Pusat kuliner terlengkap kampus dengan aneka stan makanan berat, minuman dingin, dan camilan terjangkau bagi mahasiswa.",
            openingHours = "Senin - Sabtu, 07:30 - 17:00 WIB"
        ),
        Outlet(
            outletId = "outlet_02",
            name = "Stan Ayam Geprek & Penyetan Bu Sri",
            address = "Kantin Fakultas Teknik & Sains, Stan No. 04",
            latitude = -6.200850,
            longitude = 106.817500,
            description = "Spesialis ayam geprek renyah dengan aneka pilihan tingkat kepedasan sambal bawang & sambal matah.",
            openingHours = "Senin - Jumat, 08:00 - 16:30 WIB"
        ),
        Outlet(
            outletId = "outlet_03",
            name = "Warung Barokah Nasi & Mie",
            address = "Kantin Fakultas Ekonomi & Bisnis, Stan No. 02",
            latitude = -6.199300,
            longitude = 106.815900,
            description = "Menu nasi goreng spesial, mie nyemek sedap, dan bihun goreng porsi kenyang khas kantin mahasiswa.",
            openingHours = "Senin - Sabtu, 08:00 - 17:00 WIB"
        ),
        Outlet(
            outletId = "outlet_04",
            name = "Kedai Minuman & Kopi Kampus",
            address = "Kantin Pusat Lt. 1, Stan Minuman No. 01",
            latitude = -6.200150,
            longitude = 106.816800,
            description = "Aneka racikan es teh manis jumbo, kopi susu aren segar, es jeruk peras, dan jus buah sehat.",
            openingHours = "Senin - Sabtu, 07:00 - 18:00 WIB"
        ),
        Outlet(
            outletId = "outlet_05",
            name = "Pojok Snack & Dimsum Mahasiswa",
            address = "Dekat Perpustakaan Kampus, Gazebo Kuliner",
            latitude = -6.201200,
            longitude = 106.816200,
            description = "Menyediakan dimsum ayam kukus hangat, risoles mayones, kentang goreng, dan pisang goreng keju renyah.",
            openingHours = "Senin - Jumat, 09:00 - 16:00 WIB"
        )
    )

    val initialMenus = listOf(
        MenuItem(
            menuId = "menu_01",
            name = "Ayam Geprek Sambal Bawang",
            description = "Ayam goreng tepung renyah dengan cabai rawit pedas geprek segar, disajikan lengkap bersama nasi putih hangat dan lalapan mentimun.",
            price = 15000.0,
            category = MenuItem.CATEGORY_MAKANAN,
            imageUrl = "https://images.unsplash.com/photo-1626082927389-6cd097cdc6ec?w=500&q=80",
            outletId = "outlet_02",
            outletName = "Stan Ayam Geprek & Penyetan Bu Sri",
            available = true
        ),
        MenuItem(
            menuId = "menu_02",
            name = "Nasi Goreng Spesial Telur",
            description = "Nasi goreng bumbu racikan kantin dengan suwiran ayam, bakso, telur ceplok mata sapi, acar segar, dan kerupuk renyah.",
            price = 14000.0,
            category = MenuItem.CATEGORY_MAKANAN,
            imageUrl = "https://images.unsplash.com/photo-1603133872878-684f208fb84b?w=500&q=80",
            outletId = "outlet_03",
            outletName = "Warung Barokah Nasi & Mie",
            available = true
        ),
        MenuItem(
            menuId = "menu_03",
            name = "Mie Nyemek Pedas Gurih",
            description = "Mie kuah kental dengan bumbu gurih pedas manis, sayuran sawi hijau segar, potongan sosis, dan taburan bawang goreng harum.",
            price = 13000.0,
            category = MenuItem.CATEGORY_MAKANAN,
            imageUrl = "https://images.unsplash.com/photo-1569718212165-3a8278d5f624?w=500&q=80",
            outletId = "outlet_03",
            outletName = "Warung Barokah Nasi & Mie",
            available = true
        ),
        MenuItem(
            menuId = "menu_04",
            name = "Paket Hemat Kenyang Mahasiswa",
            description = "Paket komplit hemat: Nasi Putih + Ayam Crispy Geprek + Tahu Tempe Goreng + Es Teh Manis Jumbo segar.",
            price = 18000.0,
            category = MenuItem.CATEGORY_PAKET,
            imageUrl = "https://images.unsplash.com/photo-1546069901-ba9599a7e63c?w=500&q=80",
            outletId = "outlet_01",
            outletName = "Kantin Utama Gedung Bersama",
            available = true
        ),
        MenuItem(
            menuId = "menu_05",
            name = "Es Teh Manis Jumbo",
            description = "Es teh melati segar manis dengan ukuran gelas jumbo 22 oz, pelepas dahaga nomor satu setelah kelas kuliah.",
            price = 4000.0,
            category = MenuItem.CATEGORY_MINUMAN,
            imageUrl = "https://images.unsplash.com/photo-1556679343-c7306c1976bc?w=500&q=80",
            outletId = "outlet_04",
            outletName = "Kedai Minuman & Kopi Kampus",
            available = true
        ),
        MenuItem(
            menuId = "menu_06",
            name = "Kopi Susu Gula Aren",
            description = "Espresso pilihan dipadu susu creamy dan manis legit gula aren asli nusantara, pas untuk teman nugas skripsi.",
            price = 12000.0,
            category = MenuItem.CATEGORY_MINUMAN,
            imageUrl = "https://images.unsplash.com/photo-1517701550927-30cf4ba1dba5?w=500&q=80",
            outletId = "outlet_04",
            outletName = "Kedai Minuman & Kopi Kampus",
            available = true
        ),
        MenuItem(
            menuId = "menu_07",
            name = "Es Jeruk Peras Segar",
            description = "Jeruk peras murni kaya vitamin C dengan es batu dingin dan gula tebu alami, segar maksimal.",
            price = 6000.0,
            category = MenuItem.CATEGORY_MINUMAN,
            imageUrl = "https://images.unsplash.com/photo-1613478223719-2ab802602423?w=500&q=80",
            outletId = "outlet_04",
            outletName = "Kedai Minuman & Kopi Kampus",
            available = true
        ),
        MenuItem(
            menuId = "menu_08",
            name = "Dimsum Ayam Kukus (4 pcs)",
            description = "Dimsum olahan daging ayam segar dan udang, dikukus hangat lembut disajikan lengkap dengan saus sambal asam pedas manis.",
            price = 12000.0,
            category = MenuItem.CATEGORY_SNACK,
            imageUrl = "https://images.unsplash.com/photo-1496116218417-1a781b1c416c?w=500&q=80",
            outletId = "outlet_05",
            outletName = "Pojok Snack & Dimsum Mahasiswa",
            available = true
        ),
        MenuItem(
            menuId = "menu_09",
            name = "Pisang Goreng Keju Cokelat",
            description = "Pisang kepok manis digoreng tepung renyah, ditaburi limpahan keju parut gurih dan saus cokelat susu manis.",
            price = 10000.0,
            category = MenuItem.CATEGORY_SNACK,
            imageUrl = "https://images.unsplash.com/photo-1528735602780-2552fd46c7af?w=500&q=80",
            outletId = "outlet_05",
            outletName = "Pojok Snack & Dimsum Mahasiswa",
            available = true
        ),
        MenuItem(
            menuId = "menu_10",
            name = "Paket Kuliah Siang Nasi Bakso + Es Teh",
            description = "Satu porsi Nasi Goreng Bakso komplit ditambah 1 gelas Es Teh Manis dingin hemat bersahabat bagi kantong mahasiswa.",
            price = 16000.0,
            category = MenuItem.CATEGORY_PAKET,
            imageUrl = "https://images.unsplash.com/photo-1540420773420-3366772f4999?w=500&q=80",
            outletId = "outlet_01",
            outletName = "Kantin Utama Gedung Bersama",
            available = true
        )
    )
}
