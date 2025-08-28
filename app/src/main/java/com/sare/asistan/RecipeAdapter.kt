// RecipeAdapter.kt
package com.sare.asistan

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.sare.asistan.databinding.ItemRecipeBinding
import java.text.DecimalFormat
import java.text.SimpleDateFormat
import java.util.*

class RecipeAdapter(
    private val recipes: MutableList<Recipe>,
    private val onItemClicked: (Recipe) -> Unit, // Satır tıklaması için listener
    private val onDeleteClicked: (Recipe, Int) -> Unit
) : RecyclerView.Adapter<RecipeAdapter.RecipeViewHolder>() {

    class RecipeViewHolder(val binding: ItemRecipeBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecipeViewHolder {
        val binding = ItemRecipeBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return RecipeViewHolder(binding)
    }

    override fun onBindViewHolder(holder: RecipeViewHolder, position: Int) {
        val recipe = recipes[position]
        val decimalFormat = DecimalFormat("#,##0.00")

        holder.binding.txtRecipeName.text = recipe.recipeName
        holder.binding.txtRecipeBaseAmount.text = "Ana Reçine: ${decimalFormat.format(recipe.baseAmount)} gr"

        val sdf = SimpleDateFormat("dd.MM.yyyy HH:mm", Locale.getDefault())
        val date = Date(recipe.timestamp)
        holder.binding.txtRecipeDate.text = sdf.format(date)

        // Satırın tamamına tıklandığında listener'ı tetikle
        holder.itemView.setOnClickListener {
            onItemClicked(recipe)
        }

        holder.binding.btnDeleteRecipe.setOnClickListener {
            onDeleteClicked(recipe, position)
        }
    }

    override fun getItemCount(): Int {
        return recipes.size
    }

    fun removeItem(position: Int) {
        recipes.removeAt(position)
        notifyItemRemoved(position)
        notifyItemRangeChanged(position, recipes.size)
    }
}