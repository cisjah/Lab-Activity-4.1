package com.example.recipebook

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView
import com.example.recipebook.databinding.ItemFlavorBinding
import com.example.recipebook.databinding.ItemRecipeBinding

sealed class DisplayItem {
    data class Header(val title: String, val flavor: Flavor) : DisplayItem()
    data class RecipeItem(val recipe: Recipe) : DisplayItem()
}

class RecipeAdapter(
    private val onRecipeClick: (Recipe) -> Unit
) : RecyclerView.Adapter<RecyclerView.ViewHolder>() {

    private val displayItems = mutableListOf<DisplayItem>()

    companion object {
        private const val TYPE_HEADER = 0
        private const val TYPE_RECIPE = 1
    }

    fun updateRecipes(recipes: List<Recipe>) {
        displayItems.clear()

        val sweetRecipes = recipes.filter { it.flavor == Flavor.SWEET }
        val savoryRecipes = recipes.filter { it.flavor == Flavor.SAVORY }

        // Category Headers and their corresponding recipe items
        displayItems.add(DisplayItem.Header("SWEET RECIPES", Flavor.SWEET))
        displayItems.addAll(sweetRecipes.map { DisplayItem.RecipeItem(it) })

        displayItems.add(DisplayItem.Header("SAVORY RECIPES", Flavor.SAVORY))
        displayItems.addAll(savoryRecipes.map { DisplayItem.RecipeItem(it) })

        notifyDataSetChanged()
    }

    fun isHeader(position: Int): Boolean {
        return getItemViewType(position) == TYPE_HEADER
    }

    fun getRecipeAt(position: Int): Recipe? {
        val item = displayItems.getOrNull(position)
        return (item as? DisplayItem.RecipeItem)?.recipe
    }

    override fun getItemViewType(position: Int): Int {
        return when (displayItems[position]) {
            is DisplayItem.Header -> TYPE_HEADER
            is DisplayItem.RecipeItem -> TYPE_RECIPE
        }
    }

    override fun getItemCount(): Int = displayItems.size

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
        val inflater = LayoutInflater.from(parent.context)
        return if (viewType == TYPE_HEADER) {
            val binding = ItemFlavorBinding.inflate(inflater, parent, false)
            HeaderViewHolder(binding)
        } else {
            val binding = ItemRecipeBinding.inflate(inflater, parent, false)
            RecipeViewHolder(binding)
        }
    }

    override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
        when (val item = displayItems[position]) {
            is DisplayItem.Header -> (holder as HeaderViewHolder).bind(item)
            is DisplayItem.RecipeItem -> (holder as RecipeViewHolder).bind(item.recipe)
        }
    }

    inner class HeaderViewHolder(private val binding: ItemFlavorBinding) :
        RecyclerView.ViewHolder(binding.root) {

        fun bind(header: DisplayItem.Header) {
            binding.tvHeaderTitle.text = header.title

            val context = binding.root.context
            if (header.flavor == Flavor.SWEET) {
                binding.imgHeaderIcon.setImageResource(R.drawable.ic_sweet)
                binding.headerContainer.setBackgroundResource(R.drawable.bg_sweet_header)
                binding.tvHeaderTitle.setTextColor(ContextCompat.getColor(context, R.color.sweet_color))
            } else {
                binding.imgHeaderIcon.setImageResource(R.drawable.ic_savory)
                binding.headerContainer.setBackgroundResource(R.drawable.bg_savory_header)
                binding.tvHeaderTitle.setTextColor(ContextCompat.getColor(context, R.color.savory_color))
            }
        }
    }

    inner class RecipeViewHolder(private val binding: ItemRecipeBinding) :
        RecyclerView.ViewHolder(binding.root) {

        fun bind(recipe: Recipe) {
            binding.tvRecipeTitle.text = recipe.title

            val context = binding.root.context
            if (recipe.flavor == Flavor.SWEET) {
                binding.tvRecipeFlavorTag.text = "Sweet"
                binding.tvRecipeFlavorTag.setTextColor(ContextCompat.getColor(context, R.color.sweet_color))
                binding.tvRecipeFlavorTag.setBackgroundResource(R.drawable.bg_sweet_header)
            } else {
                binding.tvRecipeFlavorTag.text = "Savory"
                binding.tvRecipeFlavorTag.setTextColor(ContextCompat.getColor(context, R.color.savory_color))
                binding.tvRecipeFlavorTag.setBackgroundResource(R.drawable.bg_savory_header)
            }

            binding.root.setOnClickListener {
                onRecipeClick(recipe)
            }
        }
    }
}
