package com.quote.quoteoftheday

import android.content.Intent
import android.graphics.Color
import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.widget.Button
import android.widget.ImageButton
import android.widget.RelativeLayout
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.airbnb.lottie.LottieAnimationView

class MainActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)


        val quoteDisplaytextview = findViewById<TextView>(R.id.tvQuote)
        val generateQuoteButton = findViewById<Button>(R.id.btnNewQuote)
        val shareActionsButton = findViewById<ImageButton>(R.id.btnShare)
        val bookmarkButton = findViewById<ImageButton>(R.id.btnFavorite)
        val openLibraryButton = findViewById<Button>(R.id.btnViewFavorites)
        val mainScreenContainer = findViewById<RelativeLayout>(R.id.rootLayout)
        val messageCardView = findViewById<androidx.cardview.widget.CardView>(R.id.quoteCard)
        val quoteRepository = findViewById<LottieAnimationView>(R.id.lottieAnimation)


        val quotes = listOf(
            "Code is like humor. When you have to explain it, it’s bad.",
            "First, solve the problem. Then, write the code.",
            "Make it work, make it right, make it fast.",
            "Simplicity is the soul of efficiency.",
            "Experience is the name everyone gives to their mistakes.",
            "Java is to JavaScript what car is to Carpet."
        )


        val colorPalettes = listOf(
            Pair("#00C6FF", "#0072FF"),
            Pair("#F7971E", "#FFD200"),
            Pair("#8E2DE2", "#4A00E0"),
            Pair("#11998e", "#38ef7d"),
            Pair("#FC466B", "#3F5EFB"),
            Pair("#FF0099", "#493240")
        )

        val sharedPreferences = getSharedPreferences("FavoriteQuotes", MODE_PRIVATE)


        generateQuoteButton.setOnClickListener {
            quoteRepository.playAnimation()


            generateQuoteButton.animate().scaleX(0.9f).scaleY(0.9f).setDuration(100).withEndAction {
                generateQuoteButton.animate().scaleX(1f).scaleY(1f).setDuration(100).start()
            }.start()


            messageCardView.animate().alpha(0f).translationY(50f).setDuration(300).withEndAction {
                quoteDisplaytextview.text = quotes.random()


                val (startColor, endColor) = colorPalettes.random()
                val gradient = GradientDrawable(
                    GradientDrawable.Orientation.TOP_BOTTOM,
                    intArrayOf(Color.parseColor(startColor), Color.parseColor(endColor))
                )
                gradient.cornerRadius = 0f
                mainScreenContainer.background = gradient


                messageCardView.animate().alpha(1f).translationY(0f).setDuration(300).start()
            }.start()
        }


        bookmarkButton.setOnClickListener {
            val currentQuote = quoteDisplaytextview.text.toString()
            val favorites = sharedPreferences.getStringSet("quotes", mutableSetOf())?.toMutableSet() ?: mutableSetOf()

            if (favorites.contains(currentQuote)) {
                Toast.makeText(this, "Already in favorites!", Toast.LENGTH_SHORT).show()
            } else {
                favorites.add(currentQuote)
                sharedPreferences.edit().putStringSet("quotes", favorites).apply()
                Toast.makeText(this, "Saved to Favorites! ❤️", Toast.LENGTH_SHORT).show()
            }
        }

        openLibraryButton.setOnClickListener {
            startActivity(Intent(this, FavoritesActivity::class.java))
        }

        shareActionsButton.setOnClickListener {
            val shareIntent = Intent(Intent.ACTION_SEND).apply {
                type = "text/plain"
                putExtra(Intent.EXTRA_TEXT, "Today's Quote: ${quoteDisplaytextview.text}")
            }
            startActivity(Intent.createChooser(shareIntent, "Share via"))
        }
    }
}