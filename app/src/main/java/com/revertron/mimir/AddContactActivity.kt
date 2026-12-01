package com.revertron.mimir

import android.content.Intent
import android.os.Bundle
import androidx.activity.result.contract.ActivityResultContracts
import com.journeyapps.barcodescanner.ScanContract
import com.journeyapps.barcodescanner.ScanOptions
import android.view.MenuItem
import androidx.appcompat.widget.AppCompatEditText
import androidx.appcompat.widget.Toolbar
import com.google.android.material.button.MaterialButton
import org.bouncycastle.util.encoders.Hex

class AddContactActivity : BaseActivity() {

    private val scanQr = registerForActivityResult(ScanContract()) { result ->
        result.contents?.let { fillContact(it) }
    }
    private val pickQr = registerForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        if (uri != null) Thread {
            val result = runCatching { readContactQrImage(applicationContext, uri) }.getOrNull()
            runOnUiThread { if (!isFinishing && !isDestroyed) {
                if (result == null) showSnackbar(R.string.custom_qr_invalid) else fillContact(result)
            } }
        }.start()
    }

    private fun fillContact(raw: String) {
        val contact = ContactQrCodec.parse(raw)
        if (contact == null || !validPublicKey(contact.key)) {
            showSnackbar(R.string.custom_qr_invalid)
            return
        }
        findViewById<AppCompatEditText>(R.id.contact_pubkey).setText(contact.key)
        val name = findViewById<AppCompatEditText>(R.id.contact_name)
        if (name.text.isNullOrBlank()) contact.name?.let { name.setText(it) }
        showShortSnackbar(R.string.custom_qr_review)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_add_contact)

        val toolbar = findViewById<Toolbar>(R.id.toolbar)
        setSupportActionBar(toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        supportActionBar?.title = getString(R.string.add_contact)

        val nameField = findViewById<AppCompatEditText>(R.id.contact_name)
        val pubkeyField = findViewById<AppCompatEditText>(R.id.contact_pubkey)
        val messageField = findViewById<AppCompatEditText>(R.id.contact_message)

        // Pre-fill pubkey if passed via intent (e.g. from QR scan or deep link)
        intent.getStringExtra("pubkey")?.let { pubkeyField.setText(it) }
        intent.getStringExtra("name")?.let { nameField.setText(it) }

        val launchScanner = {
            try {
                scanQr.launch(ScanOptions().setDesiredBarcodeFormats(ScanOptions.QR_CODE)
                    .setPrompt(getString(R.string.custom_scan_qr)).setBeepEnabled(false).setCaptureActivity(PortraitQrCaptureActivity::class.java).setOrientationLocked(true))
            } catch (e: Exception) { showSnackbar(R.string.custom_qr_invalid) }
        }
        if (savedInstanceState == null && (intent.getBooleanExtra("launch_qr_scan", false) || intent.getBooleanExtra("scan_qr", false))) {
            launchScanner()
        }

        findViewById<MaterialButton>(R.id.custom_scan_qr).setOnClickListener {
            launchScanner()
        }
        findViewById<MaterialButton>(R.id.custom_qr_image).setOnClickListener { pickQr.launch("image/*") }

        findViewById<MaterialButton>(R.id.btn_add).setOnClickListener {
            val name = nameField.text.toString().trim()
            val pubKeyString = pubkeyField.text.toString().trim()
            val message = messageField.text.toString().trim()

            if (!validPublicKey(pubKeyString)) {
                showSnackbar(R.string.wrong_public_key)
                return@setOnClickListener
            }
            if (name.isEmpty()) {
                showSnackbar(R.string.empty_name)
                return@setOnClickListener
            }

            val pubkey = Hex.decode(pubKeyString)

            // Check if it's our own key
            val myPubkey = getMimir().getAccount(1)?.pubkey ?: ByteArray(0)
            if (pubkey.contentEquals(myPubkey)) {
                showSnackbar(R.string.you_cant_add_yourself)
                return@setOnClickListener
            }

            // Check if contact already exists
            val existingId = getMimir().getContactId(pubkey)
            if (existingId > 0) {
                showSnackbar(R.string.contact_already_added)
                return@setOnClickListener
            }

            getMimir().addContact(pubkey, name)

            // Send a contact request so the other side can add us back
            val intent = Intent(this, ConnectionService::class.java).apply {
                putExtra("command", "send_contact_request")
                putExtra("pubkey", pubkey)
                putExtra("message", message)
            }
            startService(intent)

            showToastBeforeFinish(R.string.contact_added)
            finish()
        }
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        return when (item.itemId) {
            android.R.id.home -> { finish(); true }
            else -> super.onOptionsItemSelected(item)
        }
    }

    override fun finish() {
        super.finish()
        @Suppress("DEPRECATION")
        overridePendingTransition(R.anim.hold_still, R.anim.slide_out_right)
    }
}
