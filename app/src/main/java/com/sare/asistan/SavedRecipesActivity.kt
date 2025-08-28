// SavedRecipesActivity.kt
package com.sare.asistan

import android.content.Intent
import android.os.Bundle
import android.view.MenuItem
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.firebase.auth.ktx.auth
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.ktx.firestore
import com.google.firebase.ktx.Firebase
import com.sare.asistan.databinding.ActivitySavedRecipesBinding
import java.text.DecimalFormat

class SavedRecipesActivity : AppCompatActivity() {

    private lateinit var binding: ActivitySavedRecipesBinding
    private lateinit var recipeAdapter: RecipeAdapter
    private val recipeList = mutableListOf<Recipe>()
    private val decimalFormat=DecimalFormat("#,##0.00")

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivitySavedRecipesBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setSupportActionBar(binding.toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)

        setupRecyclerView()
        loadRecipes()
    }

    private fun setupRecyclerView() {
        recipeAdapter = RecipeAdapter(
            recipeList,
            onItemClicked = { recipe ->

                showRecipeDetailsDialog(recipe)
            },
            onDeleteClicked = { recipe, position ->
                showDeleteConfirmationDialog(recipe, position)
            }
        )
        binding.recyclerViewRecipes.layoutManager = LinearLayoutManager(this)
        binding.recyclerViewRecipes.adapter = recipeAdapter
    }

    private fun showRecipeDetailsDialog(recipe: Recipe){
        val detailsBuilder=StringBuilder()

        detailsBuilder.append("Ana Reçine: ${decimalFormat.format(recipe.baseAmount)} gr\n")
        detailsBuilder.append("--------------------\n\n")
        detailsBuilder.append("Bileşenler:\n")

        // Her bir katkı maddesini (additive) alt alta ekle
        recipe.additives.forEach { additive ->
            detailsBuilder.append(" • ${additive.name} (%${decimalFormat.format(additive.percentage)}): ${decimalFormat.format(additive.amount)} gr\n")
        }

        // Toplamları hesapla ve ekle
        val totalAdditiveAmount = recipe.additives.sumOf { it.amount }
        val totalMixture = recipe.baseAmount + totalAdditiveAmount
        detailsBuilder.append("\n--------------------\n")
        detailsBuilder.append("Toplam Katkı: ${decimalFormat.format(totalAdditiveAmount)} gr\n")
        detailsBuilder.append("Genel Toplam: ${decimalFormat.format(totalMixture)} gr")


        // MaterialAlertDialogBuilder ile diyalog penceresini oluştur
        MaterialAlertDialogBuilder(this)
            .setTitle(recipe.recipeName) // Başlık olarak reçete adını kullan
            .setMessage(detailsBuilder.toString()) // İçerik olarak oluşturduğumuz metni kullan
            .setPositiveButton("Kapat") { dialog, _ ->
                dialog.dismiss() // Kapat butonuna basılınca pencereyi kapat
            }
            .show()
    }


    private fun loadRecipes() {
        binding.progressBar.visibility = View.VISIBLE
        val user = Firebase.auth.currentUser ?: return

        Firebase.firestore.collection("users").document(user.uid).collection("recipes")
            .orderBy("timestamp", Query.Direction.DESCENDING)
            .get()
            .addOnSuccessListener { documents ->
                binding.progressBar.visibility = View.GONE
                if (documents.isEmpty) {
                    binding.txtEmptyList.visibility = View.VISIBLE
                } else {
                    val recipes = documents.toObjects(Recipe::class.java)
                    recipeList.clear()
                    recipeList.addAll(recipes)
                    recipeAdapter.notifyDataSetChanged() // Adapter'a verinin değiştiğini haber ver
                }
            }
            .addOnFailureListener { exception ->
                binding.progressBar.visibility = View.GONE
                Toast.makeText(this, "Veriler alınamadı: ${exception.message}", Toast.LENGTH_LONG).show()
            }
    }

    private fun showDeleteConfirmationDialog(recipe: Recipe, position: Int) {
        MaterialAlertDialogBuilder(this)
            .setTitle("Reçeteyi Sil")
            .setMessage("'${recipe.recipeName}' adlı reçeteyi silmek istediğinizden emin misiniz? Bu işlem geri alınamaz.")
            .setNegativeButton("İptal", null)
            .setPositiveButton("Sil") { _, _ ->
                deleteRecipeFromFirestore(recipe, position)
            }
            .show()
    }

    private fun deleteRecipeFromFirestore(recipe: Recipe, position: Int) {
        val user = Firebase.auth.currentUser ?: return

        // Silme işlemi için tarifin ID'sini kullanıyoruz
        Firebase.firestore.collection("users").document(user.uid).collection("recipes").document(recipe.id)
            .delete()
            .addOnSuccessListener {
                Toast.makeText(this, "'${recipe.recipeName}' silindi.", Toast.LENGTH_SHORT).show()
                // Veritabanından silme başarılı olursa, yerel listeden ve arayüzden de sil
                recipeAdapter.removeItem(position)
                if (recipeList.isEmpty()) {
                    binding.txtEmptyList.visibility = View.VISIBLE
                }
            }
            .addOnFailureListener { e ->
                Toast.makeText(this, "Silme hatası: ${e.message}", Toast.LENGTH_SHORT).show()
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