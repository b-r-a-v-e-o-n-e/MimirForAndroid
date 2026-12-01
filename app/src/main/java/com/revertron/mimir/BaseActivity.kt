package com.revertron.mimir

import android.app.ActivityOptions
import android.os.Bundle
import android.os.PersistableBundle
import android.view.Menu
import android.view.MenuItem
import android.view.View
import androidx.appcompat.app.AppCompatActivity
import uniffi.mimir.MimirApp

open class BaseActivity: AppCompatActivity() {

    companion object {
        const val MENU_THEME_TOGGLE = 0x4D4901
    }

    lateinit var animFromRight: ActivityOptions
    lateinit var animFromLeft: ActivityOptions

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        animFromRight = ActivityOptions.makeCustomAnimation(applicationContext, R.anim.slide_in_right, R.anim.hold_still)
        animFromLeft = ActivityOptions.makeCustomAnimation(applicationContext, R.anim.slide_in_left, R.anim.hold_still)
    }


    override fun onCreateOptionsMenu(menu: Menu): Boolean {
        if (menu.findItem(MENU_THEME_TOGGLE) == null) {
            val dark = ThemePrefs.isDark(this)
            menu.add(Menu.NONE, MENU_THEME_TOGGLE, 10_000, if (dark) R.string.custom_light_theme else R.string.custom_dark_theme).apply {
                setIcon(if (dark) R.drawable.ic_theme_sun else R.drawable.ic_theme_moon)
                setShowAsAction(MenuItem.SHOW_AS_ACTION_ALWAYS)
            }
        }
        return super.onCreateOptionsMenu(menu)
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        if (item.itemId == MENU_THEME_TOGGLE) {
            ThemePrefs.toggle(this)
            invalidateOptionsMenu()
            recreate()
            return true
        }
        return super.onOptionsItemSelected(item)
    }

    /**
     * Snackbars are shown above this view, so they don't cover a bar pinned to
     * the bottom of the screen. Null puts them at the bottom, as usual.
     */
    open val snackbarAnchorView: View? get() = null

    /** Single source of truth for both storage and networking. */
    fun getMimir(): MimirApp {
        return App.app.mimirApp!!
    }
}