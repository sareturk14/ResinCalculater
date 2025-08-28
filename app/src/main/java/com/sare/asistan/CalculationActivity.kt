package com.sare.asistan

import android.content.Intent
import android.graphics.Typeface
import android.os.Bundle
import android.util.Log
import android.view.Gravity
import android.view.MenuItem
import android.view.View
import android.widget.EditText
import android.widget.FrameLayout
import android.widget.ImageButton
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.widget.doAfterTextChanged
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.android.material.textfield.TextInputLayout
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.ktx.auth
import com.google.firebase.firestore.ktx.firestore
import com.google.firebase.ktx.Firebase
import com.sare.asistan.databinding.ActivityCalculationBinding
import java.text.DecimalFormat

class CalculationActivity : AppCompatActivity() {

    private lateinit var binding: ActivityCalculationBinding
    private var baseAmount: Double = 0.0
    private val decimalFormat = DecimalFormat("#,##0.00")
    private lateinit var auth: FirebaseAuth

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityCalculationBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setSupportActionBar(binding.toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)

        auth = Firebase.auth
        signInAnonymously()

        baseAmount = intent.getDoubleExtra("BASE_AMOUNT", 0.0)
        val componentCount = intent.getIntExtra("COMPONENT_COUNT", 0)
        binding.txtBaseAmountLabel.text = "Ana Reçine Miktarı: ${decimalFormat.format(baseAmount)}gr"
        generateInitialComponentRows(componentCount)
        setupButtonClickListeners()
    }

    private fun setupButtonClickListeners() {
        binding.btnCalculate.setOnClickListener { generateSummaryTable() }
        binding.btnAddRow.setOnClickListener {
            val newRowNumber = binding.componentsContainer.childCount + 1
            addComponentRow(newRowNumber)
        }
        binding.btnSave.setOnClickListener { showSaveRecipeDialog() }
        binding.btnViewSaved.setOnClickListener {
            startActivity(Intent(this, SavedRecipesActivity::class.java))
        }
    }

    private fun generateInitialComponentRows(count: Int) {
        for (i in 1..count) {
            addComponentRow(i)
        }
    }

    private fun addComponentRow(rowNumber: Int) {
        val rowLayout = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).also { it.setMargins(0, 16, 0, 0) }
        }
        val nameInputLayout = TextInputLayout(this, null, com.google.android.material.R.style.Widget_MaterialComponents_TextInputLayout_OutlinedBox_Dense).apply {
            hint = "Bileşen $rowNumber Adı"
            layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1.5f)
        }
        val edtName = EditText(this).apply {
            inputType = android.text.InputType.TYPE_CLASS_TEXT
        }
        nameInputLayout.addView(edtName)
        val percentInputLayout = TextInputLayout(this, null, com.google.android.material.R.style.Widget_MaterialComponents_TextInputLayout_OutlinedBox_Dense).apply {
            hint = "%"
            layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 0.8f)
                .also { it.marginStart = 16 }
        }
        val edtPercent = EditText(this).apply {
            inputType = android.text.InputType.TYPE_CLASS_NUMBER or android.text.InputType.TYPE_NUMBER_FLAG_DECIMAL
        }
        percentInputLayout.addView(edtPercent)
        val txtIndividualResult = TextView(this).apply {
            text = "0.00 gr"
            textSize = 16f
            setTypeface(null, Typeface.BOLD)
            gravity = Gravity.CENTER
            layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)
                .also { it.marginStart = 16 }
        }
        val btnDelete = ImageButton(this).apply {
            setImageResource(R.drawable.ic_delete)
            background = null
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).also { it.marginStart = 8 }
        }
        btnDelete.setOnClickListener {
            (rowLayout.parent as? LinearLayout)?.removeView(rowLayout)
        }
        edtPercent.doAfterTextChanged { text ->
            val percentage = text.toString().toDoubleOrNull() ?: 0.0
            val additiveAmount = if (percentage >= 100) 0.0 else (baseAmount * percentage) / (100.0 - percentage)
            txtIndividualResult.text = "${decimalFormat.format(additiveAmount)} gr"
        }
        rowLayout.addView(nameInputLayout)
        rowLayout.addView(percentInputLayout)
        rowLayout.addView(txtIndividualResult)
        rowLayout.addView(btnDelete)
        binding.componentsContainer.addView(rowLayout)
    }

    private fun generateSummaryTable() {
        binding.resultsContainer.removeAllViews()
        var totalAdditiveAmount = 0.0
        val headerRow = createTableRow("Bileşen Adı", "Yüzde (%)", "Miktar (gr)", isHeader = true)
        binding.resultsContainer.addView(headerRow)
        for (i in 0 until binding.componentsContainer.childCount) {
            val rowLayout = binding.componentsContainer.getChildAt(i) as LinearLayout
            val edtName = (rowLayout.getChildAt(0) as TextInputLayout).editText
            val edtPercent = (rowLayout.getChildAt(1) as TextInputLayout).editText
            if (edtName != null && edtPercent != null) {
                val componentName = (edtName.text?.toString() ?: "").ifBlank { "Bileşen ${i + 1}" }
                val percentage = edtPercent.text?.toString()?.toDoubleOrNull() ?: 0.0
                val additiveAmount = if (percentage >= 100) 0.0 else (baseAmount * percentage) / (100.0 - percentage)
                totalAdditiveAmount += additiveAmount
                val dataRow = createTableRow(
                    componentName,
                    "% ${decimalFormat.format(percentage)}",
                    decimalFormat.format(additiveAmount)
                )
                binding.resultsContainer.addView(dataRow)
            }
        }
        val divider = View(this).apply {
            layoutParams = LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, 2)
                .also { it.setMargins(0, 16, 0, 16) }
            setBackgroundColor(0xFFBDBDBD.toInt())
        }
        binding.resultsContainer.addView(divider)
        val totalAdditiveRow = createTableRow("Toplam Katkı Miktarı", "", decimalFormat.format(totalAdditiveAmount), isHeader = true)
        val totalMixture = baseAmount + totalAdditiveAmount
        val totalMixtureRow = createTableRow("Genel Toplam", "", decimalFormat.format(totalMixture), isHeader = true)
        binding.resultsContainer.addView(totalAdditiveRow)
        binding.resultsContainer.addView(totalMixtureRow)
        binding.resultsContainer.visibility = View.VISIBLE
    }

    private fun createTableRow(leftText: String, middleText: String, rightText: String, isHeader: Boolean = false): LinearLayout {
        val row = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT
            ).also { it.topMargin = 8 }
        }
        val leftTextView = TextView(this).apply {
            text = leftText
            layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 2f)
            textSize = if (isHeader) 16f else 14f
            setTypeface(null, if (isHeader) Typeface.BOLD else Typeface.NORMAL)
        }
        val middleTextView = TextView(this).apply {
            text = middleText
            gravity = Gravity.CENTER
            layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)
            textSize = if (isHeader) 16f else 14f
            setTypeface(null, if (isHeader) Typeface.BOLD else Typeface.NORMAL)
        }
        val rightTextView = TextView(this).apply {
            text = rightText
            gravity = Gravity.END
            layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)
            textSize = if (isHeader) 16f else 14f
            setTypeface(null, Typeface.BOLD)
        }
        row.addView(leftTextView)
        row.addView(middleTextView)
        row.addView(rightTextView)
        return row
    }

    private fun showSaveRecipeDialog() {
        val user = Firebase.auth.currentUser ?: return
        val db = Firebase.firestore
        db.collection("users").document(user.uid).collection("recipes")
            .get()
            .addOnSuccessListener { documents ->
                var maxRecipeNumber = 0
                for (doc in documents) {
                    val name = doc.getString("recipeName") ?: ""
                    if (name.startsWith("Reçete ")) {
                        val numberStr = name.substringAfter("Reçete ")
                        val number = numberStr.toIntOrNull()
                        if (number != null && number > maxRecipeNumber) {
                            maxRecipeNumber = number
                        }
                    }
                }
                val defaultRecipeName = "Reçete ${maxRecipeNumber + 1}"
                val dialogView = FrameLayout(this)
                val editText = EditText(this).apply {
                    setText(defaultRecipeName)
                    setSelection(text.length)
                    inputType = android.text.InputType.TYPE_CLASS_TEXT
                }
                val layoutParams = FrameLayout.LayoutParams(FrameLayout.LayoutParams.MATCH_PARENT, FrameLayout.LayoutParams.WRAP_CONTENT)
                layoutParams.setMargins(48, 16, 48, 0)
                editText.layoutParams = layoutParams
                dialogView.addView(editText)

                val dialog = MaterialAlertDialogBuilder(this)
                    .setTitle("Tarifi Kaydet")
                    .setMessage("Tarife bir isim verin:")
                    .setView(dialogView)
                    .setNegativeButton("İptal", null)
                    .setPositiveButton("Kaydet", null)
                    .create()

                dialog.setOnShowListener {
                    val positiveButton = dialog.getButton(AlertDialog.BUTTON_POSITIVE)
                    positiveButton.setOnClickListener {
                        // 1. HATA DÜZELTİLDİ: .toList() yerine .toString().trim() kullanıldı.
                        val recipeName = editText.text.toString().trim()

                        // 2. HATA DÜZELTİLDİ: isBlank() artık doğru çalışır.
                        if (recipeName.isBlank()) {
                            editText.error = "İsim alanı boş bırakılamaz."
                            return@setOnClickListener
                        }

                        // 3. HATA DÜZELTİLDİ: Sorgu artık String ile çalışır.
                        db.collection("users").document(user.uid).collection("recipes")
                            .whereEqualTo("recipeName", recipeName)
                            .get()
                            .addOnSuccessListener { nameCheckResult ->
                                if (nameCheckResult.isEmpty) {
                                    collectDataAndSave(recipeName)
                                    dialog.dismiss()
                                } else {
                                    // 4. HATA DÜZELTİLDİ: Toast mesajı ve error metni düzeltildi.
                                    editText.error = "'$recipeName' zaten mevcut!"
                                    Toast.makeText(this, "Bu isimde bir reçete zaten var.", Toast.LENGTH_LONG).show()
                                }
                            }
                            .addOnFailureListener {
                                Toast.makeText(this, "İsim kontrolü başarısız oldu", Toast.LENGTH_SHORT).show()
                            }
                    }
                }
                dialog.show()
            }
            .addOnFailureListener {
                Toast.makeText(this, "Mevcut reçeteler alınamadı: ${it.message}", Toast.LENGTH_LONG).show()
            }
    }

    private fun collectDataAndSave(recipeName: String) {
        val additivesList = mutableListOf<Additive>()
        for (i in 0 until binding.componentsContainer.childCount) {
            val rowLayout = binding.componentsContainer.getChildAt(i) as LinearLayout
            val edtName = (rowLayout.getChildAt(0) as TextInputLayout).editText
            val edtPercent = (rowLayout.getChildAt(1) as TextInputLayout).editText
            if (edtPercent?.text.toString().isNotBlank()) {
                val componentName = (edtName?.text?.toString() ?: "").ifBlank { "Bileşen ${i + 1}" }
                val percentage = edtPercent?.text.toString()?.toDoubleOrNull() ?: 0.0
                val amount = if (percentage >= 100) 0.0 else (baseAmount * percentage) / (100.0 - percentage)
                additivesList.add(Additive(name = componentName, percentage = percentage, amount = amount))
            }
        }
        if (additivesList.isEmpty()) {
            Toast.makeText(this, "Kaydedilecek geçerli bileşen bulunamadı.", Toast.LENGTH_SHORT).show()
            return
        }
        val recipeToSave = Recipe(
            recipeName = recipeName,
            baseAmount = baseAmount,
            additives = additivesList,
            timestamp = System.currentTimeMillis()
        )
        saveRecipeToFirestore(recipeToSave)
    }

    private fun saveRecipeToFirestore(recipe: Recipe) {
        val user = Firebase.auth.currentUser ?: return
        val db = Firebase.firestore
        db.collection("users").document(user.uid).collection("recipes")
            .add(recipe)
            .addOnSuccessListener {
                Toast.makeText(this, "'${recipe.recipeName}' başarıyla kaydedildi.", Toast.LENGTH_LONG).show()
            }
            .addOnFailureListener { e ->
                Toast.makeText(this, "Kaydetme hatası: ${e.message}", Toast.LENGTH_LONG).show()
            }
    }

    private fun signInAnonymously() {
        auth.signInAnonymously().addOnCompleteListener { task ->
            if (task.isSuccessful) {
                Log.d("FirebaseLogin", "Giriş Başarılı: ${auth.currentUser?.uid}")
            } else {
                Log.w("FirebaseLogin", "Giriş Hatası", task.exception)
                Toast.makeText(baseContext, "Kimlik doğrulama hatası.", Toast.LENGTH_SHORT).show()
            }
        }
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        if (item.itemId == android.R.id.home) {
            onBackPressedDispatcher.onBackPressed()
            return true
        }
        return super.onOptionsItemSelected(item)
    }
}