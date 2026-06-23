package com.example.stayon.ui.propietario

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.example.stayon.R
import com.example.stayon.ui.inquilino.MensajesPropietarioFragment
import com.google.android.material.bottomnavigation.BottomNavigationView


class InicioPropietarioActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_inicio_propietario)
        val bottomNavigation: BottomNavigationView = findViewById(R.id.bottom_navigation)
        bottomNavigation.setOnNavigationItemSelectedListener { menuItem ->
            val selectedFragment: androidx.fragment.app.Fragment = when (menuItem.itemId) {
                R.id.item_1 -> MisPropiedadesFragment()
                R.id.item_2 -> MensajesPropietarioFragment()
                R.id.item_3 -> PerfilPropietarioFragment()
                else -> MisPropiedadesFragment()
            }
            supportFragmentManager.beginTransaction()
                .replace(R.id.fragment_container, selectedFragment)
                .commit()
            true
        }

        if (savedInstanceState == null) {
            supportFragmentManager.beginTransaction()
                .replace(R.id.fragment_container, MisPropiedadesFragment())
                .commit()
        }
    }
}