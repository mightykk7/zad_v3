package com.bignerdranch.android.zad_v3

import android.app.AlertDialog
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.*
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController

class HistoryFragment : Fragment() {

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View? {
        val view = inflater.inflate(R.layout.fragment_history, container, false)

        val listView = view.findViewById<ListView>(R.id.listView)
        val btnClear = view.findViewById<Button>(R.id.btnClear)
        val btnBack = view.findViewById<Button>(R.id.btnBack)

        // Загрузить историю
        val history = Storage.getHistory(requireContext()).reversed()
        val adapter = ArrayAdapter(requireContext(), android.R.layout.simple_list_item_1,
            history.map { "${it.name} - ${it.calories} ккал" })
        listView.adapter = adapter

        // Редактировать при долгом нажатии
        listView.onItemLongClickListener = AdapterView.OnItemLongClickListener { _, _, position, _ ->
            editRecipe(history[position], adapter, history)
            true
        }

        btnClear.setOnClickListener {
            Storage.clearHistory(requireContext())
            adapter.clear()
            Toast.makeText(context, "История очищена", Toast.LENGTH_SHORT).show()
        }

        btnBack.setOnClickListener {
            findNavController().navigate(R.id.back_to_search)
        }

        return view
    }

    private fun editRecipe(recipe: Recipe, adapter: ArrayAdapter<String>, history: List<Recipe>) {
        val view = layoutInflater.inflate(R.layout.dialog_details, null)
        val editName = view.findViewById<EditText>(R.id.editName)
        val editCalories = view.findViewById<EditText>(R.id.editCalories)

        editName.setText(recipe.name)
        editCalories.setText(recipe.calories.toString())

        AlertDialog.Builder(requireContext())
            .setTitle("Редактировать")
            .setView(view)
            .setPositiveButton("Сохранить") { _, _ ->
                recipe.name = editName.text.toString()
                recipe.calories = editCalories.text.toString().toIntOrNull() ?: 0
                Toast.makeText(context, "Изменения сохранены", Toast.LENGTH_SHORT).show()
                adapter.clear()
                adapter.addAll(history.map { "${it.name} - ${it.calories} ккал" })
            }
            .setNegativeButton("Отмена", null)
            .show()
    }
}