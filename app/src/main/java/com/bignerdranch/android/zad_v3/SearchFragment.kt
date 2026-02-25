package com.bignerdranch.android.zad_v3


import android.app.AlertDialog
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.*
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import kotlinx.coroutines.MainScope
import kotlinx.coroutines.launch

class SearchFragment : Fragment() {

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View? {
        val view = inflater.inflate(R.layout.fragment_search, container, false)

        val editText = view.findViewById<EditText>(R.id.editText)
        val btnSearch = view.findViewById<Button>(R.id.btnSearch)
        val btnHistory = view.findViewById<Button>(R.id.btnHistory)
        val txtLast = view.findViewById<TextView>(R.id.text)

        // Показать последний рецепт
        Storage.getLast(requireContext())?.let {
            txtLast.text = "Последний: ${it.name} (${it.calories} ккал)"
        }

        btnSearch.setOnClickListener {
            val query = editText.text.toString()
            if (query.isNotEmpty()) {
                searchRecipes(query)
            } else {
                Toast.makeText(context, "Введите запрос", Toast.LENGTH_SHORT).show()
            }
        }

        btnHistory.setOnClickListener {
            findNavController().navigate(R.id.to_history)
        }

        return view
    }

    private fun searchRecipes(query: String) {
        MainScope().launch {
            try {
                val recipes = ApiService.searchRecipes(query)
                showRecipeList(recipes)
            } catch (e: Exception) {
                Toast.makeText(context, "Ошибка: ${e.message}", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun showRecipeList(recipes: List<Recipe>) {
        val items = recipes.map { it.name }.toTypedArray()

        AlertDialog.Builder(requireContext())
            .setTitle("Рецепты")
            .setItems(items) { _, which ->
                loadRecipeDetails(recipes[which].id)
            }
            .setNegativeButton("Отмена", null)
            .show()
    }

    private fun loadRecipeDetails(id: Int) {
        MainScope().launch {
            try {
                val detail = ApiService.getRecipeDetails(id)
                showRecipeDetails(detail.toRecipe())
            } catch (e: Exception) {
                Toast.makeText(context, "Ошибка загрузки", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun showRecipeDetails(recipe: Recipe) {
        val view = layoutInflater.inflate(R.layout.dialog_details, null)
        val textTitle = view.findViewById<TextView>(R.id.textRecipeTitle)
        val editName = view.findViewById<EditText>(R.id.editName)
        val editCalories = view.findViewById<EditText>(R.id.editCalories)

        textTitle.text = "Рецепт: ${recipe.name}"
        editName.setText(recipe.name)
        editCalories.setText(recipe.calories.toString())

        // Создаём диалог с обработкой кнопок
        val builder = AlertDialog.Builder(requireContext())
            .setTitle("Редактирование")
            .setView(view)
            .setPositiveButton("Сохранить") { dialog, _ ->
                val newName = editName.text.toString().trim()
                val newCalories = editCalories.text.toString().toIntOrNull() ?: recipe.calories

                if (newName.isNotEmpty()) {
                    recipe.name = newName
                    recipe.calories = newCalories
                    Storage.saveLast(requireContext(), recipe)

                    // Обновляем отображение на главном экране
                    view?.findViewById<TextView>(R.id.text)?.text =
                        "Последний: ${recipe.name} (${recipe.calories} ккал)"

                    Toast.makeText(context, "Сохранено", Toast.LENGTH_SHORT).show()
                }
                dialog.dismiss()
            }
            .setNegativeButton("Отмена") { dialog, _ ->
                dialog.dismiss()
            }

        val dialog = builder.create()
        dialog.show()
    }

}