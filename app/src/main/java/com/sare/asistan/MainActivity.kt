package com.sare.asistan

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.sare.asistan.databinding.ActivityMainBinding

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.btnNext.setOnClickListener {
            val baseAmountStr = binding.edtBaseAmount.text.toString()
            val componentCountStr = binding.edtComponentCount.text.toString()

            if (baseAmountStr.isEmpty() || componentCountStr.isEmpty()) {
                Toast.makeText(this, "Lütfen tüm alanları doldurun.", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val baseAmount = baseAmountStr.toDoubleOrNull()
            val componentCount = componentCountStr.toIntOrNull()

            if (baseAmount == null || baseAmount <= 0 || componentCount == null || componentCount <= 0) {
                Toast.makeText(this, "Lütfen geçerli sayılar girin.", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            // CalculationActivity'yi başlatmak için bir Intent oluştur
            val intent = Intent(this, CalculationActivity::class.java).apply {
                // Verileri diğer aktiviteye gönder
                putExtra("BASE_AMOUNT", baseAmount)
                putExtra("COMPONENT_COUNT", componentCount)
            }
            startActivity(intent)
        }
    }
}