package com.example.farmpay

import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.text.SpannableString
import android.text.style.ForegroundColorSpan
import android.view.WindowManager
import android.widget.ImageButton
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.app.AppCompatDelegate
import androidx.core.os.LocaleListCompat
import androidx.core.view.GravityCompat
import androidx.drawerlayout.widget.DrawerLayout
import com.example.shwechaung.InvoiceActivity
import com.example.shwechaung.LoginActivity
import com.example.shwechaung.MainActivity
import com.example.shwechaung.ManageUserActivity
import com.example.shwechaung.R
import com.example.shwechaung.RecordActivity
import com.google.android.material.navigation.NavigationView

open class BaseActivity : AppCompatActivity() {

    private var drawer: DrawerLayout? = null
    private var navView: NavigationView? = null
    private var menuBtn: ImageButton? = null
    private var titleView: TextView? = null

    protected fun initBaseUi(
        drawerLayout: DrawerLayout? = null,
        navigationView: NavigationView,
        hamburgerButton: ImageButton,
        titleTextView: TextView? = null
    ) {
        drawer = drawerLayout
        navView = navigationView
        menuBtn = hamburgerButton
        titleView = titleTextView

        navView?.itemIconTintList = null


        applyRoleBasedAccess()

        menuBtn?.setOnClickListener { drawer?.openDrawer(GravityCompat.START) }

        navView?.setNavigationItemSelectedListener { item ->
            when (item.itemId) {
                R.id.nav_home -> startActivity(Intent(this, MainActivity::class.java))
                R.id.nav_invoice -> startActivity(Intent(this, InvoiceActivity::class.java))
                R.id.nav_record -> startActivity(Intent(this, RecordActivity::class.java))
                R.id.nav_setting -> Toast.makeText(this, "Setting", Toast.LENGTH_SHORT).show()
                R.id.nav_user -> startActivity(Intent(this, ManageUserActivity::class.java))

                R.id.nav_logout -> {
                    performLogout()
                }

                R.id.lang_english -> {
                    setLocale("en")
                }
                R.id.lang_myanmar -> {
                    setLocale("my")
                }
            }
            drawer?.closeDrawer(GravityCompat.START)
            true
        }

        val menu = navView?.menu
        val logoutItem = menu?.findItem(R.id.nav_logout)
        if (logoutItem != null) {
            val s = SpannableString(logoutItem.title)
            s.setSpan(ForegroundColorSpan(Color.RED), 0, s.length, 0)
            logoutItem.title = s
        }

        val sharedPref = getSharedPreferences("AppPreferences", Context.MODE_PRIVATE)
        val isDarkMode = sharedPref.getBoolean("DARK_MODE", false)
        if (isDarkMode) {
            AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_YES)
        } else {
            AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO)
        }
    }

    private fun applyRoleBasedAccess() {
        val nav = navView ?: return

        val prefs = getSharedPreferences("LatexAppPrefs", Context.MODE_PRIVATE)
        val role = prefs.getString("USER_ROLE", "Staff")

        val menu = nav.menu

        if (role != "Admin") {
            menu.findItem(R.id.nav_user)?.isVisible = false
            menu.findItem(R.id.nav_record)?.isVisible = false
        } else {
            menu.findItem(R.id.nav_user)?.isVisible = true
            menu.findItem(R.id.nav_record)?.isVisible = true
        }
    }

    private fun performLogout() {
        val prefs = getSharedPreferences("LatexAppPrefs", Context.MODE_PRIVATE)

        prefs.edit().clear().apply()

        Toast.makeText(this, "Logged Out", Toast.LENGTH_SHORT).show()

        val intent = Intent(this, LoginActivity::class.java)
        intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        startActivity(intent)
        finish()
    }

    protected fun setPageTitle(text: String) {
        titleView?.text = text
    }

    protected fun setLocale(languageCode: String) {
        val appLocale = LocaleListCompat.forLanguageTags(languageCode)
        AppCompatDelegate.setApplicationLocales(appLocale)
    }
}