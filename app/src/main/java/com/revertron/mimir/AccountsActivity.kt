package com.revertron.mimir

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Intent
import android.graphics.Bitmap
import android.os.Bundle
import android.util.Log
import android.view.MenuItem
import android.view.View
import androidx.appcompat.widget.AppCompatEditText
import androidx.appcompat.widget.AppCompatImageView
import androidx.appcompat.widget.Toolbar
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AlertDialog
import android.graphics.Canvas
import android.graphics.Color
import android.widget.ImageView
import android.content.pm.PackageManager
import androidx.core.content.ContextCompat
import org.bouncycastle.util.encoders.Hex
import uniffi.mimir.StoredAccount
import java.io.ByteArrayOutputStream
import java.net.URLEncoder

class AccountsActivity: BaseActivity(), Toolbar.OnMenuItemClickListener {

    val accountNumber = 1 //TODO make multi account
    lateinit var accountInfo: StoredAccount
    lateinit var myNameEdit: AppCompatEditText
    lateinit var myDescriptionEdit: AppCompatEditText

    private val gallery = registerForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        if (uri != null) prepareAvatar { loadSquareAvatar(applicationContext, uri, 256) }
    }
    private val camera = registerForActivityResult(ActivityResultContracts.TakePicturePreview()) { bitmap ->
        if (bitmap != null) prepareAvatar {
            val side = minOf(bitmap.width, bitmap.height)
            val crop = Bitmap.createBitmap(bitmap, (bitmap.width - side) / 2, (bitmap.height - side) / 2, side, side)
            Bitmap.createScaledBitmap(crop, 256, 256, true)
        }
    }
    private val cameraPermission = registerForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        if (granted) launchCamera() else showSnackbar(R.string.camera_permission_required)
    }

    private fun launchCamera() {
        try { camera.launch(null) } catch (e: Exception) {
            Log.w("AccountsActivity", "Cannot open camera", e)
            showSnackbar(R.string.error_loading_avatar_picture)
        }
    }

    private fun prepareAvatar(load: () -> Bitmap?) {
        Thread {
            try {
                val bmp = load() ?: error("Cannot decode avatar")
                val opaque = Bitmap.createBitmap(bmp.width, bmp.height, Bitmap.Config.ARGB_8888)
                Canvas(opaque).apply { drawColor(Color.WHITE); drawBitmap(bmp, 0f, 0f, null) }
                val bytes = (95 downTo 35 step 5).firstNotNullOfOrNull { quality ->
                    val out = ByteArrayOutputStream()
                    if (opaque.compress(Bitmap.CompressFormat.JPEG, quality, out) && out.size() <= 48 * 1024) out.toByteArray() else null
                }
                bmp.recycle(); opaque.recycle()
                runOnUiThread {
                    if (isFinishing || isDestroyed) return@runOnUiThread
                    if (bytes == null) showSnackbar(R.string.custom_avatar_too_large) else previewAvatar(bytes)
                }
            } catch (e: Exception) {
                Log.e("AccountsActivity", "Avatar preparation failed", e)
                runOnUiThread { if (!isFinishing && !isDestroyed) showSnackbar(R.string.error_loading_avatar_picture) }
            }
        }.start()
    }

    private fun previewAvatar(bytes: ByteArray) {
        val preview = ImageView(this).apply {
            setImageBitmap(android.graphics.BitmapFactory.decodeByteArray(bytes, 0, bytes.size))
            adjustViewBounds = true; scaleType = ImageView.ScaleType.FIT_CENTER
            maxHeight = (256 * resources.displayMetrics.density).toInt()
        }
        AlertDialog.Builder(this).setTitle(R.string.custom_avatar_preview).setView(preview)
            .setNegativeButton(android.R.string.cancel, null)
            .setPositiveButton(android.R.string.ok) { _, _ -> saveAvatar(bytes) }.show()
    }

    private fun saveAvatar(bytes: ByteArray) {
        Thread {
            try {
                val path = getMimir().updateAccountAvatar(accountNumber, bytes)
                val saved = loadRoundedAvatar(this, path, 128, 64) ?: error("Stored avatar not readable")
                runOnUiThread { if (!isFinishing && !isDestroyed) {
                    findViewById<AppCompatImageView>(R.id.avatar).setImageDrawable(saved)
                    showShortSnackbar(R.string.custom_avatar_saved)
                } }
            } catch (e: Exception) {
                Log.e("AccountsActivity", "Avatar save failed", e)
                runOnUiThread { if (!isFinishing && !isDestroyed) showSnackbar(R.string.error_loading_avatar_picture) }
            }
        }.start()
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_accounts)

        val toolbar = findViewById<View>(R.id.toolbar) as Toolbar
        setSupportActionBar(toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        toolbar.setOnMenuItemClickListener(this)

        accountInfo = getMimir().getAccount(accountNumber)!!
        var name = accountInfo.name
        val public = Hex.toHexString(accountInfo.pubkey).uppercase()

        val avatarView = findViewById<AppCompatImageView>(R.id.avatar)
        avatarView.setImageDrawable(loadRoundedAvatar(this, accountInfo.avatar, 128, 64)
            ?: createPlaceholderAvatar(this, accountInfo.name, accountInfo.pubkey, 128, 64))
        avatarView.setOnClickListener {
            gallery.launch("image/*")
        }

        findViewById<View>(R.id.camera_button).apply {
            contentDescription = getString(R.string.custom_avatar_camera)
            setOnClickListener {
                if (ContextCompat.checkSelfPermission(this@AccountsActivity, android.Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED) launchCamera()
                else cameraPermission.launch(android.Manifest.permission.CAMERA)
            }
        }
        // Core removal semantics are not documented in the bundled bindings. Do not send empty bytes.
        findViewById<View>(R.id.delete_button).visibility = View.GONE
        avatarView.contentDescription = getString(R.string.custom_avatar_gallery)

        myNameEdit = findViewById(R.id.contact_name)
        myNameEdit.setText(name)

        myDescriptionEdit = findViewById(R.id.account_description)
        myDescriptionEdit.setText(accountInfo.info)

        val pubKeyEdit = findViewById<AppCompatEditText>(R.id.contact_public_key)
        pubKeyEdit.setText(public)

        findViewById<View>(R.id.button_copy).setOnClickListener {
            val clipboard: ClipboardManager = getSystemService(CLIPBOARD_SERVICE) as ClipboardManager
            val clip = ClipData.newPlainText("public key", pubKeyEdit.text)
            clipboard.setPrimaryClip(clip)
            showShortSnackbar(R.string.copied_to_clipboard)
        }

        val host = getMimirUriHost()

        val buttonLink = findViewById<View>(R.id.button_link)
        buttonLink.setOnClickListener {
            val encoded = URLEncoder.encode(name, "UTF-8")
            val link = "https://$host/u/${pubKeyEdit.text}/$encoded"
            val clipboard: ClipboardManager = getSystemService(CLIPBOARD_SERVICE) as ClipboardManager
            val clip = ClipData.newPlainText("mimir link", link)
            clipboard.setPrimaryClip(clip)
            showShortSnackbar(R.string.copied_to_clipboard)
        }

        buttonLink.setOnLongClickListener {
            val encoded = URLEncoder.encode(name, "UTF-8")
            val link = "mimir://mm/u/${pubKeyEdit.text}/$encoded"
            val clipboard: ClipboardManager = getSystemService(CLIPBOARD_SERVICE) as ClipboardManager
            val clip = ClipData.newPlainText("mimir link", link)
            clipboard.setPrimaryClip(clip)
            showShortSnackbar(R.string.copied_to_clipboard)
            true
        }

        val qrCode = findViewById<View>(R.id.button_qr)
        qrCode.setOnClickListener {
            showQrCodeDialog(this, myNameEdit.text.toString(), public)
        }
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        if (item.itemId == android.R.id.home) {
            onBackPressed()
            return true
        }
        return super.onOptionsItemSelected(item)
    }

    override fun onStop() {
        val newName = myNameEdit.text.toString()
        getMimir().updateAccountName(accountNumber, newName)
        val newDescription = myDescriptionEdit.text.toString()
        getMimir().updateAccountInfo(accountNumber, newDescription)
        super.onStop()
    }

    override fun finish() {
        super.finish()
        @Suppress("DEPRECATION")
        overridePendingTransition(R.anim.hold_still, R.anim.slide_out_left)
    }

    override fun onMenuItemClick(item: MenuItem?): Boolean {
        return true
    }

}
