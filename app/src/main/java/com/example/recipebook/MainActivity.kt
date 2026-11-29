package com.example.recipebook

import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.ItemTouchHelper
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.recipebook.databinding.ActivityMainBinding

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private lateinit var adapter: RecipeAdapter
    private val recipeList = mutableListOf<Recipe>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupRecyclerView()
        setupButtons()
        loadInitialSampleRecipes()
    }

    private fun setupRecyclerView() {
        adapter = RecipeAdapter { recipe ->
            showRecipeDialog(recipe)
        }
        binding.recyclerViewRecipes.layoutManager = LinearLayoutManager(this)
        binding.recyclerViewRecipes.adapter = adapter

        val swipeCallback = RecipeSwipeCallback(adapter) { recipeToDelete ->
            deleteRecipe(recipeToDelete)
        }
        val itemTouchHelper = ItemTouchHelper(swipeCallback)
        itemTouchHelper.attachToRecyclerView(binding.recyclerViewRecipes)
    }

    private fun setupButtons() {
        binding.btnAddSweet.setOnClickListener {
            addRecipe(Flavor.SWEET)
        }

        binding.btnAddSavory.setOnClickListener {
            addRecipe(Flavor.SAVORY)
        }
    }

    private fun loadInitialSampleRecipes() {
        recipeList.clear()

        // SWEET RECIPES
        recipeList.add(
            Recipe(
                title = "Chocolate Cake",
                description = "A soft and moist chocolate cake made with cocoa powder, flour, sugar, eggs, and butter.",
                flavor = Flavor.SWEET
            )
        )
        recipeList.add(
            Recipe(
                title = "Strawberry Pancakes",
                description = "Fluffy pancakes topped with fresh strawberries and maple syrup.",
                flavor = Flavor.SWEET
            )
        )

        // SAVORY RECIPES
        recipeList.add(
            Recipe(
                title = "Chicken Adobo",
                description = "A Filipino dish made with chicken simmered in soy sauce, vinegar, garlic, peppercorns, and bay leaves.",
                flavor = Flavor.SAVORY
            )
        )
        recipeList.add(
            Recipe(
                title = "Garlic Fried Rice",
                description = "Filipino-style fried rice cooked with garlic, oil, and leftover rice.",
                flavor = Flavor.SAVORY
            )
        )

        adapter.updateRecipes(recipeList)
    }

    private fun addRecipe(flavor: Flavor) {
        val title = binding.etRecipeTitle.text?.toString()?.trim() ?: ""
        val description = binding.etRecipeDescription.text?.toString()?.trim() ?: ""

        if (title.isEmpty() || description.isEmpty()) {
            Toast.makeText(this, getString(R.string.toast_empty_fields), Toast.LENGTH_SHORT).show()
            return
        }

        val newRecipe = Recipe(title = title, description = description, flavor = flavor)
        recipeList.add(newRecipe)
        adapter.updateRecipes(recipeList)

        binding.etRecipeTitle.text?.clear()
        binding.etRecipeDescription.text?.clear()

        val toastMessage = if (flavor == Flavor.SWEET) {
            getString(R.string.toast_sweet_added)
        } else {
            getString(R.string.toast_savory_added)
        }
        Toast.makeText(this, toastMessage, Toast.LENGTH_SHORT).show()
    }

    private fun deleteRecipe(recipe: Recipe) {
        recipeList.remove(recipe)
        adapter.updateRecipes(recipeList)
        val message = getString(R.string.toast_deleted, recipe.title)
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show()
    }

    private fun showRecipeDialog(recipe: Recipe) {
        AlertDialog.Builder(this)
            .setTitle(recipe.title)
            .setMessage(recipe.description)
            .setPositiveButton(R.string.dialog_ok) { dialog, _ ->
                dialog.dismiss()
            }
            .create()
            .show()
    }
}
