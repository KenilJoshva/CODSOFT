package com.quote.quoteoftheday

import android.os.Bundle
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.ListView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity

class FavoritesActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_favorites)

        val listView = findViewById<ListView>(R.id.favoritesListView)
        val btnClear = findViewById<Button>(R.id.btnClear)

        val sharedPreferences = getSharedPreferences("FavoriteQuotes", MODE_PRIVATE)


        val savedQuotes = sharedPreferences.getStringSet("quotes", mutableSetOf())?.toMutableList() ?: mutableListOf()


        val adapter = ArrayAdapter(this, android.R.layout.simple_list_item_1, savedQuotes)
        listView.adapter = adapter


        btnClear.setOnClickListener {

            sharedPreferences.edit().remove("quotes").apply()


            savedQuotes.clear()
            adapter.notifyDataSetChanged()


            Toast.makeText(this, "All favorites deleted!", Toast.LENGTH_SHORT).show()
        }
    }
}