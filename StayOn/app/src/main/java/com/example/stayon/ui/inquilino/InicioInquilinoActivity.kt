package com.example.stayon.ui.inquilino

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.example.stayon.R
import com.google.android.material.bottomnavigation.BottomNavigationView

class InicioInquilinoActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_inicio_inquilino)
        val bottomNavigation: BottomNavigationView = findViewById(R.id.bottom_navigation)
        bottomNavigation.setOnNavigationItemSelectedListener { menuItem ->
            val selectedFragment: androidx.fragment.app.Fragment = when (menuItem.itemId) {
                R.id.item_1 -> PropiedadesInquilinoFragment()
                R.id.item_2 -> MensajesInquilinoFragment()
                R.id.item_3 -> FavoritosInquilinnoFragment()
                R.id.item_4 -> PerfilInquilinoFragment()
                else -> PropiedadesInquilinoFragment()
            }
            supportFragmentManager.beginTransaction()
                .replace(R.id.fragment_container, selectedFragment)
                .commit()
            true
        }

        if (savedInstanceState == null) {
            supportFragmentManager.beginTransaction()
                .replace(R.id.fragment_container, PropiedadesInquilinoFragment())
                .commit()
        }
    }
}